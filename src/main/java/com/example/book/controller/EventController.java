package com.example.book.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.book.service.EventService;
import com.example.book.model.Event;

@RestController
@RequestMapping("/events") 
public class EventController {
      private final EventService service;

    public EventController(EventService service){
        this.service=service;
    }

    @PostMapping
    public Event create(@RequestBody Event event){
        return service.createEvent(event);
    }

    @PostMapping("/{id}/lock")
    public String lockSeats(@PathVariable int id,
                            @RequestParam String user,
                            @RequestParam int seats){
        return service.lockSeats(id,user,seats);
    }

    @PostMapping("/{id}/confirm")
    public String confirm(@PathVariable int id,
                          @RequestParam String user){
        return service.confirmBooking(id,user);
    }
    
}
