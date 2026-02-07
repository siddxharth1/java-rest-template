package com.example.demo.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Map;

/**
 * REST client service for making HTTP requests
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RestClientService {

    private final RestTemplate restTemplate;

    /**
     * Perform a GET request
     *
     * @param url The target URL
     * @param responseType The expected response type class
     * @param headers Optional headers
     * @return Response entity
     */
    public <T> ResponseEntity<T> get(String url, Class<T> responseType, Map<String, String> headers) {
        try {
            HttpHeaders httpHeaders = createHeaders(headers);
            HttpEntity<?> entity = new HttpEntity<>(httpHeaders);

            log.info("GET request to: {}", url);
            ResponseEntity<T> response = restTemplate.exchange(url, HttpMethod.GET, entity, responseType);
            log.info("GET response status: {}", response.getStatusCode());

            return response;
        } catch (RestClientException e) {
            log.error("Error during GET request to {}: {}", url, e.getMessage());
            throw e;
        }
    }

    /**
     * Perform a GET request with query parameters
     *
     * @param url The base URL
     * @param queryParams Query parameters
     * @param responseType The expected response type class
     * @param headers Optional headers
     * @return Response entity
     */
    public <T> ResponseEntity<T> getWithParams(String url, Map<String, String> queryParams,
                                               Class<T> responseType, Map<String, String> headers) {
        try {
            UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url);
            if (queryParams != null) {
                queryParams.forEach(builder::queryParam);
            }

            URI uri = builder.build().toUri();
            return get(uri.toString(), responseType, headers);
        } catch (RestClientException e) {
            log.error("Error during GET request with params to {}: {}", url, e.getMessage());
            throw e;
        }
    }

    /**
     * Perform a POST request
     *
     * @param url The target URL
     * @param requestBody The request body
     * @param responseType The expected response type class
     * @param headers Optional headers
     * @return Response entity
     */
    public <T, R> ResponseEntity<R> post(String url, T requestBody, Class<R> responseType,
                                         Map<String, String> headers) {
        try {
            HttpHeaders httpHeaders = createHeaders(headers);
            HttpEntity<T> entity = new HttpEntity<>(requestBody, httpHeaders);

            log.info("POST request to: {}", url);
            ResponseEntity<R> response = restTemplate.exchange(url, HttpMethod.POST, entity, responseType);
            log.info("POST response status: {}", response.getStatusCode());

            return response;
        } catch (RestClientException e) {
            log.error("Error during POST request to {}: {}", url, e.getMessage());
            throw e;
        }
    }

    /**
     * Perform a PUT request
     *
     * @param url The target URL
     * @param requestBody The request body
     * @param responseType The expected response type class
     * @param headers Optional headers
     * @return Response entity
     */
    public <T, R> ResponseEntity<R> put(String url, T requestBody, Class<R> responseType,
                                        Map<String, String> headers) {
        try {
            HttpHeaders httpHeaders = createHeaders(headers);
            HttpEntity<T> entity = new HttpEntity<>(requestBody, httpHeaders);

            log.info("PUT request to: {}", url);
            ResponseEntity<R> response = restTemplate.exchange(url, HttpMethod.PUT, entity, responseType);
            log.info("PUT response status: {}", response.getStatusCode());

            return response;
        } catch (RestClientException e) {
            log.error("Error during PUT request to {}: {}", url, e.getMessage());
            throw e;
        }
    }

    /**
     * Perform a DELETE request
     *
     * @param url The target URL
     * @param responseType The expected response type class
     * @param headers Optional headers
     * @return Response entity
     */
    public <T> ResponseEntity<T> delete(String url, Class<T> responseType, Map<String, String> headers) {
        try {
            HttpHeaders httpHeaders = createHeaders(headers);
            HttpEntity<?> entity = new HttpEntity<>(httpHeaders);

            log.info("DELETE request to: {}", url);
            ResponseEntity<T> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, responseType);
            log.info("DELETE response status: {}", response.getStatusCode());

            return response;
        } catch (RestClientException e) {
            log.error("Error during DELETE request to {}: {}", url, e.getMessage());
            throw e;
        }
    }

    /**
     * Perform a PATCH request
     *
     * @param url The target URL
     * @param requestBody The request body
     * @param responseType The expected response type class
     * @param headers Optional headers
     * @return Response entity
     */
    public <T, R> ResponseEntity<R> patch(String url, T requestBody, Class<R> responseType,
                                          Map<String, String> headers) {
        try {
            HttpHeaders httpHeaders = createHeaders(headers);
            HttpEntity<T> entity = new HttpEntity<>(requestBody, httpHeaders);

            log.info("PATCH request to: {}", url);
            ResponseEntity<R> response = restTemplate.exchange(url, HttpMethod.PATCH, entity, responseType);
            log.info("PATCH response status: {}", response.getStatusCode());

            return response;
        } catch (RestClientException e) {
            log.error("Error during PATCH request to {}: {}", url, e.getMessage());
            throw e;
        }
    }

    /**
     * Perform a GET request with generic type support
     *
     * @param url The target URL
     * @param responseType The parameterized type reference
     * @param headers Optional headers
     * @return Response entity
     */
    public <T> ResponseEntity<T> getGeneric(String url, ParameterizedTypeReference<T> responseType,
                                            Map<String, String> headers) {
        try {
            HttpHeaders httpHeaders = createHeaders(headers);
            HttpEntity<?> entity = new HttpEntity<>(httpHeaders);

            log.info("GET request (generic) to: {}", url);
            ResponseEntity<T> response = restTemplate.exchange(url, HttpMethod.GET, entity, responseType);
            log.info("GET response status: {}", response.getStatusCode());

            return response;
        } catch (RestClientException e) {
            log.error("Error during GET request (generic) to {}: {}", url, e.getMessage());
            throw e;
        }
    }

    /**
     * Create HTTP headers from a map
     *
     * @param headersMap Map of header key-value pairs
     * @return HttpHeaders object
     */
    private HttpHeaders createHeaders(Map<String, String> headersMap) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        if (headersMap != null && !headersMap.isEmpty()) {
            headersMap.forEach(headers::set);
        }

        return headers;
    }

    /**
     * Get the underlying RestTemplate instance
     *
     * @return RestTemplate instance
     */
    public RestTemplate getRestTemplate() {
        return restTemplate;
    }
}
