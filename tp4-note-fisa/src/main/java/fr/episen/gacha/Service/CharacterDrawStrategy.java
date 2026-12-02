package fr.episen.gacha.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.random.RandomGenerator;

import org.springframework.stereotype.Component;

import fr.episen.gacha.Entities.Banner;
import fr.episen.gacha.Entities.Character;
import fr.episen.gacha.Repository.CharacterRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CharacterDrawStrategy {

  private final RandomGenerator randomGenerator;
  private final CharacterRepository characterRepository;

  // Voila l'hypothese faite pour ces tirages:
  //  - On tire une classe au hasard selon les pourcentages
  //  - On tire un perso uniformément dans cette classe.
  // Pour obtenir la classe, on compare un nombre entre 0 et 1 aux sommes cumulées
  // Par exemple, si les Rates sont 0.4, 0.3, 0.2, 0.09, 0.0.01
  // Et qu'on a tiré 0.91, on a alors que
  // 0.91 > 0.4, on est au dessus de 1 en rareté
  // 0.91 > 0.4 + 0.3 = 0.7, on est au dessus de 2 en rareté
  // 0.91 > 0.4 + 0.3 + 0.2, on est au dessus de 3 en rareté
  // 0.91 < 0.99, on est en dessous de 4 en rareté
  // Donc on est à 3 étoiles.
  public Character drawCharacter(Banner banner) {
    var rarity = findRarity(banner);
    return chooseUniformCharacterOfRarity(banner, rarity);
  }

  private Integer findRarity(Banner banner) {
    var rates = banner.getRates();
    var random = BigDecimal.valueOf(randomGenerator.nextDouble());
    var cumulative = BigDecimal.ZERO;

    for (int rarity = 1; rarity <= 5; rarity++) {
      cumulative = cumulative.add(switch (rarity) {
        case 1 -> rates.getRate1();
        case 2 -> rates.getRate2();
        case 3 -> rates.getRate3();
        case 4 -> rates.getRate4();
        default -> rates.getRate5();
      });
      if (random.compareTo(cumulative) <= 0)
        return rarity;
    }
    return 5;
  }

  private Character chooseUniformCharacterOfRarity(Banner banner, Integer rarity) {

    List<Character> characters = characterRepository.findByIdInAndRarity(banner.getFeaturedCharacterIds(), rarity);

    Character chosen = characters.get(randomGenerator.nextInt(characters.size()));

    return chosen;
  }
}