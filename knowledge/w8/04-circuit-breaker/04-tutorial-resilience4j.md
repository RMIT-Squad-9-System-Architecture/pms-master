---
tags: [w8, circuit-breaker, tutorial, spring-cloud, resilience4j]
aliases: [W8 Tutorial, Resilience4J Circuit Breaker, Spring Cloud Gateway Circuit Breaker]
---
# 🧑‍💻 Tutorial W8 — Circuit Breaker với Resilience4J trên Spring Cloud Gateway

> [!abstract] TL;DR
> Gắn Circuit Breaker vào **API Gateway** (Spring Cloud Gateway, reactive). Gồm 6 bước: (1) chạy scaffold (Gateway + Eureka + Bird Service), (2) thêm dependency `spring-cloud-starter-circuitbreaker-reactor-resilience4j`, (3) cấu hình instance `defaultCircuitBreaker` trong `application.yml`, (4) gắn filter `CircuitBreaker` vào route `/bird/**` với `fallbackUri`, (5) viết `BirdFallbackController`, (6) tắt Bird Service rồi xem mạch chuyển CLOSED → OPEN → HALF-OPEN.

**Điều hướng:** [[w8/04-circuit-breaker/00-index|📂 Circuit Breaker]] · ← [[w8/04-circuit-breaker/03-pros-and-cons|Pros & Cons]]

> 📄 Nguồn: `learning-materials/w8/Tutorial/Week 8 Tutorial - Circuit Breaker.pdf` (5 trang).

---

## 0. Kiến trúc của bài lab

```mermaid
flowchart LR
    C["🌐 Browser / Postman<br/>localhost:10789/bird"] --> GW
    subgraph GW["🚪 API Gateway (Spring Cloud Gateway)"]
        F["Filter: CircuitBreaker<br/>defaultCircuitBreaker"]
        FB["BirdFallbackController<br/>/fallback/bird"]
    end
    GW -- "1. lb://BIRD-SERVICE" --> E{{"📒 Eureka<br/>Service Discovery"}}
    F -- "2a. CLOSED" --> B["🐦 Bird Service"]
    F -- "2b. OPEN" --> FB
    B -. "register" .-> E
    style GW fill:#d6eaf8,stroke:#2e86c1,color:#1a1a1a
    style E fill:#935116,stroke:#6E2C00,color:#ffffff
    style FB fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

## 1. Step 1 — Chạy scaffold

Scaffold gồm **API Gateway**, **Service Discovery (Eureka)**, **2 microservice** (Bird Service + một service mẫu).

```bash
mvn clean package -DskipTests=true   # build từng project
```

> [!important] Thứ tự khởi động
> **Eureka → các microservice → API Gateway**. Gateway khởi động trước Eureka thì không tìm được `BIRD-SERVICE`.
> Kiểm tra: `http://localhost:10789/bird` phải trả dữ liệu trước khi làm tiếp.

## 2. Step 2 — Thêm dependency vào `pom.xml` của Gateway

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-circuitbreaker-reactor-resilience4j</artifactId>
</dependency>
<dependency>
    <groupId>io.projectreactor</groupId>
    <artifactId>reactor-test</artifactId>
    <scope>test</scope>
</dependency>
```

- **Resilience4J** là thư viện fault-tolerance nhẹ.
- Dùng bản **reactor** vì Spring Cloud Gateway chạy trên **WebFlux** (reactive, non-blocking).
- IDE không tự tải thì chạy lại `mvn clean package -DskipTests=true`.

## 3. Step 3 — Cấu hình Circuit Breaker trong `application.yml`

```yaml
resilience4j:
  circuitbreaker:
    instances:
      defaultCircuitBreaker:            # tên phải khớp với filter ở Step 4
        registerHealthIndicator: true
        slidingWindowSize: 5
        failureRateThreshold: 50
        waitDurationInOpenState: 10s
        minimumNumberOfCalls: 3
        permittedNumberOfCallsInHalfOpenState: 2
        automaticTransitionFromOpenToHalfOpenEnabled: true
        slowCallRateThreshold: 100
        slowCallDurationThreshold: 5s
        recordExceptions:
          - org.springframework.cloud.gateway.support.NotFoundException
          - java.util.concurrent.TimeoutException
          - java.io.IOException

