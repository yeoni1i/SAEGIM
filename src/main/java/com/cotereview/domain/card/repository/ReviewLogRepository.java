package com.cotereview.domain.card.repository;

import java.time.LocalDate;
import java.util.List;

import com.cotereview.domain.card.entity.ReviewLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewLogRepository extends JpaRepository<ReviewLog, Long> {

    int countByUserIdAndReviewedOn(Long userId, LocalDate day);

    List<ReviewLog> findByCardIdOrderByIdAsc(Long cardId);

    void deleteByCardId(Long cardId);

    void deleteByUserId(Long userId);
}
