package com.example.fault_management_system.consumer;

import com.example.fault_management_system.queue.FaultEventQueue;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaLogConsumer {

    private final FaultEventQueue faultEventQueue;

    public KafkaLogConsumer(FaultEventQueue faultEventQueue) {

        this.faultEventQueue = faultEventQueue;
    }

    @KafkaListener(
            topics = "${topic.name}"
    )
    public void consume(String log) {

        try {

            System.out.println(
                    Thread.currentThread().getName()
                    + " Consumed : "
                    + log
            );

            faultEventQueue.add(log);

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}