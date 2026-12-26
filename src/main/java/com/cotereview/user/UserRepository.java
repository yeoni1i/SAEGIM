package com.cotereview.user;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByProviderAndProviderId(String provider, String providerId);

    @Query("select distinct u.timezone from User u")
    List<String> findTimezones();

    List<User> findByTimezoneAndMorningTime(String timezone, LocalTime time);

    List<User> findByTimezoneAndEveningTime(String timezone, LocalTime time);
}
