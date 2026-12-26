package com.cotereview.user;

import com.cotereview.notify.VapidKeys;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.format.DateTimeFormatter;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class UserController {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private final UserService users;
    private final VapidKeys vapid;

    public UserController(UserService users, VapidKeys vapid) {
        this.users = users;
        this.vapid = vapid;
    }

    public record MeResponse(String name, String email, String timezone, String morningTime, String eveningTime,
                             int dailyLimit, boolean emailEnabled, String vapidPublicKey) {}

    @GetMapping("/me")
    public MeResponse me(@AuthenticationPrincipal Long userId) {
        return toResponse(users.get(userId));
    }

    @PatchMapping("/settings")
    public MeResponse updateSettings(@AuthenticationPrincipal Long userId,
                                     @Valid @RequestBody SettingsRequest request) {
        return toResponse(users.updateSettings(userId, request));
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Long userId, HttpServletRequest request) {
        users.delete(userId);
        request.getSession().invalidate();
    }

    private MeResponse toResponse(User user) {
        return new MeResponse(user.getName(), user.getEmail(), user.getTimezone(),
                HH_MM.format(user.getMorningTime()),
                user.getEveningTime() == null ? null : HH_MM.format(user.getEveningTime()),
                user.getDailyLimit(), user.isEmailEnabled(), vapid.publicKey());
    }
}
