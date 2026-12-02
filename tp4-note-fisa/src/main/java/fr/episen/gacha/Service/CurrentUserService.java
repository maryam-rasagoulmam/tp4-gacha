package fr.episen.gacha.Service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import fr.episen.gacha.Exceptions.UnauthorizedException;

@Service
public class CurrentUserService {

    public Long getUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            throw new UnauthorizedException(
                    "Utilisateur non authentifié"
            );
        }

        Long userId = jwtAuth.getToken().getClaim("userId");

        if (userId == null) {
            throw new UnauthorizedException(
                    "Le token ne contient pas d'identifiant utilisateur"
            );
        }

        return userId;
    }
}
