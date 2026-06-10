package com.example.fault_management_system.service;

import com.example.fault_management_system.model.Alarm;
import com.example.fault_management_system.model.NetworkHierarchy;
import com.example.fault_management_system.model.RCATrigger;
import com.example.fault_management_system.repository.AlarmRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeviceRCAService {


private final AlarmRepository alarmRepository;

private final NetworkHierarchyService networkHierarchyService;

public DeviceRCAService(
        AlarmRepository alarmRepository,
        NetworkHierarchyService networkHierarchyService
) {
    this.alarmRepository = alarmRepository;
    this.networkHierarchyService = networkHierarchyService;
}

public String findRootCause(
        RCATrigger trigger
) {

    String currentDevice =
            trigger.getDeviceName();

    String failedLevel =
            trigger.getHierarchyLevel();

    int hopCount = 0;

    while (hopCount < 10) {

        hopCount++;

        String parentDevice =
                networkHierarchyService
                        .getParentDevice(
                                currentDevice
                        );

        if (parentDevice == null) {

            System.out.println(
                    "No Parent Found For : "
                            + currentDevice
            );

            break;
        }

        System.out.println(
                "Checking Parent : "
                        + parentDevice
        );

        NetworkHierarchy parentHierarchy =
                networkHierarchyService
                        .getHierarchy(
                                parentDevice
                        );

        if (parentHierarchy == null) {

            System.out.println(
                    "Hierarchy Missing For : "
                            + parentDevice
            );

            break;
        }

        List<Alarm> parentDownAlarms =
                alarmRepository
                        .findByDeviceNameAndStatusAndType(
                                parentDevice,
                                "DOWN",
                                "DEVICE"
                        );

        if (parentDownAlarms.isEmpty()) {

            System.out.println(
                    "Parent Healthy : "
                            + parentDevice
            );

            break;
        }

        System.out.println(
                "Parent Alarm Found : "
                        + parentDevice
        );

        currentDevice =
                parentDevice;

        failedLevel =
                parentHierarchy.getHierarchyLevel();
    }

    return buildRCAMessage(
            failedLevel,
            currentDevice
    );
}

private String buildRCAMessage(
        String hierarchyLevel,
        String rootDevice
) {

    switch (hierarchyLevel.toUpperCase()) {

        case "CORE":
            return "Root Cause : Core Network Failure at "
                    + rootDevice;

        case "COUNTRY":
            return "Root Cause : Country Backbone Router Failure at "
                    + rootDevice;

        case "STATE":
            return "Root Cause : State Backbone Router Failure at "
                    + rootDevice;

        case "DISTRICT":
            return "Root Cause : District Aggregation Router Failure at "
                    + rootDevice;

        case "CITY":
            return "Root Cause : City Aggregation Router Failure at "
                    + rootDevice;

        case "AREA":
            return "Root Cause : Area Access Router Failure at "
                    + rootDevice;

        case "DEVICE":
            return "Root Cause : Device Power Failure at "
                    + rootDevice;

        default:
            return "Root Cause : Unknown Network Failure";
    }
}


}
