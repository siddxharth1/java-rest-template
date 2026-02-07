package com.example.demo.service;

import com.example.demo.client.RestClientService;
import com.example.demo.dto.ApiRequest;
import com.example.demo.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Example service demonstrating how to use RestClientService
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExampleApiService {

    private final RestClientService restClientService;

    private static final String BASE_URL = "https://jsonplaceholder.typicode.com";

    /**
     * Fetch a single post by ID
     */
    public ApiResponse getPostById(Integer id) {
        String url = BASE_URL + "/posts/" + id;
        ResponseEntity<ApiResponse> response = restClientService.get(url, ApiResponse.class, null);
        return response.getBody();
    }

    /**
     * Fetch all posts
     */
    public List<ApiResponse> getAllPosts() {
        String url = BASE_URL + "/posts";
        ParameterizedTypeReference<List<ApiResponse>> typeRef = new ParameterizedTypeReference<>() {};
        ResponseEntity<List<ApiResponse>> response = restClientService.getGeneric(url, typeRef, null);
        return response.getBody();
    }

    /**
     * Fetch posts by user ID
     */
    public List<ApiResponse> getPostsByUserId(Integer userId) {
        String url = BASE_URL + "/posts";
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("userId", userId.toString());

        ParameterizedTypeReference<List<ApiResponse>> typeRef = new ParameterizedTypeReference<>() {};
        ResponseEntity<List<ApiResponse>> response =
            restClientService.getGeneric(url + "?userId=" + userId, typeRef, null);
        return response.getBody();
    }

    /**
     * Create a new post
     */
    public ApiResponse createPost(ApiRequest request) {
        String url = BASE_URL + "/posts";
        ResponseEntity<ApiResponse> response =
            restClientService.post(url, request, ApiResponse.class, null);
        return response.getBody();
    }

    /**
     * Update an existing post
     */
    public ApiResponse updatePost(Integer id, ApiRequest request) {
        String url = BASE_URL + "/posts/" + id;
        ResponseEntity<ApiResponse> response =
            restClientService.put(url, request, ApiResponse.class, null);
        return response.getBody();
    }

    /**
     * Partially update a post
     */
    public ApiResponse patchPost(Integer id, Map<String, Object> updates) {
        String url = BASE_URL + "/posts/" + id;
        ResponseEntity<ApiResponse> response =
            restClientService.patch(url, updates, ApiResponse.class, null);
        return response.getBody();
    }

    /**
     * Delete a post
     */
    public void deletePost(Integer id) {
        String url = BASE_URL + "/posts/" + id;
        restClientService.delete(url, Void.class, null);
        log.info("Post {} deleted successfully", id);
    }

    /**
     * Example with custom headers (e.g., for authentication)
     */
    public ApiResponse getPostWithAuth(Integer id, String authToken) {
        String url = BASE_URL + "/posts/" + id;

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + authToken);
        headers.put("X-Custom-Header", "custom-value");

        ResponseEntity<ApiResponse> response =
            restClientService.get(url, ApiResponse.class, headers);
        return response.getBody();
    }
}
