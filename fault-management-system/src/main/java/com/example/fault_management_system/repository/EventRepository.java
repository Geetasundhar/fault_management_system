package com.example.fault_management_system.repository;

import com.example.fault_management_system.model.Event;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EventRepository
        extends MongoRepository<Event, String> {
}