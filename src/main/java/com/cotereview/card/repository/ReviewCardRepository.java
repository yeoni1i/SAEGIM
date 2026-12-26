package com.cotereview.card.repository;

import com.cotereview.card.entity.ReviewCard;
import com.cotereview.domain.CardStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ReviewCardRepository extends JpaRepository<ReviewCard, Long>, JpaSpecificationExecutor<ReviewCard> {

    @EntityGraph(attributePaths = "problem")
    Optional<ReviewCard> findByIdAndUserId(Long id, Long userId);

    Optional<ReviewCard> findByUserIdAndProblemId(Long userId, Long problemId);

    /** 오래 밀린 문제가 먼저 온다. */
    @EntityGraph(attributePaths = "problem")
    List<ReviewCard> findByUserIdAndStatusAndNextReviewOnLessThanEqualOrderByNextReviewOnAscIdAsc(
            Long userId, CardStatus status, LocalDate day);

    List<ReviewCard> findByUserIdAndStatus(Long userId, CardStatus status);

    @Override
    @EntityGraph(attributePaths = "problem")
    List<ReviewCard> findAll(Specification<ReviewCard> filter, Sort sort);

    void deleteByUserId(Long userId);
}
