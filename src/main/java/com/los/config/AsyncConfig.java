package com.los.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
public class AsyncConfig {

    @Value("${loan-processor.pool-size:5}")
    private int poolSize;

    @Bean(name = "loanProcessorExecutor")
    public Executor loanProcessorExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(poolSize);
        executor.setMaxPoolSize(poolSize);
        executor.setQueueCapacity(25);
        executor.setThreadNamePrefix("loan-processor-");
        executor.initialize();
        return executor;
    }
}
