package com.cotereview.notify;

import jakarta.persistence.*;
import java.time.LocalDate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** 보낼 알림이자 발송 이력. 유니크 키가 같은 알림의 중복 발송을 막는다. */
@Entity
@Table(name = "notification_logs",
        uniqueConstraints = @UniqueConstraint(name = "uk_notification_once",
                columnNames = {"user_id", "send_on", "slot", "channel"}),
        indexes = @Index(name = "ix_notification_status", columnList = "status"))
public class NotificationLog {

    public enum Slot { MORNING, EVENING }
    public enum Channel { EMAIL, PUSH }
    public enum Status { PENDING, SENT, SKIPPED, FAILED }

    static final int MAX_ATTEMPTS = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "send_on", nullable = false)
    private LocalDate sendOn;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Slot slot;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Channel channel;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Status status = Status.PENDING;

    @Column(nullable = false)
    private int attempts;

    protected NotificationLog() {}

    public NotificationLog(Long userId, LocalDate sendOn, Slot slot, Channel channel) {
        this.userId = userId;
        this.sendOn = sendOn;
        this.slot = slot;
        this.channel = channel;
    }

    void finish(Status status) { this.status = status; }

    void failOnce() {
        attempts++;
        if (attempts >= MAX_ATTEMPTS) status = Status.FAILED;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Channel getChannel() { return channel; }
    public Status getStatus() { return status; }
}
