package com.designet.monitoring.webhooks;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface WebhookDeliveryRepository extends JpaRepository<WebhookDelivery, String> {
}
