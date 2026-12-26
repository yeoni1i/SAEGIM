package com.cotereview.user;

import com.cotereview.config.ApiException;
import jakarta.validation.constraints.*;
import java.time.DateTimeException;
import java.time.LocalTime;
import java.time.ZoneId;

public record SettingsRequest(
        @NotNull LocalTime morningTime,
        LocalTime eveningTime,
        @Min(1) @Max(30) int dailyLimit,
        boolean emailEnabled,
        @NotBlank @Size(max = 50) String timezone) {

    @AssertTrue(message = "알림 시간은 30분 단위로 골라 주세요.")
    public boolean isHalfHourly() {
        return halfHourly(morningTime) && halfHourly(eveningTime);
    }

    @AssertTrue(message = "저녁 알림은 아침 알림보다 늦어야 해요.")
    public boolean isEveningLater() {
        return morningTime == null || eveningTime == null || eveningTime.isAfter(morningTime);
    }

    public ZoneId zone() {
        try {
            return ZoneId.of(timezone);
        } catch (DateTimeException e) {
            throw ApiException.badRequest("알 수 없는 시간대예요.");
        }
    }

    private static boolean halfHourly(LocalTime time) {
        return time == null || (time.getMinute() % 30 == 0 && time.getSecond() == 0 && time.getNano() == 0);
    }
}
