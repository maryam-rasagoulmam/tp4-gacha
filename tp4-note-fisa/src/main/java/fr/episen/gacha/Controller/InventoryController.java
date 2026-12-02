package fr.episen.gacha.Controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.RestController;

import fr.episen.gacha.Exceptions.InvalidPaginationException;
import fr.episen.gacha.Service.CurrentUserService;
import fr.episen.gacha.Service.InventoryService;
import fr.episen.gacha.model.ElementDTO;
import fr.episen.gacha.model.InventoryPageDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class InventoryController implements fr.episen.gacha.api.InventoryApi {

  private final InventoryService inventoryService;
  private final CurrentUserService userService;

  @Override
  public ResponseEntity<InventoryPageDTO> playersMeInventoryGet(
      @Nullable @Min(1) @Max(5) @Valid Integer rarity, @Nullable @Valid ElementDTO element,
      @Min(0) @Valid Integer page, @Min(1) @Max(100) @Valid Integer size, @Valid String sort) {
    Pageable pageable = toInventoryPageable(page, size, sort);

    return ResponseEntity.ok(
        inventoryService.getPlayerInventory(
            userService.getUserId(),
            rarity,
            element,
            pageable));
  }

  private Pageable toInventoryPageable(
      Integer page,
      Integer size,
      String sort) {
    return PageRequest.of(
        page != null ? page : 0,
        size != null ? size : 20,
        toInventorySort(sort));
  }

  private Sort toInventorySort(String sort) {
    if (sort == null || sort.isBlank() || "character.name,asc".equals(sort)) {
      return defaultInventorySort();
    }

    return switch (sort) {
      case "character.name,desc" ->
        Sort.by(
            Sort.Order.desc("character.name"),
            Sort.Order.asc("character.id"));

      case "character.rarity,asc" ->
        Sort.by(
            Sort.Order.asc("character.rarity"),
            Sort.Order.asc("character.id"));

      case "character.rarity,desc" ->
        Sort.by(
            Sort.Order.desc("character.rarity"),
            Sort.Order.asc("character.id"));

      case "character.element,asc" ->
        Sort.by(
            Sort.Order.asc("character.element"),
            Sort.Order.asc("character.id"));

      case "character.element,desc" ->
        Sort.by(
            Sort.Order.desc("character.element"),
            Sort.Order.asc("character.id"));

      case "quantity,asc" ->
        Sort.by(
            Sort.Order.asc("quantity"),
            Sort.Order.asc("character.id"));

      case "quantity,desc" ->
        Sort.by(
            Sort.Order.desc("quantity"),
            Sort.Order.asc("character.id"));

      default -> throw new InvalidPaginationException(
          "Invalid inventory sort: " + sort);
    };
  }

  private Sort defaultInventorySort() {
    return Sort.by(
        Sort.Order.asc("character.name"),
        Sort.Order.asc("character.id"));
  }
}
