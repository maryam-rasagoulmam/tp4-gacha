package fr.episen.gacha.Entities;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * PullHistory
 */
@Entity
@Table(name = "pull_history")
@NoArgsConstructor
@Data
@Builder
@AllArgsConstructor
public class PullHistory {
 @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // l'heure exacte du tirage (donnée par la Clock du Service)
  @Column(nullable = false, updatable = false)
  private OffsetDateTime pulledAt;

  // le joueur qui a fait le tirage
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_profile_id", nullable = false, updatable = false)
  private UserProfile userProfile;

  // la bannière sur laquelle le tirage a été fait
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "banner_id", nullable = false, updatable = false)
  private Banner banner;

  // le personnage obtenu
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "character_id", nullable = false, updatable = false)
  private Character character;
}