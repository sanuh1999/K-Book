package com.example.book.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.stereotype.Service;


import com.example.book.kafka.EventProducer;
import com.example.book.metrics.MetricsService;
import com.example.book.model.Event;
import com.example.book.model.Booking;
import com.example.book.model.SeatLock;

@Service
public class EventService {
     private Map<Integer,Event> events=new ConcurrentHashMap<>();
    private Map<Integer,SeatLock> seatLocks=new ConcurrentHashMap<>();
    private Map<Integer,Booking> bookings=new ConcurrentHashMap<>();

    private int eventId=1;
    private int bookingId=1;

    private final ReentrantLock lock=new ReentrantLock();

    private final EventProducer producer;
    private final MetricsService metrics;

    public EventService(EventProducer producer,MetricsService metrics){
        this.producer=producer;
        this.metrics=metrics;
    }

    public Event createEvent(Event event){

        event.setId(eventId++);
        event.setAvailableSeats(event.getTotalSeats());

        events.put(event.getId(),event);

        producer.sendEvent("Event created:"+event.getName());
        metrics.incrementEvents();

        return event;
    }

    public String lockSeats(int id,String user,int seats){

        lock.lock();
        try{

            Event event=events.get(id);

            if(event==null) return "Event not found";

            if(event.getAvailableSeats()<seats) return "Seats unavailable";

            SeatLock seatLock=new SeatLock(id,user,seats,LocalDateTime.now());
            seatLocks.put(id,seatLock);

            event.setAvailableSeats(event.getAvailableSeats()-seats);

            return "Seats locked for 10 minutes";

        }finally{
            lock.unlock();
        }
    }

    public String confirmBooking(int id,String user){

        lock.lock();
        try{

            SeatLock seatLock=seatLocks.get(id);

            if(seatLock==null) return "No lock";

            if(isExpired(seatLock)){

                releaseLock(id);
                return "Lock expired";
            }

            Booking booking=new Booking(
                    bookingId++,
                    id,
                    user,
                    seatLock.getSeats());

            bookings.put(booking.getBookingId(),booking);

            seatLocks.remove(id);

            producer.sendBooking("Booking confirmed:"+user);
            metrics.incrementBookings();

            return "Booking successful";

        }finally{
            lock.unlock();
        }
    }

    private boolean isExpired(SeatLock lock){
        return Duration.between(lock.getLockTime(),
                LocalDateTime.now()).toMinutes()>10;
    }

    private void releaseLock(int id){

        SeatLock lock=seatLocks.get(id);
        if(lock!=null){
            Event event=events.get(id);
            event.setAvailableSeats(
                    event.getAvailableSeats()+lock.getSeats());
        }
    }
    
}
