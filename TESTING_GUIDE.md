# Testing Guide - REST Client Project

## Overview
This guide provides comprehensive testing instructions for the REST client project.

## Prerequisites
- Application is running on `http://localhost:8080`
- curl or Postman installed
- Internet connectivity for external API calls

## Quick Test - Verify Application is Running

```bash
curl http://localhost:8080/api/demo/health
```

Expected Response:
```json
{
  "status": "UP",
  "service": "REST Client Demo"
}
```

## Test Scenarios

### 1. Simple GET Request Test

**PowerShell:**
```powershell
curl http://localhost:8080/api/demo/test-get
```

**With Custom URL:**
```powershell
curl "http://localhost:8080/api/demo/test-get?url=https://jsonplaceholder.typicode.com/users/1"
```

**Expected:**
- Status: 200 OK
- Response contains JSON data from the API

### 2. POST Request Test

**PowerShell:**
```powershell
$body = @{
    title = "My Test Post"
    body = "This is a test post content"
    userId = 1
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/demo/test-post" `
    -Method POST `
    -ContentType "application/json" `
    -Body $body
```

**Using curl (Windows):**
```powershell
curl -X POST http://localhost:8080/api/demo/test-post `
  -H "Content-Type: application/json" `
  -d '{\"title\":\"Test\",\"body\":\"Content\",\"userId\":1}'
```

**Expected:**
- Status: 200 OK
- Response shows created post data

### 3. GET with Query Parameters Test

**PowerShell:**
```powershell
curl http://localhost:8080/api/demo/test-get-with-params
```

**Expected:**
- Status: 200 OK
- Response contains filtered posts (userId=1)

### 4. Proxy Configuration Tests

#### Configure Proxy for a Host
```powershell
curl -X POST "http://localhost:8080/api/demo/configure-proxy?targetHost=api.example.com&proxyHost=proxy.local&proxyPort=8080"
```

**Expected:**
```
Proxy configured for host: api.example.com
```

#### Remove Proxy Configuration
```powershell
curl -X DELETE "http://localhost:8080/api/demo/remove-proxy?targetHost=api.example.com"
```

**Expected:**
```
Proxy configuration removed for host: api.example.com
```

## Advanced Testing with Postman

### Collection Setup

Create a Postman collection with these requests:

#### 1. Health Check
- **Method:** GET
- **URL:** `http://localhost:8080/api/demo/health`
- **Expected:** 200 OK with status UP

#### 2. Test GET
- **Method:** GET
- **URL:** `http://localhost:8080/api/demo/test-get`
- **Query Params:**
  - key: `url`
  - value: `https://jsonplaceholder.typicode.com/posts/1`
- **Expected:** 200 OK with post data

#### 3. Test POST
- **Method:** POST
- **URL:** `http://localhost:8080/api/demo/test-post`
- **Headers:**
  - `Content-Type: application/json`
- **Body (raw JSON):**
```json
{
  "title": "Sample Post",
  "body": "This is a sample post",
  "userId": 1
}
```
- **Expected:** 200 OK with created post

#### 4. Test GET with Params
- **Method:** GET
- **URL:** `http://localhost:8080/api/demo/test-get-with-params`
- **Expected:** 200 OK with filtered posts

#### 5. Configure Proxy
- **Method:** POST
- **URL:** `http://localhost:8080/api/demo/configure-proxy`
- **Query Params:**
  - `targetHost`: `api.example.com`
  - `proxyHost`: `proxy.company.com`
  - `proxyPort`: `8080`
- **Expected:** 200 OK with confirmation message

#### 6. Remove Proxy
- **Method:** DELETE
- **URL:** `http://localhost:8080/api/demo/remove-proxy`
- **Query Params:**
  - `targetHost`: `api.example.com`
- **Expected:** 200 OK with confirmation message

## Integration Testing

### Running Usage Examples

To test comprehensive examples:

1. Open `RestClientUsageExample.java`
2. Uncomment the `@Component` annotation
3. Restart the application
4. Check console logs for example outputs

**Expected Log Output:**
```
=== Starting REST Client Usage Examples ===
--- Example 1: Simple GET Request ---
Status Code: 200 OK
Response Body: ApiResponse(id=1, title=..., body=..., userId=1)
--- Example 2: GET Request with Query Parameters ---
...
=== Completed REST Client Usage Examples ===
```

### Testing Connection Pool

**Load Test with Multiple Requests:**

```powershell
# PowerShell script to test connection pooling
1..10 | ForEach-Object {
    Start-Job -ScriptBlock {
        Invoke-RestMethod -Uri "http://localhost:8080/api/demo/test-get"
    }
}

# Wait for all jobs to complete
Get-Job | Wait-Job | Receive-Job
Get-Job | Remove-Job
```

**Expected:**
- All requests complete successfully
- Connection pool manages connections efficiently
- Check logs for connection pool activity

### Testing Timeout Configuration

**Test Connection Timeout:**

