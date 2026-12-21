package com.quickbite.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.quickbite.model.DiningTable;
import com.quickbite.model.Order;
import com.quickbite.model.enums.TableStatus;
import com.quickbite.repository.DatabaseConnection;
import com.quickbite.repository.DiningTableRepository;

public class TableManager {
    private final List<DiningTable> tables;
    private final DiningTableRepository tableRepository = new DiningTableRepository();

    public TableManager() {
        tables = new ArrayList<>();
    }

    /** Loads active dining tables from MySQL when configured, returning true if loaded from DB. */
    public boolean loadFromDatabase() {
        if (!DatabaseConnection.isConfigured()) {
            return false;
        }
        List<DiningTable> dbTables = tableRepository.findAll();
        if (dbTables.isEmpty()) {
            return false;
        }
        tables.clear();
        tables.addAll(dbTables);
        return true;
    }

    public List<DiningTable> getAvailableTables(int partySize) {
        if (partySize <= 0) {
            throw new IllegalArgumentException("Party size must be greater than zero.");
        }

        List<DiningTable> availableTables = new ArrayList<>();
        for (DiningTable table : tables) {
            if (table.isAvailable(partySize)) {
                availableTables.add(table);
            }
        }
        return availableTables;
    }

    public void addTable(DiningTable table) {
        if (table != null) {
            tables.add(table);
        }
    }

    public void assignTable(Order order, DiningTable table, int partySize) {
        List<DiningTable> availableTables = getAvailableTables(partySize);

        if (order == null || table == null) {
            throw new IllegalArgumentException("Order and table cannot be null.");
        }
        if (partySize <= 0) {
            throw new IllegalArgumentException("Party size must be greater than zero.");
        }
        if (partySize > table.getCapacity()) {
            throw new IllegalArgumentException("Table cannot accommodate the party size.");
        }
        if (!availableTables.contains(table)) {
            throw new IllegalArgumentException("Table is not available for the given party size.");
        }

        order.setTable(table);
        table.occupy();
        if (DatabaseConnection.isConfigured()) {
            tableRepository.updateStatus(table.getTableNo(), TableStatus.OCCUPIED, table.getExpectedFreeTime());
        }
    }

    public void releaseTable(DiningTable table) {
        if (table == null) {
            return;
        }
        table.release();
        if (DatabaseConnection.isConfigured()) {
            tableRepository.updateStatus(table.getTableNo(), TableStatus.AVAILABLE, null);
        }
    }

    public Duration estimateTableWait(DiningTable table) {
        if (table.getExpectedFreeTime() != null) {
            Duration waitingTime = Duration.between(LocalDateTime.now(), table.getExpectedFreeTime());
            return waitingTime.isNegative() ? Duration.ZERO : waitingTime;
        }
        return Duration.ZERO;
    }

    public List<DiningTable> getAllTables() {
        return new ArrayList<>(tables);
    }
}
