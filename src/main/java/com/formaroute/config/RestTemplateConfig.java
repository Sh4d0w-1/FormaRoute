package com.formaroute.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {
    
    @Value("${openrouteservice.api.timeout:5000}")
    private int openRouteServiceTimeout;
    
    @Value("${nominatim.api.timeout:3000}")
    private int nominatimTimeout;
    
    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        // Utiliser le timeout le plus long pour être sûr
        int timeout = Math.max(openRouteServiceTimeout, nominatimTimeout);
        factory.setConnectTimeout(timeout);
        factory.setReadTimeout(timeout * 2); // Read timeout = 2x connect timeout
        return new RestTemplate(factory);
    }
}

