package com.transcetamol.doctorverificationservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient userServiceRestClient(ServiceIntegrationProperties properties) {
        return RestClient.builder().baseUrl(properties.getUserServiceUri()).build();
    }

    @Bean
    public RestClient fileServiceRestClient(ServiceIntegrationProperties properties) {
        return RestClient.builder().baseUrl(properties.getFileServiceUri()).build();
    }

    @Bean
    public RestClient outboundRestClient() {
        return RestClient.builder().build();
    }
}