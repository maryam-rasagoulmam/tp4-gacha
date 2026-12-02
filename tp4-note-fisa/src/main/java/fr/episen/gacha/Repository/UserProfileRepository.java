package fr.episen.gacha.Repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import fr.episen.gacha.Entities.UserProfile;

@RepositoryRestResource(path = "user_profiles", collectionResourceRel = "user_profiles")
public interface UserProfileRepository extends CrudRepository<UserProfile, Long> {

  Optional<UserProfile> findByUsername(String username);

  boolean existsByUsername(String string);
}

