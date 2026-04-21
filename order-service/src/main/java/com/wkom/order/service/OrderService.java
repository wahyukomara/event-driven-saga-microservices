package com.wkom.order.service;

import com.wkom.common.dto.OrderEvent;
import com.wkom.order.entity.Order;
import com.wkom.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    @Transactional
    public Order createOrder(Order orderRequest) {
        orderRequest.setId(UUID.randomUUID().toString());
        orderRequest.setStatus("PENDING");
        Order savedOrder = orderRepository.save(orderRequest);

        OrderEvent event = OrderEvent.builder()
                .orderId(savedOrder.getId())
                .productId(savedOrder.getProductId())
                .quantity(savedOrder.getQuantity())
                .status(savedOrder.getStatus())
                .build();

        log.info("Emitting OrderPlaced event: {}", event);
        kafkaTemplate.send("order-events", event.getOrderId(), event);
        
        return savedOrder;
    }

    @Transactional
    public void updateOrderStatus(String orderId, String status) {
        orderRepository.findById(orderId).ifPresent(order -> {
            order.setStatus(status);
            orderRepository.save(order);
            log.info("Order {} status updated to {}", orderId, status);
        });
    }
}
