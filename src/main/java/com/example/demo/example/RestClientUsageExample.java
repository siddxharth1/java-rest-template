package com.example.demo.example;

import com.example.demo.client.RestClientService;
import com.example.demo.dto.ApiRequest;
import com.example.demo.dto.ApiResponse;
import com.example.demo.proxy.CustomProxyRouter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Example usage of REST client components
 * This class demonstrates how to use RestClientService and CustomProxyRouter
 *
 * Note: Uncomment @Component to run these examples on application startup
 */
// @Component  // Uncomment to enable automatic execution on startup
public class RestClientUsageExample implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(RestClientUsageExample.class);

    private final RestClientService restClientService;
    private final CustomProxyRouter customProxyRouter;

    public RestClientUsageExample(RestClientService restClientService,
                                  CustomProxyRouter customProxyRouter) {
        this.restClientService = restClientService;
        this.customProxyRouter = customProxyRouter;
    }

    @Override
    public void run(String... args) {
        log.info("=== Starting REST Client Usage Examples ===");

        // Example 1: Simple GET request
        simpleGetExample();

        // Example 2: GET request with query parameters
        getWithParamsExample();

        // Example 3: POST request
        postExample();

        // Example 4: PUT request
        putExample();

        // Example 5: DELETE request
        deleteExample();

        // Example 6: Custom headers
        customHeadersExample();

        // Example 7: Proxy configuration
        proxyConfigExample();

        log.info("=== Completed REST Client Usage Examples ===");
    }

    /**
     * Example 1: Simple GET request
     */
    private void simpleGetExample() {
        try {
            log.info("\n--- Example 1: Simple GET Request ---");
            String url = "https://jsonplaceholder.typicode.com/posts/1";

            ResponseEntity<ApiResponse> response = restClientService.get(url, ApiResponse.class, null);

            log.info("Status Code: {}", response.getStatusCode());
            log.info("Response Body: {}", response.getBody());
        } catch (Exception e) {
            log.error("Error in simpleGetExample: {}", e.getMessage());
        }
    }

    /**
     * Example 2: GET request with query parameters
     */
    private void getWithParamsExample() {
        try {
            log.info("\n--- Example 2: GET Request with Query Parameters ---");
            String url = "https://jsonplaceholder.typicode.com/posts";

            Map<String, String> queryParams = new HashMap<>();
            queryParams.put("userId", "1");
            queryParams.put("_limit", "3");

            ResponseEntity<String> response = restClientService.getWithParams(
                url, queryParams, String.class, null
            );

            log.info("Status Code: {}", response.getStatusCode());
            log.info("Response Body: {}", response.getBody());
        } catch (Exception e) {
            log.error("Error in getWithParamsExample: {}", e.getMessage());
        }
    }

    /**
     * Example 3: POST request
     */
    private void postExample() {
        try {
            log.info("\n--- Example 3: POST Request ---");
            String url = "https://jsonplaceholder.typicode.com/posts";

            ApiRequest request = ApiRequest.builder()
                .title("Sample Post")
                .body("This is a sample post created using REST client")
                .userId(1)
                .build();

            ResponseEntity<ApiResponse> response = restClientService.post(
                url, request, ApiResponse.class, null
            );

            log.info("Status Code: {}", response.getStatusCode());
            log.info("Created Resource: {}", response.getBody());
        } catch (Exception e) {
            log.error("Error in postExample: {}", e.getMessage());
        }
    }

    /**
     * Example 4: PUT request
     */
    private void putExample() {
        try {
            log.info("\n--- Example 4: PUT Request ---");
            String url = "https://jsonplaceholder.typicode.com/posts/1";

            ApiRequest request = ApiRequest.builder()
                .title("Updated Post")
                .body("This post has been updated")
                .userId(1)
                .build();

            ResponseEntity<ApiResponse> response = restClientService.put(
                url, request, ApiResponse.class, null
            );

            log.info("Status Code: {}", response.getStatusCode());
            log.info("Updated Resource: {}", response.getBody());
        } catch (Exception e) {
            log.error("Error in putExample: {}", e.getMessage());
        }
    }

    /**
     * Example 5: DELETE request
     */
    private void deleteExample() {
        try {
            log.info("\n--- Example 5: DELETE Request ---");
            String url = "https://jsonplaceholder.typicode.com/posts/1";

            ResponseEntity<Void> response = restClientService.delete(url, Void.class, null);

            log.info("Status Code: {}", response.getStatusCode());
            log.info("Delete successful");
        } catch (Exception e) {
            log.error("Error in deleteExample: {}", e.getMessage());
        }
    }

    /**
     * Example 6: Request with custom headers
     */
    private void customHeadersExample() {
        try {
            log.info("\n--- Example 6: Request with Custom Headers ---");
            String url = "https://jsonplaceholder.typicode.com/posts/1";

            Map<String, String> headers = new HashMap<>();
            headers.put("Authorization", "Bearer sample-token-123");
            headers.put("X-Custom-Header", "custom-value");
            headers.put("X-Request-ID", "req-" + System.currentTimeMillis());

            ResponseEntity<ApiResponse> response = restClientService.get(
                url, ApiResponse.class, headers
            );

            log.info("Status Code: {}", response.getStatusCode());
            log.info("Response Headers: {}", response.getHeaders());
        } catch (Exception e) {
            log.error("Error in customHeadersExample: {}", e.getMessage());
        }
    }

    /**
     * Example 7: Proxy configuration
     */
    private void proxyConfigExample() {
        try {
            log.info("\n--- Example 7: Proxy Configuration ---");

            // Add custom proxy for a specific host
            customProxyRouter.addProxyForHost("api.example.com", "proxy.company.com", 8080);
            log.info("Added proxy for api.example.com");

            // Check proxy configuration
            log.info("Proxy for api.example.com: {}",
                customProxyRouter.getProxyForHost("api.example.com"));

            // Get all proxy mappings
            log.info("All proxy mappings: {}", customProxyRouter.getAllProxyMappings());

            // Remove proxy
            customProxyRouter.removeProxyForHost("api.example.com");
            log.info("Removed proxy for api.example.com");

            // Check if proxy is enabled globally
            log.info("Global proxy enabled: {}", customProxyRouter.isProxyEnabled());
        } catch (Exception e) {
            log.error("Error in proxyConfigExample: {}", e.getMessage());
        }
    }
}
