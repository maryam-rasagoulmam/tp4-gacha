package fr.episen.gacha.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;

import fr.episen.gacha.Entities.PullHistory;

/**
 * PullHistoryRepository
 */
public interface PullHistoryRepository extends CrudRepository<PullHistory, Long> {

  Page<PullHistory> findByUserProfileId(Long userId, Pageable pageable);
}