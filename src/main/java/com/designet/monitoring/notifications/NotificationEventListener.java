package com.designet.monitoring.notifications;

import com.designet.monitoring.logs.Log;
import com.designet.monitoring.logs.LogType;
import com.designet.monitoring.users.Role;
import com.designet.monitoring.users.User;
import com.designet.monitoring.users.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    @Async
    @EventListener
    public void handleLogEvent(Log logEvent) {
        log.debug("Received log event for notification: {}", logEvent.getId());
        
        boolean isError = logEvent.getType() == LogType.ERROR;
        boolean isDeploy = logEvent.getType() == LogType.DEPLOY;

        if (!isError && !isDeploy) return;

        String title = isError ? "Error Alert" : "Deployment Successful";
        String message = logEvent.getMessage();
        String projectId = logEvent.getProject() != null ? logEvent.getProject().getId() : null;

        List<User> users;
        if (projectId != null) {
            users = userRepository.findUsersByProjectId(projectId);
        } else {
            users = userRepository.findByRole(Role.ADMIN);
        }

        if (users == null || users.isEmpty()) {
            log.warn("No users found for notification delivery");
            return;
        }

        for (User user : users) {
            NotificationRequest request = NotificationRequest.builder()
                    .userId(user.getId())
                    .projectId(projectId)
                    .title(title)
                    .message(message)
                    .link(projectId != null ? "/projects/" + projectId : null)
                    .type(NotificationType.IN_APP)
                    .build();
            
            notificationService.createNotification(request);
        }
    }
}
