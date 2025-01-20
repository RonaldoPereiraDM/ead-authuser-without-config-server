package com.ead.authuser.configs;

import org.springframework.boot.web.client.ClientHttpRequestFactorySettings;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import static java.time.Duration.ofMillis;
import static org.springframework.boot.web.client.ClientHttpRequestFactories.get;
import static org.springframework.boot.web.client.ClientHttpRequestFactorySettings.DEFAULTS;
import static org.springframework.web.client.RestClient.builder;

@Configuration
public class RestClientConfig {

    private static final int TIMEOUT = 5000;

    @LoadBalanced
    @Bean
    RestClient.Builder restClientBuilder() {
        return builder().requestFactory(requestFactory());
    }

    ClientHttpRequestFactory requestFactory() {
        ClientHttpRequestFactorySettings settings = DEFAULTS
                .withConnectTimeout(ofMillis(TIMEOUT))
                .withReadTimeout(ofMillis(TIMEOUT));
        return get(settings);
    }

}