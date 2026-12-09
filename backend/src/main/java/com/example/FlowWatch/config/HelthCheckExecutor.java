package com.example.FlowWatch.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Configuration
public class HelthCheckExecutor {
    @Bean(destroyMethod = "shutdown")
    public ExecutorService healthCheckExecutor() {
        return new ThreadPoolExecutor(
                5,                      // Maximum worker threads
                5,                      // Core worker threads
                0L,
                TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(100), // Maximum queued tasks
                new ThreadPoolExecutor.AbortPolicy()
        );
    }
}
