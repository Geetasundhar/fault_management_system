package com.example.fault_management_system.service;

import com.example.fault_management_system.model.Alarm;
import com.example.fault_management_system.model.Inventory;
import com.example.fault_management_system.model.RCAResult;
import com.example.fault_management_system.producer.RCAProducer;
import com.example.fault_management_system.repository.AlarmRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlarmService {

    private final AlarmRepository alarmRepository;

    private final RCAProducer rcaProducer;

    private final RCAService rcaService;

    public AlarmService(
            AlarmRepository alarmRepository,
            RCAProducer rcaProducer,
            RCAService rcaService
    ) {
        this.alarmRepository = alarmRepository;
        this.rcaProducer = rcaProducer;
        this.rcaService = rcaService;
    }

    public void processAlarm(Inventory inventory) {

        String deviceName =
                inventory.getDeviceName();

        String interfaceName =
                inventory.getInterfaceName();

        String status =
                inventory.getStatus();

        List<Alarm> existingAlarms =
                alarmRepository
                        .findByDeviceNameAndInterfaceNameAndStatus(
                                deviceName,
                                interfaceName,
                                status
                        );

        if (!existingAlarms.isEmpty()) {

            Alarm alarm =
                    existingAlarms.get(0);

            alarm.setTimestamp(
                    inventory.getTimestamp()
            );

            alarmRepository.save(
                    alarm
            );

           // System.out.println("Alarm Updated");

            return;
        }

        if (status.equalsIgnoreCase("UP")) {

            List<Alarm> downAlarms =
                    alarmRepository
                            .findByDeviceNameAndInterfaceNameAndStatus(
                                    deviceName,
                                    interfaceName,
                                    "DOWN"
                            );

            for (Alarm downAlarm : downAlarms) {

                downAlarm.setStatus(
                        "CLEARED"
                );

                alarmRepository.save(
                        downAlarm
                );

                //System.out.println("DOWN Alarm Cleared");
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

        alarm.setTimestamp(
                inventory.getTimestamp()
        );

        alarm.setStatus(
                status
        );

        if (status.equalsIgnoreCase("DOWN")) {

            alarm.setAlarmType(
                    "LINK_DOWN"
            );

            alarm.setSeverity(
                    "CRITICAL"
            );

            alarm.setDescription(
                    "RCA Pending"
            );

        } else {

            alarm.setAlarmType(
                    "LINK_UP"
            );

            alarm.setSeverity(
                    "CLEAR"
            );

            alarm.setDescription(
                    "Alarm Cleared"
            );
        }

        alarm =
                alarmRepository.save(
                        alarm
                );

       // System.out.println("New Alarm Created");

        // Generate RCA only for DOWN alarms
        if (status.equalsIgnoreCase("DOWN")) {

            RCAResult rcaResult =
                    rcaService.generateRCA(
                            alarm,
                            inventory
                    );

            rcaProducer.sendRCA(
                    rcaResult
            );
        }
    }
}