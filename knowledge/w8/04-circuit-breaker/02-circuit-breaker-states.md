---
tags: [w8, circuit-breaker, resilience, state-machine]
aliases: [Circuit Breaker States, CLOSED OPEN HALF-OPEN]
---
# 🔌 Circuit Breaker — Cơ chế & 3 trạng thái

> [!abstract] TL;DR
> Tạo một **Circuit Breaker object** theo dõi lỗi của service (do Michael Nygard phổ biến trong sách *Release It!*).
> - **CLOSED**: cho request đi qua, **đếm lỗi**.
> - Số lỗi đạt **threshold** thì **trip!** sang **OPEN**: trong khoảng **timeout**, mọi request **trả lỗi ngay**, không gọi service.
> - Hết timeout thì sang **HALF-OPEN**: cho **một số giới hạn** request thử. Thành công thì về **CLOSED** và **reset bộ đếm**; thất bại thì **trip** lại **OPEN**.

**Điều hướng:** [[w8/04-circuit-breaker/00-index|📂 Circuit Breaker]] · ← [[w8/04-circuit-breaker/01-why-circuit-breaker|Why Circuit Breaker]] · Next → [[w8/04-circuit-breaker/03-pros-and-cons|Pros & Cons]]

> 📄 Slide nguồn: In-class p.20–22 · Mô phỏng `circuitbreaker_illustration.html`.

---

## 1. Giải pháp (slide 20)

> *Create a Circuit Breaker Object that **tracks failure** in Services. Once the **#Failures reaches a threshold**, Circuit Breaker **trips!** During this timeout period, **return the error immediately** in subsequent requests.*

```mermaid
flowchart LR
    C["📱 Client"] --> CB{"⚡ Circuit Breaker<br/>đếm failures"}
    CB -- "CLOSED" --> S["🔧 Service"]
    S --> OK["✅ Trả kết quả"]
    CB -- "OPEN" --> ERR["❌ Trả lỗi / fallback ngay<br/>không gọi service"]
    style CB fill:#935116,stroke:#6E2C00,color:#ffffff
    style OK fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style ERR fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
```

Circuit Breaker đóng vai **[[w5/02-structural-patterns/07-proxy|Proxy]]**: cùng interface với service thật, nhưng kiểm soát việc có gọi service hay không.

## 2. Máy trạng thái (slide 21 + file HTML)

```mermaid
stateDiagram-v2
    direction LR
    [*] --> CLOSED
    CLOSED --> OPEN: failures ≥ threshold (TRIP!)
    OPEN --> HALF_OPEN: hết reset timeout
    HALF_OPEN --> CLOSED: đủ test thành công (reset counter)
    HALF_OPEN --> OPEN: bất kỳ test nào lỗi
```

> Request OK ở CLOSED và request mới ở OPEN chỉ là **self-loop** (giữ nguyên trạng thái) nên đã lược khỏi sơ đồ cho gọn — xem chi tiết ở bảng chuyển trạng thái bên dưới.

### 2.1 Ba trạng thái

| Trạng thái | Request tới service? | Bộ đếm | Hành vi | 🔌 Cầu dao điện |
|---|---|---|---|---|
| 🟢 **CLOSED** | ✅ Tất cả | `failures++` khi lỗi, reset khi OK | Chuyển tiếp bình thường, canh ngưỡng lỗi | Điện chạy bình thường |
| 🔴 **OPEN** | ❌ Không | Đóng băng | **Fail fast**: trả lỗi/fallback ngay, chờ hết timeout | Cầu dao nhảy |
| 🟡 **HALF-OPEN** | ⚠️ Chỉ vài request thử | `successTests++` khi OK | Thăm dò xem service đã hồi phục chưa | Bật thử cầu dao |

### 2.2 Bảng chuyển trạng thái

| Từ | Sự kiện | Sang | Hành động |
|---|---|---|---|
| 🟢 CLOSED | Request OK | 🟢 CLOSED | Reset `failures = 0` |
| 🟢 CLOSED | Lỗi, chưa đạt threshold | 🟢 CLOSED | `failures++`, request vẫn được xử lý |
| 🟢 CLOSED | `failures ≥ threshold` | 🔴 OPEN | **TRIP!** ghi lại `openedAt` |
| 🔴 OPEN | Request mới (chưa hết timeout) | 🔴 OPEN | **Fail fast**, không gọi service |
| 🔴 OPEN | Hết reset timeout | 🟡 HALF-OPEN | `successTests = 0` |
| 🟡 HALF-OPEN | Test OK, chưa đủ `successThreshold` | 🟡 HALF-OPEN | `successTests++` |
| 🟡 HALF-OPEN | Đủ `successThreshold` test OK | 🟢 CLOSED | Reset `failures = 0` |
| 🟡 HALF-OPEN | Bất kỳ test nào lỗi | 🔴 OPEN | **TRIP** lại, ghi lại `openedAt` |

