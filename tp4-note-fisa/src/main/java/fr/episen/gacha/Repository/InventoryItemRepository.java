package fr.episen.gacha.Repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;

import fr.episen.gacha.Entities.Character;
import fr.episen.gacha.Entities.Element;
import fr.episen.gacha.Entities.InventoryItem;
import fr.episen.gacha.Entities.UserProfile;

/**
 * InventoryRepository
 */
public interface InventoryItemRepository extends CrudRepository<InventoryItem, Long> {

  Optional<InventoryItem> findByUserProfileAndCharacter(
      UserProfile userp,
      Character character);

  Page<InventoryItem> findByUserProfileId(
      Long userId,
      Pageable pageable);

  Page<InventoryItem> findByUserProfileIdAndCharacterRarity(
      Long userId,
      Integer rarity,
      Pageable pageable);

  Page<InventoryItem> findByUserProfileIdAndCharacterElement(
      Long userId,
      Element element,
      Pageable pageable);

  Page<InventoryItem> findByUserProfileIdAndCharacterRarityAndCharacterElement(
      Long userId,
      Integer rarity,
      Element element,
      Pageable pageable);

  long countByUserProfileId(Long userId);
}
