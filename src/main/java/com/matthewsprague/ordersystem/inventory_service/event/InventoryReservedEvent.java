package com.matthewsprague.ordersystem.inventory_service.event;

public record InventoryReservedEvent(
        String orderId,
        String status){}
