package fr.episen.gacha.Entities;

import java.time.OffsetDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import fr.episen.gacha.model.CharacterDTO;
import fr.episen.gacha.model.CharacterRequestDTO;
import fr.episen.gacha.model.CharacterSummaryDTO;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "characters")
@NoArgsConstructor
@Data
@Builder
@AllArgsConstructor
public class Character {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @CreationTimestamp
    private OffsetDateTime createdAt;
    @UpdateTimestamp
    private OffsetDateTime updatedAt;

    @Enumerated(EnumType.STRING)
    private Element element;
    
    private String name;
    private Integer rarity;

    @Mapper(componentModel = "spring")
    public interface CharacterMapper {

        CharacterDTO toApi(Character entity);
        CharacterSummaryDTO toApiSummary(Character entity);

        Character toEntity(CharacterRequestDTO request);

        void update(
            @MappingTarget Character entity,
            CharacterRequestDTO request
        );
    }
}