# REST Client Architecture

## Component Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                     Application Layer                           │
│  ┌──────────────────┐  ┌──────────────────┐                    │
│  │ DemoController   │  │ ExampleApiService│                    │
│  └────────┬─────────┘  └─────────┬────────┘                    │
│           │                      │                              │
│           └──────────┬───────────┘                              │
└───────────────────────┼──────────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────────┐
│                   Service Layer                                 │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │              RestClientService                           │  │
│  │  • get()              • post()                          │  │
│  │  • getWithParams()    • put()                           │  │
│  │  • getGeneric()       • patch()                         │  │
│  │  • delete()                                             │  │
│  └──────────────────────┬───────────────────────────────────┘  │
└─────────────────────────┼───────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────────┐
│                 Configuration Layer                             │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │           RestTemplateConfig                            │   │
│  │  • RestTemplate Bean                                    │   │
│  │  • HttpClient Configuration                             │   │
│  │  • Connection Pool Management                           │   │
│  │  • Timeout Configuration                                │   │
│  └──────────────────────┬──────────────────────────────────┘   │
└─────────────────────────┼───────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────────┐
│              HTTP Client Layer                                  │
│  ┌─────────────────┐  ┌──────────────────────────────────┐    │
│  │  RestTemplate   │  │    CustomProxyRouter             │    │
│  │                 ├──┤  • Per-host proxy config         │    │
│  │  • HTTP methods │  │  • Default proxy support         │    │
│  │  • Error handle │  │  • Dynamic routing               │    │
│  └────────┬────────┘  └──────────────┬───────────────────┘    │
└───────────┼────────────────────────────┼────────────────────────┘
            │                            │
            └────────────┬───────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│              Apache HttpClient 5                                │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  • Connection Manager (Pooling)                          │  │
│  │  • Request Config (Timeouts)                             │  │
│  │  • Route Planner (Proxy)                                 │  │
│  └──────────────────────┬───────────────────────────────────┘  │
└─────────────────────────┼───────────────────────────────────────┘
                          │
                          ▼
                  ┌───────────────┐
                  │  External API │
                  └───────────────┘
```

## Request Flow

### Simple GET Request Flow

```
1. Client Code
   └─> RestClientService.get(url, Class, headers)
       └─> Create HttpHeaders
           └─> Create HttpEntity
               └─> RestTemplate.exchange()
                   └─> HttpClient.execute()
                       └─> CustomProxyRouter.determineProxy()
                           └─> Get connection from pool
                               └─> Make HTTP request
                                   └─> Return ResponseEntity
```

### POST Request with Proxy Flow

```
1. Client Code
   └─> RestClientService.post(url, body, Class, headers)
       └─> Create HttpHeaders
           └─> Create HttpEntity with body
               └─> RestTemplate.exchange()
                   └─> HttpClient.execute()
                       └─> CustomProxyRouter.determineProxy()
                           ├─> Check per-host proxy config
                           ├─> Check default proxy config
                           └─> Return proxy (or null)
                               └─> Route through proxy (if configured)
                                   └─> Get connection from pool
                                       └─> Make HTTP POST request
                                           └─> Return ResponseEntity
```

## Configuration Flow

```
Application Startup
│
├─> Load application.properties
│   ├─> rest.client.connection.timeout
│   ├─> rest.client.read.timeout
│   ├─> rest.client.max.connections
│   ├─> rest.client.max.per.route
│   ├─> proxy.enabled
│   ├─> proxy.host
│   └─> proxy.port
│
├─> RestTemplateConfig initialization
│   ├─> Create PoolingHttpClientConnectionManager
│   │   ├─> setMaxTotal(max.connections)
│   │   └─> setDefaultMaxPerRoute(max.per.route)
│   │
│   ├─> Create RequestConfig
│   │   ├─> setConnectionRequestTimeout(connection.timeout)
│   │   └─> setResponseTimeout(read.timeout)
│   │
│   ├─> Create CustomProxyRouter
│   │   └─> Initialize with proxy config
│   │
│   ├─> Create HttpClient
│   │   ├─> setConnectionManager()
│   │   ├─> setDefaultRequestConfig()
│   │   └─> setRoutePlanner(CustomProxyRouter)
│   │
│   └─> Create RestTemplate
│       └─> new HttpComponentsClientHttpRequestFactory(HttpClient)
│
└─> RestClientService initialization
    └─> Inject RestTemplate
