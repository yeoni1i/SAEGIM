package com.cotereview.domain;

import java.time.LocalDate;

/**
 * 복습 주기 규칙. 푼 날부터 1·3·7·14·30일 뒤에 복습
 */
public final class ReviewPolicy {

    public static final int LAST_STAGE = 5;

    private static final int[] GAPS = {1, 2, 4, 7, 16};

    private static final int EASY_START_STAGE = 3;
    private static final int EASY_START_DAYS = 7;

    private ReviewPolicy() {}

    public record Plan(int stage, LocalDate nextReviewOn, boolean graduated) {}

    /** 등록한 날이 아니라 푼 날을 기준으로 첫 복습일*/
    public static Plan first(SolveMethod method, LocalDate solvedOn) {
        if (method == SolveMethod.EASY) {
            return new Plan(EASY_START_STAGE, solvedOn.plusDays(EASY_START_DAYS), false);
        }
        return new Plan(1, solvedOn.plusDays(gap(1)), false);
    }

    /** 다음 간격은 예정일이 아니라 실제로 복습한 날을 기준으로 */
    public static Plan next(int stage, ReviewResult result, LocalDate reviewedOn) {
        return switch (result) {
            case SOLVED -> stage >= LAST_STAGE
                    ? new Plan(LAST_STAGE, null, true)
                    : new Plan(stage + 1, reviewedOn.plusDays(gap(stage + 1)), false);
            case HINT -> new Plan(stage, reviewedOn.plusDays(gap(stage)), false);
            case FAILED -> new Plan(1, reviewedOn.plusDays(gap(1)), false);
        };
    }

    private static int gap(int stage) {
        return GAPS[stage - 1];
    }
}
