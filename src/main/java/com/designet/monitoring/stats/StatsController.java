package com.designet.monitoring.stats;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/stats")
public class StatsController {
    
    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
    @GetMapping("/dashboard")
    public DashboardStatsResponse getDashboardStats() {
        return statsService.getDashboardStats();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
    @GetMapping("/dashboard/daily")
    public Map<String, Long> getDailyStats() {
        return statsService.getDailyStats();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
    @GetMapping("/dashboard/sources")
    public Map<String, Long> getSourceStats() {
        return statsService.getSourceStats();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
    @GetMapping("/dashboard/types")
    public Map<String, Long> getTypeStats() {
        return statsService.getTypeStats();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
    @GetMapping("/dashboard/period")
    public DashboardStatsResponse getStatsForPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate) {
        return statsService.getStatsForPeriod(startDate, endDate);
    }
}
