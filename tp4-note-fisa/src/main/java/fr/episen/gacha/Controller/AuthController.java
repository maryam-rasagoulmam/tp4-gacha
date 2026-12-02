package fr.episen.gacha.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import fr.episen.gacha.Service.AuthService;
import fr.episen.gacha.Service.UserProfileService;
import fr.episen.gacha.api.AuthApi;
import fr.episen.gacha.model.LoginRequestDTO;
import fr.episen.gacha.model.LoginResponseDTO;
import fr.episen.gacha.model.PlayerDTO;
import fr.episen.gacha.model.RegisterRequestDTO;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class AuthController implements AuthApi {

    private final AuthService authService;
    private final UserProfileService userpService;

    @Override
    public ResponseEntity<PlayerDTO> authRegisterPost(
            RegisterRequestDTO registerRequest) {

        PlayerDTO p = authService.register(registerRequest);

        return ResponseEntity
        .status(201)
        .body(p);
    }

   @Override
    public ResponseEntity<LoginResponseDTO> authLoginPost(
            LoginRequestDTO loginRequest) {

        String token = authService.login(loginRequest);
        PlayerDTO player = userpService.findByUsername(loginRequest.getUsername());

        return ResponseEntity.ok(
            new LoginResponseDTO()
                .token(token)
                .player(player)
        );
    }
}
