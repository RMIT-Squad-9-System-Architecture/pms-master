---
tags: [moc, w5, design-pattern]
aliases: [W5 Index, Week 5 - Design Patterns]
---
# 🗂️ Week 5 — Design Patterns & Gang of Four (MOC)

> [!abstract] Mục tiêu tuần
> Hiểu **design pattern là gì**, cách GoF phân loại, và nắm **17 pattern** (7 Structural + 10 Behavioral) theo cấu trúc: *Overview → Problem → Solution → Analogy → Structure → Code*.


**Điều hướng:** ⬆ [[00-index|🏠 Vault Home]] · ← [[w4/00-index|W4]] · → [[w6/00-index|W6]]

## 🧭 Lộ trình học

```mermaid
flowchart TB
    OV["📘 01 · Overview<br/>Định nghĩa, phân loại GoF"]
    subgraph ST["🧱 02 · Structural (7)"]
        direction LR
        a1[Adapter] --> a2[Bridge] --> a3[Composite] --> a4[Decorator] --> a5[Facade] --> a6[Flyweight] --> a7[Proxy]
    end
    subgraph BE["🧠 03 · Behavioral (10)"]
        direction LR
        b1[Chain] --> b2[Command] --> b3[Iterator] --> b4[Mediator] --> b5[Memento]
        b5 --> b6[Observer] --> b7[State] --> b8[Strategy] --> b9[Template] --> b10[Visitor]
    end
    OV --> ST --> BE
    style ST fill:#fef9e7,stroke:#f1c40f,color:#1a1a1a
    style BE fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
```

## 📚 Danh sách

| Phần | Note |
|---|---|
| 📘 Overview | [[w5/01-overview\|Design Patterns & GoF – Overview]] |
| 🧱 Structural | [[w5/02-structural-patterns/00-index\|Index]] · [[w5/02-structural-patterns/01-adapter\|Adapter]] · [[w5/02-structural-patterns/02-bridge\|Bridge]] · [[w5/02-structural-patterns/03-composite\|Composite]] · [[w5/02-structural-patterns/04-decorator\|Decorator]] · [[w5/02-structural-patterns/05-facade\|Facade]] · [[w5/02-structural-patterns/06-flyweight\|Flyweight]] · [[w5/02-structural-patterns/07-proxy\|Proxy]] |
| 🧠 Behavioral | [[w5/03-behavioral-patterns/00-index\|Index]] · [[w5/03-behavioral-patterns/01-chain-of-responsibility\|Chain of Responsibility]] · [[w5/03-behavioral-patterns/02-command\|Command]] · [[w5/03-behavioral-patterns/03-iterator\|Iterator]] · [[w5/03-behavioral-patterns/04-mediator\|Mediator]] · [[w5/03-behavioral-patterns/05-memento\|Memento]] · [[w5/03-behavioral-patterns/06-observer\|Observer]] · [[w5/03-behavioral-patterns/07-state\|State]] · [[w5/03-behavioral-patterns/08-strategy\|Strategy]] · [[w5/03-behavioral-patterns/09-template-method\|Template Method]] · [[w5/03-behavioral-patterns/10-visitor\|Visitor]] |

## 🧩 Cấu trúc chung của mỗi note pattern

```mermaid
flowchart LR
    s1["1 · Overview"] --> s2["2 · Problem"] --> s3["3 · Solution"] --> s4["4 · Analogy"] --> s5["5 · Structure"] --> s6["6 · Code"] --> s7["7 · Đánh giá & Liên kết"]
```

## 🌉 Từ kiến trúc (W2–W3) xuống pattern (W5)

```mermaid
flowchart LR
    GW["API Gateway"] --> FA["Facade"] & PR["Proxy"] & CR["Chain of Responsibility"]
    EDA["Event-Driven / Pub-Sub"] --> OB["Observer"] & ME["Mediator"] & CM["Command"]
    ACL["Anti-Corruption Layer"] --> AD["Adapter"]
    PS["PaymentStrategy (React)"] --> SG["Strategy"]
    HL["Headless Component"] --> BR["Bridge"] & STT["State"]
    style GW fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
    style EDA fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
    style ACL fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style PS fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style HL fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

## 🔗 Liên kết chéo
- [[w2/00-index|W2 – Backend Architecture]] · [[w3/00-index|W3 – Frontend Architecture]]
