package com.example.fault_management_system.service;

import com.example.fault_management_system.model.Alarm;
import com.example.fault_management_system.model.Inventory;
import com.example.fault_management_system.model.RCAResult;
import org.springframework.stereotype.Service;

@Service
public class RCAService {

    public RCAResult generateRCA(
            Alarm alarm,
            Inventory inventory
    ) {

        RCAResult result =
                new RCAResult();

        result.setAlarmId(
                alarm.getId()
        );

        result.setDeviceName(
                alarm.getDeviceName()
        );

        result.setInterfaceName(
                alarm.getInterfaceName()
        );

        result.setTimestamp(
                alarm.getTimestamp()
        );

        String rootCause;

        if (
                inventory.getAdminStatus()
                        .equalsIgnoreCase("down")
        ) {

            rootCause =
                    "Administrative Shutdown";

        }
        else if (
                inventory.getAdminStatus()
                        .equalsIgnoreCase("up")
                &&
                inventory.getOperStatus()
                        .equalsIgnoreCase("down")
        ) {

            rootCause =
                    "Physical Link Failure";

        }
        else {

            rootCause =
                    "Link Restored";
        }

        result.setDescription(
                rootCause
        );

        return result;
    }
}