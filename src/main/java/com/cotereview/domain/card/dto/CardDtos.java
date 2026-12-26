package com.cotereview.domain.card.dto;

import com.cotereview.domain.card.entity.Problem;
import com.cotereview.domain.card.entity.ReviewCard;
import com.cotereview.domain.CardStatus;
import com.cotereview.domain.ProblemLink.Site;
import com.cotereview.domain.ReviewResult;
import com.cotereview.domain.SolveMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public final class CardDtos {

    private CardDtos() {}

    public record CreateCard(
            @NotBlank(message = "문제 링크를 넣어 주세요.") String url,
            @NotBlank(message = "제목을 넣어 주세요.") @Size(max = 200, message = "제목은 200자까지예요.") String title,
            @NotNull(message = "푼 날을 골라 주세요.") LocalDate solvedOn,
            @NotNull(message = "어떻게 풀었는지 골라 주세요.") SolveMethod solveMethod,
            @Size(max = 30, message = "유형은 30자까지예요.") String category,
            @Size(max = 500, message = "메모는 500자까지예요.") String memo) {}

    public record UpdateCard(
            @NotBlank(message = "제목을 넣어 주세요.") @Size(max = 200, message = "제목은 200자까지예요.") String title,
            @Size(max = 30, message = "유형은 30자까지예요.") String category,
            @Size(max = 500, message = "메모는 500자까지예요.") String memo,
            CardStatus status) {}

    public record RecordReview(@NotNull ReviewResult result) {}

    public record CardResponse(Long id, Site site, String url, String title, String category, String memo,
                               LocalDate solvedOn, SolveMethod solveMethod, int stage, LocalDate nextReviewOn,
                               CardStatus status) {

        public static CardResponse of(ReviewCard card) {

            Problem problem = card.getProblem();
            return new CardResponse(card.getId(), problem.getSite(), problem.getUrl(), card.getTitle(),
                    card.getCategory(), card.getMemo(), card.getSolvedOn(), card.getSolveMethod(), card.getStage(),
                    card.getNextReviewOn(), card.getStatus());
        }
    }

    public record LogResponse(LocalDate reviewedOn, int stage, ReviewResult result) {}

    public record CardDetail(CardResponse card, List<LogResponse> logs) {}

    /**
     * @param cards       오늘 할 복습. 하루 상한만큼만 담는다.
     * @param waiting     상한을 넘겨 다음 날로 미뤄진 개수
     * @param stageCounts 1~5단계에 있는 문제 수
     */
    public record TodayResponse(LocalDate today, List<CardResponse> cards, int done, int waiting,
                                int longOverdue, List<Integer> stageCounts) {}
}
