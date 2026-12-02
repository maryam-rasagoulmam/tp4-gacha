package fr.episen.gacha.Security;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import fr.episen.gacha.Entities.Banner;
import fr.episen.gacha.Entities.Character;
import fr.episen.gacha.Entities.Element;
import fr.episen.gacha.Entities.Rates;
import fr.episen.gacha.Repository.BannerRepository;
import fr.episen.gacha.Repository.CharacterRepository;

@Configuration
public class DatabaseSeeder {

    @Bean
    CommandLineRunner seedDatabase(
            CharacterRepository characterRepository,
            BannerRepository bannerRepository
    ) {
        return args -> {

            // =========================================================
            // CHARACTERS
            //
            // At least one character exists for every rarity from
            // 1★ to 5★.
            // =========================================================

            Character link = Character.builder()
                    .name("Link")
                    .element(Element.WIND)
                    .rarity(5)
                    .build();

            Character zelda = Character.builder()
                    .name("Princess Zelda")
                    .element(Element.LIGHT)
                    .rarity(5)
                    .build();

            Character ganondorf = Character.builder()
                    .name("Ganondorf")
                    .element(Element.DARK)
                    .rarity(5)
                    .build();

            Character midna = Character.builder()
                    .name("Midna")
                    .element(Element.DARK)
                    .rarity(5)
                    .build();

            Character impa = Character.builder()
                    .name("Impa")
                    .element(Element.LIGHT)
                    .rarity(4)
                    .build();

            Character revali = Character.builder()
                    .name("Revali")
                    .element(Element.WIND)
                    .rarity(4)
                    .build();

            Character mipha = Character.builder()
                    .name("Mipha")
                    .element(Element.WATER)
                    .rarity(4)
                    .build();

            Character daruk = Character.builder()
                    .name("Daruk")
                    .element(Element.FIRE)
                    .rarity(4)
                    .build();

            Character urbosa = Character.builder()
                    .name("Urbosa")
                    .element(Element.EARTH)
                    .rarity(4)
                    .build();

            Character sheik = Character.builder()
                    .name("Sheik")
                    .element(Element.WIND)
                    .rarity(4)
                    .build();

            Character skullKid = Character.builder()
                    .name("Skull Kid")
                    .element(Element.DARK)
                    .rarity(4)
                    .build();

            Character tingle = Character.builder()
                    .name("Tingle")
                    .element(Element.WIND)
                    .rarity(3)
                    .build();

            Character saria = Character.builder()
                    .name("Saria")
                    .element(Element.WIND)
                    .rarity(3)
                    .build();

            Character darunia = Character.builder()
                    .name("Darunia")
                    .element(Element.FIRE)
                    .rarity(3)
                    .build();

            Character ruto = Character.builder()
                    .name("Princess Ruto")
                    .element(Element.WATER)
                    .rarity(3)
                    .build();

            Character hestu = Character.builder()
                    .name("Hestu")
                    .element(Element.EARTH)
                    .rarity(3)
                    .build();

            Character beedle = Character.builder()
                    .name("Beedle")
                    .element(Element.WIND)
                    .rarity(2)
                    .build();

            Character cucco = Character.builder()
                    .name("Cucco")
                    .element(Element.EARTH)
                    .rarity(1)
                    .build();

            // =========================================================
            // SAVE / LOAD CHARACTERS
            //
            // The returned entity is used so that generated IDs are
            // guaranteed to be available when creating the banners.
            // =========================================================

            link = getOrCreateCharacter(characterRepository, link);
            zelda = getOrCreateCharacter(characterRepository, zelda);
            ganondorf = getOrCreateCharacter(characterRepository, ganondorf);
            midna = getOrCreateCharacter(characterRepository, midna);

            impa = getOrCreateCharacter(characterRepository, impa);
            revali = getOrCreateCharacter(characterRepository, revali);
            mipha = getOrCreateCharacter(characterRepository, mipha);
            daruk = getOrCreateCharacter(characterRepository, daruk);
            urbosa = getOrCreateCharacter(characterRepository, urbosa);
            sheik = getOrCreateCharacter(characterRepository, sheik);
            skullKid = getOrCreateCharacter(characterRepository, skullKid);

            tingle = getOrCreateCharacter(characterRepository, tingle);
            saria = getOrCreateCharacter(characterRepository, saria);
            darunia = getOrCreateCharacter(characterRepository, darunia);
            ruto = getOrCreateCharacter(characterRepository, ruto);
            hestu = getOrCreateCharacter(characterRepository, hestu);

            beedle = getOrCreateCharacter(characterRepository, beedle);
            cucco = getOrCreateCharacter(characterRepository, cucco);

            // =========================================================
            // RATES
            //
            // rate1 = 1★
            // rate2 = 2★
            // rate3 = 3★
            // rate4 = 4★
            // rate5 = 5★
            // =========================================================

            Rates standardRates = Rates.of(
                    "0.30", // 1★
                    "0.30", // 2★
                    "0.25", // 3★
                    "0.10", // 4★
                    "0.05"  // 5★
            );

            Rates legendaryRates = Rates.of(
                    "0.20", // 1★
                    "0.25", // 2★
                    "0.25", // 3★
                    "0.20", // 4★
                    "0.10"  // 5★
            );

            Rates twilightRates = Rates.of(
                    "0.25", // 1★
                    "0.30", // 2★
                    "0.25", // 3★
                    "0.15", // 4★
                    "0.05"  // 5★
            );

            // =========================================================
            // BANNERS
            //
            // Every banner contains at least one character of EACH
            // rarity from 1★ through 5★.
            // =========================================================

            if (bannerRepository.count() > 0) {
                return;
            }

            OffsetDateTime now = OffsetDateTime.now();

            Banner championsOfHyrule = Banner.builder()
                    .name("Champions of Hyrule")
                    .costPerPull(160)
                    .startsAt(now)
                    .endsAt(now.plusDays(14))
                    .featuredCharacterIds(Set.of(
                            cucco.getId(),       // 1★
                            beedle.getId(),      // 2★
                            tingle.getId(),      // 3★
                            revali.getId(),      // 4★
                            mipha.getId(),       // 4★
                            daruk.getId(),       // 4★
                            urbosa.getId(),      // 4★
                            link.getId()         // 5★
                    ))
                    .rates(standardRates)
                    .enabled(true)
                    .build();

            Banner triforceLegends = Banner.builder()
                    .name("Legends of the Triforce")
                    .costPerPull(200)
                    .startsAt(now)
                    .endsAt(now.plusDays(21))
                    .featuredCharacterIds(Set.of(
                            cucco.getId(),       // 1★
                            beedle.getId(),      // 2★
                            tingle.getId(),      // 3★
                            impa.getId(),        // 4★
                            link.getId(),        // 5★
                            zelda.getId(),       // 5★
                            ganondorf.getId()    // 5★
                    ))
                    .rates(legendaryRates)
                    .enabled(true)
                    .build();

            Banner twilightRealm = Banner.builder()
                    .name("Twilight Realm")
                    .costPerPull(150)
                    .startsAt(now.plusDays(2))
                    .endsAt(now.plusDays(12))
                    .featuredCharacterIds(Set.of(
                            cucco.getId(),       // 1★
                            beedle.getId(),      // 2★
                            saria.getId(),       // 3★
                            sheik.getId(),       // 4★
                            skullKid.getId(),    // 4★
                            midna.getId()        // 5★
                    ))
                    .rates(twilightRates)
                    .enabled(true)
                    .build();

            Banner heroesOfHyrule = Banner.builder()
                    .name("Heroes of Hyrule")
                    .costPerPull(100)
                    .startsAt(now.minusDays(5))
                    .endsAt(now.plusDays(30))
                    .featuredCharacterIds(Set.of(
                            cucco.getId(),       // 1★
                            beedle.getId(),      // 2★
                            tingle.getId(),      // 3★
                            saria.getId(),       // 3★
                            darunia.getId(),     // 3★
                            ruto.getId(),        // 3★
                            hestu.getId(),       // 3★
                            impa.getId(),        // 4★
                            link.getId()         // 5★
                    ))
                    .rates(standardRates)
                    .enabled(true)
                    .build();

            bannerRepository.saveAll(List.of(
                    championsOfHyrule,
                    triforceLegends,
                    twilightRealm,
                    heroesOfHyrule
            ));
        };
    }

    /**
     * Returns the existing character if it already exists,
     * otherwise saves and returns the new character.
     */
    private Character getOrCreateCharacter(
            CharacterRepository characterRepository,
            Character character
    ) {
        return characterRepository
                .findByName(character.getName())
                .orElseGet(() -> characterRepository.save(character));
    }
}
