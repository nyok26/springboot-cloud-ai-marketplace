package com.cloudmarketplace.order_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {
        // Menggunakan JdkClientHttpRequestFactory agar mendukung HTTP PATCH
        return new RestTemplate(new JdkClientHttpRequestFactory());
    }
}