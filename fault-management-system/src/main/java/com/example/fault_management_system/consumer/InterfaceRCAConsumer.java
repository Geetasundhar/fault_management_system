package com.example.fault_management_system.consumer;

import com.example.fault_management_system.model.RCATrigger;
import com.example.fault_management_system.model.RCAResult;
import com.example.fault_management_system.producer.RCAProducer;
import com.example.fault_management_system.service.InterfaceRCAService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class InterfaceRCAConsumer {

    private final ObjectMapper objectMapper;

    private final InterfaceRCAService interfaceRCAService;

    private final RCAProducer rcaProducer;

    public InterfaceRCAConsumer(
            ObjectMapper objectMapper,
            InterfaceRCAService interfaceRCAService,
            RCAProducer rcaProducer
    ) {
        this.objectMapper = objectMapper;
        this.interfaceRCAService = interfaceRCAService;
        this.rcaProducer = rcaProducer;
    }

    @KafkaListener(
            topics = "${rca.trigger.topic.name}",
            groupId = "interface-rca-group"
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

            if (!"INTERFACE".equalsIgnoreCase(
                    trigger.getType()
            )) {

                return;
            }

            RCAResult result =
                    interfaceRCAService
                            .generateRCA(
                                    trigger
                            );

            rcaProducer.sendRCA(
                    result
            );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}