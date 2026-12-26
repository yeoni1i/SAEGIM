package com.cotereview.domain;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 문제 링크에서 사이트와 문제 번호를 알아옴 */
public record ProblemLink(Site site, String externalId, String url) {

    public enum Site { PROGRAMMERS, BOJ, LEETCODE, SWEA, SOFTEER, CODEFORCES, OTHER }

    private static final int MAX_LENGTH = 1000;
    private static final Pattern PROGRAMMERS = Pattern.compile("/lessons/(\\d+)");
    private static final Pattern BOJ = Pattern.compile("^/problem/(\\d+)");
    private static final Pattern LEETCODE = Pattern.compile("^/problems/([\\w-]+)");
    private static final Pattern SWEA = Pattern.compile("(?:^|&)contestProbId=([\\w-]+)");
    private static final Pattern SOFTEER = Pattern.compile("^/practice/(\\d+)");
    private static final Pattern CODEFORCES =
            Pattern.compile("^/(?:contest/(\\d+)/problem|problemset/problem/(\\d+))/(\\w+)");

    public static ProblemLink parse(String raw) {
        URI uri = toUri(raw);
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        String path = uri.getRawPath() == null ? "" : uri.getRawPath();
        String query = uri.getRawQuery() == null ? "" : uri.getRawQuery();
        String url = uri.toString();

        if (on(host, "programmers.co.kr")) {
            Matcher m = PROGRAMMERS.matcher(path);
            if (m.find()) return new ProblemLink(Site.PROGRAMMERS, m.group(1), url);
        } else if (on(host, "acmicpc.net")) {
            Matcher m = BOJ.matcher(path);
            if (m.find()) return new ProblemLink(Site.BOJ, m.group(1), url);
        } else if (on(host, "leetcode.com")) {
            Matcher m = LEETCODE.matcher(path);
            if (m.find()) return new ProblemLink(Site.LEETCODE, m.group(1), url);
        } else if (on(host, "swexpertacademy.com")) {
            Matcher m = SWEA.matcher(query);
            if (m.find()) return new ProblemLink(Site.SWEA, m.group(1), url);
        } else if (on(host, "softeer.ai")) {
            Matcher m = SOFTEER.matcher(path);
            if (m.find()) return new ProblemLink(Site.SOFTEER, m.group(1), url);
        } else if (on(host, "codeforces.com")) {
            Matcher m = CODEFORCES.matcher(path);
            if (m.find()) {
                String contest = m.group(1) != null ? m.group(1) : m.group(2);
                return new ProblemLink(Site.CODEFORCES, contest + m.group(3).toUpperCase(Locale.ROOT), url);
            }
        }
        return new ProblemLink(Site.OTHER, sha256(host + path + "?" + query), url);
    }

    private static URI toUri(String raw) {
        String text = raw == null ? "" : raw.strip();
        if (text.isEmpty() || text.length() > MAX_LENGTH) throw invalid();
        if (!text.contains("://")) text = "https://" + text;
        try {
            URI uri = new URI(text);
            String scheme = uri.getScheme().toLowerCase(Locale.ROOT);
            boolean web = scheme.equals("http") || scheme.equals("https");
            if (!web || uri.getHost() == null || !uri.getHost().contains(".") || uri.getUserInfo() != null) {
                throw invalid();
            }
            return uri;
        } catch (URISyntaxException e) {
            throw invalid();
        }
    }

    private static boolean on(String host, String domain) {
        return host.equals(domain) || host.endsWith("." + domain);
    }

    private static IllegalArgumentException invalid() {
        return new IllegalArgumentException("올바른 문제 링크를 넣어 주세요.");
    }

    private static String sha256(String text) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
