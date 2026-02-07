package com.example.demo.controller;

import com.example.demo.client.RestClientService;
import com.example.demo.proxy.CustomProxyRouter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Sample controller to demonstrate REST client usage
 */
@Slf4j
@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
public class DemoController {

    private final RestClientService restClientService;
    private final CustomProxyRouter customProxyRouter;

    /**
     * Demo endpoint to test GET request
     */
    @GetMapping("/test-get")
    public ResponseEntity<String> testGet(@RequestParam(required = false) String url) {
        if (url == null) {
            url = "https://jsonplaceholder.typicode.com/posts/1";
        }

        try {
            ResponseEntity<String> response = restClientService.get(url, String.class, null);
            return ResponseEntity.ok("Response received: " + response.getBody());
        } catch (Exception e) {
            log.error("Error in test-get: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    /**
     * Demo endpoint to test POST request
     */
    @PostMapping("/test-post")
    public ResponseEntity<String> testPost(@RequestBody Map<String, Object> requestBody) {
        String url = "https://jsonplaceholder.typicode.com/posts";

        try {
            ResponseEntity<String> response = restClientService.post(url, requestBody, String.class, null);
            return ResponseEntity.ok("Response received: " + response.getBody());
        } catch (Exception e) {
            log.error("Error in test-post: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    /**
     * Demo endpoint to test GET request with query parameters
     */
    @GetMapping("/test-get-with-params")
    public ResponseEntity<String> testGetWithParams() {
        String url = "https://jsonplaceholder.typicode.com/posts";
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("userId", "1");

        try {
            ResponseEntity<String> response = restClientService.getWithParams(url, queryParams, String.class, null);
            return ResponseEntity.ok("Response received: " + response.getBody());
        } catch (Exception e) {
            log.error("Error in test-get-with-params: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    /**
     * Configure proxy for a specific host
     */
    @PostMapping("/configure-proxy")
    public ResponseEntity<String> configureProxy(
            @RequestParam String targetHost,
            @RequestParam String proxyHost,
            @RequestParam int proxyPort) {

        try {
            customProxyRouter.addProxyForHost(targetHost, proxyHost, proxyPort);
            return ResponseEntity.ok("Proxy configured for host: " + targetHost);
        } catch (Exception e) {
            log.error("Error configuring proxy: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    /**
     * Remove proxy configuration for a host
     */
    @DeleteMapping("/remove-proxy")
    public ResponseEntity<String> removeProxy(@RequestParam String targetHost) {
        try {
            customProxyRouter.removeProxyForHost(targetHost);
            return ResponseEntity.ok("Proxy configuration removed for host: " + targetHost);
        } catch (Exception e) {
            log.error("Error removing proxy: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "REST Client Demo");
        return ResponseEntity.ok(response);
    }
}
