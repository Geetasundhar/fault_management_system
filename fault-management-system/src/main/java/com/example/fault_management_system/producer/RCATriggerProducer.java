package com.example.fault_management_system.producer;

import com.example.fault_management_system.model.RCATrigger;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class RCATriggerProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper;

    @Value("${rca.trigger.topic.name}")
    private String triggerTopic;

    public RCATriggerProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendTrigger(
            RCATrigger trigger
    ) {

        try {

            String json =
                    objectMapper.writeValueAsString(
                            trigger
                    );

            kafkaTemplate.send(
                    triggerTopic,
                    json
            );

            System.out.println(
                    "RCA Trigger Sent : "
                            + trigger.getAlarmId()
            );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}