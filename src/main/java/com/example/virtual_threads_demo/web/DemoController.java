package com.example.virtual_threads_demo.web;




import com.example.virtual_threads_demo.service.SlowService;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.StructuredTaskScope;

@RestController
@RequestMapping("/api")
public class DemoController {

    private final SlowService slow;

    public DemoController(SlowService slow) {
        this.slow = slow;
    }

    // Shows the current (virtual) thread
    @GetMapping("/hello")
    public String hello() {
        return "Hello at " + Instant.now() + " on " + Thread.currentThread();
    }

    // Offload blocking work to a virtual thread via @Async
    @GetMapping("/sleep")
    public CompletableFuture<String> sleep(@RequestParam(defaultValue = "1000") long ms) {
        return slow.simulateBlocking(ms);
    }

    // Java 21 Structured Concurrency: run multiple blocking tasks in parallel on VTHREADs
    @GetMapping("/aggregate")
    public String aggregate() throws Exception {
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            var t1 = scope.fork(() -> slowIo(500));  // each fork uses its own VTHREAD
            var t2 = scope.fork(() -> slowIo(700));
            scope.join().throwIfFailed();
            return "Results: %s | %s (on %s)".formatted(t1.get(), t2.get(), Thread.currentThread());
        }
    }

    private String slowIo(long ms) {
        try {
            Thread.sleep(ms); // pretend JDBC/file/http blocking call
            return "slept " + ms + "ms on " + Thread.currentThread();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}
