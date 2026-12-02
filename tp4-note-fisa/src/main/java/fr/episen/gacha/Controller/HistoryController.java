package fr.episen.gacha.Controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import fr.episen.gacha.Exceptions.InvalidPaginationException;
import fr.episen.gacha.Service.CurrentUserService;
import fr.episen.gacha.Service.HistoryService;
import fr.episen.gacha.api.HistoryApi;
import fr.episen.gacha.model.PullHistoryPageDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class HistoryController implements HistoryApi {

  private final HistoryService historyService;
  private final CurrentUserService userService;

  @Override
  public ResponseEntity<PullHistoryPageDTO> playersMeHistoryGet(
      @Min(0) @Valid Integer page,
      @Min(1) @Max(100) @Valid Integer size,
      @Valid String sort) {

    return ResponseEntity.ok(
        historyService.getPlayerHistory(
            userService.getUserId(),
            toPageable(page, size, sort)));
  }

  private Pageable toPageable(Integer page, Integer size, String sort) {
    return PageRequest.of(
        page != null ? page : 0,
        size != null ? size : 20,
        getHistorySort(sort));
  }

  private Sort getHistorySort(String sort) {
    if (sort == null || sort.isBlank() || "pulledAt,desc".equals(sort)) {
      return Sort.by(
          new Sort.Order(Sort.Direction.DESC, "pulledAt"),
          new Sort.Order(Sort.Direction.DESC, "id"));
    }

    if ("pulledAt,asc".equals(sort)) {
      return Sort.by(
          new Sort.Order(Sort.Direction.ASC, "pulledAt"),
          new Sort.Order(Sort.Direction.ASC, "id"));
    }

    throw new InvalidPaginationException("Invalid sort parameter: " + sort);
  }

}