package fr.episen.gacha.Service;

import java.time.Instant;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import fr.episen.gacha.Security.CustomUserDetails;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtService {

  private final JwtEncoder jwtEncoder;

  public String generateToken(Authentication authentication) {

    Instant now = Instant.now();

    List<String> roles = authentication.getAuthorities()
        .stream()
        .map(GrantedAuthority::getAuthority)
        .map(authority -> authority.replaceFirst("^ROLE_", ""))
        .toList();

    CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

    JwtClaimsSet claims = JwtClaimsSet.builder()
        .issuer("episen-gacha")
        .issuedAt(now)
        .expiresAt(now.plusSeconds(3600))
        .subject(authentication.getName())
        .claim("roles", roles)
        .claim("userId", userDetails.getId())
        .build();

    return jwtEncoder
        .encode(JwtEncoderParameters.from(claims))
        .getTokenValue();
  }
}
