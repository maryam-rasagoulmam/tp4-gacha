package fr.episen.gacha.Service;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.episen.gacha.Entities.Mappers.PullHistoryMapper;
import fr.episen.gacha.Repository.PullHistoryRepository;
import fr.episen.gacha.model.PullHistoryPageDTO;
import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class HistoryService {

  private final PullHistoryRepository pullHistoryRepository;
  private final PullHistoryMapper pullHistoryMapper;

  public PullHistoryPageDTO getPlayerHistory(Long userId, Pageable pageable) {

    return pullHistoryMapper.toPageDto(
        pullHistoryRepository
            .findByUserProfileId(userId, pageable));
  }
}