```

## Proxy Routing Decision Tree

```
Incoming Request
│
├─> CustomProxyRouter.determineProxy(target)
    │
    ├─> Check hostProxyMap for target host
    │   ├─> Found? ──> Return custom proxy
    │   └─> Not found? ──> Continue
    │
    ├─> Check proxy.enabled
    │   ├─> true? ──> Return default proxy (proxy.host:proxy.port)
    │   └─> false? ──> Continue
    │
    └─> Return null (no proxy)
```

## Connection Pool Management

```
┌────────────────────────────────────────┐
│  PoolingHttpClientConnectionManager    │
│                                        │
│  Max Total: 100 connections            │
│  Max Per Route: 20 connections         │
│                                        │
│  ┌──────────────────────────────────┐ │
│  │  Route 1: api.example.com        │ │
│  │  └─ [●][●][○][○][○] (2/20)      │ │
│  ├──────────────────────────────────┤ │
│  │  Route 2: api.other.com          │ │
│  │  └─ [●][●][●][○][○] (3/20)      │ │
│  ├──────────────────────────────────┤ │
│  │  Route 3: ...                    │ │
│  │  └─ [○][○][○][○][○] (0/20)      │ │
│  └──────────────────────────────────┘ │
│                                        │
│  ● = Active connection                │
│  ○ = Available slot                   │
└────────────────────────────────────────┘
```

## Component Interactions

### Making a Request

```
┌──────────────┐
│ Your Service │
└──────┬───────┘
       │ 1. Call REST method
       ▼
┌──────────────────┐
│RestClientService │
└──────┬───────────┘
       │ 2. Prepare request
       ▼
┌──────────────┐
│ RestTemplate │
└──────┬───────┘
       │ 3. Execute via HttpClient
       ▼
┌──────────────┐    4. Determine route    ┌──────────────────┐
│  HttpClient  │◄────────────────────────►│CustomProxyRouter │
└──────┬───────┘                          └──────────────────┘
       │ 5. Get connection
       ▼
┌────────────────────────────┐
│ ConnectionManager (Pool)   │
└──────┬─────────────────────┘
       │ 6. Make HTTP request
       ▼
┌──────────────┐
│ External API │
└──────────────┘
```

### Dynamic Proxy Configuration

```
┌─────────────────┐
│ DemoController  │
└────────┬────────┘
         │ POST /configure-proxy
         ▼
┌──────────────────┐
│CustomProxyRouter │
│                  │
│ addProxyForHost()│
│      │           │
│      ├─> hostProxyMap.put(host, proxy)
│      └─> log "Proxy configured"
│                  │
└──────────────────┘
         │
         │ Next request to configured host
         ▼
┌──────────────────┐
│ determineProxy() │
│      │           │
│      ├─> Check hostProxyMap
│      ├─> Found custom proxy
│      └─> Return custom proxy
│                  │
└──────────────────┘
```

## Error Handling Flow

```
Request Execution
│
├─> Connection Timeout?
│   └─> RestClientException
│       └─> Logged and thrown
│
├─> Read Timeout?
│   └─> RestClientException
│       └─> Logged and thrown
│
├─> HTTP Error (4xx, 5xx)?
│   └─> RestClientException
│       └─> Logged and thrown
│
└─> Success
    └─> Return ResponseEntity
```

## Key Design Patterns

1. **Dependency Injection**: All components use constructor injection
2. **Configuration Pattern**: Centralized configuration via @Configuration
3. **Strategy Pattern**: CustomProxyRouter for routing strategies
4. **Template Method**: RestTemplate for HTTP operations
5. **Factory Pattern**: Bean creation in configuration classes
6. **Builder Pattern**: DTOs use Lombok @Builder

## Performance Optimizations

1. **Connection Pooling**: Reuse HTTP connections
2. **Configurable Pool Size**: max.connections and max.per.route
3. **Timeout Management**: Prevent hanging connections
4. **Proxy Caching**: Store proxy configurations in memory
5. **Efficient Logging**: DEBUG level for detailed traces

---

This architecture provides a robust, scalable, and maintainable REST client solution.
