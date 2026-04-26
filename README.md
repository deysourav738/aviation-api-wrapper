# Aviation API Wrapper

Production-oriented Java/Spring Boot microservice that wraps the [AviationWeather Data API](https://aviationweather.gov/data/api/) for airport lookups by ICAO code.

## What It Does

- Exposes `GET /api/v1/airports/{icao}`
- Validates ICAO input before calling the upstream API
- Fetches airport details from `https://aviationweather.gov/api/data/airport`
- Returns a clean, stable response contract decoupled from the upstream schema
- Handles transient upstream failures with retries and a circuit breaker
- Adds basic observability through health endpoints, metrics readiness, structured error payloads, and request IDs
- Uses a short in-memory cache to reduce upstream pressure and improve latency for repeated lookups

## Tech Stack

- Java 21
- Spring Boot 3.3
- Spring WebFlux `WebClient`
- Resilience4j
- Caffeine cache
- Springdoc OpenAPI
- Spring Boot Actuator
- JUnit 5 + WireMock

## API

### Request

```http
GET /api/v1/airports/KJFK
```

### Example Response

```json
{
  "icao": "KJFK",
  "iata": "JFK",
  "faa": "JFK",
  "name": "NEW YORK/JOHN F KENNEDY INTL",
  "city": "NEW YORK",
  "state": "NY",
  "country": "US",
  "latitude": 40.6399,
  "longitude": -73.7787,
  "elevationFt": 4,
  "magneticDeclination": "13W",
  "source": "FAA",
  "type": "ARP",
  "hasTower": true,
  "runways": [
    {
      "identifier": "04L/22R",
      "dimension": "12079x200",
      "surface": "C"
    }
  ]
}
```

### Error Response

```json
{
  "timestamp": "2026-04-26T04:00:00Z",
  "status": 503,
  "code": "UPSTREAM_UNAVAILABLE",
  "message": "Airport data provider is temporarily unavailable",
  "path": "/api/v1/airports/KJFK",
  "requestId": "18d4aa76-76cf-4af6-b6a7-0e1ef8d61e30"
}
```

## Architecture

The service is intentionally small, but the structure is production-shaped:

- `controller`: external HTTP API and validation
- `service`: lookup orchestration and caching
- `provider`: provider abstraction and AviationWeather adapter
- `domain`: stable internal airport model
- `support`: exception mapping, error responses, request correlation

This keeps the business-facing API contract independent from the AviationWeather response schema. If a second provider is added later, it can implement `AirportDataProvider` without changing the controller or service layers.

## Resilience and Operational Decisions

- `WebClient` with explicit connect/read/write timeouts
- Custom `User-Agent` because the AviationWeather docs request one
- Retry for transient upstream failures
- Circuit breaker to stop repeatedly hammering an unhealthy upstream
- Cache for repeated lookups to reduce latency and upstream load
- Request ID propagation via `X-Request-Id`
- Actuator endpoints for health and metrics readiness

## Assumptions

- Only airport lookup by ICAO is in scope.
- The upstream airport endpoint returns either a JSON array with one matching airport or an empty result for no match.
- Returning a simplified response contract is preferable to passing through raw upstream payloads.
- A short local cache is acceptable because airport metadata changes infrequently and the upstream is rate limited.

## Running Locally

The project targets Java 21. On this machine the default `java` command points to Java 8, so use a Java 21+ `JAVA_HOME`.

Example with the Homebrew OpenJDK installation already present:

```bash
export JAVA_HOME=/opt/homebrew/Cellar/openjdk/25.0.2/libexec/openjdk.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
mvn spring-boot:run
```

The service starts on `http://localhost:8080`.

OpenAPI:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Actuator:

- Health: `http://localhost:8080/actuator/health`
- Metrics: `http://localhost:8080/actuator/metrics`

## Running Tests

```bash
export JAVA_HOME=/opt/homebrew/Cellar/openjdk/25.0.2/libexec/openjdk.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
mvn test
```

The integration tests use WireMock to simulate the AviationWeather API and cover:

- successful airport lookup
- empty upstream result mapped to `404`
- invalid ICAO validation mapped to `400`

## Docker

```bash
docker build -t aviation-api-wrapper .
docker run --rm -p 8080:8080 aviation-api-wrapper
```

## AI Usage

AI assistance was used to accelerate boilerplate generation and structure exploration. All generated content was reviewed, adapted, and verified against the assignment requirements and the live AviationWeather airport response format before being committed into the solution.
