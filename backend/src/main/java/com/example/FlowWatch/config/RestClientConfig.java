package com.example.FlowWatch.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class RestClientConfig {
    @Bean
    public RestClient restClient(){
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

        // Maximum time to establish a connection
        factory.setConnectTimeout(Duration.ofSeconds(2));
        // Maximum time to wait for response data
        factory.setReadTimeout(Duration.ofSeconds(3));
        return RestClient.builder().requestFactory(factory).build();
    }
}
