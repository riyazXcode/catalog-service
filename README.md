# catalog-service

ShopWave product catalog REST API. Java 17 / Spring Boot 3.3, port 8080.

Stateless by design — the catalog lives in memory, which makes this the
service to scale horizontally in Module 12.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| GET | `/` | Service info, version, pod name, product count |
| GET | `/healthz` | Liveness probe |
| GET | `/ready` | Readiness probe |
| GET | `/api/products` | All products |
| GET | `/api/products?category=audio` | Filter by category |
| GET | `/api/products/search?q=monitor` | Keyword search |
| GET | `/api/products/{sku}` | Single product, 404 if unknown |
| GET | `/api/categories` | Distinct category list |
| GET | `/actuator/health/liveness` | Spring-native liveness |
| GET | `/actuator/health/readiness` | Spring-native readiness |
| GET | `/actuator/prometheus` | Metrics scrape target (Module 11) |

## Configuration

| Variable | Default | Effect |
|---|---|---|
| `PORT` | `8080` | Listen port (injected by OpenShift) |
| `app.version` | `1.0.0` | Reported by `GET /` |
| `JAVA_OPTS_APPEND` | unset | JVM tuning, e.g. `-XX:MaxRAMPercentage=75` |

## Run locally

```bash
mvn spring-boot:run
curl localhost:8080/api/products | jq
```

## Deploy on OpenShift (S2I)

```bash
oc new-app java:17~https://github.com/<you>/catalog-service.git --name=catalog-service
oc expose service catalog-service
curl http://$(oc get route catalog-service -o jsonpath='{.spec.host}')/api/products
```

The Java S2I builder runs `mvn package` and launches the resulting fat JAR.
First build takes 5–8 minutes while Maven populates its dependency cache.
