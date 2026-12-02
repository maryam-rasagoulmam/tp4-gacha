package fr.episen.gacha.Service;

import java.time.Clock;

import org.springframework.stereotype.Service;

import fr.episen.gacha.Entities.Banner;
import fr.episen.gacha.Entities.Character;
import fr.episen.gacha.Entities.Mappers.PullInteractionMapper;
import fr.episen.gacha.Entities.PullResult;
import fr.episen.gacha.Entities.UserProfile;
import lombok.RequiredArgsConstructor;

/**
 * GachaService
 */
@RequiredArgsConstructor
@Service
public class GachaService {

  private final CharacterDrawStrategy drawStrategy;
  private final PullInteractionMapper pullMapper;
  private final Clock clock;


  private void validatePullCount(int count) {
    /* Partie 3.2 */
  }

  private void validateBanner(Banner banner) {
    /* Partie 3.2 */
  }

  private void validateGems(UserProfile userp, int cost) {
    /* Partie 3.2 */
  }

  private PullResult performPull(UserProfile userp, Banner banner) {

    /* Partie 3.2 */
    throw new UnsupportedOperationException("Unimplemented method 'performPull'");
  }

  private boolean updateInventory(UserProfile userp, Character character) {

    /* Partie 3.2 */
    throw new UnsupportedOperationException("Unimplemented method 'updateInventory'");
  }

}