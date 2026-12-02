package com.mypersonalportifolio.food_delivery_api.infrastructure.kafka_worker;

import com.mypersonalportifolio.food_delivery_api.application.use_case.UpdateOrderStatusUseCase;
import com.mypersonalportifolio.food_delivery_api.application.use_case.dto.OrderStatusInputDTO;
import com.mypersonalportifolio.food_delivery_api.domain.event.PaymentConfirmedEvent;
import com.mypersonalportifolio.food_delivery_api.domain.model.OrderStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {

    private final UpdateOrderStatusUseCase updateOrderStatusUseCase;

    public PaymentEventConsumer(UpdateOrderStatusUseCase updateOrderStatusUseCase) {
        this.updateOrderStatusUseCase = updateOrderStatusUseCase;
    }

    @KafkaListener(topics = "payment-processed")
    public void handlePaymentEvent(PaymentConfirmedEvent event) {

        var newOrderStatusInput = new OrderStatusInputDTO(OrderStatus.PAID);
        newOrderStatusInput.setOrderId(event.orderId());

        updateOrderStatusUseCase.execute(newOrderStatusInput);


        //TODO: notificar app restaurante
    }
}
