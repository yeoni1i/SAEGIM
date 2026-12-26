package com.cotereview.notify;

import com.cotereview.config.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/push-subscriptions")
public class PushController {

    private final PushSubscriptionRepository subscriptions;

    public PushController(PushSubscriptionRepository subscriptions) {
        this.subscriptions = subscriptions;
    }

    public record Keys(@NotBlank @Size(max = 100) String p256dh, @NotBlank @Size(max = 50) String auth) {}
    public record Subscribe(@NotBlank @Size(max = 1000) String endpoint, @NotNull @Valid Keys keys) {}
    public record Unsubscribe(@NotBlank @Size(max = 1000) String endpoint) {}

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void subscribe(@AuthenticationPrincipal Long userId, @Valid @RequestBody Subscribe request) {
        if (!PushEndpoints.isAllowed(request.endpoint())) {
            throw ApiException.badRequest("지원하지 않는 브라우저예요.");
        }
        String hash = hash(request.endpoint());
        PushSubscription subscription = subscriptions.findByEndpointHash(hash)
                .orElseGet(() -> new PushSubscription(request.endpoint(), hash));
        subscription.assign(userId, request.keys().p256dh(), request.keys().auth());
        subscriptions.save(subscription);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unsubscribe(@AuthenticationPrincipal Long userId, @Valid @RequestBody Unsubscribe request) {
        subscriptions.deleteByUserIdAndEndpointHash(userId, hash(request.endpoint()));
    }

    private static String hash(String text) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
