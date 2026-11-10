package com.portfolio.shopsphere.order.outbox;

import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.shopsphere.contracts.OrderCreatedEvent;

@Component
public class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxRepository outbox;
    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;

    public OutboxPublisher(OutboxRepository outbox,
                           KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate,
                           ObjectMapper objectMapper,
                           @Value("${app.kafka.topics.order-created}") String topic) {
        this.outbox = outbox;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    @Scheduled(fixedDelayString = "${app.outbox.fixed-delay-ms:1000}")
    public void publishPendingEvents() {
        for (OutboxEvent record : outbox.findTop50ByPublishedAtIsNullOrderByCreatedAtAsc()) {
            try {
                OrderCreatedEvent event = objectMapper.readValue(record.getPayload(), OrderCreatedEvent.class);
                kafkaTemplate.send(topic, record.getAggregateId().toString(), event).get(10, TimeUnit.SECONDS);
                record.markPublished();
                outbox.save(record);
                log.info("Published {} event {} for aggregate {}", record.getEventType(), record.getId(),
                        record.getAggregateId());
            } catch (Exception exception) {
                record.markFailed(exception);
                outbox.save(record);
                log.warn("Could not publish outbox event {}. It will be retried. Attempt {}. Reason: {}",
                        record.getId(), record.getAttempts(), exception.getMessage());
            }
        }
    }
}
