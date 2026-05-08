package com.designet.monitoring.logs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LogCleanupScheduler {
    private static final Logger logger = LoggerFactory.getLogger(LogCleanupScheduler.class);
    private final LogService logService;

    public LogCleanupScheduler(LogService logService) {
        this.logService = logService;
    }

    
    @Scheduled(cron = "0 0 0 * * *")
    public void runCleanup() {
        logger.info("Starting automatic logs cleanup (older than 90 days)...");
        try {
            logService.cleanupOldLogs();
            logger.info("Automatic logs cleanup completed successfully.");
        } catch (Exception e) {
            logger.error("Error during automatic logs cleanup", e);
        }
    }
}
