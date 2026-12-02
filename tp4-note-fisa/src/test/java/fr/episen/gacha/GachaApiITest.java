package fr.episen.gacha;

import java.time.OffsetDateTime;
import java.util.Set;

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
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import fr.episen.gacha.Entities.Banner;
import fr.episen.gacha.Entities.Character;
import fr.episen.gacha.Entities.Element;
import fr.episen.gacha.Entities.InventoryItem;
import fr.episen.gacha.Entities.Rates;
import fr.episen.gacha.Entities.Role;
import fr.episen.gacha.Entities.UserProfile;
import fr.episen.gacha.Repository.BannerRepository;
import fr.episen.gacha.Repository.CharacterRepository;
import fr.episen.gacha.Repository.InventoryItemRepository;
import fr.episen.gacha.Repository.PullHistoryRepository;
import fr.episen.gacha.Repository.UserProfileRepository;
import fr.episen.gacha.model.LoginRequestDTO;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GachaApiITest {

  private static final String TEST_USERNAME = "gacha_test_user";
  private static final String TEST_PASSWORD = "password123";

  private static final int INITIAL_GEMS = 1000;
  private static final int PULL_COST = 10;

  @LocalServerPort
  private int port;

  private RestTestClient restTestClient;

  private final ObjectMapper objectMapper = new ObjectMapper()
      .registerModule(new JavaTimeModule());

  @Autowired
  private UserProfileRepository userProfileRepository;

  @Autowired
  private BannerRepository bannerRepository;

  @Autowired
  private CharacterRepository characterRepository;

  @Autowired
  private InventoryItemRepository inventoryRepository;

  @Autowired
  private PullHistoryRepository pullHistoryRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  private Long userId;
  private Long bannerId;
  private String token;

  @BeforeEach
  void setUp() throws Exception {
    cleanDatabase();
    createTestCharacters();
    createTestUser();
    createTestBanner();

    restTestClient = RestTestClient
        .bindToServer()
        .baseUrl("http://localhost:" + port + "/api")
        .build();

    token = login(TEST_USERNAME, TEST_PASSWORD);
  }

  // ---------------------------------------------------------------------------
  // Successful pulls
  // ---------------------------------------------------------------------------

  @Test
  void pull_shouldReturnSuccessfulResponse() throws Exception {
    OffsetDateTime before = OffsetDateTime.now();

    JsonNode json = pullAndGetJson(1);

    OffsetDateTime after = OffsetDateTime.now();

    assertThat(json.get("bannerId").asLong())
        .isEqualTo(bannerId);

    assertThat(json.get("count").asInt())
        .isEqualTo(1);

    assertThat(json.get("cost").asInt())
        .isEqualTo(PULL_COST);

    assertThat(json.get("remainingGems").asInt())
        .isEqualTo(INITIAL_GEMS - PULL_COST);

    assertThat(json.get("results"))
        .isNotNull();

    assertThat(json.get("results"))
        .hasSize(1);

    assertThat(json.get("pulledAt"))
        .isNotNull();

    OffsetDateTime pulledAt = OffsetDateTime.parse(
        json.get("pulledAt").asText());

    assertThat(pulledAt)
        .isBetween(
            before.minusSeconds(1),
            after.plusSeconds(1));
  }

  @Test
  void pull_shouldReturnTheExpectedCharacter() throws Exception {
    Character expectedCharacter = makeBannerDeterministic();

    JsonNode json = pullAndGetJson(1);

    JsonNode result = json.get("results").get(0);

    assertThat(result)
        .isNotNull();

    assertThat(result.get("character"))
        .isNotNull();

    JsonNode returnedCharacter = result.get("character");

    assertThat(returnedCharacter.get("id").asLong())
        .isEqualTo(expectedCharacter.getId());

    assertThat(returnedCharacter.get("name").asText())
        .isEqualTo(expectedCharacter.getName());

    assertThat(returnedCharacter.get("rarity").asInt())
        .isEqualTo(expectedCharacter.getRarity());

    assertThat(returnedCharacter.get("element").asText())
        .isEqualTo(expectedCharacter.getElement().name().toLowerCase());
  }

  @Test
  void pull_ten_shouldReturnTenResults() throws Exception {
    OffsetDateTime before = OffsetDateTime.now();

    JsonNode json = pullAndGetJson(10);

    OffsetDateTime after = OffsetDateTime.now();

    assertThat(json.get("count").asInt())
        .isEqualTo(10);

    assertThat(json.get("cost").asInt())
        .isEqualTo(PULL_COST * 10);

    assertThat(json.get("remainingGems").asInt())
        .isEqualTo(INITIAL_GEMS - (PULL_COST * 10));

    assertThat(json.get("results"))
        .isNotNull();

    assertThat(json.get("results"))
        .hasSize(10);

    assertThat(json.get("pulledAt"))
        .isNotNull();

    OffsetDateTime pulledAt = OffsetDateTime.parse(
        json.get("pulledAt").asText());

    assertThat(pulledAt)
        .isBetween(
            before.minusSeconds(1),
            after.plusSeconds(1));
  }

  // ---------------------------------------------------------------------------
  // Gems
  // ---------------------------------------------------------------------------

  @Test
  void pull_shouldDeductGems() {
    UserProfile before = userProfileRepository
        .findById(userId)
        .orElseThrow();

    assertThat(before.getGems())
        .isEqualTo(INITIAL_GEMS);

    pull(1)
        .expectStatus()
        .isOk();

    UserProfile after = userProfileRepository
        .findById(userId)
        .orElseThrow();

    assertThat(after.getGems())
        .isEqualTo(INITIAL_GEMS - PULL_COST);
  }

  // ---------------------------------------------------------------------------
  // History
  // ---------------------------------------------------------------------------

  @Test
  void pull_shouldCreateHistory() {
    assertThat(getHistoryCount())
        .isZero();

    pull(1)
        .expectStatus()
        .isOk();

    assertThat(getHistoryCount())
        .isEqualTo(1);
  }

  @Test
  void pull_ten_shouldCreateTenHistoryEntries() {
    assertThat(getHistoryCount())
        .isZero();

    pull(10)
        .expectStatus()
        .isOk();

    assertThat(getHistoryCount())
        .isEqualTo(10);
  }

  // ---------------------------------------------------------------------------
  // Validation / errors
  // ---------------------------------------------------------------------------

  @Test
  void pull_shouldRejectInvalidCount() {
    pull(5)
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void pull_shouldRejectUnauthenticatedRequest() {
    restTestClient
        .post()
        .uri("/banners/{bannerId}/pull", bannerId)
        .contentType(MediaType.APPLICATION_JSON)
        .body(pullRequest(1))
        .exchange()
        .expectStatus()
        .isUnauthorized();
  }

  @Test
  void pull_shouldRejectInvalidToken() {
    restTestClient
        .post()
        .uri("/banners/{bannerId}/pull", bannerId)
        .header("Authorization", "Bearer invalid-token")
        .contentType(MediaType.APPLICATION_JSON)
        .body(pullRequest(1))
        .exchange()
        .expectStatus()
        .isUnauthorized();
  }

  @Test
  void pull_shouldRejectInsufficientGems() {
    UserProfile user = userProfileRepository
        .findById(userId)
        .orElseThrow();

    user.setGems(0);
    userProfileRepository.save(user);

    pull(1)
        .expectStatus()
        .isEqualTo(409);
  }

  @Test
  void pull_shouldRejectInactiveBanner() {
    Banner banner = bannerRepository
        .findById(bannerId)
        .orElseThrow();

    banner.setEnabled(false);
    bannerRepository.save(banner);

    pull(1)
        .expectStatus()
        .isEqualTo(409);
  }

  @Test
  void pull_shouldRejectUnknownBanner() {
    restTestClient
        .post()
        .uri("/banners/{bannerId}/pull", 999999L)
        .header("Authorization", "Bearer " + token)
        .contentType(MediaType.APPLICATION_JSON)
        .body(pullRequest(1))
        .exchange()
        .expectStatus()
        .isNotFound();
  }

  // ---------------------------------------------------------------------------
  // Inventory
  // ---------------------------------------------------------------------------

  @Test
  void pull_shouldIncreaseInventoryQuantityForDuplicateCharacter() {
    Character character = makeBannerDeterministic();

    pull(1)
        .expectStatus()
        .isOk();

    pull(1)
        .expectStatus()
        .isOk();

    assertThat(inventoryRepository.countByUserProfileId(userId))
        .isEqualTo(1);

    InventoryItem inventoryItem = inventoryRepository
        .findByUserProfileAndCharacter(
            userProfileRepository.findById(userId).orElseThrow(),
            character)
        .orElseThrow();

    assertThat(inventoryItem.getQuantity())
        .isEqualTo(2);
  }

  @Test
  void pull_shouldMarkFirstCharacterAsNewAndSecondAsDuplicate()
      throws Exception {

    makeBannerDeterministic();

    JsonNode firstJson = pullAndGetJson(1);

    assertThat(firstJson.get("results"))
        .isNotNull();

    assertThat(firstJson.get("results").get(0).get("isNew").asBoolean())
        .isTrue();

    JsonNode secondJson = pullAndGetJson(1);

    assertThat(secondJson.get("results"))
        .isNotNull();

    assertThat(secondJson.get("results").get(0).get("isNew").asBoolean())
        .isFalse();
  }

  // ---------------------------------------------------------------------------
  // Test setup helpers
  // ---------------------------------------------------------------------------

  private void cleanDatabase() {
    pullHistoryRepository.deleteAll();
    inventoryRepository.deleteAll();
    bannerRepository.deleteAll();
    characterRepository.deleteAll();
    userProfileRepository.deleteAll();
  }

  private void createTestCharacters() {
    characterRepository.save(
        Character.builder()
            .name("Test Character 1")
            .element(Element.FIRE)
            .rarity(1)
            .build());

    characterRepository.save(
        Character.builder()
            .name("Test Character 2")
            .element(Element.WATER)
            .rarity(2)
            .build());

    characterRepository.save(
        Character.builder()
            .name("Test Character 3")
            .element(Element.EARTH)
            .rarity(3)
            .build());

    characterRepository.save(
        Character.builder()
            .name("Test Character 4")
            .element(Element.WIND)
            .rarity(4)
            .build());

    characterRepository.save(
        Character.builder()
            .name("Test Character 5")
            .element(Element.DARK)
            .rarity(5)
            .build());
  }

  private void createTestUser() {
    UserProfile user = userProfileRepository.save(
        UserProfile.builder()
            .username(TEST_USERNAME)
            .password(passwordEncoder.encode(TEST_PASSWORD))
            .role(Role.USER)
            .gems(INITIAL_GEMS)
            .build());

    userId = user.getId();
  }

  private void createTestBanner() {
    Character character1 = characterRepository
        .findByName("Test Character 1")
        .orElseThrow();

    Character character2 = characterRepository
        .findByName("Test Character 2")
        .orElseThrow();

    Character character3 = characterRepository
        .findByName("Test Character 3")
        .orElseThrow();

    Character character4 = characterRepository
        .findByName("Test Character 4")
        .orElseThrow();

    Character character5 = characterRepository
        .findByName("Test Character 5")
        .orElseThrow();

    Banner banner = bannerRepository.save(
        Banner.builder()
            .name("Test Banner")
            .costPerPull(PULL_COST)
            .startsAt(OffsetDateTime.now().minusHours(1))
            .endsAt(OffsetDateTime.now().plusHours(1))
            .enabled(true)
            .featuredCharacterIds(
                Set.of(
                    character1.getId(),
                    character2.getId(),
                    character3.getId(),
                    character4.getId(),
                    character5.getId()))
            .rates(
                Rates.of(
                    "0.90",
                    "0.05",
                    "0.03",
                    "0.015",
                    "0.005"))
            .build());

    bannerId = banner.getId();
  }

  // ---------------------------------------------------------------------------
  // HTTP helpers
  // ---------------------------------------------------------------------------

  private RestTestClient.ResponseSpec pull(int count) {
    return pullWithToken(token, count);
  }

  private RestTestClient.ResponseSpec pullWithToken(
      String authToken,
      int count) {

    return restTestClient
        .post()
        .uri("/banners/{bannerId}/pull", bannerId)
        .header("Authorization", "Bearer " + authToken)
        .contentType(MediaType.APPLICATION_JSON)
        .body(pullRequest(count))
        .exchange();
  }

  private JsonNode pullAndGetJson(int count) throws Exception {
    String response = pull(count)
        .expectStatus()
        .isOk()
        .expectBody(String.class)
        .returnResult()
        .getResponseBody();

    assertThat(response)
        .isNotBlank();

    return objectMapper.readTree(response);
  }

  private String pullRequest(int count) {
    return """
        {
          "count": %d
        }
        """.formatted(count);
  }

  private String login(String username, String password)
      throws Exception {

    LoginRequestDTO request = new LoginRequestDTO()
        .username(username)
        .password(password);

    String body = objectMapper.writeValueAsString(request);

    String response = restTestClient
        .post()
        .uri("/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .body(body)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(String.class)
        .returnResult()
        .getResponseBody();

    assertThat(response)
        .isNotBlank();

    JsonNode json = objectMapper.readTree(response);

    assertThat(json.get("token"))
        .isNotNull();

    return json.get("token").asText();
  }

  // ---------------------------------------------------------------------------
  // Repository helpers
  // ---------------------------------------------------------------------------

  private long getHistoryCount() {
    return pullHistoryRepository
        .findByUserProfileId(
            userId,
            org.springframework.data.domain.PageRequest.of(0, 100))
        .getTotalElements();
  }

  // ---------------------------------------------------------------------------
  // Deterministic gacha setup
  // ---------------------------------------------------------------------------

  private Character makeBannerDeterministic() {
    Character character = characterRepository
        .findByName("Test Character 1")
        .orElseThrow();

    Banner banner = bannerRepository
        .findById(bannerId)
        .orElseThrow();

    banner.setFeaturedCharacterIds(
        Set.of(character.getId()));

    banner.setRates(
        Rates.of(
            "1.0",
            "0.0",
            "0.0",
            "0.0",
            "0.0"));

    bannerRepository.save(banner);

    return character;
  }
}