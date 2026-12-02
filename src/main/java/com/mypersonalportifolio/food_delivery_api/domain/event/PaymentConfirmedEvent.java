package com.mypersonalportifolio.food_delivery_api.domain.event;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentConfirmedEvent(UUID orderId, OffsetDateTime timestamp) {

}
