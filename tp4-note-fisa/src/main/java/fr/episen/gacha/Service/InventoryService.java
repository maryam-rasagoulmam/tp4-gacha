package fr.episen.gacha.Service;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import fr.episen.gacha.Entities.Element;
import fr.episen.gacha.Entities.InventoryItem;
import fr.episen.gacha.Entities.Mappers.InventoryMapper;
import fr.episen.gacha.Repository.InventoryItemRepository;
import fr.episen.gacha.model.ElementDTO;
import fr.episen.gacha.model.InventoryPageDTO;
import lombok.RequiredArgsConstructor;

/**
 * InventoryService
 */
@Service
@RequiredArgsConstructor
public class InventoryService {

  private final InventoryItemRepository itemRepo;
  private final Element.Mapper elemMapper;
  private final InventoryMapper invMapper;

  public @Nullable InventoryPageDTO getPlayerInventory(
      Long userId,
      Integer rarity,
      ElementDTO element,
      Pageable pageable) {

    Element elementEntity = element == null ? null : elemMapper.toEntity(element);

    return invMapper.toPageDto(
        findInventory(userId, rarity, elementEntity, pageable));
  }

  private Page<InventoryItem> findInventory(
      Long userId,
      Integer rarity,
      Element element,
      Pageable pageable) {

    if (rarity == null && element == null) {
      return itemRepo.findByUserProfileId(userId, pageable);
    }

    if (rarity == null) {
      return itemRepo.findByUserProfileIdAndCharacterElement(
          userId,
          element,
          pageable);
    }

    if (element == null) {
      return itemRepo.findByUserProfileIdAndCharacterRarity(
          userId,
          rarity,
          pageable);
    }

    return itemRepo.findByUserProfileIdAndCharacterRarityAndCharacterElement(
        userId,
        rarity,
        element,
        pageable);
  }
}
