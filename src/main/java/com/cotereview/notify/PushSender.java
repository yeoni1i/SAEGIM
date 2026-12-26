package com.cotereview.notify;

import com.cotereview.config.AppProperties;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PushSender {

    private static final Logger log = LoggerFactory.getLogger(PushSender.class);

    private final PushSubscriptionRepository subscriptions;
    private final VapidKeys keys;
    private final AppProperties properties;
    private final Clock clock;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    public PushSender(PushSubscriptionRepository subscriptions, VapidKeys keys, AppProperties properties, Clock clock) {
        this.subscriptions = subscriptions;
        this.keys = keys;
        this.properties = properties;
        this.clock = clock;
    }

    /** 등록된 기기 중 하나라도 받으면 성공으로 본다. 재시도할 때 이미 받은 기기에 또 보내지 않기 위해서다. */
    public boolean send(Long userId, String text) {
        List<PushSubscription> devices = subscriptions.findByUserId(userId);
        boolean delivered = false;
        for (PushSubscription device : devices) {
            try {
                delivered |= sendTo(device, text);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return delivered;
            } catch (IOException | GeneralSecurityException | IllegalArgumentException e) {
                log.warn("웹 푸시 발송 실패: userId={}, {}", userId, e.toString());
            }
        }
        return delivered;
    }

    private boolean sendTo(PushSubscription device, String text)
            throws IOException, InterruptedException, GeneralSecurityException {
        byte[] body = WebPushCrypto.encrypt(text.getBytes(StandardCharsets.UTF_8), device.getP256dh(), device.getAuth());
        String authorization = WebPushCrypto.authorization(device.getEndpoint(), properties.vapid().subject(),
                keys.publicKey(), keys.privateKey(), clock.instant());
        HttpRequest request = HttpRequest.newBuilder(URI.create(device.getEndpoint()))
                .timeout(Duration.ofSeconds(10))
                .header("Authorization", authorization)
                .header("Content-Encoding", "aes128gcm")
                .header("Content-Type", "application/octet-stream")
                .header("TTL", "14400")
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();
        int status = http.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
        if (status == 404 || status == 410) {
            subscriptions.delete(device); // 사용자가 알림을 끈 기기
            return false;
        }
        if (status >= 300) log.warn("푸시 서버 응답 {}: userId={}", status, device.getUserId());
        return status < 300;
    }
}
