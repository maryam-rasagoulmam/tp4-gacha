package fr.episen.gacha.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.stereotype.Repository;

import fr.episen.gacha.Entities.Character;

/**
 * CharacterRepository
 */
@Repository
@RepositoryRestResource(path = "characters", collectionResourceRel = "characters")
public interface CharacterRepository extends CrudRepository<Character, Long> {

  List<Character> findByIdInAndRarity(Set<Long> ids, Integer rarity);
  Optional<Character> findByName(String name);
}

