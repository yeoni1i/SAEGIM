package com.cotereview.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app")
public record AppProperties(String baseUrl, String mailFrom, Vapid vapid) {

    public record Vapid(String publicKey, String privateKey, String subject, String keyFile) {}
}
