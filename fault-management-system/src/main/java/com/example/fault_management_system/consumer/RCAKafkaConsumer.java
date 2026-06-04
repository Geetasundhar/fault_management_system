package com.example.fault_management_system.consumer;

import com.example.fault_management_system.model.Alarm;
import com.example.fault_management_system.model.Event;
import com.example.fault_management_system.model.RCAResult;
import com.example.fault_management_system.repository.AlarmRepository;
import com.example.fault_management_system.repository.EventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RCAKafkaConsumer {

    private final ObjectMapper objectMapper;

    private final EventRepository eventRepository;

    private final AlarmRepository alarmRepository;

    public RCAKafkaConsumer(
            ObjectMapper objectMapper,
            EventRepository eventRepository,
            AlarmRepository alarmRepository
    ) {
        this.objectMapper = objectMapper;
        this.eventRepository = eventRepository;
        this.alarmRepository = alarmRepository;
    }

    @KafkaListener(
            topics = "${rca.topic.name}"
    )
    public void consumeRCA(
            String message
    ) {

        try {

            RCAResult rcaResult =
                    objectMapper.readValue(
                            message,
                            RCAResult.class
                    );

            // Save RCA Event

            Event event =
                    new Event();

            event.setAlarmId(
                    rcaResult.getAlarmId()
            );

            event.setTimestamp(
                    rcaResult.getTimestamp()
            );

            event.setDeviceName(
                    rcaResult.getDeviceName()
            );

            event.setInterfaceName(
                    rcaResult.getInterfaceName()
            );

            event.setEventType(
                    "RCA_EVENT"
            );

            event.setDescription(
                    rcaResult.getDescription()
            );

            eventRepository.save(
                    event
            );

            //System.out.println("RCA Event Saved");

            // Update Alarm Description

            Optional<Alarm> optionalAlarm =
                    alarmRepository.findById(
                            rcaResult.getAlarmId()
                    );

            if (optionalAlarm.isPresent()) {

                Alarm alarm =
                        optionalAlarm.get();

                alarm.setDescription(
                        rcaResult.getDescription()
                );

                alarmRepository.save(
                        alarm
                );

                //System.out.println("Alarm Description Updated");
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}