logging:
  level:
    io:
      github:
        resilience4j: DEBUG             # xem log chuyển trạng thái
```

### Giải thích từng tham số

| Tham số | Giá trị | Nghĩa | Gắn với trạng thái |
|---|---|---|---|
| `slidingWindowSize` | `5` | Tính tỉ lệ lỗi trên **5 call gần nhất** | CLOSED |
| `minimumNumberOfCalls` | `3` | Phải có **≥ 3 call** mới bắt đầu tính tỉ lệ (tránh 1/1 = 100% lỗi) | CLOSED |
| `failureRateThreshold` | `50` | Tỉ lệ lỗi **≥ 50%** thì trip | CLOSED → OPEN |
| `slowCallDurationThreshold` | `5s` | Call lâu hơn 5s bị coi là **chậm** | CLOSED |
| `slowCallRateThreshold` | `100` | **100%** call chậm thì cũng trip | CLOSED → OPEN |
| `recordExceptions` | NotFound, Timeout, IO | Những exception nào **tính là lỗi** | CLOSED |
| `waitDurationInOpenState` | `10s` | Mạch mở trong **10 giây** | OPEN |
| `automaticTransitionFromOpenToHalfOpenEnabled` | `true` | Hết 10s **tự** chuyển HALF-OPEN (không cần chờ request tới) | OPEN → HALF-OPEN |
| `permittedNumberOfCallsInHalfOpenState` | `2` | Cho **2 call thử** | HALF-OPEN |
| `registerHealthIndicator` | `true` | Hiện trạng thái mạch ở `/actuator/health` | – |

> [!warning] Comment trong PDF bị lệch với giá trị
> PDF ghi `waitDurationInOpenState: 10s # Stays OPEN for 4 seconds`: **giá trị thật là 10 giây**, comment là sót từ bản cũ. Step 6 cũng nói "after the wait duration (10s)".
> Comment *"50% = trips after 2 failures in 4 calls"* chỉ là ví dụ minh họa; thực tế cửa sổ là 5 call và cần tối thiểu 3 call.

```mermaid
stateDiagram-v2
    direction LR
    [*] --> CLOSED
    CLOSED --> OPEN: ≥3 call và lỗi ≥ 50% trong 5 call gần nhất<br/>(hoặc 100% call chậm > 5s)
    OPEN --> HALF_OPEN: sau 10s (tự động)
    HALF_OPEN --> CLOSED: 2 call thử đạt
    HALF_OPEN --> OPEN: 2 call thử lỗi ≥ 50%
```

## 4. Step 4 — Gắn filter vào route

```yaml
spring:
  cloud:
    gateway:
      httpclient:
        response-timeout: 5s             # Gateway chờ service tối đa 5s
      routes:
        - id: bird-service
          uri: lb://BIRD-SERVICE         # lb = load balancer qua Eureka
          predicates:
            - Path=/bird/**
          filters:
            - name: CircuitBreaker
              args:
                name: defaultCircuitBreaker      # trỏ tới instance ở Step 3
                fallbackUri: forward:/fallback/bird
                statusCodes:                     # HTTP code từ service cũng tính là lỗi
                  - 500
                  - 503
                  - 404
```

| Thành phần | Ý nghĩa |
|---|---|
| `uri: lb://BIRD-SERVICE` | Hỏi **Eureka** địa chỉ của `BIRD-SERVICE`, load balance giữa các instance → [[w6/03-service-discovery-pattern/00-index\|W6]] |
| `predicates: Path=/bird/**` | Request bắt đầu bằng `/bird` đi vào route này |
| `name: defaultCircuitBreaker` | **Phải trùng** tên instance trong `resilience4j.circuitbreaker.instances` |
| `fallbackUri: forward:/fallback/bird` | Mạch OPEN (hoặc call lỗi) thì **forward nội bộ** tới controller fallback trong chính Gateway |
| `statusCodes` | Service trả 500/503/404 cũng **tính là lỗi** (mặc định chỉ exception mới tính) |

