package fr.episen.gacha.Entities.Mappers;

import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;

import fr.episen.gacha.Entities.PullHistory;
import fr.episen.gacha.model.PullHistoryDTO;
import fr.episen.gacha.model.PullHistoryPageDTO;

@Mapper(
    componentModel = "spring",
    uses = {
        BannerMapper.class,
        CharacterMapper.class
    }
)
public interface PullHistoryMapper {

    PullHistoryDTO toDto(PullHistory history);

    default PullHistoryPageDTO toPageDto(Page<PullHistory> page) {
        return new PullHistoryPageDTO(
            page.getContent().stream()
                .map(this::toDto)
                .toList(),
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages()
        );
    }
}


