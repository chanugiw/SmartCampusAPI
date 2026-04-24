# Smart Campus Sensor & Room Management API
### 5COSC022W Client-Server Architectures — Coursework 2025/26

A JAX-RS RESTful web service for managing campus **Rooms** and **Sensors** as part of the University's Smart Campus initiative. Built with Jersey 2.40 and deployed as a WAR to Apache Tomcat.

---

## API Design Overview

The API follows RESTful architectural principles with a logical resource hierarchy:

```
/api/v1                            ← Discovery (HATEOAS entry point)
/api/v1/rooms                      ← Room collection
/api/v1/rooms/{roomId}             ← Individual room
/api/v1/sensors                    ← Sensor collection (filterable by ?type=)
/api/v1/sensors/{sensorId}         ← Individual sensor
/api/v1/sensors/{sensorId}/readings ← Reading history (sub-resource)
```

**Key design decisions:**
- All state is held in thread-safe `ConcurrentHashMap` / `CopyOnWriteArrayList` via a singleton `InMemoryStore`
- Every error returns a structured JSON body — no raw stack traces are ever exposed
- Exception mappers cover: 404, 409, 415, 422, 403, 500
- A `ContainerRequestFilter` + `ContainerResponseFilter` provides request/response logging

---

## Technology Stack

| Component | Technology |
|---|---|
| Framework | JAX-RS (Jakarta RESTful Web Services) via Jersey 2.40 |
| Deployment | WAR → Apache Tomcat 9.x |
| Build | Apache Maven 3.x |
| Java | Java 11 |
| JSON | Jackson (via `jersey-media-json-jackson`) |
| Database | None — in-memory `ConcurrentHashMap` |

---

## How to Build and Deploy

### Prerequisites
- Java 11+
- Maven 3.6+
- Apache Tomcat 9.x

### Step 1 — Build the WAR
```bash
mvn clean package -DskipTests
```
This produces `target/smart-campus-api.war`.

### Step 2 — Deploy to Tomcat
Copy the WAR into Tomcat's webapps directory:
```bash
cp target/smart-campus-api.war /path/to/tomcat/webapps/
```
Start Tomcat:
```bash
/path/to/tomcat/bin/startup.sh      # Linux/Mac
/path/to/tomcat/bin/startup.bat     # Windows
```

### Step 3 — Verify
Open your browser or send a GET request to:
```
http://localhost:8080/smart-campus-api/api/v1
```
> ⚠️ Note: `http://localhost:8080/smart-campus-api/` (without `/api/v1`) will return a 404 — this is expected. Always use the full path `/api/v1` to access the API.

Expected: JSON object with API metadata and resource links.

---

## Sample curl Commands

### 1. Discovery — GET /api/v1
```bash
curl -X GET http://localhost:8080/smart-campus-api/api/v1 \
  -H "Accept: application/json"
```

### 2. Create a Room — POST /api/v1/rooms
```bash
curl -X POST http://localhost:8080/smart-campus-api/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"name": "Library Quiet Study", "capacity": 50}'
```

### 3. Register a Sensor — POST /api/v1/sensors
```bash
curl -X POST http://localhost:8080/smart-campus-api/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"type": "CO2", "roomId": "<roomId-from-step-2>", "status": "ACTIVE"}'
```

### 4. Filter Sensors by Type — GET /api/v1/sensors?type=CO2
```bash
curl -X GET "http://localhost:8080/smart-campus-api/api/v1/sensors?type=CO2" \
  -H "Accept: application/json"
```

### 5. Post a Sensor Reading — POST /api/v1/sensors/{id}/readings
```bash
curl -X POST http://localhost:8080/smart-campus-api/api/v1/sensors/<sensorId>/readings \
  -H "Content-Type: application/json" \
  -d '{"value": 412.5}'
```

### 6. Get Reading History — GET /api/v1/sensors/{id}/readings
```bash
curl -X GET http://localhost:8080/smart-campus-api/api/v1/sensors/<sensorId>/readings \
  -H "Accept: application/json"
```

