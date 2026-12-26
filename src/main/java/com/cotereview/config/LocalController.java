package com.cotereview.config;

import com.cotereview.notify.NotificationService;
import com.cotereview.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.Locale;
import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** 내 컴퓨터에서 개발할 때만 쓰는 기능. local 프로필이 아니면 등록되지 않는다. */
@RestController
@Profile("local")
public class LocalController {

    private final UserService users;
    private final LoginSession loginSession;
    private final NotificationService notifications;

    public LocalController(UserService users, LoginSession loginSession, NotificationService notifications) {
        this.users = users;
        this.loginSession = loginSession;
        this.notifications = notifications;
    }

    public record LocalLoginRequest(@NotBlank @Email(message = "이메일 형식을 확인해 주세요.") String email) {}

    @PostMapping("/api/auth/local-login")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void login(@Valid @RequestBody LocalLoginRequest body, HttpServletRequest request,
                      HttpServletResponse response) {
        String email = body.email().strip().toLowerCase(Locale.ROOT);
        Long userId = users.signIn("local", email, email, email.substring(0, email.indexOf('@')));
        loginSession.start(userId, request, response);
    }

    /** 정해진 시간을 기다리지 않고 알림을 바로 보내 본다. */
    @PostMapping("/api/local/notify-now")
    public Map<String, Integer> notifyNow(@AuthenticationPrincipal Long userId) {
        return Map.of("sent", notifications.sendNow(userId));
    }
}
