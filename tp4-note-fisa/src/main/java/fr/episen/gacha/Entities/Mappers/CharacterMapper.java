package fr.episen.gacha.Entities.Mappers;

import fr.episen.gacha.Entities.Character;
import fr.episen.gacha.model.CharacterDTO;
import fr.episen.gacha.model.CharacterSummaryDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CharacterMapper {

    CharacterDTO toDto(Character character);

    CharacterSummaryDTO toSummaryDto(Character character);
}