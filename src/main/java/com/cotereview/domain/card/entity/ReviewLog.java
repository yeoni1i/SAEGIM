package com.cotereview.domain.card.entity;

import com.cotereview.domain.ReviewResult;
import jakarta.persistence.*;
import java.time.LocalDate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

//문제 복습 이력 저장
@Entity
@Table(name = "review_logs", indexes = {
        @Index(name = "ix_review_logs_card", columnList = "card_id"),
        @Index(name = "ix_review_logs_user_day", columnList = "user_id, reviewed_on")})
public class ReviewLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "card_id", nullable = false)
    private Long cardId;

    /** 사용자 시간대 기준으로 날짜*/
    @Column(name = "reviewed_on", nullable = false)
    private LocalDate reviewedOn;

    /** 복습하기 전 단계*/
    @Column(nullable = false)
    private int stage;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReviewResult result;

    protected ReviewLog() {}

    public ReviewLog(Long userId, Long cardId, LocalDate reviewedOn, int stage, ReviewResult result) {
        this.userId = userId;
        this.cardId = cardId;
        this.reviewedOn = reviewedOn;
        this.stage = stage;
        this.result = result;
    }

    public LocalDate getReviewedOn() { return reviewedOn; }
    public int getStage() { return stage; }
    public ReviewResult getResult() { return result; }
}
