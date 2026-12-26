package com.cotereview;

import static org.junit.jupiter.api.Assertions.*;

import com.cotereview.notify.PushEndpoints;
import org.junit.jupiter.api.Test;

class PushEndpointsTest {

    @Test
    void 알려진_푸시_서버만_허용한다() {
        assertTrue(PushEndpoints.isAllowed("https://fcm.googleapis.com/fcm/send/abc"));
        assertTrue(PushEndpoints.isAllowed("https://web.push.apple.com/abc"));
        assertFalse(PushEndpoints.isAllowed("http://fcm.googleapis.com/abc"));
        assertFalse(PushEndpoints.isAllowed("https://fcm.googleapis.com.evil.com/abc"));
        assertFalse(PushEndpoints.isAllowed("https://localhost/abc"));
        assertFalse(PushEndpoints.isAllowed("https://fcm.googleapis.com@10.0.0.1/abc"));
        assertFalse(PushEndpoints.isAllowed("not a url"));
    }
}
