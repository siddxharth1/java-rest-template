package com.example.demo.config;

import com.example.demo.proxy.CustomProxyRouter;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.util.Timeout;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration class for RestTemplate with custom timeout and connection pool settings
 */
@Configuration
public class RestTemplateConfig {

    @Value("${rest.client.connection.timeout:5000}")
    private int connectionTimeout;

    @Value("${rest.client.read.timeout:10000}")
    private int readTimeout;

    @Value("${rest.client.max.connections:100}")
    private int maxConnections;

    @Value("${rest.client.max.per.route:20}")
    private int maxPerRoute;

    /**
     * Creates a pooling connection manager for HTTP connections
     */
    @Bean
    public PoolingHttpClientConnectionManager poolingHttpClientConnectionManager() {
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
        connectionManager.setMaxTotal(maxConnections);
        connectionManager.setDefaultMaxPerRoute(maxPerRoute);
        return connectionManager;
    }

    /**
     * Creates request configuration with timeout settings
     */
    @Bean
    public RequestConfig requestConfig() {
        return RequestConfig.custom()
                .setConnectionRequestTimeout(Timeout.ofMilliseconds(connectionTimeout))
                .setResponseTimeout(Timeout.ofMilliseconds(readTimeout))
                .build();
    }

    /**
     * Creates HTTP client with custom configuration and proxy router
     */
    @Bean
    public HttpClient httpClient(PoolingHttpClientConnectionManager connectionManager,
                                  RequestConfig requestConfig,
                                  CustomProxyRouter customProxyRouter) {
        return HttpClientBuilder.create()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(requestConfig)
                .setRoutePlanner(customProxyRouter)
                .build();
    }

    /**
     * Creates RestTemplate bean with custom HTTP client
     */
    @Bean
    public RestTemplate restTemplate(HttpClient httpClient) {
        HttpComponentsClientHttpRequestFactory requestFactory =
                new HttpComponentsClientHttpRequestFactory(httpClient);
        return new RestTemplate(requestFactory);
    }
}
