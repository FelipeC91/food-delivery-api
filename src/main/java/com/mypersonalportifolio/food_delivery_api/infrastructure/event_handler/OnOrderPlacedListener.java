package com.mypersonalportifolio.food_delivery_api.infrastructure.event_handler;

import com.mypersonalportifolio.food_delivery_api.domain.event.OrderPlacedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
public class OnOrderPlacedListener {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String ORDER_TOPIC;

    public OnOrderPlacedListener(KafkaTemplate<String, Object> kafkaTemplate,
                                 @Value("${kafka.topic.on-order-placed.name}") String orderTopic) {
        this.kafkaTemplate = kafkaTemplate;
        ORDER_TOPIC = orderTopic;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void dispatchToPaymentProcessor(OrderPlacedEvent event) {

        log.info("event dispatched to kafka: " + event.toString());

        kafkaTemplate.send(ORDER_TOPIC, event.orderId().toString(),event);
    }
}