### 7. Delete a Room with Sensors (expect 409)
```bash
curl -X DELETE http://localhost:8080/smart-campus-api/api/v1/rooms/<roomId-with-sensors>
```

### 8. Post to MAINTENANCE sensor (expect 403)
```bash
# First set sensor status to MAINTENANCE by registering one with that status, then:
curl -X POST http://localhost:8080/smart-campus-api/api/v1/sensors/<maintenanceSensorId>/readings \
  -H "Content-Type: application/json" \
  -d '{"value": 99.9}'
```

---

## Conceptual Report — Question Answers

### Part 1.1 — JAX-RS Resource Lifecycle
By default, JAX-RS creates a **new resource class instance for every incoming HTTP request** (request-scoped). This means any instance variables declared inside a resource class are not shared between requests and are discarded after the response is sent.

This design has a direct impact on in-memory data management: if state (e.g. a `HashMap` of rooms) were stored as an instance variable inside `RoomResource`, it would be created fresh for each request and all previously stored data would be lost. To prevent this, shared mutable state must live in a **singleton** outside the resource classes. This project uses `InMemoryStore`, a singleton with `ConcurrentHashMap` and `CopyOnWriteArrayList` structures. These are thread-safe collections that allow multiple concurrent requests to read and write data without race conditions or data corruption.

### Part 1.2 — HATEOAS
HATEOAS (Hypermedia as the Engine of Application State) means embedding navigation links inside API responses so clients can discover available actions without relying on external documentation. For example, a response that creates a room also returns the URI where that room can be fetched or deleted. This benefits client developers because: (1) the API becomes self-documenting — clients do not need to hard-code or guess URLs; (2) the server can evolve URL structures without breaking clients, since clients follow links rather than constructing them; (3) it reduces the risk of integration errors caused by stale documentation.

### Part 2.1 — ID-only vs Full Object in List Responses
Returning only IDs (`["id1", "id2"]`) minimises payload size and is faster over low-bandwidth connections, but forces the client to make N additional requests to retrieve the details of each resource — an "N+1 request" problem. Returning full objects in the list response increases payload size but eliminates those round trips, reducing latency for clients that need the data immediately. For this API, returning full Room objects in `GET /rooms` is the correct choice because campus management systems typically need name, capacity, and sensor assignments all at once.

### Part 2.2 — DELETE Idempotency
Yes, `DELETE /rooms/{id}` is idempotent in this implementation. The first call removes the room and returns `204 No Content`. Any subsequent call for the same ID finds `null` in the store and also returns `204 No Content`. The observable outcome — the resource does not exist — is identical for every call. This complies with RFC 9110, which defines idempotency as producing the same server state regardless of how many times the operation is applied.

### Part 3.1 — @Consumes and Content-Type Mismatches
`@Consumes(MediaType.APPLICATION_JSON)` tells Jersey that the POST method only accepts `application/json` request bodies. If a client sends `Content-Type: text/plain` or `Content-Type: application/xml`, Jersey cannot find a matching method and automatically throws a `NotSupportedException`. This is mapped by `NotSupportedExceptionMapper` to **HTTP 415 Unsupported Media Type** with a JSON error body. Without the mapper, Jersey would return a default HTML error page, leaking internal framework information.

### Part 3.2 — @QueryParam vs Path Segment for Filtering
Using `@QueryParam("type")` for filtering (`GET /sensors?type=CO2`) is superior to a path segment (`GET /sensors/type/CO2`) for several reasons: (1) Query parameters are semantically correct for filtering — they narrow a view of an existing collection without implying a new resource hierarchy. (2) Multiple filters can be combined naturally (`?type=CO2&status=ACTIVE`). (3) The canonical collection URL `/sensors` remains clean and consistent. (4) Path segments are appropriate for identifying specific resources (e.g. `/sensors/{id}`), not for search criteria. The path segment approach would also break REST conventions by conflating "resource identity" with "search parameters".

