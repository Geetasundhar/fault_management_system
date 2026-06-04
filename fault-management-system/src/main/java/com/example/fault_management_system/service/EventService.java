package com.example.fault_management_system.service;

import com.example.fault_management_system.model.Event;
import com.example.fault_management_system.model.Inventory;
import com.example.fault_management_system.repository.EventRepository;
import org.springframework.stereotype.Service;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public void saveEvent(Inventory inventory) {

        Event event = new Event();

        event.setTimestamp(inventory.getTimestamp());
        event.setDeviceName(inventory.getDeviceName());
        event.setIpAddress(inventory.getIpAddress());
        event.setInterfaceName(inventory.getInterfaceName());
        event.setIfIndex(inventory.getIfIndex());
        event.setStatus(inventory.getStatus());
        event.setRawLog(inventory.getRawLog());

        if (inventory.getStatus().equalsIgnoreCase("DOWN")) {
            event.setEventType("LINK_DOWN");
        } else {
            event.setEventType("LINK_UP");
        }

        eventRepository.save(event);

        //System.out.println("Event Saved");
    }
}