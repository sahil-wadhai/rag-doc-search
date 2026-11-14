package com.sahil.rag_doc_search.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class ThreadPoolConfig {
    @Bean(name = "cpuHeavyExecutor")
    public ExecutorService cpuHeavyExecutor() {
        // Automatically scales platform threads to matches the system's physical CPU cores
        int cores = Runtime.getRuntime().availableProcessors();
        return Executors.newFixedThreadPool(cores);
    }
}
