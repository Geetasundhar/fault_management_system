package com.example.fault_management_system.producer;

import com.example.fault_management_system.model.RCAResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class RCAProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper;

    @Value("${rca.topic.name}")
    private String rcaTopic;

    public RCAProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendRCA(
            RCAResult rcaResult
    ) {

        try {

            String json =
                    objectMapper
                            .writeValueAsString(
                                    rcaResult
                            );

            kafkaTemplate.send(
                    rcaTopic,
                    json
            );

            //System.out.println("RCA Sent To Kafka : " + json);

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}