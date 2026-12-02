package fr.episen.gacha.Entities.Converters;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import fr.episen.gacha.model.ElementDTO;

// Ce truc sert car spring transforme FIRE en fire parfois
// Ca evite ce changement
@Component
public class ElementDTOConverter implements Converter<String, ElementDTO> {

  @Override
  public ElementDTO convert(String source) {
    return ElementDTO.fromValue(source);
  }
}
