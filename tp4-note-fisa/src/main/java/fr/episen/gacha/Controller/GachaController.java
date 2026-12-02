package fr.episen.gacha.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import fr.episen.gacha.Service.CurrentUserService;
import fr.episen.gacha.Service.GachaService;
import fr.episen.gacha.api.GachaApi;
import fr.episen.gacha.model.PullRequestDTO;
import fr.episen.gacha.model.PullResponseDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

public class GachaController {
  /* Partie 3.2 */
}