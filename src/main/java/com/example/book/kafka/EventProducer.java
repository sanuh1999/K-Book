package com.example.book.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class EventProducer {
     private final KafkaTemplate<String,String> kafkaTemplate;

    public EventProducer(KafkaTemplate<String,String> kafkaTemplate){
        this.kafkaTemplate=kafkaTemplate;
    }

    public void sendEvent(String message){
        kafkaTemplate.send("event-topic",message);
    }

    public void sendBooking(String message){
        kafkaTemplate.send("booking-topic",message);
    }
    
}
