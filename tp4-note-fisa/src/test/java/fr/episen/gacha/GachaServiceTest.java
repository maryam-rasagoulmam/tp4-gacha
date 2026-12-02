package fr.episen.gacha;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InOrder;
import org.mockito.Mock;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.episen.gacha.Entities.Banner;
import fr.episen.gacha.Entities.Character;
import fr.episen.gacha.Entities.Element;
import fr.episen.gacha.Entities.InventoryItem;
import fr.episen.gacha.Entities.Mappers.CharacterMapperImpl;
import fr.episen.gacha.Entities.Mappers.PullInteractionMapper;
import fr.episen.gacha.Entities.Mappers.PullInteractionMapperImpl;
import fr.episen.gacha.Entities.PullHistory;
import fr.episen.gacha.Entities.UserProfile;
import fr.episen.gacha.Exceptions.BannerNotActiveException;
import fr.episen.gacha.Exceptions.BannerNotFoundException;
import fr.episen.gacha.Exceptions.InsufficientGemsException;
import fr.episen.gacha.Exceptions.InvalidPullCountException;
import fr.episen.gacha.Exceptions.UserProfileNotFoundException;
import fr.episen.gacha.Repository.BannerRepository;
import fr.episen.gacha.Repository.InventoryItemRepository;
import fr.episen.gacha.Repository.PullHistoryRepository;
import fr.episen.gacha.Repository.UserProfileRepository;
import fr.episen.gacha.Service.CharacterDrawStrategy;
import fr.episen.gacha.Service.GachaService;
import fr.episen.gacha.model.PullResponseDTO;

@ExtendWith(MockitoExtension.class)
class GachaServiceTest {

  @Mock
  private UserProfileRepository userpRepository;

  @Mock
  private BannerRepository bannerRepository;

  @Mock
  private InventoryItemRepository inventoryRepository;

  @Mock
  private PullHistoryRepository pullHistoryRepository;

  @Mock
  private CharacterDrawStrategy drawStrategy;

  private final Clock clock = Clock.fixed(
      Instant.parse("2026-01-01T12:00:00Z"),
      ZoneOffset.UTC);

  private fr.episen.gacha.Entities.Mappers.CharacterMapper characterMapper;
  private PullInteractionMapper pullMapper;

  private GachaService gachaService;

  private UserProfile userp;
  private Banner banner;
  private Character character;

  @BeforeEach
  void setUp() {

    characterMapper = new CharacterMapperImpl();
    pullMapper = new PullInteractionMapperImpl(characterMapper);

    gachaService = new GachaService(
        userpRepository,
        bannerRepository,
        inventoryRepository,
        pullHistoryRepository,
        drawStrategy,
        pullMapper,
        clock);

    userp = new UserProfile();
    userp.setId(1L);
    userp.setUsername("alice");
    userp.setGems(1000);

    banner = new Banner();
    banner.setId(10L);
    banner.setName("Festival");
    banner.setCostPerPull(100);
    banner.setEnabled(true);
    OffsetDateTime now = OffsetDateTime.now(clock);
    banner.setStartsAt(now.minusDays(30));
    banner.setEndsAt(now.plusDays(30));

    character = new Character();
    character.setId(42L);
    character.setName("Flame Knight");
    character.setRarity(5);
    character.setElement(Element.FIRE);
  }

  private void simpleSetup() {
    when(userpRepository.findById(1L))
        .thenReturn(Optional.of(userp));

    when(bannerRepository.findById(10L))
        .thenReturn(Optional.of(banner));
  }

  private void workingSetup() {
    simpleSetup();

    when(drawStrategy.drawCharacter(banner))
        .thenReturn(character);
  }

  private void checkNothingHappened() {

    verify(userpRepository, never())
        .save(any());
    verifyNoInteractions(pullHistoryRepository);
  }

  // Un joueur disposant de suffisamment de gems peut effectuer un tirage.
  @Test
  void shouldPerformSinglePull() {

    workingSetup();

    PullResponseDTO response = gachaService.pull(1L, 10L, 1);

    assertThat(response)
        .isNotNull()
        .returns(1, PullResponseDTO::getCount)
        .returns(100, PullResponseDTO::getCost)
        .returns(900, PullResponseDTO::getRemainingGems);

    verify(userpRepository).save(userp);
    verify(pullHistoryRepository).save(any(PullHistory.class));
  }

  @Test
  void shouldPerformTenPulls() {

    workingSetup();

    PullResponseDTO response = gachaService.pull(1L, 10L, 10);

    assertThat(response)
        .isNotNull()
        .returns(10, PullResponseDTO::getCount)
        .returns(1000, PullResponseDTO::getCost)
        .returns(0, PullResponseDTO::getRemainingGems);

    verify(userpRepository).save(userp);

    verify(pullHistoryRepository, times(10))
        .save(any(PullHistory.class));
  }

