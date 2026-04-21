package com.wkom.inventory.consumer;

import com.wkom.common.dto.OrderEvent;
import com.wkom.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryConsumer {

    private final InventoryService inventoryService;

    @KafkaListener(topics = "order-events", groupId = "inventory-group")
    public void consumeOrderEvent(OrderEvent event) {
        log.info("Received OrderEvent: {}", event);
        inventoryService.processOrder(event);
    }
}
