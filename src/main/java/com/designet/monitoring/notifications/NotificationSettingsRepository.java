package com.designet.monitoring.notifications;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface NotificationSettingsRepository extends JpaRepository<NotificationSettings, String> {
    Optional<NotificationSettings> findByUserId(String userId);
}
