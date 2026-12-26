package com.cotereview.notify;

import jakarta.persistence.*;

/** 기기(브라우저)별 웹 푸시 구독. */
@Entity
@Table(name = "push_subscriptions",
        uniqueConstraints = @UniqueConstraint(name = "uk_push_endpoint", columnNames = "endpoint_hash"),
        indexes = @Index(name = "ix_push_user", columnList = "user_id"))
public class PushSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 1000)
    private String endpoint;

    /** 주소가 길어 유니크 키로 쓸 수 없으므로 해시로 구분한다. */
    @Column(name = "endpoint_hash", nullable = false, length = 64)
    private String endpointHash;

    @Column(nullable = false, length = 100)
    private String p256dh;

    @Column(nullable = false, length = 50)
    private String auth;

    protected PushSubscription() {}

    public PushSubscription(String endpoint, String endpointHash) {
        this.endpoint = endpoint;
        this.endpointHash = endpointHash;
    }

    void assign(Long userId, String p256dh, String auth) {
        this.userId = userId;
        this.p256dh = p256dh;
        this.auth = auth;
    }

    public Long getUserId() { return userId; }
    public String getEndpoint() { return endpoint; }
    public String getP256dh() { return p256dh; }
    public String getAuth() { return auth; }
}
