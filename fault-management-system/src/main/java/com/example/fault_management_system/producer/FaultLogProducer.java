package com.example.fault_management_system.producer;

import com.example.fault_management_system.queue.FaultEventQueue;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
public class FaultLogProducer {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private FaultEventQueue faultEventQueue;

    private static final String TOPIC = "fault-topic";

    @PostConstruct
    public void startSending() {

        Executors.newSingleThreadScheduledExecutor()
                .scheduleWithFixedDelay(() -> {

                    try {

                        
                        if (faultEventQueue.size() == 0) {

                            System.out.println(
                                    "\n================================="
                            );

                            System.out.println(
                                    "QUEUE EMPTY"
                            );

                            System.out.println(
                                    "SENDING NEXT BATCH TO KAFKA"
                            );

                            System.out.println(
                                    "=================================\n"
                            );

                            sendLogs();
                        }

                    } catch (Exception e) {

                        e.printStackTrace();
                    }

                }, 0, 20, TimeUnit.SECONDS);
    }

    public void sendLogs() {

        try {

            InputStream is = getClass()
                    .getClassLoader()
                    .getResourceAsStream("faultlogs.csv");

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(is)
                    );

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.replace("\"", "").trim();

                if (line.isEmpty()) {
                    continue;
                }

                kafkaTemplate.send(TOPIC, line);
            }

            System.out.println(
                    "Batch Successfully Sent To Kafka"
            );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}