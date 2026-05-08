package com.designet.monitoring.notifications;

import com.designet.monitoring.projects.ProjectRepository;
import com.designet.monitoring.users.User;
import com.designet.monitoring.users.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationSettingsRepository settingsRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final SlackService slackService;
    private final SimpMessagingTemplate messagingTemplate;
    private final ProjectRepository projectRepository;

    @Transactional
    public void createNotification(NotificationRequest request) {
        log.info("Creating notification for user: {}", request.getUserId());
        
        Notification notification = new Notification();
        notification.setUserId(request.getUserId());
        notification.setProjectId(request.getProjectId());
        notification.setTitle(request.getTitle());
        notification.setMessage(request.getMessage());
        notification.setLink(request.getLink());
        notification.setType(request.getType() != null ? request.getType() : NotificationType.IN_APP);
        notification.setRead(false);

        notificationRepository.save(notification);

        // Deliver real-time via WebSocket
        deliverRealTime(notification);

        // Check user preferences for Email and Slack
        checkAndDeliverExternal(notification);
    }

    private void deliverRealTime(Notification notification) {
        NotificationResponse response = new NotificationResponse(notification);
        populateProjectName(response);
        
        String destination = "/queue/notifications";
        log.debug("Broadcasting WebSocket notification to /user/{}{}", notification.getUserId(), destination);
        messagingTemplate.convertAndSendToUser(notification.getUserId(), destination, response);
    }

    private void checkAndDeliverExternal(Notification notification) {
        NotificationSettings settings = getOrCreateSettings(notification.getUserId());

        Optional<User> userOpt = userRepository.findById(notification.getUserId());
        if (userOpt.isEmpty()) return;
        
        User user = userOpt.get();

        // Email delivery
        if (settings.isEmailEnabled() && user.getEmail() != null) {
            String subject = notification.getTitle() != null ? notification.getTitle() : "Monitoring Alert";
            emailService.sendEmail(user.getEmail(), subject, notification.getMessage());
        }

        // Slack delivery
        if (settings.isSlackEnabled() && settings.getSlackWebhookUrl() != null) {
            slackService.sendSlackNotification(settings.getSlackWebhookUrl(), notification.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotifications(String userId, String projectId, Pageable pageable) {
        Page<Notification> page;
        if (projectId != null && !projectId.isBlank()) {
            page = notificationRepository.findByUserIdAndProjectId(userId, projectId, pageable);
        } else {
            page = notificationRepository.findByUserId(userId, pageable);
        }

        return page.map(n -> {
            NotificationResponse res = new NotificationResponse(n);
            populateProjectName(res);
            return res;
        });
    }

    @Transactional
    public void markAsRead(String notificationId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }

    @Transactional
    public void markAllAsRead(String userId) {
        List<Notification> unread = notificationRepository.findByUserIdAndReadFalse(userId);
        if (!unread.isEmpty()) {
            unread.forEach(n -> n.setRead(true));
            notificationRepository.saveAll(unread);
        }
    }

    @Transactional
    public void deleteNotification(String notificationId) {
        notificationRepository.deleteById(notificationId);
    }

    public long countUnread(String userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    private NotificationSettings getOrCreateSettings(String userId) {
        return settingsRepository.findByUserId(userId)
                .orElseGet(() -> {
                    NotificationSettings defaultSettings = new NotificationSettings();
                    defaultSettings.setUserId(userId);
                    defaultSettings.setEmailEnabled(true);
                    defaultSettings.setSlackEnabled(false);
                    defaultSettings.setOnError(true);
                    defaultSettings.setOnDeploy(true);
                    defaultSettings.setOnPipeline(true);
                    return settingsRepository.save(defaultSettings);
                });
    }

    private void populateProjectName(NotificationResponse response) {
        if (response.getProjectId() != null) {
            try {
                projectRepository.findById(response.getProjectId())
                        .ifPresent(p -> response.setProjectName(p.getName()));
            } catch (Exception e) {
                log.warn("Could not fetch project name for ID: {}. Error: {}", response.getProjectId(), e.getMessage());
            }
        }
    }
}
