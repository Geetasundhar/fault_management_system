package com.example.fault_management_system.scheduler;

import com.example.fault_management_system.queue.FaultEventQueue;
import com.example.fault_management_system.service.FaultProcessingService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class QueueScheduler {

    private final FaultEventQueue faultEventQueue;

    private final FaultProcessingService faultProcessingService;

    private final ExecutorService workerPool =
            Executors.newFixedThreadPool(3);

    private final ScheduledExecutorService statsScheduler =
            Executors.newSingleThreadScheduledExecutor();

    private final AtomicLong totalProcessed =
            new AtomicLong(0);

    private final AtomicLong lastWindowProcessed =
            new AtomicLong(0);

    public QueueScheduler(
            FaultEventQueue faultEventQueue,
            FaultProcessingService faultProcessingService
    ) {
        this.faultEventQueue = faultEventQueue;
        this.faultProcessingService = faultProcessingService;
    }

    @PostConstruct
    public void startProcessing() {

        System.out.println(
                "\n================================="
        );

        System.out.println(
                "STARTING QUEUE PROCESSING"
        );

        System.out.println(
                "Worker Threads : 3"
        );

        System.out.println(
                "=================================\n"
        );

        // Start Worker Threads
        for (int i = 0; i < 3; i++) {

            workerPool.submit(() -> {

                while (true) {

                    try {

                        String log =
                                faultEventQueue.get();

                        faultProcessingService.process(
                                log
                        );

                        long currentCount =
                                totalProcessed.incrementAndGet();

                        
                        if (currentCount % 1000 == 0) {

                            System.out.println(
                                    "Processed Records : "
                                            + currentCount
                            );
                        }

                    } catch (Exception e) {

                        e.printStackTrace();
                    }
                }
            });
        }

        // Performance Report Every 20 Seconds
        statsScheduler.scheduleAtFixedRate(() -> {

            long currentTotal =
                    totalProcessed.get();

            long processedInWindow =
                    currentTotal -
                    lastWindowProcessed.get();

            lastWindowProcessed.set(
                    currentTotal
            );

            System.out.println(
                    "\n================================="
            );

            System.out.println(
                    "PERFORMANCE REPORT"
            );

            System.out.println(
                    "Processed Last 20 Sec : "
                            + processedInWindow
            );

            System.out.println(
                    "Total Processed : "
                            + currentTotal
            );

            System.out.println(
                    "Current Queue Size : "
                            + faultEventQueue.size()
            );

            System.out.println(
                    "Active Worker Threads : 3"
            );

            System.out.println(
                    "=================================\n"
            );

        }, 20, 20, TimeUnit.SECONDS);
    }
}