### Part 4.1 — Sub-Resource Locator Pattern
The sub-resource locator pattern delegates handling of a URL subtree to a separate class. In `SensorResource`, the method annotated `@Path("/{id}/readings")` (with no HTTP method annotation) returns a new `SensorReadingResource` instance. JAX-RS then dispatches `GET` and `POST` on that sub-path to the returned object. This benefits large APIs by: (1) keeping each class focused on one concern — `SensorResource` manages sensors, `SensorReadingResource` manages readings; (2) enabling sub-resource classes to be unit-tested independently; (3) preventing a single "god controller" class that grows unmaintainably large as new nested paths are added.

### Part 5.2 — 422 vs 404 for Missing Reference
When a client POSTs a sensor with a `roomId` that does not exist, returning **404 Not Found** would be misleading because the request URI (`/api/v1/sensors`) was found correctly. The problem is inside the request payload — the JSON body references a resource (`roomId`) that does not exist. **422 Unprocessable Entity** is semantically accurate: the server understood the request structure and content type, but could not process it because of a failed semantic constraint (a broken foreign key reference). 404 is a routing error; 422 is a data integrity error.

### Part 5.4 — Cybersecurity Risks of Exposing Stack Traces
Exposing raw Java stack traces to API consumers reveals: (1) **Internal class and package names** — attackers learn the application's internal structure and can search for known vulnerabilities in those libraries; (2) **Library names and version numbers** — an attacker can match these against public CVE databases to find exploitable vulnerabilities; (3) **File system paths** — the server's directory structure is exposed, aiding further attacks; (4) **Application logic and code flow** — attackers can craft inputs that trigger specific code paths. The global `ExceptionMapper<Throwable>` prevents all of this by logging the full detail server-side while returning only a generic message to the client.

### Part 5.5 — JAX-RS Filters vs Manual Logging
Using a JAX-RS filter for logging is superior to inserting `Logger.info()` into every resource method because: (1) **DRY principle** — one filter applies to all endpoints with zero duplication; (2) **Automatic coverage** — new resources added in the future are automatically logged without any code change; (3) **Separation of concerns** — resource methods contain only business logic; logging is an infrastructure concern handled at the framework level; (4) **Consistency** — log format is uniform across all endpoints; (5) **Maintainability** — changing the log format requires editing one class, not dozens of resource methods.

---

## Project Structure

```
src/
└── main/
    ├── java/com/university/
    │   ├── RestConfig.java                          # JAX-RS Application (@ApplicationPath)
    │   ├── models/
    │   │   ├── Room.java
    │   │   ├── Sensor.java
    │   │   ├── SensorReading.java
    │   │   └── ApiError.java
    │   ├── resources/
    │   │   ├── DiscoveryResource.java               # GET /api/v1
    │   │   ├── RoomResource.java                    # /api/v1/rooms
    │   │   ├── SensorResource.java                  # /api/v1/sensors
    │   │   └── SensorReadingResource.java           # sub-resource /readings
    │   ├── store/
    │   │   └── InMemoryStore.java                   # Thread-safe singleton store
    │   ├── exceptions/
    │   │   ├── RoomNotEmptyException.java
    │   │   ├── LinkedResourceNotFoundException.java
    │   │   └── SensorUnavailableException.java
    │   ├── exceptions/mappers/
    │   │   ├── RoomNotEmptyExceptionMapper.java      # 409
    │   │   ├── LinkedResourceNotFoundExceptionMapper.java # 422
    │   │   ├── SensorUnavailableExceptionMapper.java # 403
    │   │   ├── NotFoundExceptionMapper.java          # 404
    │   │   ├── NotSupportedExceptionMapper.java      # 415
    │   │   └── GlobalThrowableExceptionMapper.java   # 500
    │   └── filters/
    │       └── LoggingFilter.java                   # Request & response logging
    └── webapp/WEB-INF/
        └── web.xml                                  # Tomcat servlet configuration
```
