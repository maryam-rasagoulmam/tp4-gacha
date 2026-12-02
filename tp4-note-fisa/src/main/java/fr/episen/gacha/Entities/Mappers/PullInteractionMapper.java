package fr.episen.gacha.Entities.Mappers;

import java.time.OffsetDateTime;
import java.util.List;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;

import fr.episen.gacha.Entities.PullResult;
import fr.episen.gacha.model.PullResponseDTO;
import fr.episen.gacha.model.PullResultDTO;

@Mapper(
    componentModel = "spring",
    uses = CharacterMapper.class,
    injectionStrategy = InjectionStrategy.CONSTRUCTOR
)
public interface PullInteractionMapper {

  PullResultDTO toDto(PullResult result);

  List<PullResultDTO> toDtos(List<PullResult> results);

  default PullResponseDTO toResponse(
      Long bannerId,
      int count,
      int cost,
      int remainingGems,
      OffsetDateTime pulledAt,
      List<PullResult> results) {

    return new PullResponseDTO(
        bannerId,
        count,
        cost,
        remainingGems,
        pulledAt,
        toDtos(results));
  }
}