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


  /* Partie 3.2 */
  @RestController                       // c'est un Controller REST
  @RequiredArgsConstructor              // injection des dépendances par constructeur (champs final)
  public class GachaController implements GachaApi {   // il implémente l'interface générée depuis api.yaml
    private final GachaService gachaService;
    private final CurrentUserService currentUserService;

    @Override
  public ResponseEntity<PullResponseDTO> bannersBannerIdPullPost(
      @NotNull @Min(1) Long bannerId,               // le {bannerId} de l'URL
      @Valid PullRequestDTO pullRequestDTO) {       // le body {"count": 10}
  Long userId = currentUserService.getUserId();   // qui fait le tirage ? (lu dans le token)
  PullResponseDTO response = gachaService.pull( userId, bannerId,pullRequestDTO.getCount().getValue());      // count : 1 ou 10

    return ResponseEntity.ok(response);             // 200 + le résultat
  }
}
