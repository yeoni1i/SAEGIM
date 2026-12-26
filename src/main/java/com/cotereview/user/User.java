package com.cotereview.user;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.time.ZoneId;

@Entity
@Table(name = "users",
        uniqueConstraints = @UniqueConstraint(name = "uk_users_provider", columnNames = {"provider", "provider_id"}),
        indexes = @Index(name = "ix_users_timezone", columnList = "timezone"))
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String provider;

    @Column(name = "provider_id", nullable = false, length = 191)
    private String providerId;

    /** 깃허브에서 이메일을 비공개로 두면 비어 있을 수 있다. */
    @Column(length = 254)
    private String email;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String timezone = "Asia/Seoul";

    @Column(name = "morning_time", nullable = false)
    private LocalTime morningTime = LocalTime.of(8, 0);

    /** null이면 저녁 알림을 보내지 않는다. */
    @Column(name = "evening_time")
    private LocalTime eveningTime = LocalTime.of(20, 0);

    @Column(name = "daily_limit", nullable = false)
    private int dailyLimit = 5;

    @Column(name = "email_enabled", nullable = false)
    private boolean emailEnabled = true;

    protected User() {}

    public User(String provider, String providerId, String email, String name) {
        this.provider = provider;
        this.providerId = providerId;
        this.email = email;
        this.name = name;
    }

    public void updateSettings(LocalTime morningTime, LocalTime eveningTime, int dailyLimit,
                               boolean emailEnabled, ZoneId zone) {
        this.morningTime = morningTime;
        this.eveningTime = eveningTime;
        this.dailyLimit = dailyLimit;
        this.emailEnabled = emailEnabled;
        this.timezone = zone.getId();
    }

    public void updateEmail(String email) { this.email = email; }

    public ZoneId zone() { return ZoneId.of(timezone); }
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getName() { return name; }
    public String getTimezone() { return timezone; }
    public LocalTime getMorningTime() { return morningTime; }
    public LocalTime getEveningTime() { return eveningTime; }
    public int getDailyLimit() { return dailyLimit; }
    public boolean isEmailEnabled() { return emailEnabled; }
}
