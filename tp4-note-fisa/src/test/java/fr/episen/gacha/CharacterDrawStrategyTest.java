package fr.episen.gacha;
import static org.assertj.core.api.Assertions.assertThat;
import java.security.SecureRandom;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anySet;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.episen.gacha.Entities.Banner;
import fr.episen.gacha.Entities.Character;
import fr.episen.gacha.Entities.Element;
import fr.episen.gacha.Entities.Rates;
import fr.episen.gacha.Repository.CharacterRepository;
import fr.episen.gacha.Service.CharacterDrawStrategy;

@ExtendWith(MockitoExtension.class)
public class CharacterDrawStrategyTest {

  @Mock
  private SecureRandom randomGenerator;

  @Mock
  private CharacterRepository characterRepository;

  @InjectMocks
  private CharacterDrawStrategy drawStrategy;

  private Banner banner;

  @BeforeEach
  void setUp() {
    banner = Banner.builder()
        .id(10L)
        .name("Festival")
        .costPerPull(100)
        .enabled(true)
        .rates(
            Rates.of(
                "0.20",
                "0.20",
                "0.20",
                "0.20",
                "0.20"))
        .featuredCharacterIds(
            LongStream.rangeClosed(1, 20)
                .boxed()
                .collect(Collectors.toSet()))
        .build();

    List<Character> characters = List.of(
        Character.builder()
            .id(1L)
            .name("Kokiri")
            .element(Element.FIRE)
            .rarity(1)
            .build(),
        Character.builder()
            .id(2L)
            .name("Deku")
            .element(Element.WATER)
            .rarity(1)
            .build(),

        Character.builder()
            .id(3L)
            .name("Tingle")
            .element(Element.EARTH)
            .rarity(2)
            .build(),
        Character.builder()
            .id(4L)
            .name("Malon")
            .element(Element.WIND)
            .rarity(2)
            .build(),

        Character.builder()
            .id(5L)
            .name("Impa")
            .element(Element.FIRE)
            .rarity(3)
            .build(),
        Character.builder()
            .id(6L)
            .name("Darunia")
            .element(Element.WATER)
            .rarity(3)
            .build(),

        Character.builder()
            .id(7L)
            .name("Midna")
            .element(Element.EARTH)
            .rarity(4)
            .build(),
        Character.builder()
            .id(8L)
            .name("Sheik")
            .element(Element.WIND)
            .rarity(4)
            .build(),

        Character.builder()
            .id(9L)
            .name("Zelda")
            .element(Element.FIRE)
            .rarity(5)
            .build(),
        Character.builder()
            .id(10L)
            .name("Link")
            .element(Element.WATER)
            .rarity(5)
            .build());

    when(characterRepository.findByIdInAndRarity(anySet(), anyInt()))
        .thenAnswer(invocation -> {
          Set<Long> ids = invocation.getArgument(0);
          int rarity = invocation.getArgument(1);

          return characters.stream()
              .filter(character -> ids.contains(character.getId()))
              .filter(character -> character.getRarity() == rarity)
              .toList();
        });
  }

  @Test
void shouldDrawNStarsWhenRandomValueIsInNStarRange() {
  // une valeur au milieu de la zone de chaque rareté (1★ à 5★)
  double[] values = { 0.1, 0.3, 0.5, 0.7, 0.9 };

  for (int n = 1; n <= 5; n++) {
    // on force le "hasard" à tomber dans la zone de la rareté n
    when(randomGenerator.nextDouble()).thenReturn(values[n - 1]);

    Character drawn = drawStrategy.drawCharacter(banner);

    // le personnage tiré doit être de rareté n
    assertThat(drawn.getRarity()).isEqualTo(n);
  }
}
  @Test
void shouldBeAbleToDrawEveryCharacterOfRarity() {
  // 1er dé : toujours dans la zone 1★
  when(randomGenerator.nextDouble()).thenReturn(0.1);
  // 2e dé : 0 au premier tirage, 1 au deuxième
  when(randomGenerator.nextInt(anyInt())).thenReturn(0, 1);

  // on fait 2 tirages et on garde l'id de chaque personnage obtenu
  Set<Long> drawnIds = new HashSet<>();
  for (int i = 0; i < 2; i++) {
    drawnIds.add(drawStrategy.drawCharacter(banner).getId());
  }

  // on a bien obtenu les deux personnages 1★ : Kokiri (1) et Deku (2)
  assertThat(drawnIds).containsExactlyInAnyOrder(1L, 2L);
}

  @Test
void shouldDrawEveryRarity() {
  // 1er dé : une valeur différente à chaque tirage, une par zone (1★ à 5★)
  when(randomGenerator.nextDouble()).thenReturn(0.1, 0.3, 0.5, 0.7, 0.9);

  // on fait 5 tirages et on garde la rareté de chaque personnage obtenu
  Set<Integer> drawnRarities = new HashSet<>();
  for (int i = 0; i < 5; i++) {
    drawnRarities.add(drawStrategy.drawCharacter(banner).getRarity());
  }

  // toutes les raretés ont pu sortir
  assertThat(drawnRarities).containsExactlyInAnyOrder(1, 2, 3, 4, 5);
}
}
