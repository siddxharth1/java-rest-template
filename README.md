# REST Client Demo Project

This is a Spring Boot project demonstrating REST client implementation with custom configuration, proxy routing, and comprehensive HTTP client functionality.

## Features

- **RestTemplate Configuration**: Custom configured RestTemplate with connection pooling and timeout settings
- **REST Client Service**: Comprehensive service supporting all HTTP methods (GET, POST, PUT, PATCH, DELETE)
- **Custom Proxy Router**: Dynamic proxy routing based on target host
- **Demo Controller**: Sample endpoints to demonstrate REST client usage

## Project Structure

```
src/main/java/com/example/demo/
├── DemoApplication.java                 # Main Spring Boot application
├── client/
│   └── RestClientService.java          # REST client service with HTTP methods
├── config/
│   └── RestTemplateConfig.java         # RestTemplate configuration with connection pooling
├── controller/
│   └── DemoController.java             # Demo controller with sample endpoints
├── dto/
│   ├── ApiRequest.java                 # Sample request DTO
│   └── ApiResponse.java                # Sample response DTO
└── proxy/
    └── CustomProxyRouter.java          # Custom HTTP proxy router
```

## Configuration

The application can be configured via `application.properties`:

```properties
# REST Client Configuration
rest.client.connection.timeout=5000      # Connection timeout in milliseconds
rest.client.read.timeout=10000           # Read timeout in milliseconds
rest.client.max.connections=100          # Maximum total connections
rest.client.max.per.route=20             # Maximum connections per route

# Proxy Configuration
proxy.enabled=false                      # Enable/disable default proxy
proxy.host=localhost                     # Default proxy host
proxy.port=8080                          # Default proxy port
```

## Components

### 1. RestTemplateConfig

Configures RestTemplate with:
- Connection pooling (PoolingHttpClientConnectionManager)
- Custom timeout settings
- HTTP Client 5 integration

### 2. RestClientService

Provides methods for:
- **GET**: Simple GET requests and GET with query parameters
- **POST**: POST requests with request body
- **PUT**: PUT requests with request body
- **PATCH**: PATCH requests with request body
- **DELETE**: DELETE requests
- Support for custom headers
- Generic type support for complex response types

### 3. CustomProxyRouter

Features:
- Dynamic proxy configuration per host
- Default proxy support
- Route determination based on target
- HTTPS/HTTP support

### 4. DemoController

Sample endpoints:
- `/api/demo/health` - Health check
- `/api/demo/test-get` - Test GET request
- `/api/demo/test-post` - Test POST request
- `/api/demo/test-get-with-params` - Test GET with query parameters
- `/api/demo/configure-proxy` - Configure proxy for a host
- `/api/demo/remove-proxy` - Remove proxy configuration

## Usage Examples

### 1. Simple GET Request

```java
@Autowired
private RestClientService restClientService;

public void exampleGet() {
    String url = "https://api.example.com/data";
    ResponseEntity<String> response = restClientService.get(url, String.class, null);
    System.out.println(response.getBody());
}
```

### 2. POST Request with Body

```java
public void examplePost() {
    String url = "https://api.example.com/data";
    Map<String, Object> requestBody = new HashMap<>();
    requestBody.put("name", "John");
    requestBody.put("age", 30);
    
    ResponseEntity<String> response = restClientService.post(url, requestBody, String.class, null);
    System.out.println(response.getBody());
}
```

### 3. GET with Query Parameters

```java
public void exampleGetWithParams() {
    String url = "https://api.example.com/search";
    Map<String, String> queryParams = new HashMap<>();
    queryParams.put("q", "spring boot");
    queryParams.put("page", "1");
    
    ResponseEntity<String> response = restClientService.getWithParams(url, queryParams, String.class, null);
    System.out.println(response.getBody());
}
```

### 4. Configure Custom Proxy

```java
@Autowired
private CustomProxyRouter customProxyRouter;

public void configureProxy() {
    customProxyRouter.addProxyForHost("api.example.com", "proxy.company.com", 8080);
}
```

### 5. Using Custom Headers

```java
public void exampleWithHeaders() {
    String url = "https://api.example.com/data";
    Map<String, String> headers = new HashMap<>();
    headers.put("Authorization", "Bearer token123");
    headers.put("X-Custom-Header", "custom-value");
    
    ResponseEntity<String> response = restClientService.get(url, String.class, headers);
    System.out.println(response.getBody());
}
```

## Building and Running

### Build the project:
```bash
./mvnw clean install
```

### Run the application:
```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## Testing the Endpoints

### Test GET request:
```bash
curl http://localhost:8080/api/demo/test-get
```

### Test POST request:
```bash
curl -X POST http://localhost:8080/api/demo/test-post \
  -H "Content-Type: application/json" \
  -d '{"title":"Test","body":"Test body","userId":1}'
```

### Configure proxy:
```bash
curl -X POST "http://localhost:8080/api/demo/configure-proxy?targetHost=api.example.com&proxyHost=proxy.local&proxyPort=8080"
```

### Health check:
```bash
curl http://localhost:8080/api/demo/health
```

## Dependencies

- Spring Boot 3.5.10
- Spring Web
- Apache HttpClient 5
- Lombok
- Spring Boot Starter Test

## Requirements

- Java 21
- Maven 3.6+

## License

This is a demo project for educational purposes.
