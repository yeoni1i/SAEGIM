package com.cotereview;

import static org.junit.jupiter.api.Assertions.*;

import com.cotereview.domain.*;
import com.cotereview.domain.ReviewPolicy.Plan;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ReviewPolicyTest {

    private static final LocalDate SOLVED = LocalDate.of(2026, 12, 22);

    @Test
    void 제때_혼자_풀면_푼_날부터_1_3_7_14_30일_뒤에_복습하고_졸업한다() {
        int[] days = {1, 3, 7, 14, 30};
        Plan plan = ReviewPolicy.first(SolveMethod.HINT, SOLVED);
        for (int i = 0; i < days.length; i++) {
            assertEquals(i + 1, plan.stage());
            assertEquals(SOLVED.plusDays(days[i]), plan.nextReviewOn());
            plan = ReviewPolicy.next(plan.stage(), ReviewResult.SOLVED, plan.nextReviewOn());
        }
        assertTrue(plan.graduated());
        assertNull(plan.nextReviewOn());
    }

    @Test
    void 쉽게_푼_문제는_7일_뒤_3단계부터_시작한다() {
        assertEquals(new Plan(3, SOLVED.plusDays(7), false), ReviewPolicy.first(SolveMethod.EASY, SOLVED));
    }

    @Test
    void 힌트를_보면_같은_단계를_같은_간격으로_반복한다() {
        assertEquals(new Plan(4, SOLVED.plusDays(7), false), ReviewPolicy.next(4, ReviewResult.HINT, SOLVED));
    }

    @Test
    void 못_풀면_1단계로_돌아가_내일_다시_한다() {
        assertEquals(new Plan(1, SOLVED.plusDays(1), false), ReviewPolicy.next(5, ReviewResult.FAILED, SOLVED));
    }

    @Test
    void 밀린_복습은_실제로_복습한_날부터_센다() {
        LocalDate late = SOLVED.plusDays(10);
        assertEquals(late.plusDays(2), ReviewPolicy.next(1, ReviewResult.SOLVED, late).nextReviewOn());
    }
}
