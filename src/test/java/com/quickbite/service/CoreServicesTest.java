package com.quickbite.service;

import com.quickbite.config.AppConfig;
import com.quickbite.model.MenuItem;
import com.quickbite.model.Order;
import com.quickbite.model.OrderItem;
import com.quickbite.model.TransactionRecord;
import com.quickbite.model.enums.OrderStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CoreServicesTest {

    private MenuItem makeItem(int id, String name, String category, double price, boolean available) {
        MenuItem item = new MenuItem();
        item.setItemId(id);
        item.setName(name);
        item.setCategory(category);
        item.setPrice(price);
        item.setAvailability(available);
        return item;
    }

    @Test
    void kitchenQueueProcessesOrdersAndEstimatesTime() {
        KitchenQueue queue = new KitchenQueue(new ArrayList<>(), 5);
        Order order = new Order(1001, "Dine In");
        order.addItem(new OrderItem(makeItem(1, "Chicken Adobo", "Meals", 149.00, true), 2, "Regular", ""));
        order.addItem(new OrderItem(makeItem(2, "Iced Tea", "Drinks", 39.00, true), 1, "Regular", ""));

        assertEquals(Duration.ofMinutes(15), queue.estimateOrderTime(order));
        assertEquals(Duration.ZERO, queue.estimateOrderTime(null));

        queue.receiveOrder(null);
        queue.receiveOrder(order);

        Order next = queue.getNextOrder();
        assertSame(order, next);
        assertNull(queue.getNextOrder());

        queue.markReady(next);
        assertEquals(OrderStatus.READY, next.getStatus());
        assertDoesNotThrow(() -> queue.markReady(null));
    }

    @Test
    void menuCatalogFiltersByCategoryQueryAndAvailability() {
        MenuCatalog catalog = new MenuCatalog();
        catalog.addItem(makeItem(1, "Chicken Adobo", "Meals", 149.00, true), "chicken adobo.jpg", "Savory classic");
        catalog.addItem(makeItem(2, "Sold Out Dish", "Meals", 120.00, false), null, "Unavailable");
        catalog.addItem(makeItem(3, "Iced Tea", "Drinks", 39.00, true), "tea.jpg", "Refreshing drink");

        List<MenuItem> meals = catalog.filter("Meals", "");
        assertEquals(1, meals.size());
        assertEquals("Chicken Adobo", meals.get(0).getName());

        List<MenuItem> search = catalog.filter("All", "refreshing");
        assertEquals(1, search.size());
        assertEquals("Iced Tea", search.get(0).getName());

        assertEquals("chicken adobo.jpg", catalog.getImageName(1));
        assertNull(catalog.getImageName(2));
    }

    @Test
    void receiptLinesUseConfiguredCurrencyCode() {
        CashPayment cash = new CashPayment(new BigDecimal("500.00"));
        String cashLine = cash.getReceiptLine(new BigDecimal("350.00"));
        assertTrue(cashLine.contains(AppConfig.CURRENCY_CODE + " 500.00"));
        assertTrue(cashLine.contains(AppConfig.CURRENCY_CODE + " 150.00"));

        TransactionRecord record = new TransactionRecord("TXN1001", new Timestamp(0), 350.0);
        String txnLine = record.generateReceipt();
        assertTrue(txnLine.contains("TXN1001"));
        assertTrue(txnLine.contains(AppConfig.CURRENCY_CODE + " 350.00"));
    }
}
