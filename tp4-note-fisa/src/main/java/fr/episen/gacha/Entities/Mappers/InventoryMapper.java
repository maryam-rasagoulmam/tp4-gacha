package fr.episen.gacha.Entities.Mappers;

import fr.episen.gacha.Entities.Character.CharacterMapper;
import fr.episen.gacha.Entities.InventoryItem;
import fr.episen.gacha.model.InventoryItemDTO;
import fr.episen.gacha.model.InventoryPageDTO;
import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;

@Mapper(
    componentModel = "spring",
    uses = CharacterMapper.class
)
public interface InventoryMapper {

    InventoryItemDTO toDto(InventoryItem item);

    default InventoryPageDTO toPageDto(Page<InventoryItem> page) {
        return new InventoryPageDTO(
            page.getContent()
                .stream()
                .map(this::toDto)
                .toList(),
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages()
        );
    }

    InventoryItem toEntity(InventoryItemDTO dto);
}

