package fr.episen.gacha.Security;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import fr.episen.gacha.Entities.Role;
import fr.episen.gacha.Entities.UserProfile;
import fr.episen.gacha.Repository.UserProfileRepository;

@Configuration
public class AdminProfileInitializer {

  @Bean
  CommandLineRunner initDatabaseWithAdmin(UserProfileRepository userpRepository, PasswordEncoder passwordEncoder) {
    return args -> {
      if (!userpRepository.existsByUsername("administrator")) {

        UserProfile admin = UserProfile.builder()
            .username("administrator")
            .password(passwordEncoder.encode("admin_password_is_cool"))
            .role(Role.ADMIN)
            .gems(40000)
            .build();

        userpRepository.save(admin);
      }
    };
  }
}
