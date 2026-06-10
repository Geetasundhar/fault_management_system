package com.example.fault_management_system.consumer;

import com.example.fault_management_system.model.RCATrigger;
import com.example.fault_management_system.model.RCAResult;
import com.example.fault_management_system.producer.RCAProducer;
import com.example.fault_management_system.service.DeviceRCAService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DeviceRCAConsumer {

    private final ObjectMapper objectMapper;

    private final DeviceRCAService deviceRCAService;

    private final RCAProducer rcaProducer;

    public DeviceRCAConsumer(
            ObjectMapper objectMapper,
            DeviceRCAService deviceRCAService,
            RCAProducer rcaProducer
    ) {
        this.objectMapper = objectMapper;
        this.deviceRCAService = deviceRCAService;
        this.rcaProducer = rcaProducer;
    }

    @KafkaListener(
            topics = "${rca.trigger.topic.name}",
            groupId = "device-rca-group"
    )
    public void consume(
            String message
    ) {

        try {

            RCATrigger trigger =
                    objectMapper.readValue(
                            message,
                            RCATrigger.class
                    );

            if (!"DEVICE".equalsIgnoreCase(
                    trigger.getType()
            )) {

                return;
            }

            String rootCause =
                    deviceRCAService.findRootCause(
                            trigger
                    );

            RCAResult result =
                    new RCAResult();

            result.setAlarmId(
                    trigger.getAlarmId()
            );

            result.setDeviceName(
                    trigger.getDeviceName()
            );

            result.setTimestamp(
                    trigger.getTimestamp()
            );

            result.setDescription(
                    rootCause
            );

            rcaProducer.sendRCA(
                    result
            );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}