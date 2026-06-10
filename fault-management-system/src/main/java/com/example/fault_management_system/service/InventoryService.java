package com.example.fault_management_system.service;

import com.example.fault_management_system.model.Inventory;
import com.example.fault_management_system.repository.InventoryRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(
            InventoryRepository inventoryRepository
    ) {
        this.inventoryRepository =
                inventoryRepository;
    }

    public void saveInventory(
            Inventory inventory
    ) {

        Optional<Inventory> existingInventory;

        // INTERFACE Inventory
        if ("INTERFACE".equalsIgnoreCase(
                inventory.getType()
        )) {

            existingInventory =
                    inventoryRepository
                            .findByDeviceNameAndInterfaceNameAndType(
                                    inventory.getDeviceName(),
                                    inventory.getInterfaceName(),
                                    inventory.getType()
                            );
        }

        // DEVICE Inventory
        else {

            existingInventory =
                    inventoryRepository
                            .findByDeviceNameAndHierarchyLevelAndType(
                                    inventory.getDeviceName(),
                                    inventory.getHierarchyLevel(),
                                    inventory.getType()
                            );
        }

        Inventory inventoryData;

        if (existingInventory.isPresent()) {

            inventoryData =
                    existingInventory.get();

        } else {

            inventoryData =
                    new Inventory();
        }

        inventoryData.setType(
                inventory.getType()
        );

        inventoryData.setHierarchyLevel(
                inventory.getHierarchyLevel()
        );

        inventoryData.setDeviceName(
                inventory.getDeviceName()
        );

        inventoryData.setIpAddress(
                inventory.getIpAddress()
        );

        inventoryData.setInterfaceName(
                inventory.getInterfaceName()
        );

        inventoryData.setIfIndex(
                inventory.getIfIndex()
        );

        inventoryData.setAdminStatus(
                inventory.getAdminStatus()
        );

        inventoryData.setOperStatus(
                inventory.getOperStatus()
        );

        inventoryData.setStatus(
                inventory.getStatus()
        );

        inventoryData.setParentDevice(
                inventory.getParentDevice()
        );

        inventoryData.setTimestamp(
                inventory.getTimestamp()
        );

        inventoryData.setRawLog(
                inventory.getRawLog()
        );

        inventoryRepository.save(
                inventoryData
        );
    }
}