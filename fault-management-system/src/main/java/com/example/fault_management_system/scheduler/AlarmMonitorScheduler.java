package com.example.fault_management_system.scheduler;

import com.example.fault_management_system.model.Alarm;
import com.example.fault_management_system.model.RCATrigger;
import com.example.fault_management_system.producer.RCATriggerProducer;
import com.example.fault_management_system.repository.AlarmRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class AlarmMonitorScheduler {

    private final AlarmRepository alarmRepository;

    private final RCATriggerProducer triggerProducer;

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    private static final long RCA_WAIT_TIME =
            5_000;

    public AlarmMonitorScheduler(
            AlarmRepository alarmRepository,
            RCATriggerProducer triggerProducer
    ) {
        this.alarmRepository = alarmRepository;
        this.triggerProducer = triggerProducer;
    }

    @PostConstruct
    public void startMonitoring() {

        scheduler.scheduleAtFixedRate(

                this::checkOpenAlarms,

                30,

                30,

                TimeUnit.SECONDS
        );
    }

    private void checkOpenAlarms() {

        try {

            List<Alarm> openAlarms =
                    alarmRepository.findByAlarmState(
                            "OPEN"
                    );

            long currentTime =
                    System.currentTimeMillis();

            for (Alarm alarm : openAlarms) {

                // Process only DOWN alarms
                if (!"DOWN".equalsIgnoreCase(
                        alarm.getStatus()
                )) {
                    continue;
                }

                // Process only CRITICAL alarms
                if (!"CRITICAL".equalsIgnoreCase(
                        alarm.getSeverity()
                )) {
                    continue;
                }

                long age =
                        currentTime -
                        alarm.getCreatedTime();

                if (age >= RCA_WAIT_TIME) {

                    RCATrigger trigger =
                            new RCATrigger();

                    trigger.setAlarmId(
                            alarm.getId()
                    );

                    trigger.setDeviceName(
                            alarm.getDeviceName()
                    );

                    trigger.setInterfaceName(
                            alarm.getInterfaceName()
                    );

                    trigger.setHierarchyLevel(
                            alarm.getHierarchyLevel()
                    );

                    trigger.setType(
                            alarm.getType()
                    );

                    trigger.setStatus(
                            alarm.getStatus()
                    );

                    trigger.setTimestamp(
                            alarm.getTimestamp()
                    );

                    triggerProducer.sendTrigger(
                            trigger
                    );

                    alarm.setAlarmState(
                            "RCA_SENT"
                    );

                    alarmRepository.save(
                            alarm
                    );

                    System.out.println(
                            "RCA Triggered For Alarm : "
                                    + alarm.getId()
                    );
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}