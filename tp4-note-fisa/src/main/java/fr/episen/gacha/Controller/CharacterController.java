package fr.episen.gacha.Controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.RestController;

import fr.episen.gacha.api.CharactersApi;
import fr.episen.gacha.model.CharacterDTO;
import fr.episen.gacha.model.CharacterRequestDTO;
import fr.episen.gacha.model.ElementDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@RestController
public class CharacterController implements CharactersApi {

    @Override
    public ResponseEntity<Void> charactersCharacterIdDelete(@NotNull @Min(1) Long characterId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'charactersCharacterIdDelete'");
    }

    @Override
    public ResponseEntity<CharacterDTO> charactersCharacterIdGet(@NotNull @Min(1) Long characterId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'charactersCharacterIdGet'");
    }

    @Override
    public ResponseEntity<CharacterDTO> charactersCharacterIdPut(@NotNull @Min(1) Long characterId,
            @Valid CharacterRequestDTO characterRequestDTO) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'charactersCharacterIdPut'");
    }

    @Override
    public ResponseEntity<List<CharacterDTO>> charactersGet(@Nullable @Min(1) @Max(5) @Valid Integer rarity,
            @Nullable @Valid ElementDTO element) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'charactersGet'");
    }

    @Override
    public ResponseEntity<CharacterDTO> charactersPost(@Valid CharacterRequestDTO characterRequestDTO) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'charactersPost'");
    }
}