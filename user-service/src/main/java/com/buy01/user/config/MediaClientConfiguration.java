package com.buy01.user.config;

import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Scope;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
class MediaClientConfiguration {

    // Eureka must reach its configured URL before service discovery is available.
    @Bean
    @Primary
    @Scope("prototype")
    RestClient.Builder directClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    @LoadBalanced
    RestClient.Builder mediaClientBuilder() {
        var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        var requests = new JdkClientHttpRequestFactory(client);
        requests.setReadTimeout(Duration.ofSeconds(20));
        return RestClient.builder().requestFactory(requests).baseUrl("http://media-service");
    }

    @Bean
    RestClient productRestClient(@LoadBalanced RestClient.Builder builder) {
        return builder.clone().baseUrl("http://product-service").build();
    }

    @Bean
    RestClient mediaRestClient(@LoadBalanced RestClient.Builder builder) {
        return builder.build();
    }
}
