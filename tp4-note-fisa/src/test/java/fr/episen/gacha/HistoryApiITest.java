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
class HistoryApiITest {

  private static final String TEST_USERNAME = "history_test_user";
  private static final String TEST_PASSWORD = "password123";

  private static final int INITIAL_GEMS = 1000;
  private static final int PULL_COST = 10;

  private static final int DEFAULT_PAGE = 0;
  private static final int DEFAULT_SIZE = 20;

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

  // ---------------------------------------------------------------------------
  // Setup
  // ---------------------------------------------------------------------------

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

  private void cleanDatabase() {
    pullHistoryRepository.deleteAll();
    inventoryRepository.deleteAll();
    bannerRepository.deleteAll();
    characterRepository.deleteAll();
    userProfileRepository.deleteAll();
  }

  private void createTestCharacters() {
    createCharacter(
        "Test Character 1",
        Element.FIRE,
        1);

    createCharacter(
        "Test Character 2",
        Element.WATER,
        2);

    createCharacter(
        "Test Character 3",
        Element.EARTH,
        3);

    createCharacter(
        "Test Character 4",
        Element.WIND,
        4);

    createCharacter(
        "Test Character 5",
        Element.DARK,
        5);
  }

  private Character createCharacter(
      String name,
      Element element,
      int rarity) {

    return characterRepository.save(
        Character.builder()
            .name(name)
            .element(element)
            .rarity(rarity)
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
    Character character1 = findCharacter("Test Character 1");
    Character character2 = findCharacter("Test Character 2");
    Character character3 = findCharacter("Test Character 3");
    Character character4 = findCharacter("Test Character 4");
    Character character5 = findCharacter("Test Character 5");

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

  private Character findCharacter(String name) {
    return characterRepository
        .findByName(name)
        .orElseThrow();
  }

  // ---------------------------------------------------------------------------
  // API tests
  // ---------------------------------------------------------------------------

  @Test
  void history_shouldReturnEmptyHistoryForNewUser() throws Exception {
    JsonNode json = getHistory();

    assertPageMetadata(
        json,
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        0,
        0);

    assertThat(json.get("content")).isNotNull();
    assertThat(json.get("content")).hasSize(0);
  }

  @Test
  void history_shouldReturnPullAfterPulling() throws Exception {
    pull(1)
        .expectStatus()
        .isOk();

    JsonNode json = getHistory();

    assertPageMetadata(
        json,
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        1,
        1);

    assertThat(json.get("content")).hasSize(1);

    JsonNode history = json.get("content").get(0);

    assertThat(history.get("id")).isNotNull();
    assertThat(history.get("banner")).isNotNull();
    assertThat(history.get("character")).isNotNull();
    assertThat(history.get("pulledAt")).isNotNull();
  }

  @Test
  void history_shouldReturnCorrectBanner() throws Exception {
    pull(1)
        .expectStatus()
        .isOk();

    JsonNode history = getHistory()
        .get("content")
        .get(0);

    JsonNode banner = history.get("banner");

    assertThat(banner.get("id").asLong())
        .isEqualTo(bannerId);

    assertThat(banner.get("name").asText())
        .isEqualTo("Test Banner");
  }

  @Test
  void history_shouldReturnCharacterFromPull() throws Exception {
    makeBannerDeterministic();

    JsonNode pullResponse = pullAndGetJson(1);

    JsonNode pulledCharacter = pullResponse
        .get("results")
        .get(0)
        .get("character");

    JsonNode history = getHistory()
        .get("content")
        .get(0);

    JsonNode historyCharacter = history.get("character");

    assertThat(historyCharacter.get("id").asLong())
        .isEqualTo(pulledCharacter.get("id").asLong());

    assertThat(historyCharacter.get("name").asText())
        .isEqualTo(pulledCharacter.get("name").asText());

    assertThat(historyCharacter.get("rarity").asInt())
        .isEqualTo(pulledCharacter.get("rarity").asInt());

    assertThat(historyCharacter.get("element").asText())
        .isEqualTo(pulledCharacter.get("element").asText());
  }

  @Test
  void history_shouldReturnPulledAt() throws Exception {
    pull(1)
        .expectStatus()
        .isOk();

    JsonNode history = getHistory()
        .get("content")
        .get(0);

    String pulledAtText = history
        .get("pulledAt")
        .asText();

    assertThat(pulledAtText).isNotBlank();

    OffsetDateTime pulledAt =
        OffsetDateTime.parse(pulledAtText);

    assertThat(pulledAt).isNotNull();
  }

  @Test
  void history_shouldReturnMultiplePulls() throws Exception {
    pull(10)
        .expectStatus()
        .isOk();

    JsonNode json = getHistory();

    assertPageMetadata(
        json,
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        10,
        1);

    assertThat(json.get("content")).hasSize(10);

    for (JsonNode history : json.get("content")) {
      assertThat(history.get("id")).isNotNull();
      assertThat(history.get("banner")).isNotNull();
      assertThat(history.get("character")).isNotNull();
      assertThat(history.get("pulledAt")).isNotNull();
    }
  }

  @Test
  void history_shouldRespectPageParameter() throws Exception {
    pull(10)
        .expectStatus()
        .isOk();

    JsonNode json = getHistory(
        1,
        5,
        null);

    assertPageMetadata(
        json,
        1,
        5,
        10,
        2);

    assertThat(json.get("content")).hasSize(5);
  }

  @Test
  void history_shouldRespectSizeParameter() throws Exception {
    pull(10)
        .expectStatus()
        .isOk();

    JsonNode json = getHistory(
        0,
        5,
        null);

    assertPageMetadata(
        json,
        0,
        5,
        10,
        2);

    assertThat(json.get("content")).hasSize(5);
  }

  @Test
  void history_shouldReturnSecondPage() throws Exception {
    pull(10)
        .expectStatus()
        .isOk();

    JsonNode firstPage = getHistory(
        0,
        5,
        null);

    JsonNode secondPage = getHistory(
        1,
        5,
        null);

    assertThat(firstPage.get("content")).hasSize(5);
    assertThat(secondPage.get("content")).hasSize(5);

    assertThat(secondPage.get("page").asInt())
        .isEqualTo(1);

    assertThat(
        secondPage.get("content").get(0).get("id").asLong())
        .isNotEqualTo(
            firstPage.get("content").get(0).get("id").asLong());
  }

  @Test
  void history_shouldSortByPulledAtDescendingByDefault()
      throws Exception {

    pull(10)
        .expectStatus()
        .isOk();

    JsonNode json = getHistory();

    assertHistoryIsSortedByPulledAt(json, false);
  }

  @Test
  void history_shouldSortByPulledAtAscending()
      throws Exception {

    pull(10)
        .expectStatus()
        .isOk();

    JsonNode json = getHistory(
        0,
        DEFAULT_SIZE,
        "pulledAt,asc");

    assertHistoryIsSortedByPulledAt(json, true);
  }

  @Test
  void history_shouldSortByPulledAtDescending()
      throws Exception {

    pull(10)
        .expectStatus()
        .isOk();

    JsonNode json = getHistory(
        0,
        DEFAULT_SIZE,
        "pulledAt,desc");

    assertHistoryIsSortedByPulledAt(json, false);
  }

  @Test
  void history_shouldRejectUnauthenticatedRequest() {
    restTestClient
        .get()
        .uri(uriBuilder -> uriBuilder
            .path("/players/me/history")
            .queryParam("page", 0)
            .queryParam("size", 20)
            .build())
        .accept(MediaType.APPLICATION_JSON)
        .exchange()
        .expectStatus()
        .isUnauthorized();
  }

  @Test
  void history_shouldRejectInvalidPage() {
    getHistoryResponse(
        -1,
        DEFAULT_SIZE,
        null)
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void history_shouldRejectInvalidSize() {
    getHistoryResponse(
        DEFAULT_PAGE,
        0,
        null)
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void history_shouldRejectSizeAboveMaximum() {
    getHistoryResponse(
        DEFAULT_PAGE,
        101,
        null)
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void history_shouldRejectInvalidSort() {
    getHistoryResponse(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        "invalid,sort")
        .expectStatus()
        .isBadRequest();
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

  private JsonNode pullAndGetJson(int count)
      throws Exception {

    String response = pull(count)
        .expectStatus()
        .isOk()
        .expectBody(String.class)
        .returnResult()
        .getResponseBody();

    assertThat(response).isNotBlank();

    return objectMapper.readTree(response);
  }

  private String pullRequest(int count) {
    return """
        {
          "count": %d
        }
        """.formatted(count);
  }

  private JsonNode getHistory() throws Exception {
    return getHistory(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        null);
  }

  private JsonNode getHistory(
      int page,
      int size,
      String sort) throws Exception {

    String response = getHistoryResponse(
        page,
        size,
        sort)
        .expectStatus()
        .isOk()
        .expectBody(String.class)
        .returnResult()
        .getResponseBody();

    assertThat(response).isNotBlank();

    return objectMapper.readTree(response);
  }

  private RestTestClient.ResponseSpec getHistoryResponse(
      Integer page,
      Integer size,
      String sort) {

    return restTestClient
        .get()
        .uri(uriBuilder -> {
          uriBuilder
              .path("/players/me/history")
              .queryParam("page", page)
              .queryParam("size", size);

          if (sort != null) {
            uriBuilder.queryParam("sort", sort);
          }

          return uriBuilder.build();
        })
        .header("Authorization", "Bearer " + token)
        .accept(MediaType.APPLICATION_JSON)
        .exchange();
  }

  // ---------------------------------------------------------------------------
  // Assertions
  // ---------------------------------------------------------------------------

  private void assertPageMetadata(
      JsonNode json,
      int expectedPage,
      int expectedSize,
      int expectedTotalElements,
      int expectedTotalPages) {

    assertThat(json.get("content")).isNotNull();

    assertThat(json.get("page").asInt())
        .isEqualTo(expectedPage);

    assertThat(json.get("size").asInt())
        .isEqualTo(expectedSize);

    assertThat(json.get("totalElements").asLong())
        .isEqualTo(expectedTotalElements);

    assertThat(json.get("totalPages").asInt())
        .isEqualTo(expectedTotalPages);
  }

  private void assertHistoryIsSortedByPulledAt(
      JsonNode json,
      boolean ascending) {

    JsonNode content = json.get("content");

    assertThat(content).isNotNull();

    for (int i = 1; i < content.size(); i++) {
      OffsetDateTime previous = OffsetDateTime.parse(
          content
              .get(i - 1)
              .get("pulledAt")
              .asText());

      OffsetDateTime current = OffsetDateTime.parse(
          content
              .get(i)
              .get("pulledAt")
              .asText());

      if (ascending) {
        assertThat(previous)
            .isBeforeOrEqualTo(current);
      } else {
        assertThat(previous)
            .isAfterOrEqualTo(current);
      }
    }
  }

  // ---------------------------------------------------------------------------
  // Authentication
  // ---------------------------------------------------------------------------

  private String login(
      String username,
      String password) throws Exception {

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

    assertThat(response).isNotBlank();

    JsonNode json = objectMapper.readTree(response);

    assertThat(json.get("token")).isNotNull();

    return json.get("token").asText();
  }

  // ---------------------------------------------------------------------------
  // Deterministic gacha setup
  // ---------------------------------------------------------------------------

  private Character makeBannerDeterministic() {
    Character character = findCharacter("Test Character 1");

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
