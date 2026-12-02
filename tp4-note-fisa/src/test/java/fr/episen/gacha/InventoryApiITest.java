package fr.episen.gacha;

import java.util.List;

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

import fr.episen.gacha.Entities.Character;
import fr.episen.gacha.Entities.Element;
import fr.episen.gacha.Entities.InventoryItem;
import fr.episen.gacha.Entities.Role;
import fr.episen.gacha.Entities.UserProfile;
import fr.episen.gacha.Repository.BannerRepository;
import fr.episen.gacha.Repository.CharacterRepository;
import fr.episen.gacha.Repository.InventoryItemRepository;
import fr.episen.gacha.Repository.PullHistoryRepository;
import fr.episen.gacha.Repository.UserProfileRepository;
import fr.episen.gacha.model.LoginRequestDTO;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class InventoryApiITest {

  private static final String TEST_USERNAME = "inventory_test_user";
  private static final String TEST_PASSWORD = "password123";

  private static final int INITIAL_GEMS = 1000;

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

  private UserProfile user;

  private String token;

  private List<Character> characters;

  // ---------------------------------------------------------------------------
  // Setup
  // ---------------------------------------------------------------------------

  @BeforeEach
  void setUp() throws Exception {
    cleanDatabase();

    createTestUser();
    createTestCharacters();
    createTestInventory();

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

  private void createTestUser() {
    user = userProfileRepository.save(
        UserProfile.builder()
            .username(TEST_USERNAME)
            .password(passwordEncoder.encode(TEST_PASSWORD))
            .role(Role.USER)
            .gems(INITIAL_GEMS)
            .build());
  }

  private void createTestCharacters() {
    characters = List.of(
        createCharacter("Test Character 1", Element.FIRE, 1),
        createCharacter("Test Character 2", Element.WATER, 2),
        createCharacter("Test Character 3", Element.EARTH, 3),
        createCharacter("Test Character 4", Element.WIND, 4),
        createCharacter("Test Character 5", Element.DARK, 5));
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

  private void createTestInventory() {
    createInventoryItem(characters.get(0), 1);
    createInventoryItem(characters.get(1), 2);
    createInventoryItem(characters.get(2), 3);
    createInventoryItem(characters.get(3), 4);
    createInventoryItem(characters.get(4), 5);
  }

  private InventoryItem createInventoryItem(
      Character character,
      int quantity) {

    return inventoryRepository.save(
        InventoryItem.builder()
            .userProfile(user)
            .character(character)
            .quantity(quantity)
            .build());
  }

  // ---------------------------------------------------------------------------
  // API tests
  // ---------------------------------------------------------------------------

  @Test
  void inventory_shouldReturnExpectedResponseShape() throws Exception {
    JsonNode json = getInventory();

    assertPageMetadata(
        json,
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        5,
        1);

    JsonNode content = json.get("content");

    assertThat(content).isNotNull();
    assertThat(content).hasSize(5);

    for (JsonNode item : content) {
      assertThat(item).isNotNull();
      assertThat(item.get("character")).isNotNull();
      assertThat(item.get("quantity")).isNotNull();

      JsonNode character = item.get("character");

      assertThat(character.get("id")).isNotNull();
      assertThat(character.get("name")).isNotNull();
      assertThat(character.get("rarity")).isNotNull();
      assertThat(character.get("element")).isNotNull();
    }
  }

  @Test
  void inventory_shouldReturnCorrectQuantities() throws Exception {
    JsonNode json = getInventory();

    JsonNode content = json.get("content");

    assertThat(content).hasSize(5);

    for (JsonNode item : content) {
      String characterName = item
          .get("character")
          .get("name")
          .asText();

      int quantity = item
          .get("quantity")
          .asInt();

      switch (characterName) {
        case "Test Character 1" -> assertThat(quantity).isEqualTo(1);
        case "Test Character 2" -> assertThat(quantity).isEqualTo(2);
        case "Test Character 3" -> assertThat(quantity).isEqualTo(3);
        case "Test Character 4" -> assertThat(quantity).isEqualTo(4);
        case "Test Character 5" -> assertThat(quantity).isEqualTo(5);
        default -> throw new AssertionError(
            "Unexpected character: " + characterName);
      }
    }
  }

  @Test
  void inventory_shouldReturnEmptyInventoryForUserWithoutItems()
      throws Exception {

    inventoryRepository.deleteAll();

    JsonNode json = getInventory();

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
  void inventory_shouldRespectPageParameter() throws Exception {
    JsonNode json = getInventory(
        1,
        2,
        null,
        null,
        null);

    assertPageMetadata(
        json,
        1,
        2,
        5,
        3);

    assertThat(json.get("content")).hasSize(2);
  }

  @Test
  void inventory_shouldRespectSizeParameter() throws Exception {
    JsonNode json = getInventory(
        0,
        2,
        null,
        null,
        null);

    assertPageMetadata(
        json,
        0,
        2,
        5,
        3);

    assertThat(json.get("content")).hasSize(2);
  }

  @Test
  void inventory_shouldReturnSecondPage() throws Exception {
    JsonNode firstPage = getInventory(
        0,
        2,
        null,
        null,
        null);

    JsonNode secondPage = getInventory(
        1,
        2,
        null,
        null,
        null);

    assertThat(firstPage.get("content")).hasSize(2);
    assertThat(secondPage.get("content")).hasSize(2);

    assertThat(secondPage.get("page").asInt())
        .isEqualTo(1);

    assertThat(
        secondPage
            .get("content")
            .get(0)
            .get("character")
            .get("id")
            .asLong())
        .isNotEqualTo(
            firstPage
                .get("content")
                .get(0)
                .get("character")
                .get("id")
                .asLong());
  }

  @Test
  void inventory_shouldSortByCharacterNameAscendingByDefault()
      throws Exception {

    JsonNode json = getInventory();

    assertInventorySortedByCharacterName(json, true);
  }

  @Test
  void inventory_shouldSortByCharacterNameAscending()
      throws Exception {

    JsonNode json = getInventory(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        null,
        null,
        "character.name,asc");

    assertInventorySortedByCharacterName(json, true);
  }

  @Test
  void inventory_shouldSortByCharacterNameDescending()
      throws Exception {

    JsonNode json = getInventory(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        null,
        null,
        "character.name,desc");

    assertInventorySortedByCharacterName(json, false);
  }

  @Test
  void inventory_shouldSortByCharacterRarityAscending()
      throws Exception {

    JsonNode json = getInventory(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        null,
        null,
        "character.rarity,asc");

    assertInventorySortedByCharacterRarity(json, true);
  }

  @Test
  void inventory_shouldSortByCharacterRarityDescending()
      throws Exception {

    JsonNode json = getInventory(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        null,
        null,
        "character.rarity,desc");

    assertInventorySortedByCharacterRarity(json, false);
  }

  @Test
  void inventory_shouldSortByQuantityAscending()
      throws Exception {

    JsonNode json = getInventory(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        null,
        null,
        "quantity,asc");

    assertInventorySortedByQuantity(json, true);
  }

  @Test
  void inventory_shouldSortByQuantityDescending()
      throws Exception {

    JsonNode json = getInventory(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        null,
        null,
        "quantity,desc");

    assertInventorySortedByQuantity(json, false);
  }

  @Test
  void inventory_shouldFilterByRarity() throws Exception {
    JsonNode json = getInventory(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        5,
        null,
        null);

    assertThat(json.get("totalElements").asLong())
        .isEqualTo(1);

    assertThat(json.get("content")).hasSize(1);

    JsonNode character = json
        .get("content")
        .get(0)
        .get("character");

    assertThat(character.get("rarity").asInt())
        .isEqualTo(5);
  }

  @Test
  void inventory_shouldFilterByElement() throws Exception {
    JsonNode json = getInventory(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        null,
        "fire",
        null);

    assertThat(json.get("totalElements").asLong())
        .isEqualTo(1);

    assertThat(json.get("content")).hasSize(1);

    JsonNode character = json
        .get("content")
        .get(0)
        .get("character");

    assertThat(character.get("element").asText())
        .isEqualTo("fire");
  }

  @Test
  void inventory_shouldFilterByRarityAndElement()
      throws Exception {

    JsonNode json = getInventory(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        5,
        "dark",
        null);

    assertThat(json.get("totalElements").asLong())
        .isEqualTo(1);

    assertThat(json.get("content")).hasSize(1);

    JsonNode character = json
        .get("content")
        .get(0)
        .get("character");

    assertThat(character.get("rarity").asInt())
        .isEqualTo(5);

    assertThat(character.get("element").asText())
        .isEqualTo("dark");
  }

  @Test
  void inventory_shouldReturnEmptyResultWhenFiltersMatchNothing()
      throws Exception {

    JsonNode json = getInventory(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        5,
        "fire",
        null);

    assertThat(json.get("totalElements").asLong())
        .isEqualTo(0);

    assertThat(json.get("content")).hasSize(0);
  }

  @Test
  void inventory_shouldRejectUnauthenticatedRequest() {
    restTestClient
        .get()
        .uri(uriBuilder -> uriBuilder
            .path("/players/me/inventory")
            .queryParam("page", DEFAULT_PAGE)
            .queryParam("size", DEFAULT_SIZE)
            .build())
        .accept(MediaType.APPLICATION_JSON)
        .exchange()
        .expectStatus()
        .isUnauthorized();
  }

  @Test
  void inventory_shouldRejectInvalidPage() {
    getInventoryResponse(
        -1,
        DEFAULT_SIZE,
        null,
        null,
        null)
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void inventory_shouldRejectInvalidSize() {
    getInventoryResponse(
        DEFAULT_PAGE,
        0,
        null,
        null,
        null)
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void inventory_shouldRejectSizeAboveMaximum() {
    getInventoryResponse(
        DEFAULT_PAGE,
        101,
        null,
        null,
        null)
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void inventory_shouldRejectRarityBelowMinimum() {
    getInventoryResponse(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        0,
        null,
        null)
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void inventory_shouldRejectRarityAboveMaximum() {
    getInventoryResponse(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        6,
        null,
        null)
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void inventory_shouldRejectInvalidSortProperty() {
    getInventoryResponse(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        null,
        null,
        "invalid,asc")
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void inventory_shouldRejectInvalidSortDirection() {
    getInventoryResponse(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        null,
        null,
        "quantity,invalid")
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void inventory_shouldRejectSortWithoutDirection() {
    getInventoryResponse(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        null,
        null,
        "quantity")
        .expectStatus()
        .isBadRequest();
  }

  // ---------------------------------------------------------------------------
  // HTTP helpers
  // ---------------------------------------------------------------------------

  private JsonNode getInventory() throws Exception {
    return getInventory(
        DEFAULT_PAGE,
        DEFAULT_SIZE,
        null,
        null,
        null);
  }

  private JsonNode getInventory(
      int page,
      int size,
      Integer rarity,
      String element,
      String sort) throws Exception {

    String response = getInventoryResponse(
        page,
        size,
        rarity,
        element,
        sort)
        .expectStatus()
        .isOk()
        .expectBody(String.class)
        .returnResult()
        .getResponseBody();

    assertThat(response).isNotBlank();

    return objectMapper.readTree(response);
  }

  private RestTestClient.ResponseSpec getInventoryResponse(
      Integer page,
      Integer size,
      Integer rarity,
      String element,
      String sort) {

    return restTestClient
        .get()
        .uri(uriBuilder -> {
          uriBuilder
              .path("/players/me/inventory")
              .queryParam("page", page)
              .queryParam("size", size);

          if (rarity != null) {
            uriBuilder.queryParam("rarity", rarity);
          }

          if (element != null) {
            uriBuilder.queryParam("element", element);
          }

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

  private void assertInventorySortedByCharacterName(
      JsonNode json,
      boolean ascending) {

    JsonNode content = json.get("content");

    assertThat(content).isNotNull();

    for (int i = 1; i < content.size(); i++) {
      String previous = content
          .get(i - 1)
          .get("character")
          .get("name")
          .asText();

      String current = content
          .get(i)
          .get("character")
          .get("name")
          .asText();

      if (ascending) {
        assertThat(previous.compareTo(current))
            .isLessThanOrEqualTo(0);
      } else {
        assertThat(previous.compareTo(current))
            .isGreaterThanOrEqualTo(0);
      }
    }
  }

  private void assertInventorySortedByCharacterRarity(
      JsonNode json,
      boolean ascending) {

    JsonNode content = json.get("content");

    assertThat(content).isNotNull();

    for (int i = 1; i < content.size(); i++) {
      int previous = content
          .get(i - 1)
          .get("character")
          .get("rarity")
          .asInt();

      int current = content
          .get(i)
          .get("character")
          .get("rarity")
          .asInt();

      if (ascending) {
        assertThat(previous)
            .isLessThanOrEqualTo(current);
      } else {
        assertThat(previous)
            .isGreaterThanOrEqualTo(current);
      }
    }
  }

  private void assertInventorySortedByQuantity(
      JsonNode json,
      boolean ascending) {

    JsonNode content = json.get("content");

    assertThat(content).isNotNull();

    for (int i = 1; i < content.size(); i++) {
      int previous = content
          .get(i - 1)
          .get("quantity")
          .asInt();

      int current = content
          .get(i)
          .get("quantity")
          .asInt();

      if (ascending) {
        assertThat(previous)
            .isLessThanOrEqualTo(current);
      } else {
        assertThat(previous)
            .isGreaterThanOrEqualTo(current);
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
}
