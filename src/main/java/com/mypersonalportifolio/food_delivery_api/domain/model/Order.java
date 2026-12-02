package com.mypersonalportifolio.food_delivery_api.domain.model;

import com.mypersonalportifolio.food_delivery_api.domain.concept.AggregateRootUUID;
import com.mypersonalportifolio.food_delivery_api.domain.event.OrderCancelledEvent;
import com.mypersonalportifolio.food_delivery_api.domain.event.OrderConfirmedEvent;
import com.mypersonalportifolio.food_delivery_api.domain.event.OrderPlacedEvent;
import com.mypersonalportifolio.food_delivery_api.domain.exception.BusinessConstraintsViolationException;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

@Entity(name = "order_model")
@Getter
@ToString
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor
public class Order extends AggregateRootUUID {

    @ManyToOne
    private Restaurant restaurant;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_method_id")
    @Setter
    @ToString.Exclude
    private PaymentMethod paymentMethod;

    @ManyToOne
    @Setter
    private User customer;


    @AttributeOverrides({
            @AttributeOverride(name = "neighborhood", column = @Column(name = "customer_address_neighborhood")),
            @AttributeOverride(name = "zipCode", column = @Column(name = "customer_address_zip_code")),
            @AttributeOverride(name = "streetName", column = @Column(name = "customer_address_street_name")),
            @AttributeOverride(name = "streetNumber", column = @Column(name = "customer_address_street_number"))
    })
    @AssociationOverride(name = "city", joinColumns = @JoinColumn(name = "customer_address_city_id"))
    @Embedded
    private Address shippingAddress;

    @Column(name = "shipping_cost")
    private BigDecimal shippingCost;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status")
    private OrderStatus status;

    @ElementCollection
    @CollectionTable(name = "order_item",
                    joinColumns = @JoinColumn(name = "order_id")
    )
    private Set<OrderItem> items = new HashSet<>();

    private BigDecimal subtotal;

    @Column(name = "total_price")
    private BigDecimal totalPrice;

    @CreationTimestamp
    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Column(name = "confirmed_at")
    private OffsetDateTime confirmedAt;

    @Column(name = "cancelled_at")
    private OffsetDateTime cancelledAt;

    @Column(name = "delivered_in")
    private OffsetDateTime DeliveredIn;

    public static Order createNewOrder(Restaurant restaurant, PaymentMethod paymentMethod, User customer, Address shippingAddress, Set<OrderItem> items) {
        var subtotal = calculateSubtotal(items);

        return new Order(
                    restaurant,
                    paymentMethod,
                    customer,
                    shippingAddress,
                    restaurant.getShippingCost(),
                    OrderStatus.CREATED,
                    items,
                    subtotal,
                    subtotal.add(restaurant.getShippingCost()),
                    OffsetDateTime.now(),
                    null,
                    null,
                    null
        );
    }
    private static BigDecimal calculateSubtotal(Collection<OrderItem> items) {
        return items.stream().map(OrderItem::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void setStatus(OrderStatus newOrderStatus, OrderStatus previousMustBe) {
        if ( previousMustBe == this.status ) {
            this.status = newOrderStatus;

        } else {
            var message = String.format("Status do pedido %s, estando em %s não pode ser alterado para %s", this.getId(), this.getStatus(), newOrderStatus);
            throw new BusinessConstraintsViolationException(message);
        }
    }
    public void placeOrderToPayment() {
        super.registerEvent(new OrderPlacedEvent(this));
    }

    public void confirmPayment() {
        setStatus(OrderStatus.PAID, OrderStatus.CREATED);
    }

    public void confirm() {
        setStatus(OrderStatus.CONFIRMED, OrderStatus.PAID);
        this.confirmedAt = OffsetDateTime.now();

        super.registerEvent(new OrderConfirmedEvent(this));

    }

    public void dispatch() {
        setStatus(OrderStatus.READY_TO_DISPATCH, OrderStatus.CONFIRMED);
        this.DeliveredIn = OffsetDateTime.now();

        //TODO create event
    }


    public void cancel() {
        setStatus(OrderStatus.CANCELLED, OrderStatus.PAID);
        this.cancelledAt = OffsetDateTime.now();

        super.registerEvent(new OrderCancelledEvent(this));
    }


}
