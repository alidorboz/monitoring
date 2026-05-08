package com.designet.monitoring.stats;

import com.designet.monitoring.logs.LogRepository;
import com.designet.monitoring.logs.LogStatus;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsService {
    private final LogRepository logRepository;

    public StatsService(LogRepository logRepository) {
        this.logRepository = logRepository;
    }

    @Cacheable(value = "stats", key = "'dashboard'")
    @Transactional(readOnly = true)
    public DashboardStatsResponse getDashboardStats() {
        long totalLogs = logRepository.count();
        long successLogs = logRepository.countByStatus(LogStatus.SUCCESS);
        long failureLogs = logRepository.countByStatus(LogStatus.FAILED);

        double successRate = totalLogs == 0 ? 0 : ((double) successLogs / totalLogs) * 100;
        double failureRate = totalLogs == 0 ? 0 : ((double) failureLogs / totalLogs) * 100;

        DashboardStatsResponse response = new DashboardStatsResponse();
        response.setTotalLogs(totalLogs);
        response.setSuccessRate(Math.round(successRate * 100.0) / 100.0);
        response.setFailureRate(Math.round(failureRate * 100.0) / 100.0);
        response.setLogsPerProject(convertToMap(logRepository.countLogsPerProject()));
        response.setLogsPerDay(convertToMap(logRepository.countLogsPerDay()));
        response.setLogsPerSource(convertToMap(logRepository.countLogsPerSource()));
        response.setLogsPerType(convertToMap(logRepository.countLogsPerType()));

        return response;
    }

    @Cacheable(value = "stats", key = "'daily'")
    @Transactional(readOnly = true)
    public Map<String, Long> getDailyStats() {
        return convertToMap(logRepository.countLogsPerDay());
    }

    @Cacheable(value = "stats", key = "'sources'")
    @Transactional(readOnly = true)
    public Map<String, Long> getSourceStats() {
        return convertToMap(logRepository.countLogsPerSource());
    }

    @Cacheable(value = "stats", key = "'types'")
    @Transactional(readOnly = true)
    public Map<String, Long> getTypeStats() {
        return convertToMap(logRepository.countLogsPerType());
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse getStatsForPeriod(Instant start, Instant end) {
        long total = logRepository.countByCreatedAtBetween(start, end);
        long success = logRepository.countByStatusAndCreatedAtBetween(LogStatus.SUCCESS, start, end);
        long failure = logRepository.countByStatusAndCreatedAtBetween(LogStatus.FAILED, start, end);

        DashboardStatsResponse response = new DashboardStatsResponse();
        response.setTotalLogs(total);
        response.setSuccessRate(total == 0 ? 0 : Math.round(((double) success / total * 100) * 100.0) / 100.0);
        response.setFailureRate(total == 0 ? 0 : Math.round(((double) failure / total * 100) * 100.0) / 100.0);
        
        return response;
    }

    private Map<String, Long> convertToMap(List<Object[]> results) {
        Map<String, Long> map = new HashMap<>();
        for (Object[] result : results) {
            if (result[0] != null) {
                map.put(result[0].toString(), (Long) result[1]);
            }
        }
        return map;
    }
}
