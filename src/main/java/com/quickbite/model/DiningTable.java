package com.quickbite.model;


import java.time.LocalDateTime;

import com.quickbite.model.enums.TableStatus;

public class DiningTable {
    private int tableNo;
    private int capacity;
    private TableStatus status;
    private LocalDateTime expectedFreeTime;
    private boolean isActive;

    public DiningTable(int tableNo, int capacity) {
        this.tableNo = tableNo;
        this.capacity = capacity;
        this.expectedFreeTime = null;
        this.status = TableStatus.AVAILABLE;
        isActive = true;
    }

    public void setStatus(TableStatus status) {
        this.status = status;
    }

    public void reserve() {
        status = TableStatus.RESERVED;
        setExpectedFreeTime(LocalDateTime.now().plusMinutes(40));
    }

    public void occupy() {
        status = TableStatus.OCCUPIED;
        setExpectedFreeTime(LocalDateTime.now().plusMinutes(50));
    }

    public void release() {
        status = TableStatus.AVAILABLE;
        setExpectedFreeTime(null);
    }

    public int getTableNo() {
        return tableNo;
    }

    public boolean isAvailable(int partySize) {
        return status == TableStatus.AVAILABLE && capacity >= partySize;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setExpectedFreeTime(LocalDateTime expectedFreeTime) {
        this.expectedFreeTime = expectedFreeTime;
    }

    public LocalDateTime getExpectedFreeTime() {
        return expectedFreeTime;
    }

    public TableStatus getStatus() {
        return status;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    public boolean getActive() {
        return isActive;
    }
}