## 3. Giám sát service lỗi — 4 bước (slide 21)

Vòng "thăm dò" khi mạch đang OPEN:

```mermaid
flowchart LR
    OP["🔴 OPEN"] -- "hết reset timeout (a)" --> HA["🟡 HALF-OPEN"]
    HA -- "b) test call OK" --> C["c) vài request thử"]
    C -- "c1) đủ test OK" --> CL["🟢 CLOSED<br/>reset counter"]
    C -- "c2) có test lỗi" --> OP
    HA -- "b) test call lỗi" --> OP
    style OP fill:#922B21,stroke:#641E16,color:#ffffff
    style HA fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style C fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style CL fill:#1E8449,stroke:#145A32,color:#ffffff
```

| Bước | Việc xảy ra | Nếu OK | Nếu lỗi |
|---|---|---|---|
| **a) Kiểm tra định kỳ** | Hết reset timeout, breaker thử lại service | → b) | Ở lại OPEN, chờ tiếp |
| **b) Test call** | Gửi một request thử | → c) | 🔴 Trip lại OPEN |
| **c) Số request giới hạn** | Cho vài request thật đi qua, đếm kết quả | **c1)** → 🟢 CLOSED, reset counter | **c2)** → 🔴 OPEN |

## 4. Mô phỏng từng bước (theo file `circuitbreaker_illustration.html`)

File HTML có 3 tham số: **Failure Threshold = 3**, **Reset Timeout = 3000 ms**, **Successful Test Threshold = 2**.

| # | Sự kiện | Trạng thái | Failures | Successful tests | Ghi chú |
|---|---|---|---|---|---|
| 1 | Service khỏe, request OK | 🟢 CLOSED | 0 | – | |
| 2 | Chuyển service sang *Failing*, request lỗi | 🟢 CLOSED | 1 | – | |
| 3 | Lỗi | 🟢 CLOSED | 2 | – | |
| 4 | Lỗi | 🔴 **OPEN** | 3 | – | Đạt threshold → **trip** |
| 5 | Request mới | 🔴 OPEN | 3 | – | **Fail fast**, không gọi service |
| 6 | Sau 3000 ms | 🟡 **HALF-OPEN** | – | 0 | |
| 7 | Service đã *Healthy*, test OK | 🟡 HALF-OPEN | – | 1 | |
| 8 | Test OK | 🟢 **CLOSED** | 0 | 2 | Đủ 2 test → đóng mạch, reset |
| 8' | *(nếu ở bước 7 test lỗi)* | 🔴 **OPEN** | – | – | "Any failure reopens the circuit" |

> [!tip] Tự chơi thử
> Mở `learning-materials/w8/In-class/circuitbreaker_illustration.html` trong trình duyệt, kéo các slider và quan sát log.

## 5. Ví dụ code tối giản (ngoài slide)

```java
class CircuitBreaker {
    enum State { CLOSED, OPEN, HALF_OPEN }
    State state = State.CLOSED;
    int failures = 0, successTests = 0;
    final int threshold = 3, successThreshold = 2;
    final long resetTimeoutMs = 3000;
    long openedAt;

    <T> T call(Supplier<T> service, Supplier<T> fallback) {
        if (state == State.OPEN) {
            if (now() - openedAt < resetTimeoutMs) return fallback.get(); // fail fast
            state = State.HALF_OPEN; successTests = 0;
        }
        try {
            T result = service.get();
            onSuccess();
            return result;
        } catch (Exception e) {
            onFailure();
            return fallback.get();
        }
    }
    void onSuccess() {
        if (state == State.HALF_OPEN && ++successTests >= successThreshold) {
            state = State.CLOSED; failures = 0;            // c1) reset counter
        } else if (state == State.CLOSED) failures = 0;
    }
    void onFailure() {
        if (state == State.HALF_OPEN || ++failures >= threshold) {
            state = State.OPEN; openedAt = now();          // trip!
        }
    }
}
```

> [!warning] Đếm lỗi liên tiếp hay tỉ lệ lỗi?
> Code trên đếm **lỗi liên tiếp** (giống file HTML). Resilience4J trong tutorial dùng **tỉ lệ lỗi trong cửa sổ trượt** (`failureRateThreshold: 50` trên `slidingWindowSize: 5`) → xem [[w8/04-circuit-breaker/04-tutorial-resilience4j|Tutorial]].

## 🔗 Liên kết kiến thức
- State pattern → [[w5/03-behavioral-patterns/07-state|State]]
- Proxy pattern → [[w5/02-structural-patterns/07-proxy|Proxy]]
- Ưu nhược và cách phản ứng khi OPEN → [[w8/04-circuit-breaker/03-pros-and-cons|Pros & Cons]]
