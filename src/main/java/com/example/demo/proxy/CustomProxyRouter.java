package com.example.demo.proxy;

import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.impl.routing.DefaultRoutePlanner;
import org.apache.hc.core5.http.HttpException;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.http.protocol.HttpContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Custom HTTP proxy router that routes requests through different proxies based on target host
 */
@Slf4j
@Component
public class CustomProxyRouter extends DefaultRoutePlanner {

    @Value("${proxy.enabled:false}")
    private boolean proxyEnabled;

    @Value("${proxy.host:localhost}")
    private String proxyHost;

    @Value("${proxy.port:8080}")
    private int proxyPort;

    // Map to store custom proxy configurations for specific hosts
    private final Map<String, HttpHost> hostProxyMap = new HashMap<>();

    public CustomProxyRouter() {
        super(null);
    }

    /**
     * Add a custom proxy for a specific host
     *
     * @param targetHost The target host to route through proxy
     * @param proxyHost The proxy hostname
     * @param proxyPort The proxy port
     */
    public void addProxyForHost(String targetHost, String proxyHost, int proxyPort) {
        HttpHost proxy = new HttpHost(proxyHost, proxyPort);
        hostProxyMap.put(targetHost, proxy);
        log.info("Added proxy {} for host {}", proxy, targetHost);
    }

    /**
     * Remove proxy configuration for a specific host
     *
     * @param targetHost The target host
     */
    public void removeProxyForHost(String targetHost) {
        HttpHost removed = hostProxyMap.remove(targetHost);
        if (removed != null) {
            log.info("Removed proxy configuration for host {}", targetHost);
        }
    }

    /**
     * Determine the route for the request, applying proxy if configured
     */
    @Override
    protected HttpHost determineProxy(HttpHost target, HttpContext context) throws HttpException {
        // Check if a specific proxy is configured for this host
        String targetHostName = target.getHostName();

        if (hostProxyMap.containsKey(targetHostName)) {
            HttpHost customProxy = hostProxyMap.get(targetHostName);
            log.debug("Using custom proxy {} for target {}", customProxy, target);
            return customProxy;
        }

        // Use default proxy if enabled
        if (proxyEnabled) {
            HttpHost defaultProxy = new HttpHost(proxyHost, proxyPort);
            log.debug("Using default proxy {} for target {}", defaultProxy, target);
            return defaultProxy;
        }

        // No proxy
        log.debug("No proxy configured for target {}", target);
        return null;
    }

    /**
     * Clear all custom proxy configurations
     */
    public void clearAllProxies() {
        hostProxyMap.clear();
        log.info("Cleared all custom proxy configurations");
    }

    /**
     * Get current proxy configuration for a host
     */
    public HttpHost getProxyForHost(String targetHost) {
        return hostProxyMap.get(targetHost);
    }

    /**
     * Check if proxy is enabled
     */
    public boolean isProxyEnabled() {
        return proxyEnabled;
    }

    /**
     * Get all configured custom proxies
     */
    public Map<String, HttpHost> getAllProxyMappings() {
        return new HashMap<>(hostProxyMap);
    }
}
