package com.cotereview.domain.card.service;

import com.cotereview.domain.card.dto.CardDtos.*;
import com.cotereview.domain.card.entity.Problem;
import com.cotereview.domain.card.entity.ReviewCard;
import com.cotereview.domain.card.entity.ReviewLog;
import com.cotereview.domain.card.repository.ProblemRepository;
import com.cotereview.domain.card.repository.ReviewCardRepository;
import com.cotereview.domain.card.repository.ReviewLogRepository;
import com.cotereview.config.ApiException;
import com.cotereview.domain.CardStatus;
import com.cotereview.domain.ProblemLink;
import com.cotereview.domain.ProblemLink.Site;
import com.cotereview.domain.ReviewPolicy;
import com.cotereview.domain.ReviewResult;
import com.cotereview.user.User;
import com.cotereview.user.UserRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CardService {

    static final int LONG_OVERDUE_DAYS = 14;

    private final ReviewCardRepository cards;
    private final ReviewLogRepository logs;
    private final ProblemRepository problems;
    private final UserRepository users;
    private final Clock clock;

    public CardService(ReviewCardRepository cards, ReviewLogRepository logs, ProblemRepository problems,
                       UserRepository users, Clock clock) {
        this.cards = cards;
        this.logs = logs;
        this.problems = problems;
        this.users = users;
        this.clock = clock;
    }

    @Transactional
    public CardResponse create(Long userId, CreateCard request) {
        LocalDate today = today(user(userId));
        if (request.solvedOn().isAfter(today)) {
            throw ApiException.badRequest("푼 날은 오늘보다 늦을 수 없어요.");
        }
        ProblemLink link = ProblemLink.parse(request.url());
        Problem problem = problems.findBySiteAndExternalId(link.site(), link.externalId())
                .orElseGet(() -> problems.save(new Problem(link)));
        if (cards.findByUserIdAndProblemId(userId, problem.getId()).isPresent()) {
            throw ApiException.conflict("이미 등록한 문제예요. 내 문제에서 확인해 주세요.");
        }
        return CardResponse.of(cards.save(new ReviewCard(userId, problem, request.title().strip(),
                blankToNull(request.category()), blankToNull(request.memo()),
                request.solvedOn(), request.solveMethod())));
    }

    @Transactional(readOnly = true)
    public TodayResponse today(Long userId) {
        User user = user(userId);
        LocalDate today = today(user);
        List<ReviewCard> due = due(userId, today);
        int done = logs.countByUserIdAndReviewedOn(userId, today);
        int show = Math.min(due.size(), Math.max(0, user.getDailyLimit() - done));
        int longOverdue = (int) due.stream().filter(card -> isLongOverdue(card, today)).count();

        int[] stages = new int[ReviewPolicy.LAST_STAGE];
        cards.findByUserIdAndStatus(userId, CardStatus.ACTIVE).forEach(card -> stages[card.getStage() - 1]++);
        List<Integer> stageCounts = new ArrayList<>();
        for (int count : stages) stageCounts.add(count);

        return new TodayResponse(today, due.subList(0, show).stream().map(CardResponse::of).toList(),
                done, due.size() - show, longOverdue, stageCounts);
    }

    @Transactional
    public CardResponse review(Long userId, Long cardId, ReviewResult result) {
        ReviewCard card = card(userId, cardId);
        LocalDate today = today(user(userId));
        if (!card.isDue(today)) {
            throw ApiException.conflict("오늘 복습할 문제가 아니에요. 이미 기록했는지 확인해 주세요.");
        }
        logs.save(new ReviewLog(userId, cardId, today, card.getStage(), result));
        card.review(result, today);
        return CardResponse.of(card);
    }

    @Transactional(readOnly = true)
    public List<CardResponse> search(Long userId, String text, Site site, Integer stage, CardStatus status) {
        Specification<ReviewCard> filter = (root, query, cb) -> {
            List<Predicate> conditions = new ArrayList<>();
            conditions.add(cb.equal(root.get("userId"), userId));
            if (text != null && !text.isBlank()) {
                String like = "%" + text.strip().toLowerCase(Locale.ROOT)
                        .replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
                conditions.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like, '!'),
                        cb.like(cb.lower(root.get("category")), like, '!')));
            }
            if (site != null) conditions.add(cb.equal(root.get("problem").get("site"), site));
            if (stage != null) conditions.add(cb.equal(root.get("stage"), stage));
            if (status != null) conditions.add(cb.equal(root.get("status"), status));
            return cb.and(conditions.toArray(new Predicate[0]));
        };
        return cards.findAll(filter, Sort.by(Sort.Direction.DESC, "id")).stream().map(CardResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public CardDetail detail(Long userId, Long cardId) {
        ReviewCard card = card(userId, cardId);
        List<LogResponse> history = logs.findByCardIdOrderByIdAsc(cardId).stream()
                .map(log -> new LogResponse(log.getReviewedOn(), log.getStage(), log.getResult())).toList();
        return new CardDetail(CardResponse.of(card), history);
    }

    @Transactional
    public CardResponse update(Long userId, Long cardId, UpdateCard request) {
        ReviewCard card = card(userId, cardId);
        card.edit(request.title().strip(), blankToNull(request.category()), blankToNull(request.memo()));
        if (request.status() == CardStatus.PAUSED) card.pause();
        if (request.status() == CardStatus.ACTIVE) card.resume(today(user(userId)));
        return CardResponse.of(card);
    }

    @Transactional
    public void delete(Long userId, Long cardId) {
        ReviewCard card = card(userId, cardId);
        logs.deleteByCardId(cardId);
        cards.delete(card);
    }

    @Transactional
    public int pauseLongOverdue(Long userId) {
        LocalDate today = today(user(userId));
        List<ReviewCard> old = due(userId, today).stream().filter(card -> isLongOverdue(card, today)).toList();
        old.forEach(ReviewCard::pause);
        return old.size();
    }

    // 향후 7일간 복습 예정 문제 조회
    @Transactional(readOnly = true)
    public List<CardResponse> upcoming(Long userId) {

        LocalDate today = today(user(userId));

        LocalDate start = today.plusDays(1);
        LocalDate end = today.plusDays(7);

        return cards
                .findByUserIdAndStatusAndNextReviewOnBetweenOrderByNextReviewOnAscIdAsc(
                        userId, CardStatus.ACTIVE, start, end)
                .stream()
                .map(CardResponse::of)
                .toList();
    }

    private List<ReviewCard> due(Long userId, LocalDate today) {
        return cards.findByUserIdAndStatusAndNextReviewOnLessThanEqualOrderByNextReviewOnAscIdAsc(
                userId, CardStatus.ACTIVE, today);
    }

    private static boolean isLongOverdue(ReviewCard card, LocalDate today) {
        return !card.getNextReviewOn().isAfter(today.minusDays(LONG_OVERDUE_DAYS));
    }

    private ReviewCard card(Long userId, Long cardId) {
        return cards.findByIdAndUserId(cardId, userId)
                .orElseThrow(() -> ApiException.notFound("문제를 찾을 수 없어요."));
    }

    private User user(Long userId) {
        return users.findById(userId).orElseThrow(() -> ApiException.unauthorized("다시 로그인해 주세요."));
    }

    private LocalDate today(User user) {
        return LocalDate.now(clock.withZone(user.zone()));
    }

    private static String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text.strip();
    }
}
