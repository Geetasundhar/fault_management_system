package com.example.fault_management_system.queue;

import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Component
public class FaultEventQueue {

    private final BlockingQueue<String> queue =
            new LinkedBlockingQueue<>();

    // Add log into queue
    public void add(String log)
            throws InterruptedException {

        queue.put(log);
    }

    // Get log from queue
    public String get()
            throws InterruptedException {

        return queue.take();
    }

    // Queue size
    public int size() {

        return queue.size();
    }
}