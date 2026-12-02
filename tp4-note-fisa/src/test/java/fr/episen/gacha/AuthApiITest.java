package fr.episen.gacha;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.client.RestTestClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.episen.gacha.Entities.Role;
import fr.episen.gacha.Entities.UserProfile;
import fr.episen.gacha.Repository.UserProfileRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthApiITest {

  private static final String API = "/api";

  @Autowired
  private UserProfileRepository userProfileRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  private final ObjectMapper objectMapper = new ObjectMapper();

  @LocalServerPort
  private int port;

  private RestTestClient client;

  @BeforeEach
  void setUp() {

    client = RestTestClient.bindToServer()
        .baseUrl("http://localhost:" + port)
        .build();

    userProfileRepository.deleteAll();
  }

  @Test
  void register_shouldCreatePlayer() throws Exception {
    String request = """
        {
            "username": "alice",
            "password": "secret123"
        }
        """;

    var response = client.post()
        .uri(API + "/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .body(request)
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody()
        .returnResult();

    JsonNode json = objectMapper.readTree(response.getResponseBody());

    assertThat(json.get("id").asLong())
        .isPositive();

    assertThat(json.get("username").asText())
        .isEqualTo("alice");

    assertThat(json.get("gems").asInt())
        .isEqualTo(500);

    assertThat(json.get("createdAt").asText())
        .isNotBlank();

    assertThat(json.has("password"))
        .isFalse();

    UserProfile user = userProfileRepository
        .findByUsername("alice")
        .orElseThrow();

    assertThat(user.getRole())
        .isEqualTo(Role.USER);

    assertThat(user.getGems())
        .isEqualTo(500);

    assertThat(user.getPassword())
        .isNotEqualTo("secret123");

    assertThat(passwordEncoder.matches(
        "secret123",
        user.getPassword())).isTrue();
  }

  @Test
  void register_shouldRejectDuplicateUsername() throws Exception {
    UserProfile existingUser = UserProfile.builder()
        .username("alice")
        .password(passwordEncoder.encode("secret123"))
        .role(Role.USER)
        .gems(500)
        .build();

    userProfileRepository.save(existingUser);

    String request = """
        {
            "username": "alice",
            "password": "anotherPassword123"
        }
        """;

    var response = client.post()
        .uri(API + "/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .body(request)
        .exchange()
        .expectStatus()
        .isEqualTo(409)
        .expectBody()
        .returnResult();

    JsonNode json = objectMapper.readTree(response.getResponseBody());

    assertThat(json.get("code").asText())
        .isEqualTo("USERNAME_ALREADY_EXISTS");

    assertThat(userProfileRepository.findAll())
        .hasSize(1);
  }

  @Test
  void register_shouldRejectUsernameTooShort() {
    String request = """
        {
            "username": "ab",
            "password": "secret123"
        }
        """;

    client.post()
        .uri(API + "/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .body(request)
        .exchange()
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void register_shouldRejectPasswordTooShort() {
    String request = """
        {
            "username": "alice",
            "password": "short"
        }
        """;

    client.post()
        .uri(API + "/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .body(request)
        .exchange()
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void register_shouldRejectMissingUsername() {
    String request = """
        {
            "password": "secret123"
        }
        """;

    client.post()
        .uri(API + "/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .body(request)
        .exchange()
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void register_shouldRejectMissingPassword() {
    String request = """
        {
            "username": "alice"
        }
        """;

    client.post()
        .uri(API + "/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .body(request)
        .exchange()
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void login_shouldReturnTokenAndPlayer() throws Exception {
    UserProfile user = UserProfile.builder()
        .username("alice")
        .password(passwordEncoder.encode("secret123"))
        .role(Role.USER)
        .gems(500)
        .build();

    userProfileRepository.save(user);

    String request = """
        {
            "username": "alice",
            "password": "secret123"
        }
        """;

    var response = client.post()
        .uri(API + "/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .body(request)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .returnResult();

    JsonNode json = objectMapper.readTree(response.getResponseBody());

    assertThat(json.get("token").asText())
        .isNotBlank();

    JsonNode player = json.get("player");

    assertThat(player.get("id").asLong())
        .isEqualTo(user.getId());

    assertThat(player.get("username").asText())
        .isEqualTo("alice");

    assertThat(player.get("gems").asInt())
        .isEqualTo(500);

    assertThat(player.get("createdAt").asText())
        .isNotBlank();

    assertThat(player.has("password"))
        .isFalse();
  }

  @Test
  void login_shouldRejectWrongPassword() throws Exception {
    UserProfile user = UserProfile.builder()
        .username("alice")
        .password(passwordEncoder.encode("secret123"))
        .role(Role.USER)
        .gems(500)
        .build();

    userProfileRepository.save(user);

    String request = """
        {
            "username": "alice",
            "password": "wrongPassword"
        }
        """;

    var response = client.post()
        .uri(API + "/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .body(request)
        .exchange()
        .expectStatus()
        .isUnauthorized()
        .expectBody()
        .returnResult();

    JsonNode json = objectMapper.readTree(response.getResponseBody());

    assertThat(json.get("code").asText())
        .isEqualTo("INVALID_CREDENTIALS");
  }

  @Test
  void login_shouldRejectUnknownUsername() throws Exception {
    String request = """
        {
            "username": "does_not_exist",
            "password": "secret123"
        }
        """;

    var response = client.post()
        .uri(API + "/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .body(request)
        .exchange()
        .expectStatus()
        .isUnauthorized()
        .expectBody()
        .returnResult();

    JsonNode json = objectMapper.readTree(response.getResponseBody());

    assertThat(json.get("code").asText())
        .isEqualTo("INVALID_CREDENTIALS");
  }
}