package fr.episen.gacha.Service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import fr.episen.gacha.Entities.Role;
import fr.episen.gacha.Entities.UserProfile;
import fr.episen.gacha.Exceptions.UsernameAlreadyExistsException;
import fr.episen.gacha.Repository.UserProfileRepository;
import fr.episen.gacha.model.LoginRequestDTO;
import fr.episen.gacha.model.PlayerDTO;
import fr.episen.gacha.model.RegisterRequestDTO;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserProfileRepository userpRepository;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;

  public String login(LoginRequestDTO request) {

    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            request.getUsername(),
            request.getPassword()));

    return jwtService.generateToken(authentication);
  }

  public PlayerDTO register(RegisterRequestDTO request) {

    if (userpRepository.findByUsername(request.getUsername()).isPresent()) {
      throw new UsernameAlreadyExistsException();
    }

    UserProfile userp = UserProfile.builder()
        .username(request.getUsername())
        .password(passwordEncoder.encode(request.getPassword()))
        .role(Role.USER)
        .gems(500)
        .build();

    userpRepository.save(userp);

    return userp.toPlayerDTO();
  }
}

