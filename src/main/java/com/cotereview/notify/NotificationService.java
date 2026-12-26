package com.cotereview.notify;

import com.cotereview.domain.card.dto.CardDtos.CardResponse;
import com.cotereview.domain.card.dto.CardDtos.TodayResponse;
import com.cotereview.domain.card.service.CardService;
import com.cotereview.config.AppProperties;
import com.cotereview.notify.NotificationLog.*;
import com.cotereview.user.User;
import com.cotereview.user.UserRepository;
import java.time.Clock;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final UserRepository users;
    private final CardService cards;
    private final NotificationLogRepository logs;
    private final PushSubscriptionRepository subscriptions;
    private final EmailSender email;
    private final PushSender push;
    private final AppProperties properties;
    private final Clock clock;

    public NotificationService(UserRepository users, CardService cards, NotificationLogRepository logs,
                               PushSubscriptionRepository subscriptions, EmailSender email, PushSender push,
                               AppProperties properties, Clock clock) {
        this.users = users;
        this.cards = cards;
        this.logs = logs;
        this.subscriptions = subscriptions;
        this.email = email;
        this.push = push;
        this.properties = properties;
        this.clock = clock;
    }

    /** 30분마다 지금이 알림 시간인 사용자를 찾아 보낼 알림을 기록한다. */
    @Scheduled(cron = "0 0/30 * * * *")
    public void enqueue() {
        for (String timezone : users.findTimezones()) {
            ZonedDateTime now = clock.instant().atZone(ZoneId.of(timezone));
            LocalTime slotTime = LocalTime.of(now.getHour(), now.getMinute() < 30 ? 0 : 30);
            users.findByTimezoneAndMorningTime(timezone, slotTime).forEach(user -> enqueue(user, now, Slot.MORNING));
            users.findByTimezoneAndEveningTime(timezone, slotTime).forEach(user -> enqueue(user, now, Slot.EVENING));
        }
    }

    private void enqueue(User user, ZonedDateTime now, Slot slot) {
        if (cards.today(user.getId()).cards().isEmpty()) return;
        for (Channel channel : channels(user)) {
            if (logs.existsByUserIdAndSendOnAndSlotAndChannel(user.getId(), now.toLocalDate(), slot, channel)) continue;
            try {
                logs.save(new NotificationLog(user.getId(), now.toLocalDate(), slot, channel));
            } catch (DataIntegrityViolationException alreadyQueued) {
                // 다른 서버가 먼저 기록했다. 유니크 키 덕분에 한 번만 나간다.
            }
        }
    }

    /** 기록해 둔 알림을 보낸다. 실패하면 다음 차례에 다시 시도하고 3번 실패하면 멈춘다. */
    @Scheduled(fixedDelay = 30_000)
    public void dispatch() {
        for (NotificationLog entry : logs.findTop100ByStatusOrderByIdAsc(Status.PENDING)) {
            User user = users.findById(entry.getUserId()).orElse(null);
            TodayResponse today = user == null ? null : cards.today(user.getId());
            if (today == null || today.cards().isEmpty()) {
                entry.finish(Status.SKIPPED); // 그사이 복습을 마쳤다.
            } else if (send(user, entry.getChannel(), today)) {
                entry.finish(Status.SENT);
            } else {
                entry.failOnce();
            }
            logs.save(entry);
        }
    }

    public int sendNow(Long userId) {
        User user = users.findById(userId).orElseThrow();
        TodayResponse today = cards.today(userId);
        if (today.cards().isEmpty()) return 0;
        return (int) channels(user).stream().filter(channel -> send(user, channel, today)).count();
    }

    private List<Channel> channels(User user) {
        List<Channel> channels = new ArrayList<>();
        if (user.isEmailEnabled() && user.getEmail() != null) channels.add(Channel.EMAIL);
        if (subscriptions.existsByUserId(user.getId())) channels.add(Channel.PUSH);
        return channels;
    }

    private boolean send(User user, Channel channel, TodayResponse today) {
        String title = "오늘 복습할 문제 " + today.cards().size() + "개";
        return switch (channel) {
            case PUSH -> push.send(user.getId(), title);
            case EMAIL -> email.send(user.getEmail(), title, today.cards().stream()
                    .map(CardResponse::title).map(name -> "- " + name)
                    .collect(Collectors.joining("\n", "", "\n\n복습하러 가기: " + properties.baseUrl()
                            + "\n알림 시간과 수신 여부는 설정에서 바꿀 수 있어요.")));
        };
    }
}
