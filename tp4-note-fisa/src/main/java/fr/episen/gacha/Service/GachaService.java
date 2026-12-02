package fr.episen.gacha.Service;
import java.util.Optional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import fr.episen.gacha.model.PullResponseDTO;
import fr.episen.gacha.Entities.Banner;
import fr.episen.gacha.Entities.Character;
import fr.episen.gacha.Entities.InventoryItem;
import fr.episen.gacha.Entities.PullHistory;
import fr.episen.gacha.Entities.Mappers.PullInteractionMapper;
import fr.episen.gacha.Exceptions.BannerNotActiveException;
import fr.episen.gacha.Exceptions.BannerNotFoundException;
import fr.episen.gacha.Exceptions.InsufficientGemsException;
import fr.episen.gacha.Exceptions.InvalidPullCountException;
import fr.episen.gacha.Exceptions.UserProfileNotFoundException;
import fr.episen.gacha.Repository.BannerRepository;
import fr.episen.gacha.Repository.InventoryItemRepository;
import fr.episen.gacha.Repository.PullHistoryRepository;
import fr.episen.gacha.Repository.UserProfileRepository;
import fr.episen.gacha.Entities.PullResult;
import fr.episen.gacha.Entities.UserProfile;
import lombok.RequiredArgsConstructor;


/**
 * GachaService
 */
@RequiredArgsConstructor
@Service
public class GachaService {
  private final UserProfileRepository userpRepository;
private final BannerRepository bannerRepository;
private final InventoryItemRepository inventoryRepository;
private final PullHistoryRepository pullHistoryRepository;
  private final CharacterDrawStrategy drawStrategy;
  private final PullInteractionMapper pullMapper;
  private final Clock clock; 

  // count doit valoir 1 ou 10, sinon -> erreur 400
private void validatePullCount(int count) {
  if (count != 1 && count != 10) {
    throw new InvalidPullCountException();
  }
}

// la bannière doit être active (en ce moment), sinon -> erreur 409
private void validateBanner(Banner banner) {
  if (!banner.isActive(clock)) {
    throw new BannerNotActiveException();
  }
}

// le joueur doit avoir au moins "cost" gemmes, sinon -> erreur 409
private void validateGems(UserProfile userp, int cost) {
  if (userp.getGems() < cost) {
    throw new InsufficientGemsException();
  }
}

 // Q10 : exactement UN tirage
private PullResult performPull(UserProfile userp, Banner banner) {
  Character character = drawStrategy.drawCharacter(banner);   // 1. le hasard est délégué à la stratégie
  boolean isNew = updateInventory(userp, character);         // 2. on l'ajoute à l'inventaire (Q11) : nouveau ou pas ?
  return new PullResult(character, isNew);                   // 3. le résultat de ce tirage
}

  // Q11 : ajoute le personnage à l'inventaire ; renvoie true s'il est nouveau
private boolean updateInventory(UserProfile userp, Character character) {
  Optional<InventoryItem> existing =
      inventoryRepository.findByUserProfileAndCharacter(userp, character);

  // Cas 1 : le joueur a déjà ce personnage -> quantité + 1
  if (existing.isPresent()) {
    InventoryItem item = existing.get();
    item.setQuantity(item.getQuantity() + 1);
    inventoryRepository.save(item);
    return false;                                   // pas nouveau
  }

  // Cas 2 : première fois -> on crée une ligne avec quantité 1
  InventoryItem newItem = InventoryItem.builder()
      .userProfile(userp)
      .character(character)
      .quantity(1)
      .build();
  inventoryRepository.save(newItem);
  return true;                                      // nouveau
}
 // Q12 : effectue "count" tirages pour le joueur sur la bannière
public PullResponseDTO pull(Long userId, Long bannerId, int count) {

  // 1. count doit valoir 1 ou 10 (avant tout accès à la base)
  validatePullCount(count);

  // 2. le joueur et la bannière doivent exister
  UserProfile userp = userpRepository.findById(userId)
      .orElseThrow(UserProfileNotFoundException::new);
  Banner banner = bannerRepository.findById(bannerId)
      .orElseThrow(BannerNotFoundException::new);

  // 3. la bannière doit être active
  validateBanner(banner);

  // 4. le joueur doit avoir assez de gemmes
  int cost = banner.getCostPerPull() * count;
  validateGems(userp, cost);

  // 5. on retire les gemmes et on enregistre le joueur (AVANT l'historique)
  userp.setGems(userp.getGems() - cost);
  userpRepository.save(userp);

  // 6. on fait "count" tirages, chacun enregistré dans l'historique
  OffsetDateTime pulledAt = OffsetDateTime.now(clock);
  List<PullResult> results = new ArrayList<>();

  for (int i = 0; i < count; i++) {
    PullResult result = performPull(userp, banner);
    results.add(result);

    pullHistoryRepository.save(PullHistory.builder()
        .userProfile(userp)
        .banner(banner)
        .character(result.character())
        .pulledAt(pulledAt)
        .build());
  }

  // 7. la réponse (DTO) construite par le Mapper
  return pullMapper.toResponse(bannerId, count, cost, userp.getGems(), pulledAt, results);
}

}