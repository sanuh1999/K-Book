package com.example.book.metrics;

import org.springframework.stereotype.Service;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

@Service
public class MetricsService {
     private final Counter eventCounter;
    private final Counter bookingCounter;

    public MetricsService(MeterRegistry registry){
        eventCounter=registry.counter("events_created_total");
        bookingCounter=registry.counter("bookings_total");
    }

    public void incrementEvents(){
        eventCounter.increment();
    }

    public void incrementBookings(){
        bookingCounter.increment();
    }
}
