package com.example.fault_management_system.repository;

import com.example.fault_management_system.model.Inventory;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface InventoryRepository
        extends MongoRepository<Inventory, String> {

    Optional<Inventory>
    findByDeviceNameAndInterfaceNameAndType(
            String deviceName,
            String interfaceName,
            String type
    );

    Optional<Inventory>
    findByDeviceNameAndHierarchyLevelAndType(
            String deviceName,
            String hierarchyLevel,
            String type
    );
    
    Optional<Inventory>
    findByDeviceName(
            String deviceName
    );
}