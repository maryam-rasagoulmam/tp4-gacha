package fr.episen.gacha.Entities;

import java.time.OffsetDateTime;

import org.hibernate.annotations.Audited.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import fr.episen.gacha.model.PlayerDTO;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user_profiles")
@NoArgsConstructor
@Data
@Builder
@AllArgsConstructor
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @CreationTimestamp
        private OffsetDateTime createdAt;
    @UpdateTimestamp
        private OffsetDateTime updatedAt;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private Integer gems;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    public PlayerDTO toPlayerDTO() {
        return new PlayerDTO()
                .id(getId())
                .username(getUsername())
                .createdAt(getCreatedAt())
                .gems(getGems());
    }
}

