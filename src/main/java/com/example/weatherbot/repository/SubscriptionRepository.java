package com.example.weatherbot.repository;

import com.example.weatherbot.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findAllByNotificationTime(String notificationTime);
}
