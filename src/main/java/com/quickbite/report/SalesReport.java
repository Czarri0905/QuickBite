package com.quickbite.report;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.quickbite.model.MenuItem;
import com.quickbite.model.Order;
import com.quickbite.model.OrderItem;
import com.quickbite.model.TransactionRecord;
import com.quickbite.repository.SalesReportRepository;

public class SalesReport {

    public record DailySales(LocalDate saleDate, int transactions, double totalSales) {}

    public record BestSeller(String itemName, int unitsSold) {}

    private final Collection<TransactionRecord> transaction;
    private final Map<MenuItem, Integer> unitsSoldByItem = new LinkedHashMap<>();
    private final SalesReportRepository repository = new SalesReportRepository();
    private double totalSales = 0.0;

    public SalesReport() {
        this.transaction = new ArrayList<>();
    }

    public SalesReport(Collection<TransactionRecord> transactions) {
        this.transaction = transactions != null ? new ArrayList<>(transactions) : new ArrayList<>();
        for (TransactionRecord record : this.transaction) {
            totalSales += record.getTotal();
        }
    }

    public void recordOrder(Order order, TransactionRecord record) {
        if (record != null) {
            transaction.add(record);
            totalSales += record.getTotal();
        }
        if (order != null) {
            for (OrderItem oi : order.getItems()) {
                MenuItem item = oi.getItem();
                if (item != null) {
                    unitsSoldByItem.merge(item, oi.getQuantity(), Integer::sum);
                }
            }
        }
    }

    public void generateDailySales() {
        double sum = 0.0;
        for (TransactionRecord rec : transaction) {
            sum += rec.getTotal();
        }
        this.totalSales = sum;
    }

    public double getTotalSales() {
        return totalSales;
    }

    public int getTransactionCount() {
        return transaction.size();
    }

    public List<MenuItem> getBestSellers() {
        List<Map.Entry<MenuItem, Integer>> entries = new ArrayList<>(unitsSoldByItem.entrySet());
        entries.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        List<MenuItem> result = new ArrayList<>(entries.size());
        for (Map.Entry<MenuItem, Integer> entry : entries) {
            result.add(entry.getKey());
        }
        return result;
    }

    public int getUnitsSold(MenuItem item) {
        return unitsSoldByItem.getOrDefault(item, 0);
    }

    public List<DailySales> fetchDailySales() throws SQLException {
        return repository.findDailySales();
    }

    public List<BestSeller> fetchBestSellers() throws SQLException {
        return repository.findBestSellers();
    }
}

