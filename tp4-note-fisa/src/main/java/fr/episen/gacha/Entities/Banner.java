package fr.episen.gacha.Entities;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Set;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "banners")
@NoArgsConstructor
@Data
@Builder
@AllArgsConstructor
public class Banner {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @CreationTimestamp
  private OffsetDateTime createdAt;

  @UpdateTimestamp
  private OffsetDateTime updatedAt;

  private String name;

  private Integer costPerPull;

  private OffsetDateTime startsAt;

  private OffsetDateTime endsAt;

  @Valid
  private Set<@Min(1L) Long> featuredCharacterIds;

  @Embedded
  private Rates rates;

  private Boolean enabled;

  public boolean isActive(Clock clock) {
      OffsetDateTime now = OffsetDateTime.now(clock);

      return Boolean.TRUE.equals(enabled)
          && !now.isBefore(startsAt)
          && now.isBefore(endsAt);
  }
}
