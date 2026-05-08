package com.designet.monitoring.notifications;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
public class NotificationResponse {
    private String id;
    private String title;
    private String message;
    private String link;
    private NotificationType type;
    private boolean read;
    private Instant createdAt;
    private String projectId;
    private String projectName;

    public NotificationResponse(Notification n) {
        this.id = n.getId();
        this.title = n.getTitle();
        this.message = n.getMessage();
        this.link = n.getLink();
        this.type = n.getType();
        this.read = n.isRead();
        this.createdAt = n.getCreatedAt();
        this.projectId = n.getProjectId();
        // ProjectName will be filled by the service if needed
    }
}
