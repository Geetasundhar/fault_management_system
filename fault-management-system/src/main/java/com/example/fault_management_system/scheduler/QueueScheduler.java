package com.example.fault_management_system.scheduler;

import com.example.fault_management_system.queue.FaultEventQueue;
import com.example.fault_management_system.service.FaultProcessingService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@Component
public class QueueScheduler {

    // One Scheduler Thread
    private final ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(1);

    // 3 Worker Threads
    private final ExecutorService workerPool =
            Executors.newFixedThreadPool(3);

    private final FaultEventQueue faultEventQueue;

    // Only service call
    private final FaultProcessingService faultProcessingService;

    private static final int BATCH_SIZE = 10000;

    public QueueScheduler(
            FaultEventQueue faultEventQueue,
            FaultProcessingService faultProcessingService
    ) {
        this.faultEventQueue = faultEventQueue;
        this.faultProcessingService = faultProcessingService;
    }

    @PostConstruct
    public void startScheduler() {
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                // Wait until 10k logs available
                if (faultEventQueue.size() < BATCH_SIZE) {
                    return;
                }

                System.out.println("\n=================================");

                System.out.println("PROCESSING NEW BATCH");

                System.out.println("=================================");

                long startTime = System.currentTimeMillis();

                List<String> batchLogs = new ArrayList<>();

                // Take 10k logs from queue
                for (int i = 0; i < BATCH_SIZE; i++) {

                    String log =
                            faultEventQueue.get();

                    if (log != null) {

                        batchLogs.add(log);
                    }
                }

                CountDownLatch latch = new CountDownLatch(batchLogs.size());

                // Multi-thread processing
                for (String log : batchLogs) {

                    workerPool.submit(() -> {
                        try {
                            // Only send log to service
                            faultProcessingService.process(log);

                        } catch (Exception e) {

                            e.printStackTrace();

                        } finally {

                            latch.countDown();
                        }
                    });
                }

                // Wait until all workers finish
                latch.await();

                long endTime = System.currentTimeMillis();

                long totalTime = endTime - startTime;

                System.out.println( "\n=================================");

                System.out.println("BATCH PROCESSING COMPLETED");

                System.out.println("Processed Records : " + batchLogs.size());

                System.out.println("Processing Time : "+ totalTime + " ms");

                System.out.println("Remaining Queue Size : "+ faultEventQueue.size());

                System.out.println( "=================================\n");

            } catch (Exception e) {

                e.printStackTrace();
            }

        }, 0, 20, TimeUnit.MILLISECONDS);
    }
}