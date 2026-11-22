---
tags: [architecture-style, modular-monolith, team-topologies, conway-law, w2]
aliases: [Modular Monolith, Modular Architecture, Linking Modular Architecture to Development Teams]
---
# 🧩 Modular Architecture & Development Teams

> [!abstract] TL;DR
> Muốn scale phần mềm thì phải scale **cả kiến trúc lẫn tổ chức đội ngũ**. Chia app thành các **domain** độc lập, giao mỗi domain cho một team tự trị (Inverse Conway Maneuver), và đầu tư một **Platform team** lo Developer Experience.

**Điều hướng:** [[w2/00-index|🏠 W2 Index]] · ← Prev [[w2/01-n-tier-architecture|N-tier]] · Next → [[w2/03-microservice-architecture/01-overview|Microservices]]

> [!question] Layer vs Tier — câu hỏi tự đặt
> *"Nói tóm lại layers là các tầng trong một deployable, còn khi nói đến microservice hay monolith là đang nói đến tier? vì nó là thêm nhiều deployable"*
>
> **Gần đúng.** Layer = ranh giới logic trong code (cùng 1 deployable). Tier = ranh giới vật lý (process/máy riêng). **Modular monolith** vẫn là **1 deployable** nhưng chia theo *module nghiệp vụ* (chia dọc) thay vì chỉ chia theo layer kỹ thuật (chia ngang). **Microservices** = mỗi module thành **1 deployable riêng**. Xem thêm [[w2/01-n-tier-architecture#1. Định nghĩa N-tier Architecture|Layer ≠ Tier]].

```mermaid
flowchart LR
    subgraph NT["N-tier (chia NGANG)"]
        direction TB
        n1["Controllers"] --- n2["Services"] --- n3["Repositories"]
    end
    subgraph MM["Modular Monolith (chia DỌC, 1 deployable)"]
        direction LR
        m1["Order<br/>module"]
        m2["Product<br/>module"]
        m3["Customer<br/>module"]
    end
    subgraph MS["Microservices (N deployables)"]
        direction LR
        s1["Order<br/>service"]
        s2["Product<br/>service"]
        s3["Customer<br/>service"]
    end
    NT ==> MM ==> MS
    style NT fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style MM fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
    style MS fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

---

## 1. Vấn đề cốt lõi khi mở rộng ứng dụng doanh nghiệp

Khi quy mô ứng dụng lớn dần (đặc biệt là các ứng dụng di động đa thị trường), doanh nghiệp thường gặp hai vấn đề:

| **Vấn đề** | **Biểu hiện thực tế** | **Nguyên nhân sâu xa** |
|---|---|---|
| **1. Chậm đưa tính năng mới ra thị trường** | Thời gian từ ý tưởng đến phát hành (Cycle time) ngày càng kéo dài. | App phình thành monolith, code **tight coupling** và **low cohesion**. |
| **2. Chênh lệch tính năng giữa các thị trường** | App ở các quốc gia khó chia sẻ tính năng, phải viết lại code từ đầu. | Thiếu **optionality of reuse**, phụ thuộc chéo, không quản lý tốt ranh giới domain (**bounded context**). |

```mermaid
flowchart LR
    A["App phình to<br/>(monolith)"] --> B["Tight coupling<br/>Low cohesion"]
    B --> C["⏱️ Cycle time tăng"]
    B --> D["🔁 Không tái sử dụng<br/>được giữa các thị trường"]
    C & D --> E["😩 Thêm người<br/>(Cargo Cult)"]
    E --> F["📞 Quá tải giao tiếp"]
    F --> C
    style E fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
```

> [!warning] Sai lầm phổ biến — "Cargo Cult"
> Cố giải quyết bằng cách **"cứ thêm người"** (quá tải giao tiếp — số kênh giao tiếp tăng theo `n(n-1)/2`, ngược với nguyên tắc *Two-Pizza Team* của Amazon) hoặc **cắt nhỏ team nhưng giữ nguyên kiến trúc monolith**, khiến gánh nặng giao tiếp đè lên từng thành viên. Xem thêm [[terms/01-anti-patterns|Anti-patterns]].

```chart
type: line
labels: [2, 4, 6, 8, 10, 12, 15]
series:
  - title: "Số kênh giao tiếp n(n-1)/2"
    data: [1, 6, 15, 28, 45, 66, 105]
width: 70%
beginAtZero: true
```

---

## 2. Các bước giải quyết và Tiến hóa kiến trúc (Modular Architecture & Team Topologies)

Cần kết hợp đồng thời **Kiến trúc phần mềm** và **Cấu trúc tổ chức đội ngũ (Inverse Conway Maneuver)** qua 3 kịch bản:

| **Kịch bản tiến hóa** | **Đặc điểm kiến trúc & Tổ chức đội ngũ** | **Hạn chế / Vấn đề phát sinh** |
|---|---|---|
| **Kịch bản 1: "The Tidy Monolith"** | - Chia app thành các **domains** riêng (Checkout, Loyalty points…).<br>- Mỗi team phụ trách một domain trong phạm vi một app. | Tốt khi chỉ có 1 app. Sang app thứ 2 (thị trường khác) thì phát sinh xung đột quyền sở hữu. |
| **Kịch bản 2: "The Next Market Opportunity"** | - Tái sử dụng domain của app UK sang app Mỹ. | **Conflict of Interest:** Team Mỹ muốn sửa domain do team UK nắm → phải chờ đợi vô thời hạn. |
| **Kịch bản 3: "Market Agnostic Domains"** | - **Inverse Conway Maneuver**: tách domain khỏi app cụ thể thành các team tự trị.<br>- Quan hệ **Consumer ↔ Provider**. | Phải đầu tư mạnh vào hạ tầng chung, công cụ, **Developer Experience** để tránh phân mảnh. |

```mermaid
flowchart TB
    subgraph K1["Kịch bản 1 — Tidy Monolith"]
        UK1["📱 App UK"] --- D1["Checkout"] & D2["Loyalty"]
        T1["Team A"] -.owns.- D1
        T2["Team B"] -.owns.- D2
    end
    subgraph K2["Kịch bản 2 — Next Market"]
        UK2["📱 App UK"] --- D3["Checkout<br/>(owned by UK)"]
        US2["📱 App US"] -- "❌ phải chờ UK" --> D3
    end
    subgraph K3["Kịch bản 3 — Market Agnostic"]
        DC["🧩 Checkout Domain<br/>(Provider team)"]
        UK3["📱 App UK<br/>(Consumer)"] --> DC
        US3["📱 App US<br/>(Consumer)"] --> DC
        PL["🛠️ Platform Domain"] -. "tooling, CI/CD, DX" .-> DC
    end
    K1 ==> K2 ==> K3
    style K2 fill:#fdedec,stroke:#e74c3c,color:#1a1a1a
    style K3 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

> [!info] Conway's Law vs Inverse Conway Maneuver
> - **Conway's Law:** *Kiến trúc hệ thống sẽ phản chiếu cấu trúc giao tiếp của tổ chức.*
> - **Inverse Conway Maneuver:** Chủ động **thiết kế tổ chức trước** theo kiến trúc mong muốn → kiến trúc sẽ "mọc" theo.

---

## 3. Vai trò sống còn của "Platform Domain" (Developer Experience – DX)

Khi phân rã thành nhiều domain/team độc lập, nảy sinh vấn đề tập trung mới (nhất quán UI/UX, cách test, discoverability, CI/CD). Cần một **Platform Domain** với 2 cam kết:

| **Trụ cột DX** | **Cam kết hỗ trợ các đội phát triển** |
|---|---|
| **1. Efficient Bootstrapping** | • Công cụ khởi tạo domain mới kèm toàn bộ dependency, UI/UX chung, Telemetry và CI/CD **chỉ trong 1 lệnh**.<br>• Domain có thể build, test, chạy độc lập. |
| **2. Technical Architecture as a Service** | • **Servant leadership** thay vì *command & control*.<br>• Cung cấp best-practice kèm ví dụ mẫu, mã nguồn sẵn có, duy trì bức tranh toàn cảnh domain giữa các app. |

```mermaid
flowchart LR
    P(("🛠️ Platform<br/>Domain"))
    P -->|"bootstrap 1 lệnh"| D1["Domain Team 1"]
    P -->|"templates & guides"| D2["Domain Team 2"]
    P -->|"CI/CD, telemetry"| D3["Domain Team 3"]
    D1 & D2 & D3 -->|"feedback"| P
    style P fill:#d6eaf8,stroke:#2980b9,stroke-width:2px,color:#1a1a1a
```

---

## 4. Kết quả thực tế đạt được (Case Study)

| **Tiêu chí đo lường** | **Trước (Legacy)** | **Sau (Modular)** | **Mức độ cải thiện** |
|---|---|---|---|
| **Cycle Time** | 17 ngày | 10.3 ngày (TB) | Giảm **40% – 60%** |
| **Thời gian tái sử dụng tính năng** | 90 ngày (viết lại) | 5 ngày (plug-and-play domain) | Nhanh hơn **18 lần** |
| **Team Startup Cost** | ~1 tuần thiết lập | 1 buổi chiều nhờ Platform Domain | Giảm hơn **80%** |

```chart
type: bar
labels: [Cycle Time (ngày), Tái sử dụng tính năng (ngày)]
series:
  - title: Legacy Monolith
    data: [17, 90]
  - title: Modular Architecture
    data: [10.3, 5]
width: 70%
beginAtZero: true
```

---

## 5. Bài học cốt lõi (Summary)

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Scale phần mềm))
    Kiến trúc + Tổ chức
      Conway's Law
      Inverse Conway Maneuver
    Tránh Cargo Cult
      Không copy Amazon/Netflix máy móc
      Không chỉ thêm người
    Đầu tư DX
      Platform Domain
      Bootstrapping 1 lệnh
