package com.example.fault_management_system.repository;

import com.example.fault_management_system.model.NetworkHierarchy;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface NetworkHierarchyRepository
        extends MongoRepository<NetworkHierarchy, String> {

    Optional<NetworkHierarchy>
    findByDeviceName(
            String deviceName
    );

}