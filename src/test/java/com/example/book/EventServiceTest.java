package com.example.book;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.example.book.kafka.EventProducer;
import com.example.book.metrics.MetricsService;
import com.example.book.service.EventService;
import com.example.book.model.Event;

public class EventServiceTest {
    private EventService eventService;
    private EventProducer producer;
    private MetricsService metrics;

    @BeforeEach
    void setup() {

        producer = Mockito.mock(EventProducer.class);
        metrics = Mockito.mock(MetricsService.class);

        eventService = new EventService(producer, metrics);
    }

    @Test
    void testCreateEvent() {

        Event event = new Event();
        event.setName("Coldplay Concert");
        event.setLocation("Berlin");
        event.setTotalSeats(100);

        Event created = eventService.createEvent(event);

        assertNotNull(created);
        assertEquals(1, created.getId());
        assertEquals(100, created.getAvailableSeats());

        Mockito.verify(producer).sendEvent(Mockito.anyString());
        Mockito.verify(metrics).incrementEvents();
    }

    @Test
    void testSeatLock() {

        Event event = new Event();
        event.setName("Concert");
        event.setLocation("Arena");
        event.setTotalSeats(50);

        Event created = eventService.createEvent(event);

        String result = eventService.lockSeats(
                created.getId(),
                "John",
                5
        );

        assertEquals("Seats locked for 10 minutes", result);
    }

    @Test
    void testBookingConfirmation() {

        Event event = new Event();
        event.setName("Music Show");
        event.setLocation("Stadium");
        event.setTotalSeats(20);

        Event created = eventService.createEvent(event);

        eventService.lockSeats(created.getId(), "John", 3);

        String booking = eventService.confirmBooking(
                created.getId(),
                "John"
        );

        assertEquals("Booking successful", booking);

        Mockito.verify(producer).sendBooking(Mockito.anyString());
        Mockito.verify(metrics).incrementBookings();
    }

    @Test
    void testBookingWithoutLock() {

        Event event = new Event();
        event.setName("Comedy Show");
        event.setLocation("Hall");
        event.setTotalSeats(30);

        Event created = eventService.createEvent(event);

        String response = eventService.confirmBooking(
                created.getId(),
                "Alice"
        );

        assertEquals("No lock", response);
    }

    @Test
    void testSeatUnavailable() {

        Event event = new Event();
        event.setName("Festival");
        event.setLocation("Park");
        event.setTotalSeats(10);

        Event created = eventService.createEvent(event);

        String response = eventService.lockSeats(
                created.getId(),
                "John",
                15
        );

        assertEquals("Seats unavailable", response);
    }

    @Test
    void testConcurrentSeatLock() throws InterruptedException {

        Event event = new Event();
        event.setName("Football Match");
        event.setLocation("Stadium");
        event.setTotalSeats(10);

        Event created = eventService.createEvent(event);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        Runnable user1 = () -> {
            eventService.lockSeats(created.getId(), "User1", 6);
        };

        Runnable user2 = () -> {
            eventService.lockSeats(created.getId(), "User2", 6);
        };

        executor.submit(user1);
        executor.submit(user2);

        executor.shutdown();
        Thread.sleep(1000);

        // Only one should succeed logically
        // seat availability should never go negative
        assertTrue(created.getAvailableSeats() >= 0);
    }
}
