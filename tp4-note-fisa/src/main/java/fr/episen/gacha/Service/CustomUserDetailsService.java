package fr.episen.gacha.Service;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import fr.episen.gacha.Entities.UserProfile;
import fr.episen.gacha.Repository.UserProfileRepository;
import fr.episen.gacha.Security.CustomUserDetails;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

  private final UserProfileRepository userpRepository;

  @Override
  public UserDetails loadUserByUsername(String Username)
      throws UsernameNotFoundException {

    UserProfile userp = userpRepository.findByUsername(Username)
        .orElseThrow(() -> new UsernameNotFoundException("User not found"));

    return new CustomUserDetails(
        userp.getId(),
        userp.getUsername(),
        userp.getPassword(),
        List.of(
            new SimpleGrantedAuthority(
                "ROLE_" + userp.getRole().name())));
  }
}