  @Test
  void shouldRejectInvalidPullCount() {

    assertThatExceptionOfType(InvalidPullCountException.class)
        .isThrownBy(() -> gachaService.pull(1L, 10L, 5));

    verifyNoInteractions(userpRepository);
    verifyNoInteractions(bannerRepository);
  }

  @Test
  void shouldRejectUnknownUserProfile() {
    when(userpRepository.findById(999L))
        .thenReturn(Optional.empty());

    assertThatExceptionOfType(UserProfileNotFoundException.class)
        .isThrownBy(() -> gachaService.pull(999L, 10L, 1));

    // On ne crée pas un utilisateur si il n'existe pas, ce n'est pas le rôle
    checkNothingHappened();
  }

  @Test
  void shouldRejectUnknownBanner() {

    when(userpRepository.findById(1L))
        .thenReturn(Optional.of(userp));
    when(bannerRepository.findById(999L))
        .thenReturn(Optional.empty());

    assertThatExceptionOfType(BannerNotFoundException.class)
        .isThrownBy(() -> gachaService.pull(1L, 999L, 1));

    checkNothingHappened();
  }

  @Test
  void shouldRejectInactiveBanner() {

    simpleSetup();
    banner.setEnabled(false);

    assertThatExceptionOfType(BannerNotActiveException.class)
        .isThrownBy(() -> gachaService.pull(1L, 10L, 1));

    checkNothingHappened();
  }

  @Test
  void shouldRejectPullWhenUserProfileHasNotEnoughGems() {

    simpleSetup();
    userp.setGems(50);

    assertThatExceptionOfType(InsufficientGemsException.class)
        .isThrownBy(() -> gachaService.pull(1L, 10L, 1));

    assertThat(userp)
        .extracting(UserProfile::getGems)
        .isEqualTo(50);

    checkNothingHappened();
  }

  @Test
  void shouldCalculateCostCorrectly() {

    workingSetup();

    PullResponseDTO response = gachaService.pull(1L, 10L, 10);

    assertThat(response)
        .returns(1000, PullResponseDTO::getCost)
        .returns(0, PullResponseDTO::getRemainingGems);
  }

  @Test
  void shouldSavePullHistory() {

    workingSetup();

    gachaService.pull(1L, 10L, 1);

    ArgumentCaptor<PullHistory> captor = ArgumentCaptor.forClass(PullHistory.class);

    verify(pullHistoryRepository)
        .save(captor.capture());

    PullHistory history = captor.getValue();

    assertThat(captor.getValue())
        .returns(userp, PullHistory::getUserProfile)
        .returns(banner, PullHistory::getBanner)
        .returns(character, PullHistory::getCharacter);

  }

  @Test
  void shouldAddCharacterToInventory() {

    workingSetup();

    when(inventoryRepository
        .findByUserProfileAndCharacter(userp, character))
        .thenReturn(Optional.empty());

    gachaService.pull(1L, 10L, 1);

    ArgumentCaptor<InventoryItem> captor = ArgumentCaptor.forClass(InventoryItem.class);

    verify(inventoryRepository)
        .save(captor.capture());

    InventoryItem item = captor.getValue();

    assertThat(item)
        .returns(userp, InventoryItem::getUserProfile)
        .returns(character, InventoryItem::getCharacter)
        .returns(1, InventoryItem::getQuantity);

  }

  @Test
  void shouldIncrementExistingCharacterQuantity() {

    InventoryItem existingItem = InventoryItem.builder()
        .userProfile(userp)
        .character(character)
        .quantity(1)
        .build();

    workingSetup();

    when(inventoryRepository
        .findByUserProfileAndCharacter(userp, character))
        .thenReturn(Optional.of(existingItem));

    gachaService.pull(1L, 10L, 1);

    assertThat(existingItem)
        .extracting(InventoryItem::getQuantity)
        .isEqualTo(2);

    verify(inventoryRepository)
        .save(existingItem);
  }

  @Test
  void tenPullsShouldCreateTenHistoryEntries() {

    workingSetup();
    gachaService.pull(1L, 10L, 10);

    verify(
        pullHistoryRepository,
        times(10))
        .save(any(PullHistory.class));
  }

  @Test
  void shouldSaveUserProfileBeforeHistory() {

    workingSetup();

    InOrder inOrder = inOrder(
        userpRepository,
        pullHistoryRepository);

    gachaService.pull(1L, 10L, 1);

    inOrder.verify(userpRepository)
        .save(userp);

    inOrder.verify(pullHistoryRepository)
        .save(any(PullHistory.class));
  }
}