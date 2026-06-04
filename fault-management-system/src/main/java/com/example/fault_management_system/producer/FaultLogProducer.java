package com.example.fault_management_system.producer;

import com.example.fault_management_system.model.Inventory;
import com.example.fault_management_system.parser.RegexLogParser;
import com.example.fault_management_system.queue.FaultEventQueue;
import jakarta.annotation.PostConstruct;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
public class FaultLogProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    private final RegexLogParser regexLogParser;

    private final FaultEventQueue faultEventQueue;

    private static final String TOPIC = "fault-topic";

    private static final long SUPPRESSION_TIME = 10_000;

    private final ConcurrentHashMap<String, Long>
            suppressionCache =
            new ConcurrentHashMap<>();

    public FaultLogProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            RegexLogParser regexLogParser,
            FaultEventQueue faultEventQueue
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.regexLogParser = regexLogParser;
        this.faultEventQueue = faultEventQueue;
    }

    @PostConstruct
    public void startSending() {

        Executors.newSingleThreadScheduledExecutor()
                .scheduleWithFixedDelay(() -> {

                    try {

                        int queueSize =
                                faultEventQueue.size();

                        if (queueSize <= 1000) {

                            System.out.println(
                                    "\n================================="
                            );

                            System.out.println(
                                    "QUEUE LOW : " + queueSize
                            );

                            System.out.println(
                                    "STARTING NEW FILE INGESTION"
                            );

                            System.out.println(
                                    "Run Time : "
                                            + LocalDateTime.now()
                            );

                            System.out.println(
                                    "=================================\n"
                            );

                            suppressionCache.clear();

                            sendLogs();

                        } else {

                            System.out.println(
                                    "Queue Healthy : "
                                            + queueSize
                            );
                        }

                    } catch (Exception e) {

                        e.printStackTrace();
                    }

                }, 0, 10, TimeUnit.SECONDS);
    }

    public void sendLogs() {

        long sentCount = 0;

        long suppressedCount = 0;

        try {

            InputStream is =
                    getClass()
                            .getClassLoader()
                            .getResourceAsStream(
                                    "fault1.csv"
                            );

            if (is == null) {

                System.out.println(
                        "fault1.csv not found!"
                );

                return;
            }

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(is)
                    );

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.replace("\t", ", ");

                line = line.replace("\"", "")
                           .trim();

                if (line.isEmpty()) {
                    continue;
                }

                Inventory inventory =
                        regexLogParser.parse(line);

                if (inventory == null) {
                    continue;
                }

                String key =
                        inventory.getDeviceName()
                                + "-"
                                + inventory.getInterfaceName();

                long currentTime =
                        System.currentTimeMillis();

                Long lastSeen =
                        suppressionCache.get(key);

                if (lastSeen != null &&
                        currentTime - lastSeen
                                < SUPPRESSION_TIME) {

                    suppressedCount++;

                    continue;
                }

                suppressionCache.put(
                        key,
                        currentTime
                );

                kafkaTemplate.send(
                        TOPIC,
                        line
                );

                sentCount++;

                if (sentCount % 1000 == 0) {

                    System.out.println(
                            "Sent Records : "
                                    + sentCount
                    );
                }
            }

            reader.close();

            System.out.println(
                    "\n================================="
            );

            System.out.println(
                    "FILE PROCESSING COMPLETED"
            );

            System.out.println(
                    "Sent Records : "
                            + sentCount
            );

            System.out.println(
                    "Suppressed Records : "
                            + suppressedCount
            );

            System.out.println(
                    "Current Queue Size : "
                            + faultEventQueue.size()
            );

            System.out.println(
                    "=================================\n"
            );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}