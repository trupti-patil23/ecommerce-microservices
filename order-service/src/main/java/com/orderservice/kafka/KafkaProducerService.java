package com.orderservice.kafka;

import com.orderservice.event.OrderCreatedEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    private static final Logger logger =
            LoggerFactory.getLogger(KafkaProducerService.class);

    private static final String TOPIC = "order-created";

    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    public KafkaProducerService(
            KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendOrderCreatedEvent(OrderCreatedEvent event) {

        kafkaTemplate.send(TOPIC, event.orderId(), event)
                .whenComplete((result, exception) -> {

                    if (exception == null) {
                        logger.info(
                                "Order event published successfully. Order ID: {}",
                                event.orderId());
                    } else {
                        logger.error(
                                "Failed to publish order event. Order ID: {}",
                                event.orderId(),
                                exception);
                    }
                });
    }
}