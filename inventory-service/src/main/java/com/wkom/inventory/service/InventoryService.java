package com.wkom.inventory.service;

import com.wkom.common.dto.InventoryEvent;
import com.wkom.common.dto.OrderEvent;
import com.wkom.inventory.entity.Inventory;
import com.wkom.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final KafkaTemplate<String, InventoryEvent> kafkaTemplate;

    @Transactional
    public void processOrder(OrderEvent orderEvent) {
        log.info("Processing order for inventory: {}", orderEvent);
        
        Inventory inventory = inventoryRepository.findById(orderEvent.getProductId())
                .orElse(Inventory.builder()
                        .productId(orderEvent.getProductId())
                        .availableQuantity(100) // Default for demo
                        .build());

        InventoryEvent responseEvent = InventoryEvent.builder()
                .orderId(orderEvent.getOrderId())
                .build();

        if (inventory.getAvailableQuantity() >= orderEvent.getQuantity()) {
            inventory.setAvailableQuantity(inventory.getAvailableQuantity() - orderEvent.getQuantity());
            inventoryRepository.save(inventory);
            responseEvent.setStatus("RESERVED");
            log.info("Stock reserved for order {}", orderEvent.getOrderId());
        } else {
            responseEvent.setStatus("REJECTED");
            log.warn("Insufficient stock for order {}", orderEvent.getOrderId());
        }

        kafkaTemplate.send("inventory-events", responseEvent.getOrderId(), responseEvent);
    }
}