Modify `application.properties`:
```properties
rest.client.connection.timeout=1
rest.client.read.timeout=1
```

Restart and make a request:
```powershell
curl http://localhost:8080/api/demo/test-get
```

**Expected:**
- Timeout exception
- Error logged in console

**Reset to Normal:**
```properties
rest.client.connection.timeout=5000
rest.client.read.timeout=10000
```

## Unit Testing Examples

### Create Test for RestClientService

Create `RestClientServiceTest.java`:

```java
@SpringBootTest
class RestClientServiceTest {
    
    @Autowired
    private RestClientService restClientService;
    
    @Test
    void testGet() {
        String url = "https://jsonplaceholder.typicode.com/posts/1";
        ResponseEntity<String> response = restClientService.get(url, String.class, null);
        
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
    }
    
    @Test
    void testPost() {
        String url = "https://jsonplaceholder.typicode.com/posts";
        
        Map<String, Object> request = new HashMap<>();
        request.put("title", "Test");
        request.put("body", "Test body");
        request.put("userId", 1);
        
        ResponseEntity<String> response = 
            restClientService.post(url, request, String.class, null);
        
        assertNotNull(response);
        assertEquals(201, response.getStatusCode().value());
    }
}
```

**Run Tests:**
```powershell
.\mvnw.cmd test
```

## Performance Testing

### Measure Response Times

```powershell
# PowerShell script to measure response times
$times = 1..20 | ForEach-Object {
    $start = Get-Date
    Invoke-RestMethod -Uri "http://localhost:8080/api/demo/test-get"
    $end = Get-Date
    ($end - $start).TotalMilliseconds
}

$avg = ($times | Measure-Object -Average).Average
Write-Host "Average response time: $avg ms"
```

**Expected:**
- Average response time < 1000ms for external API calls
- Consistent performance across multiple requests

## Troubleshooting Tests

### Test 1: Application Not Starting

**Check:**
```powershell
# View full logs
.\mvnw.cmd spring-boot:run
```

**Common Issues:**
- Port 8080 already in use
- Missing dependencies
- Configuration errors

**Solution:**
- Change port in `application.properties`
- Run `.\mvnw.cmd clean install`
- Check error messages

### Test 2: Connection Refused

**Check:**
```powershell
# Test if application is listening
netstat -ano | findstr :8080
```

**Solution:**
- Ensure application is running
- Check firewall settings
- Verify port configuration

### Test 3: Timeout Errors

**Check Configuration:**
- Increase timeouts in `application.properties`
- Check network connectivity
- Verify external API availability

### Test 4: Proxy Errors

**Check:**
- Proxy host is reachable
- Proxy port is correct
- Proxy supports HTTP/HTTPS

**Test Proxy Connectivity:**
```powershell
Test-NetConnection -ComputerName proxy.company.com -Port 8080
```

## Validation Checklist

- [ ] Application starts successfully
- [ ] Health check returns 200 OK
- [ ] GET request works
- [ ] POST request works
- [ ] Query parameters work
- [ ] Custom headers work
- [ ] Proxy configuration works
- [ ] Proxy removal works
- [ ] Connection pooling works
- [ ] Timeout handling works
- [ ] Error handling works
- [ ] Logging is detailed
- [ ] All endpoints respond correctly
- [ ] Performance is acceptable

## Test Results Documentation

### Success Criteria

| Test Case | Expected | Status |
|-----------|----------|--------|
| Health Check | 200 OK | ✓ |
| Simple GET | 200 OK with data | ✓ |
| POST Request | 201 Created | ✓ |
| GET with Params | 200 OK filtered | ✓ |
| Configure Proxy | Success message | ✓ |
| Remove Proxy | Success message | ✓ |
| Connection Pool | Handles 10+ concurrent | ✓ |
| Timeout Handling | Exception logged | ✓ |

## Additional Testing

### Stress Testing

```powershell
# Test with 100 concurrent requests
1..100 | ForEach-Object -Parallel {
    Invoke-RestMethod -Uri "http://localhost:8080/api/demo/health"
} -ThrottleLimit 50
```

### Security Testing

- Test with invalid headers
- Test with malformed JSON
- Test with SQL injection attempts (should be sanitized)
- Test with XSS attempts (should be escaped)

### API Compatibility Testing

Test with different external APIs:
- JSONPlaceholder (default)
- GitHub API
- Any RESTful API

## Monitoring During Tests

**Watch Logs:**
```powershell
# In a separate terminal, watch the application logs
.\mvnw.cmd spring-boot:run
```

**Monitor:**
- Request/Response times
- Connection pool status
- Error messages
- Proxy routing decisions
- HTTP status codes

---

## Summary

This testing guide covers:
- ✓ Manual testing with curl
- ✓ Postman collection testing
- ✓ Integration testing
- ✓ Unit testing examples
- ✓ Performance testing
- ✓ Troubleshooting
- ✓ Validation checklist

Follow this guide to thoroughly test all components of the REST client project.
