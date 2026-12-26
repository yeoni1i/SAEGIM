package com.cotereview.domain.card.repository;

import com.cotereview.domain.card.entity.ReviewCard;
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

    //밀린 문제 먼저
    @EntityGraph(attributePaths = "problem")
    List<ReviewCard> findByUserIdAndStatusAndNextReviewOnLessThanEqualOrderByNextReviewOnAscIdAsc(
            Long userId, CardStatus status, LocalDate today);

    List<ReviewCard> findByUserIdAndStatus(Long userId, CardStatus status);

    @Override
    @EntityGraph(attributePaths = "problem")
    List<ReviewCard> findAll(Specification<ReviewCard> filter, Sort sort);

    void deleteByUserId(Long userId);

    // 같은 사용자가 이 문제를 이미 등록했는지 확인
    Optional<ReviewCard> findByUserIdAndProblemId(Long userId, Long problemId);

    // 카드 ID와 사용자 ID가 모두 일치하는 카드 조회
    @EntityGraph(attributePaths = "problem")
    Optional<ReviewCard> findByIdAndUserId(Long id, Long userId);

    // 시작일과 종료일 사이에 복습할 카드 조회
    @EntityGraph(attributePaths = "problem")
    List<ReviewCard> findByUserIdAndStatusAndNextReviewOnBetweenOrderByNextReviewOnAscIdAsc(
            Long userId, CardStatus status, LocalDate start, LocalDate end);
}
