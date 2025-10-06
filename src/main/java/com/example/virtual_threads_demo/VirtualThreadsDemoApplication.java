package com.example.virtual_threads_demo;



import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@EnableAsync
@SpringBootApplication
public class VirtualThreadsDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(VirtualThreadsDemoApplication.class, args);
    }

    // A single, shared virtual-thread-per-task executor for the app
    @Bean(destroyMethod = "shutdown")
    public ExecutorService virtualThreadExecutorService() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }

    // Expose it for Spring’s @Async machinery (Spring will adapt it automatically)
    @Bean(name = "taskExecutor")
    public Executor taskExecutor(ExecutorService virtualThreadExecutorService) {
        return virtualThreadExecutorService;
    }
}

