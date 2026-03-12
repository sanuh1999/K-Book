package com.example.book.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsConsumerService {
    private int totalEvents=0;
    private int totalBookings=0;

    @KafkaListener(topics="event-topic",groupId="analytics")
    public void consumeEvent(String msg){
        totalEvents++;
        System.out.println("Analytics Event:"+msg);
    }

    @KafkaListener(topics="booking-topic",groupId="analytics")
    public void consumeBooking(String msg){
        totalBookings++;
        System.out.println("Analytics Booking:"+msg);
    }

    public int getTotalEvents(){return totalEvents;}
    public int getTotalBookings(){return totalBookings;}
    
}
