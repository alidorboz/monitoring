package com.designet.monitoring.notifications;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "notification_settings")
@Getter
@Setter
public class NotificationSettings {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "user_id", nullable = false, unique = true)
    private String userId;

    private boolean emailEnabled = true;
    private boolean slackEnabled = false;
    private String slackWebhookUrl;

    private boolean onError = true;
    private boolean onDeploy = true;
    private boolean onPipeline = true;
}
