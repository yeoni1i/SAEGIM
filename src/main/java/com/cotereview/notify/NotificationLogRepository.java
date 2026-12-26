package com.cotereview.notify;

import com.cotereview.notify.NotificationLog.*;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {

    boolean existsByUserIdAndSendOnAndSlotAndChannel(Long userId, LocalDate sendOn, Slot slot, Channel channel);

    List<NotificationLog> findTop100ByStatusOrderByIdAsc(Status status);

    @Transactional
    void deleteByUserId(Long userId);
}
