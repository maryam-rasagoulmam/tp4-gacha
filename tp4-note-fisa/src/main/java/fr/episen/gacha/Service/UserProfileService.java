package fr.episen.gacha.Service;

import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import fr.episen.gacha.Entities.UserProfile;
import fr.episen.gacha.Repository.UserProfileRepository;
import fr.episen.gacha.model.PlayerDTO;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserProfileService {

  private final UserProfileRepository userpRepo;

  public PlayerDTO findByUsername(String username) {
    return userpRepo
        .findByUsername(username)
        .map(UserProfile::toPlayerDTO)
        .orElseThrow(() -> new ResourceNotFoundException("No such User in the database"));
  }
}
