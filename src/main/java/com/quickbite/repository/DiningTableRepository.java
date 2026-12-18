package com.quickbite.repository;

import java.time.LocalDateTime;
import java.util.List;

import com.quickbite.model.DiningTable;
import com.quickbite.model.enums.TableStatus;

public class DiningTableRepository {
    
    public DiningTable save(DiningTable table) {
        // To implement functionality
        return table;
    }

    public List<DiningTable> findAll() {
        // To implement functionality
        return null;
    }

    public DiningTable findByTableNo(int tableNo) {
        // To implement functionality
        return new DiningTable(1, tableNo);
    }

    public List<DiningTable> findAvailableByPartySize(int partySize) {
        // To implement functionality
        return null;
    }

    public boolean updateStatus(int tableNo, TableStatus status, LocalDateTime expectedFreeTime) {
        // To implement functionality
        return false;
    }

    public boolean delete(int tableNo) {
        // To implement functionality
        return false;
    }
}
