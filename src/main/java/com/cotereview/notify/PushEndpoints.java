package com.cotereview.notify;

import java.net.URI;
import java.util.List;
import java.util.Locale;

/** 푸시 주소는 브라우저가 보내온 값이라, 알려진 푸시 서버일 때만 요청을 보낸다. */
public final class PushEndpoints {

    private static final List<String> HOSTS = List.of("fcm.googleapis.com", "push.services.mozilla.com",
            "push.apple.com", "notify.windows.com");

    private PushEndpoints() {}

    public static boolean isAllowed(String endpoint) {
        try {
            URI uri = URI.create(endpoint);
            if (!"https".equals(uri.getScheme()) || uri.getHost() == null
                    || uri.getUserInfo() != null || uri.getPort() != -1) {
                return false;
            }
            String host = uri.getHost().toLowerCase(Locale.ROOT);
            return HOSTS.stream().anyMatch(allowed -> host.equals(allowed) || host.endsWith("." + allowed));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
