package fr.episen.gacha.Entities;

import fr.episen.gacha.model.ElementDTO;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum Element {

  FIRE("fire"),

  WATER("water"),

  EARTH("earth"),

  WIND("wind"),

  LIGHT("light"),

  DARK("dark");

  private final String value;

  @org.mapstruct.Mapper(componentModel = "spring")
  public interface Mapper {
    ElementDTO toDto(Element product);

    Element toEntity(ElementDTO dto);
  }
}