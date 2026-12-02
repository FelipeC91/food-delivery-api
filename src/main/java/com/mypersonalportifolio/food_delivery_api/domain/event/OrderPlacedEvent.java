package com.mypersonalportifolio.food_delivery_api.domain.event;

import com.mypersonalportifolio.food_delivery_api.domain.model.Order;
import com.mypersonalportifolio.food_delivery_api.domain.model.PaymentMethod;

import java.time.OffsetDateTime;
import java.util.UUID;


public record OrderPlacedEvent(UUID orderId, OffsetDateTime timestamp, PaymentMethod paymentMethod) {

    public OrderPlacedEvent(Order order) {
        this(order.getId(), order.getCreatedAt(), order.getPaymentMethod());
    }

}
