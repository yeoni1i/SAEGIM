package com.cotereview.notify;

import com.cotereview.config.AppProperties;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.util.Properties;
import org.springframework.stereotype.Component;

/** 웹 푸시 서버 키. 키가 바뀌면 기존 구독이 모두 끊기므로 파일이나 환경 변수로 유지한다. */
@Component
public class VapidKeys {

    private final String publicKey;
    private final PrivateKey privateKey;

    public VapidKeys(AppProperties properties) throws IOException, GeneralSecurityException {
        AppProperties.Vapid vapid = properties.vapid();
        String publicText = vapid.publicKey();
        String privateText = vapid.privateKey();
        if (publicText == null || publicText.isBlank() || privateText == null || privateText.isBlank()) {
            Properties saved = loadOrCreate(Path.of(vapid.keyFile()));
            publicText = saved.getProperty("public");
            privateText = saved.getProperty("private");
        }
        this.publicKey = publicText;
        this.privateKey = WebPushCrypto.decodePrivate(privateText);
    }

    private static Properties loadOrCreate(Path file) throws IOException, GeneralSecurityException {
        Properties keys = new Properties();
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                keys.load(reader);
            }
            return keys;
        }
        KeyPair pair = WebPushCrypto.generateKeyPair();
        keys.setProperty("public", WebPushCrypto.encodePublic(pair.getPublic()));
        keys.setProperty("private", WebPushCrypto.encodePrivate(pair.getPrivate()));
        if (file.getParent() != null) Files.createDirectories(file.getParent());
        try (Writer writer = Files.newBufferedWriter(file)) {
            keys.store(writer, "web push keys - keep this file");
        }
        return keys;
    }

    public String publicKey() { return publicKey; }
    PrivateKey privateKey() { return privateKey; }
}
