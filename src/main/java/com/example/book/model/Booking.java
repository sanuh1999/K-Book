package com.example.book.model;

public class Booking {
    
    private int bookingId;
    private int eventId;
    private String userName;
    private int seatsBooked;
    public Booking() {
    }
    public Booking(int bookingId, int eventId, String userName, int seatsBooked) {
        this.bookingId = bookingId;
        this.eventId = eventId;
        this.userName = userName;
        this.seatsBooked = seatsBooked;
    }
    public int getBookingId() {
        return bookingId;
    }
    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }
    public int getEventId() {
        return eventId;
    }
    public void setEventId(int eventId) {
        this.eventId = eventId;
    }
    public String getUserName() {
        return userName;
    }
    public void setUserName(String userName) {
        this.userName = userName;
    }
    public int getSeatsBooked() {
        return seatsBooked;
    }
    public void setSeatsBooked(int seatsBooked) {
        this.seatsBooked = seatsBooked;
    }
}
