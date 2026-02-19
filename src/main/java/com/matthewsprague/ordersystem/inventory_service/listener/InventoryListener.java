package com.matthewsprague.ordersystem.inventory_service.listener;

import com.matthewsprague.ordersystem.inventory_service.config.RabbitConfig;
import com.matthewsprague.ordersystem.inventory_service.event.InventoryReservedEvent;
import com.matthewsprague.ordersystem.inventory_service.event.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryListener {
    
    private final RabbitTemplate rabbitTemplate;
    
    @RabbitListener(queues = RabbitConfig.ORDER_CREATED_QUEUE, containerFactory = "rabbitListenerContainerFactory")
    public void receive(OrderCreatedEvent event){
        log.info("Inventory received, orderId={}, customerId={}, totalAmount={}, createdAt={}",
                    event.orderId(), event.customerId(), event.totalAmount(), event.createdAt());
        //reserve logic (example)
        String status = "RESERVED"; //or FAILED if out of stock
        InventoryReservedEvent reservedEvent = new InventoryReservedEvent(event.orderId(), status);
        
        rabbitTemplate.convertAndSend(RabbitConfig.INVENTORY_EXCHANGE
                                        , RabbitConfig.INVENTORY_RESERVED_KEY
                                        , reservedEvent);
        log.info("Published InventoryReservedEvent for order {} with status {}", event.orderId(), status);
    }
}
