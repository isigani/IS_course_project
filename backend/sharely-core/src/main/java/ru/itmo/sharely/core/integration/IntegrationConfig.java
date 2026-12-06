package ru.itmo.sharely.core.integration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
@EnableConfigurationProperties(IntegrationProperties.class)
public class IntegrationConfig {

    private static final int SERVICE_CALL_THREADS = 4;

    @Bean
    public RestClient serviceRestClient(RestClient.Builder builder, IntegrationProperties properties) {
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(properties.connectTimeout()).build());
        requestFactory.setReadTimeout(properties.readTimeout());
        return builder.requestFactory(requestFactory).build();
    }

    @Bean(destroyMethod = "shutdownNow")
    public ExecutorService serviceCallExecutor() {
        return Executors.newFixedThreadPool(SERVICE_CALL_THREADS, runnable -> {
            Thread thread = new Thread(runnable, "service-client");
            thread.setDaemon(true);
            return thread;
        });
    }

    @Configuration
    @EnableScheduling
    @ConditionalOnProperty(name = "sharely.scheduling.enabled", havingValue = "true", matchIfMissing = true)
    static class SchedulingConfig {
    }
}
