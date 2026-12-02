package com.mypersonalportifolio.food_delivery_api.application.use_case;

import com.mypersonalportifolio.food_delivery_api.application.use_case.concept.UseCase;
import com.mypersonalportifolio.food_delivery_api.application.use_case.dto.OrderStatusInputDTO;
import com.mypersonalportifolio.food_delivery_api.domain.repository.OrderRepository;
import com.mypersonalportifolio.food_delivery_api.domain.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class UpdateOrderStatusUseCase implements UseCase<OrderStatusInputDTO, Void> {

    private final OrderService orderService;
    private final OrderRepository orderRepository;

    @Autowired
    public UpdateOrderStatusUseCase(OrderService orderService,
                                    OrderRepository orderRepository) {
        this.orderService = orderService;
        this.orderRepository = orderRepository;
    }

    @Transactional
    @Override
    public Void execute(OrderStatusInputDTO inputDTO) {
        var orderTarget = orderService.findValidOrder(inputDTO.getOrderId());

        switch (inputDTO.getOrderStatus()) {
            case CONFIRMED -> {
                orderTarget.confirm();

                orderRepository.save(orderTarget); //it only to fire a domain event
            }

            case PAID -> {
                orderTarget.confirmPayment();

            }

            case READY_TO_DISPATCH -> {
                orderTarget.dispatch();
            }

            case CANCELLED -> {
                orderTarget.cancel();

                orderRepository.save(orderTarget); //it only to fire a domain event
            }
        }

        log.info("Order {} status has been changed to {}.", orderTarget.getId(), orderTarget.getStatus());

        return null;
    }
}
