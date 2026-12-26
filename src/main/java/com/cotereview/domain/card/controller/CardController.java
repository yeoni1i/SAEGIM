package com.cotereview.domain.card.controller;

import com.cotereview.domain.card.dto.CardDtos.*;
import com.cotereview.domain.card.service.CardService;
import com.cotereview.domain.CardStatus;
import com.cotereview.domain.ProblemLink.Site;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CardController {

    private final CardService service;

    public CardController(CardService service) {
        this.service = service;
    }

    @PostMapping("/cards")
    @ResponseStatus(HttpStatus.CREATED)
    public CardResponse create(@AuthenticationPrincipal Long userId, @Valid @RequestBody CreateCard request) {
        return service.create(userId, request);
    }

    @GetMapping("/cards")
    public List<CardResponse> search(@AuthenticationPrincipal Long userId,
                                     @RequestParam(required = false) String q,
                                     @RequestParam(required = false) Site site,
                                     @RequestParam(required = false) Integer stage,
                                     @RequestParam(required = false) CardStatus status) {
        return service.search(userId, q, site, stage, status);
    }

    @GetMapping("/cards/{id}")
    public CardDetail detail(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        return service.detail(userId, id);
    }

    @PatchMapping("/cards/{id}")
    public CardResponse update(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                               @Valid @RequestBody UpdateCard request) {
        return service.update(userId, id, request);
    }

    @DeleteMapping("/cards/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        service.delete(userId, id);
    }

    @PostMapping("/cards/{id}/reviews")
    public CardResponse review(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                               @Valid @RequestBody RecordReview request) {
        return service.review(userId, id, request.result());
    }

    @GetMapping("/reviews/today")
    public TodayResponse today(@AuthenticationPrincipal Long userId) {
        return service.today(userId);
    }

    @PostMapping("/reviews/pause-overdue")
    public Map<String, Integer> pauseOverdue(@AuthenticationPrincipal Long userId) {
        return Map.of("paused", service.pauseLongOverdue(userId));
    }

    // 복습 예정 문제 조회
    @GetMapping("/reviews/upcoming")
    public List<CardResponse> upcoming(
            @AuthenticationPrincipal Long userId) {

        return service.upcoming(userId);
    }
}