> [!danger] Bẫy hay gặp
> - Tên `defaultCircuitBreaker` ở 2 chỗ **không khớp** thì Resilience4J tạo instance với config mặc định, và tham số của bạn không có tác dụng.
> - `response-timeout: 5s` và `slowCallDurationThreshold: 5s` bằng nhau. Call vượt 5s bị Gateway **timeout** (tính là lỗi qua `TimeoutException`) trước khi kịp bị tính là "chậm".

## 5. Step 5 — Fallback Controller

Tạo package `rmit.eeet2582.fallback`, class `BirdFallbackController.java`:

```java
package rmit.eeet2582.fallback;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class BirdFallbackController {
    private static final Logger log = LoggerFactory.getLogger(BirdFallbackController.class);

    // Được gọi khi circuit breaker OPEN (hoặc call bị tính là lỗi)
    @GetMapping("/fallback/bird")
    public Mono<String> birdFallback() {
        log.info("Bird Microservice Fallback is called.");
        return Mono.just("Bird Microservice is temporarily unavailable. Please try again later.");
    }
}
```

- `Mono<String>`: kiểu **reactive** (0 hoặc 1 giá trị, non-blocking), khớp với WebFlux của Gateway.
- Đây là chiến lược fallback "trả lỗi thân thiện"; có thể nâng cấp thành "show alternative data" → [[w8/04-circuit-breaker/03-pros-and-cons#2. Khi mạch OPEN thì phản ứng thế nào? (slide 24)|Pros & Cons §2]].

## 6. Step 6 — Chạy & kiểm thử

```mermaid
sequenceDiagram
    autonumber
    participant T as 🧪 Bạn (Postman)
    participant GW as Gateway + CB
    participant B as Bird Service
    T->>GW: GET /bird
    GW->>B: forward
    B-->>GW: 200 OK
    GW-->>T: dữ liệu chim 🐦 (CLOSED)
    Note over B: ⛔ Tắt Bird Service
    T->>GW: GET /bird (×3)
    GW-->>T: fallback message (lỗi được ghi nhận)
    Note over GW: lỗi ≥ 50% → OPEN
    T->>GW: GET /bird
    GW-->>T: fallback NGAY, không gọi Bird
    Note over GW: sau 10s → HALF-OPEN
    Note over B: ▶️ Bật lại Bird Service
    T->>GW: GET /bird (×2 call thử)
    GW->>B: forward
    B-->>GW: 200 OK
    Note over GW: → CLOSED ✅
```

**Checklist:**
- [ ] Build & chạy Gateway: `mvn clean package -DskipTests=true`
- [ ] Gọi `http://localhost:10789/bird` → có dữ liệu
- [ ] **Tắt Bird Service**, gọi liên tục → thấy fallback message
- [ ] Xem log DEBUG: `CLOSED → OPEN`
- [ ] Chờ 10s → log `OPEN → HALF_OPEN`
- [ ] Bật lại Bird Service, gọi 2 lần → `HALF_OPEN → CLOSED`
- [ ] Thử đổi `failureRateThreshold`, `waitDurationInOpenState` để xem hành vi thay đổi

## 🔗 Liên kết kiến thức
- Lý thuyết 3 trạng thái → [[w8/04-circuit-breaker/02-circuit-breaker-states|Cơ chế & 3 trạng thái]]
- API Gateway & route → [[w6/02-api-gateway/01-api-gateway-model|W6 – API Gateway Model]]
- Eureka → [[w6/03-service-discovery-pattern/03-discovery-methods-and-steps|W6 – Discovery Methods]]
- Chạy cả hệ thống bằng Docker Compose → [[w11/03-docker/04-docker-compose|W11 – Docker Compose]]
