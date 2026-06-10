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

        event.setTimestamp(
                inventory.getTimestamp()
        );

        event.setDeviceName(
                inventory.getDeviceName()
        );

        event.setIpAddress(
                inventory.getIpAddress()
        );

        event.setInterfaceName(
                inventory.getInterfaceName()
        );

        event.setIfIndex(
                inventory.getIfIndex()
        );

        event.setStatus(
                inventory.getStatus()
        );

        event.setRawLog(
                inventory.getRawLog()
        );

        event.setType(
                inventory.getType()
        );

        event.setHierarchyLevel(
                inventory.getHierarchyLevel()
        );

        // Interface Events
        if ("INTERFACE".equalsIgnoreCase(
                inventory.getType()
        )) {

            if ("DOWN".equalsIgnoreCase(
                    inventory.getStatus()
            )) {

                event.setEventType(
                        "LINK_DOWN"
                );

            } else {

                event.setEventType(
                        "LINK_UP"
                );
            }
        }

        // Device Events
        else {

            if ("DOWN".equalsIgnoreCase(
                    inventory.getStatus()
            )) {

                event.setEventType(
                        inventory.getHierarchyLevel()
                                + "_DOWN"
                );

            } else {

                event.setEventType(
                        inventory.getHierarchyLevel()
                                + "_UP"
                );
            }
        }

        eventRepository.save(
                event
        );
    }
}