package com.quickbite.service;
import java.time.Duration;
import java.util.List;

import com.quickbite.model.Order;
import com.quickbite.model.OrderItem;
import com.quickbite.model.enums.OrderStatus;

public class KitchenQueue {
    private List<Order> orders;
    private int avgPrepMinutes;

    public KitchenQueue(List<Order> orders, int avgPrepMinutes) {
        this.orders = orders;
        this.avgPrepMinutes = avgPrepMinutes;
    }

    public void receiveOrder(Order order) {
        if (order != null) {
            orders.add(order);
        }
    }

    public Order getNextOrder() {
        if (!orders.isEmpty()) {
            return orders.remove(0);
        }
        return null;
    }

    public void markReady(Order order) {
        if (order != null) {
            order.setStatus(OrderStatus.READY);
        }
    }

    public Duration estimateOrderTime(Order order) {
        if(order == null) 
            return Duration.ZERO;
        
        int totalQuantity = 0;
        for(OrderItem item : order.getItems()) {
            totalQuantity += item.getQuantity();
        }
        return Duration.ofMinutes(avgPrepMinutes * totalQuantity); // Estimate time based on average prep time and total quantity of items
    }
}
