package com.example.book.model;

import java.time.LocalDateTime;

public class SeatLock {
    private int eventId;
    private String user;
    private int seats;
    private LocalDateTime lockTime;
    public SeatLock() {
    }
    public SeatLock(int eventId, String user, int seats, LocalDateTime lockTime) {
        this.eventId = eventId;
        this.user = user;
        this.seats = seats;
        this.lockTime = lockTime;
    }
    public int getEventId() {
        return eventId;
    }
    public void setEventId(int eventId) {
        this.eventId = eventId;
    }
    public String getUser() {
        return user;
    }
    public void setUser(String user) {
        this.user = user;
    }
    public int getSeats() {
        return seats;
    }
    public void setSeats(int seats) {
        this.seats = seats;
    }
    public LocalDateTime getLockTime() {
        return lockTime;
    }
    public void setLockTime(LocalDateTime lockTime) {
        this.lockTime = lockTime;
    }
}
