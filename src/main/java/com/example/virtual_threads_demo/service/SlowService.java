package com.example.virtual_threads_demo.service;



import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class SlowService {

    // Simulate blocking I/O (sleep) on a VTHREAD thanks to our @Async executor
    @Async
    public CompletableFuture<String> simulateBlocking(long ms) {
        try {
            Thread.sleep(ms);
            return CompletableFuture.completedFuture(
                    "Slept " + ms + " ms on " + Thread.currentThread()
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return CompletableFuture.failedFuture(e);
        }
    }
}
