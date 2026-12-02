package fr.episen.gacha.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import fr.episen.gacha.api.PlayersApi;
import fr.episen.gacha.model.PlayerDTO;
import fr.episen.gacha.model.UpdatePlayerRequestDTO;
import jakarta.validation.Valid;

@RestController
public class PlayersController implements PlayersApi {

  @Override
  public ResponseEntity<PlayerDTO> playersMeGet() {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'playersMeGet'");
  }

  @Override
  public ResponseEntity<PlayerDTO> playersMePatch(@Valid UpdatePlayerRequestDTO updatePlayerRequestDTO) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'playersMePatch'");
  }
}