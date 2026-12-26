package com.cotereview;

import static org.junit.jupiter.api.Assertions.*;

import com.cotereview.domain.ProblemLink;
import com.cotereview.domain.ProblemLink.Site;
import org.junit.jupiter.api.Test;

class ProblemLinkTest {

    @Test
    void 사이트와_문제_번호를_알아낸다() {
        check("https://school.programmers.co.kr/learn/courses/30/lessons/42586?language=java", Site.PROGRAMMERS, "42586");
        check("https://www.acmicpc.net/problem/1753", Site.BOJ, "1753");
        check("acmicpc.net/problem/1753", Site.BOJ, "1753");
        check("https://leetcode.com/problems/two-sum/description/", Site.LEETCODE, "two-sum");
        check("https://swexpertacademy.com/main/code/problem/problemDetail.do?contestProbId=AV5PzOCKAigDFAUq", Site.SWEA, "AV5PzOCKAigDFAUq");
        check("https://softeer.ai/practice/6250", Site.SOFTEER, "6250");
        check("https://codeforces.com/contest/1/problem/A", Site.CODEFORCES, "1A");
        check("https://codeforces.com/problemset/problem/1/a", Site.CODEFORCES, "1A");
    }

    @Test
    void 모르는_사이트도_링크로_구분해_등록한다() {
        ProblemLink a = ProblemLink.parse("https://example.com/quiz?id=1");
        ProblemLink b = ProblemLink.parse("https://example.com/quiz?id=2");
        assertEquals(Site.OTHER, a.site());
        assertNotEquals(a.externalId(), b.externalId());
        assertEquals(Site.OTHER, ProblemLink.parse("https://notacmicpc.net/problem/1753").site());
    }

    @Test
    void 웹_주소가_아니면_거절한다() {
        for (String bad : new String[] {"", "  ", "javascript:alert(1)", "javascript://a.com/%0aalert(1)",
                "ftp://a.com/1", "문제 링크", "https://user@a.com/1"}) {
            assertThrows(IllegalArgumentException.class, () -> ProblemLink.parse(bad), bad);
        }
    }

    private static void check(String url, Site site, String id) {
        ProblemLink link = ProblemLink.parse(url);
        assertEquals(site, link.site());
        assertEquals(id, link.externalId());
    }
}
