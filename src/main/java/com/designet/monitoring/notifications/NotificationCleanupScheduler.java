package com.designet.monitoring.notifications;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
@Slf4j
@RequiredArgsConstructor
public class NotificationCleanupScheduler {

    private final NotificationRepository notificationRepository;

    /**
     * Delete notifications older than 30 days.
     * Runs every day at midnight.
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void cleanupOldNotifications() {
        log.info("Starting notification cleanup...");
        Instant thirtyDaysAgo = Instant.now().minus(30, ChronoUnit.DAYS);
        notificationRepository.deleteOldNotifications(thirtyDaysAgo);
        log.info("Notification cleanup completed.");
    }
}
