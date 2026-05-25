package com.example.fault_management_system.service;

import com.example.fault_management_system.model.Alarm;
import com.example.fault_management_system.model.Inventory;
import com.example.fault_management_system.repository.AlarmRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlarmService {

    private final AlarmRepository alarmRepository;

    public AlarmService(AlarmRepository alarmRepository) {
        this.alarmRepository = alarmRepository;
    }

    public void processAlarm(Inventory inventory) {

        String deviceName =
                inventory.getDeviceName();

        String interfaceName =
                inventory.getInterfaceName();

        String status =
                inventory.getStatus();

        // Find existing same-status alarms
        List<Alarm> existingAlarms =
                alarmRepository
                        .findByDeviceNameAndInterfaceNameAndStatus(
                                deviceName,
                                interfaceName,
                                status
                        );

        // If already exists -> update timestamp only
        if (!existingAlarms.isEmpty()) {

            Alarm alarm = existingAlarms.get(0);

            alarm.setTimestamp(
                    inventory.getTimestamp()
            );

            alarmRepository.save(alarm);

            System.out.println(
                    "Alarm Updated"
            );

            return;
        }

        // If current status is UP
        // clear all DOWN alarms
        if (status.equalsIgnoreCase("UP")) {

            List<Alarm> downAlarms =
                    alarmRepository
                            .findByDeviceNameAndInterfaceNameAndStatus(
                                    deviceName,
                                    interfaceName,
                                    "DOWN"
                            );

            for (Alarm downAlarm : downAlarms) {

                downAlarm.setStatus("CLEARED");

                alarmRepository.save(downAlarm);

                System.out.println(
                        "DOWN Alarm Cleared"
                );
            }
        }

        // Create new alarm
        Alarm alarm = new Alarm();

        alarm.setDeviceName(deviceName);

        alarm.setInterfaceName(interfaceName);

        alarm.setTimestamp(
                inventory.getTimestamp()
        );

        alarm.setStatus(status);

        if (status.equalsIgnoreCase("DOWN")) {

            alarm.setAlarmType("LINK_DOWN");

            alarm.setSeverity("CRITICAL");

        } else {

            alarm.setAlarmType("LINK_UP");

            alarm.setSeverity("CLEAR");
        }

        alarmRepository.save(alarm);

        System.out.println(
                "New Alarm Created"
        );
    }
}