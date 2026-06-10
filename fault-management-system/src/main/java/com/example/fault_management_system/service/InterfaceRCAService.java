package com.example.fault_management_system.service;

import com.example.fault_management_system.model.Inventory;
import com.example.fault_management_system.model.RCAResult;
import com.example.fault_management_system.model.RCATrigger;
import com.example.fault_management_system.repository.InventoryRepository;
import org.springframework.stereotype.Service;

@Service
public class InterfaceRCAService {

    private final InventoryRepository inventoryRepository;

    public InterfaceRCAService(
            InventoryRepository inventoryRepository
    ) {
        this.inventoryRepository = inventoryRepository;
    }

    public RCAResult generateRCA(
            RCATrigger trigger
    ) {

        RCAResult result =
                new RCAResult();

        result.setAlarmId(
                trigger.getAlarmId()
        );

        result.setDeviceName(
                trigger.getDeviceName()
        );

        result.setInterfaceName(
                trigger.getInterfaceName()
        );

        result.setTimestamp(
                trigger.getTimestamp()
        );

        String rootCause =
                "Unknown Interface Failure";

        Inventory inventory =
                inventoryRepository
                        .findByDeviceNameAndInterfaceNameAndType(
                                trigger.getDeviceName(),
                                trigger.getInterfaceName(),
                                "INTERFACE"
                        )
                        .orElse(null);

        if (inventory != null) {

            String adminStatus =
                    inventory.getAdminStatus();

            String operStatus =
                    inventory.getOperStatus();

            if ("DOWN".equalsIgnoreCase(adminStatus)
                    && "DOWN".equalsIgnoreCase(operStatus)) {

                rootCause =
                        "Interface Administratively Shutdown";

            }

            else if ("UP".equalsIgnoreCase(adminStatus)
                    && "DOWN".equalsIgnoreCase(operStatus)) {

                rootCause =
                        "Physical Link Failure";

            }

            else if ("DOWN".equalsIgnoreCase(adminStatus)
                    && "UP".equalsIgnoreCase(operStatus)) {

                rootCause =
                        "Configuration Mismatch";

            }

            else if ("UP".equalsIgnoreCase(adminStatus)
                    && "UP".equalsIgnoreCase(operStatus)) {

                rootCause =
                        "Interface Healthy";
            }
        }

        result.setDescription(
                rootCause
        );

        return result;
    }
}