```

- **Kiến trúc và Tổ chức đi đôi với nhau:** Không thể scale chỉ bằng công nghệ hoặc chỉ bằng đổi sơ đồ nhân sự; phải đồng bộ cả hai theo **Conway's Law** và **Inverse Conway Maneuver**.
- **Tránh bẫy "Cargo Cult":** Đừng áp dụng máy móc mô hình của công ty khác khi chưa hiểu vấn đề của mình.
- **Đầu tư vào Developer Experience (DX):** Thành công của modular architecture phụ thuộc lớn vào platform team.

---

## 🔗 Liên kết kiến thức
- Cách hiện thực Modular Monolith trong Spring Boot (internal/external, interface, DTO) → [[w2/06-backend-architecture-style#2. Tiến hóa lên Modular Monolith Architecture|Backend Styles §2]]
- Chia service theo Conway's Law / Team Topologies → [[w2/03-microservice-architecture/03-service-splitting-methods#5. Phân chia theo Đội ngũ phát triển (Conway's Law / Team Topologies)|Service Splitting §5]]
- Anti-pattern *Cargo Cult*, *Monolithic Ownership* → [[terms/01-anti-patterns|Anti-patterns]]
- Modular hóa ở frontend → [[w3/02-modularizing-react-applications|W3 – Modularizing React]]
