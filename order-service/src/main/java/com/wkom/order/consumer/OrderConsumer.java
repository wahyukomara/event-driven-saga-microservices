package com.wkom.order.consumer;

import com.wkom.common.dto.InventoryEvent;
import com.wkom.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderConsumer {

    private final OrderService orderService;

    @KafkaListener(topics = "inventory-events", groupId = "order-group")
    public void consumeInventoryEvent(InventoryEvent event) {
        log.info("Received InventoryEvent: {}", event);
        if ("RESERVED".equals(event.getStatus())) {
            orderService.updateOrderStatus(event.getOrderId(), "CONFIRMED");
        } else {
            orderService.updateOrderStatus(event.getOrderId(), "CANCELLED");
        }
    }
}
