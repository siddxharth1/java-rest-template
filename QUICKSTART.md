# Quick Start Guide - REST Client Project

## Overview
This guide will help you get started with the REST client project quickly.

## Prerequisites
- Java 21
- Maven 3.6+
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

## Quick Start

### 1. Build the Project
```bash
./mvnw clean install
```

### 2. Run the Application
```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## Testing the REST Client

### Option 1: Using Demo Controller Endpoints

Once the application is running, test the endpoints:

#### Health Check
```bash
curl http://localhost:8080/api/demo/health
```

#### Test GET Request
```bash
curl http://localhost:8080/api/demo/test-get
```

#### Test GET with Custom URL
```bash
curl "http://localhost:8080/api/demo/test-get?url=https://jsonplaceholder.typicode.com/users/1"
```

#### Test POST Request
```bash
curl -X POST http://localhost:8080/api/demo/test-post ^
  -H "Content-Type: application/json" ^
  -d "{\"title\":\"My Post\",\"body\":\"Post content\",\"userId\":1}"
```

#### Test GET with Query Parameters
```bash
curl http://localhost:8080/api/demo/test-get-with-params
```

#### Configure Proxy
```bash
curl -X POST "http://localhost:8080/api/demo/configure-proxy?targetHost=api.example.com&proxyHost=proxy.local&proxyPort=8080"
```

#### Remove Proxy
```bash
curl -X DELETE "http://localhost:8080/api/demo/remove-proxy?targetHost=api.example.com"
```

### Option 2: Using the Usage Examples

To run the comprehensive examples:

1. Open `RestClientUsageExample.java`
2. Uncomment the `@Component` annotation
3. Restart the application
4. The examples will run automatically on startup

### Option 3: Create Your Own Service

Create a new service that uses `RestClientService`:

```java
@Service
@RequiredArgsConstructor
public class MyApiService {
    
    private final RestClientService restClientService;
    
    public MyData fetchData() {
        String url = "https://api.example.com/data";
        ResponseEntity<MyData> response = 
            restClientService.get(url, MyData.class, null);
        return response.getBody();
    }
}
```

## Configuration

Edit `application.properties` to customize:

```properties
# Connection timeout (milliseconds)
rest.client.connection.timeout=5000

# Read timeout (milliseconds)
rest.client.read.timeout=10000

# Maximum total connections
rest.client.max.connections=100

# Maximum connections per route
rest.client.max.per.route=20

# Enable default proxy
proxy.enabled=false

# Default proxy host
proxy.host=localhost

# Default proxy port
proxy.port=8080

# Server port
server.port=8080

# Logging level
logging.level.com.example.demo=DEBUG
```

## Key Components

### 1. RestClientService
Main service for making HTTP requests. Supports:
- GET, POST, PUT, PATCH, DELETE
- Query parameters
- Custom headers
- Generic type responses

### 2. RestTemplateConfig
Configures RestTemplate with:
- Connection pooling
- Custom timeouts
- HTTP Client 5 integration
- Proxy routing

### 3. CustomProxyRouter
Manages proxy configurations:
- Per-host proxy settings
- Default proxy support
- Dynamic proxy management

## Common Use Cases

### Make a GET Request
```java
ResponseEntity<MyDto> response = 
    restClientService.get("https://api.example.com/data", MyDto.class, null);
```

### Make a POST Request
```java
MyRequest request = new MyRequest("data");
ResponseEntity<MyResponse> response = 
    restClientService.post("https://api.example.com/data", request, MyResponse.class, null);
```

### Add Custom Headers
```java
Map<String, String> headers = new HashMap<>();
headers.put("Authorization", "Bearer token");
ResponseEntity<MyDto> response = 
    restClientService.get("https://api.example.com/data", MyDto.class, headers);
```

### Configure Proxy for a Host
```java
customProxyRouter.addProxyForHost("api.example.com", "proxy.company.com", 8080);
```

## Troubleshooting

### Connection Timeout
If you get connection timeout errors, increase the timeout in `application.properties`:
```properties
rest.client.connection.timeout=10000
rest.client.read.timeout=30000
```

### SSL/TLS Issues
For HTTPS endpoints with self-signed certificates, you may need to configure SSL trust.

### Proxy Issues
Check proxy configuration and ensure the proxy is reachable:
```properties
proxy.enabled=true
proxy.host=your-proxy-host
proxy.port=your-proxy-port
```

## Next Steps

1. Explore the `ExampleApiService` for real-world usage patterns
2. Check `RestClientUsageExample` for comprehensive examples
3. Review the demo controller for API endpoint patterns
4. Customize configuration based on your needs

## Support

For issues or questions:
1. Check the README.md for detailed documentation
2. Review the code examples in the `example` package
3. Check Spring Boot and Apache HttpClient 5 documentation

## Additional Resources

- [Spring RestTemplate Documentation](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/client/RestTemplate.html)
- [Apache HttpClient 5 Documentation](https://hc.apache.org/httpcomponents-client-5.3.x/)
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
