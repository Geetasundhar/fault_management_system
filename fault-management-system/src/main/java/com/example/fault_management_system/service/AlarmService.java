package com.example.fault_management_system.service;

import com.example.fault_management_system.model.Alarm;
import com.example.fault_management_system.model.Inventory;
import com.example.fault_management_system.repository.AlarmRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlarmService {


private final AlarmRepository alarmRepository;

public AlarmService(
        AlarmRepository alarmRepository
) {
    this.alarmRepository = alarmRepository;
}

public void processAlarm(Inventory inventory) {

    String deviceName =
            inventory.getDeviceName();

    String interfaceName =
            inventory.getInterfaceName();

    String status =
            inventory.getStatus();

    List<Alarm> existingAlarms;

    // INTERFACE Alarm Logic
    if ("INTERFACE".equalsIgnoreCase(
            inventory.getType()
    )) {

        existingAlarms =
                alarmRepository
                        .findByDeviceNameAndInterfaceNameAndStatusAndType(
                                deviceName,
                                interfaceName,
                                status,
                                inventory.getType()
                        );
    }

    // DEVICE Alarm Logic
    else {

        existingAlarms =
                alarmRepository
                        .findByDeviceNameAndHierarchyLevelAndStatusAndType(
                                deviceName,
                                inventory.getHierarchyLevel(),
                                status,
                                inventory.getType()
                        );
    }

    // Duplicate Alarm Found
    if (!existingAlarms.isEmpty()) {

        Alarm alarm =
                existingAlarms.get(0);

        alarm.setTimestamp(
                inventory.getTimestamp()
        );

        alarmRepository.save(
                alarm
        );

        return;
    }

    // Clear Existing DOWN Alarm
    if (status.equalsIgnoreCase("UP")) {

        List<Alarm> downAlarms;

        if ("INTERFACE".equalsIgnoreCase(
                inventory.getType()
        )) {

            downAlarms =
                    alarmRepository
                            .findByDeviceNameAndInterfaceNameAndStatusAndType(
                                    deviceName,
                                    interfaceName,
                                    "DOWN",
                                    inventory.getType()
                            );
        }

        else {

            downAlarms =
                    alarmRepository
                            .findByDeviceNameAndHierarchyLevelAndStatusAndType(
                                    deviceName,
                                    inventory.getHierarchyLevel(),
                                    "DOWN",
                                    inventory.getType()
                            );
        }

        for (Alarm downAlarm : downAlarms) {

            downAlarm.setStatus(
                    "CLEARED"
            );

            downAlarm.setAlarmState(
                    "CLEARED"
            );

            alarmRepository.save(
                    downAlarm
            );
        }
    }

    Alarm alarm =
            new Alarm();

    alarm.setDeviceName(
            deviceName
    );

    alarm.setInterfaceName(
            interfaceName
    );

    alarm.setHierarchyLevel(
            inventory.getHierarchyLevel()
    );

    alarm.setType(
            inventory.getType()
    );

    alarm.setTimestamp(
            inventory.getTimestamp()
    );

    alarm.setStatus(
            status
    );

    if (status.equalsIgnoreCase("DOWN")) {

        alarm.setAlarmType(
                "DOWN"
        );

        alarm.setSeverity(
                "CRITICAL"
        );

        alarm.setDescription(
                "RCA Pending"
        );

        alarm.setAlarmState(
                "OPEN"
        );

        alarm.setCreatedTime(
                System.currentTimeMillis()
        );

    } else {

        alarm.setAlarmType(
                "UP"
        );

        alarm.setSeverity(
                "CLEAR"
        );

        alarm.setDescription(
                "Alarm Cleared"
        );

        alarm.setAlarmState(
                "CLEARED"
        );
    }

    alarmRepository.save(
            alarm
    );
}


}
