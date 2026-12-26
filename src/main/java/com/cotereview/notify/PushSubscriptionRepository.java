package com.cotereview.notify;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public interface PushSubscriptionRepository extends JpaRepository<PushSubscription, Long> {

    List<PushSubscription> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    Optional<PushSubscription> findByEndpointHash(String endpointHash);

    @Transactional
    void deleteByUserIdAndEndpointHash(Long userId, String endpointHash);

    @Transactional
    void deleteByUserId(Long userId);
}
