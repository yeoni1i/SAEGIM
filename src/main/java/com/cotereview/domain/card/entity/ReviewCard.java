package com.cotereview.domain.card.entity;

import com.cotereview.domain.CardStatus;
import com.cotereview.domain.ReviewPolicy;
import com.cotereview.domain.ReviewResult;
import com.cotereview.domain.SolveMethod;
import jakarta.persistence.*;
import java.time.LocalDate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

//사용자 한 명이 등록한 문제 하나의 복습 상태
@Entity
@Table(name = "review_cards",
        uniqueConstraints = @UniqueConstraint(name = "uk_cards_user_problem", columnNames = {"user_id", "problem_id"}),
        indexes = @Index(name = "ix_cards_due", columnList = "user_id, status, next_review_on"))
public class ReviewCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 결과 버튼을 두 번 눌러도 한 번만 반영되게-
    @Version
    private long version;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    /** 공용 문제가 아니라 카드에 둔다. 다른 사용자가 입력한 제목이 섞이지 않게 하기 위해서다. */
    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 30)
    private String category;

    @Column(length = 500)
    private String memo;

    @Column(name = "solved_on", nullable = false)
    private LocalDate solvedOn;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Enumerated(EnumType.STRING)
    @Column(name = "solve_method", nullable = false, length = 20)
    private SolveMethod solveMethod;

    @Column(nullable = false)
    private int stage;

    // GRADUATEDGRADUATED면 null
    @Column(name = "next_review_on")
    private LocalDate nextReviewOn;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CardStatus status = CardStatus.ACTIVE;

    protected ReviewCard() {}

    public ReviewCard(Long userId, Problem problem, String title, String category, String memo,
                      LocalDate solvedOn, SolveMethod solveMethod) {
        this.userId = userId;
        this.problem = problem;
        this.title = title;
        this.category = category;
        this.memo = memo;
        this.solvedOn = solvedOn;
        this.solveMethod = solveMethod;
        apply(ReviewPolicy.first(solveMethod, solvedOn));
    }

    public boolean isDue(LocalDate today) {
        return status == CardStatus.ACTIVE && !nextReviewOn.isAfter(today);
    }

    public void review(ReviewResult result, LocalDate today) {
        apply(ReviewPolicy.next(stage, result, today));
    }

    public void edit(String title, String category, String memo) {
        this.title = title;
        this.category = category;
        this.memo = memo;
    }

    public void pause() {
        if (status == CardStatus.ACTIVE) status = CardStatus.PAUSED;
    }

    //멈춘 문제는 하던 단계부터, GRADUATED 문제는 1단계부터 다시 시작
    public void resume(LocalDate today) {
        if (status == CardStatus.GRADUATED) {
            apply(ReviewPolicy.next(stage, ReviewResult.FAILED, today));
        } else if (status == CardStatus.PAUSED) {
            status = CardStatus.ACTIVE;
            if (nextReviewOn.isBefore(today)) nextReviewOn = today;
        }
    }

    private void apply(ReviewPolicy.Plan plan) {
        this.stage = plan.stage();
        this.nextReviewOn = plan.nextReviewOn();
        this.status = plan.graduated() ? CardStatus.GRADUATED : CardStatus.ACTIVE;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Problem getProblem() { return problem; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getMemo() { return memo; }
    public LocalDate getSolvedOn() { return solvedOn; }
    public SolveMethod getSolveMethod() { return solveMethod; }
    public int getStage() { return stage; }
    public LocalDate getNextReviewOn() { return nextReviewOn; }
    public CardStatus getStatus() { return status; }
}
