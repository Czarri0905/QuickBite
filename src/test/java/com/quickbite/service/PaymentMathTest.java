package com.quickbite.service;

import com.quickbite.model.AddOn;
import com.quickbite.model.MenuItem;
import com.quickbite.model.Order;
import com.quickbite.model.OrderItem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PaymentMathTest {

    private MenuItem makeItem(int id, String name, double price) {
        MenuItem item = new MenuItem();
        item.setItemId(id);
        item.setName(name);
        item.setPrice(price);
        item.setAvailability(true);
        return item;
    }

    @Test
    void orderTotalAvoidsFloatingPointDrift() {
        Order order = new Order(101, "Dine In");
        order.addItem(new OrderItem(makeItem(1, "Item A", 0.10), 1, "Regular", ""));
        order.addItem(new OrderItem(makeItem(2, "Item B", 0.20), 1, "Regular", ""));

        assertEquals(new BigDecimal("0.30"), order.computeTotal());
    }

    @Test
    void orderItemSubtotalIncludesAddOnsAndQuantity() {
        OrderItem oi = new OrderItem(makeItem(1, "Chicken Adobo", 149.00), 2, "Regular", "");
        oi.addAddOn(new AddOn("Extra rice", 15.00));
        oi.addAddOn(new AddOn("Egg", 20.00));

        // (149.00 + 15.00 + 20.00) * 2 = 368.00
        assertEquals(new BigDecimal("368.00"), oi.getSubtotal());
    }

    @Test
    void cashPaymentComputesExactBigDecimalChange() {
        CashPayment cash = new CashPayment(new BigDecimal("500.00"));
        BigDecimal total = new BigDecimal("327.35");

        assertTrue(cash.process(total));
        assertEquals(new BigDecimal("172.65"), cash.getChange(total));
    }

    @Test
    void cashPaymentRejectsInsufficientAmount() {
        CashPayment cash = new CashPayment(new BigDecimal("100.00"));
        BigDecimal total = new BigDecimal("149.00");

        assertFalse(cash.process(total));
        assertThrows(IllegalArgumentException.class, () -> cash.getChange(total));
    }
}
