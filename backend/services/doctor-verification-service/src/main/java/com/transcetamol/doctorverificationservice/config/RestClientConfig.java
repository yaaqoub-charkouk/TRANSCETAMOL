package com.transcetamol.doctorverificationservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient userServiceRestClient(ServiceIntegrationProperties properties) {
        return RestClient.builder().baseUrl(properties.getUserServiceUri()).build();
    }

    @Bean
    public RestClient fileServiceRestClient(ServiceIntegrationProperties properties) {
        return RestClient.builder().baseUrl(properties.getFileServiceUri())
                .requestFactory(fileRequestFactory()).build();
    }

    @Bean
    public RestClient fileTokenRestClient() {
        return RestClient.builder().requestFactory(fileRequestFactory()).build();
    }

    private SimpleClientHttpRequestFactory fileRequestFactory() {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(5000);
        return factory;
    }

    @Bean
    public RestClient outboundRestClient() {
        return RestClient.builder().requestFactory(fileRequestFactory()).build();
    }

}
