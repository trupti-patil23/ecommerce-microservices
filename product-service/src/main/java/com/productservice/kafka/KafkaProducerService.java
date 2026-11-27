package com.productservice.kafka;

import com.productservice.event.ProductCreatedEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    private static final Logger logger =
            LoggerFactory.getLogger(KafkaProducerService.class);

    private static final String TOPIC = "product-created";

    private final KafkaTemplate<String, ProductCreatedEvent> kafkaTemplate;

    public KafkaProducerService(
            KafkaTemplate<String, ProductCreatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendProductCreatedEvent(ProductCreatedEvent event) {

        kafkaTemplate.send(TOPIC, event.productId(), event)
                .whenComplete((result, exception) -> {

                    if (exception == null) {
                        logger.info(
                                "Product created event published. Product ID: {}",
                                event.productId());
                    } else {
                        logger.error(
                                "Failed to publish product created event. Product ID: {}",
                                event.productId(), exception);
                    }
                });
    }
}