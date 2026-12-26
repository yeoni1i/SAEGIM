package com.cotereview.user;

import com.cotereview.domain.card.repository.ReviewCardRepository;
import com.cotereview.domain.card.repository.ReviewLogRepository;
import com.cotereview.config.ApiException;
import com.cotereview.notify.NotificationLogRepository;
import com.cotereview.notify.PushSubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository users;
    private final ReviewCardRepository cards;
    private final ReviewLogRepository reviewLogs;
    private final PushSubscriptionRepository subscriptions;
    private final NotificationLogRepository notificationLogs;

    public UserService(UserRepository users, ReviewCardRepository cards, ReviewLogRepository reviewLogs,
                       PushSubscriptionRepository subscriptions, NotificationLogRepository notificationLogs) {
        this.users = users;
        this.cards = cards;
        this.reviewLogs = reviewLogs;
        this.subscriptions = subscriptions;
        this.notificationLogs = notificationLogs;
    }

    @Transactional
    public Long signIn(String provider, String providerId, String email, String name) {
        User user = users.findByProviderAndProviderId(provider, providerId)
                .orElseGet(() -> users.save(new User(provider, providerId, email, name)));
        if (email != null) user.updateEmail(email);
        return user.getId();
    }

    @Transactional(readOnly = true)
    public User get(Long id) {
        return users.findById(id).orElseThrow(() -> ApiException.unauthorized("다시 로그인해 주세요."));
    }

    @Transactional
    public User updateSettings(Long id, SettingsRequest request) {
        User user = get(id);
        user.updateSettings(request.morningTime(), request.eveningTime(), request.dailyLimit(),
                request.emailEnabled(), request.zone());
        return user;
    }

    /** 탈퇴하면 이 사용자의 기록을 모두 지운다. 공용 문제 링크(problems)는 개인정보가 아니라서 남긴다. */
    @Transactional
    public void delete(Long id) {
        reviewLogs.deleteByUserId(id);
        cards.deleteByUserId(id);
        subscriptions.deleteByUserId(id);
        notificationLogs.deleteByUserId(id);
        users.deleteById(id);
    }
}
