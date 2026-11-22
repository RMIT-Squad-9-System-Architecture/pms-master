---
tags: [moc, w4]
aliases: [W4 Index, Week 4 - Software Design]
---
# 🗂️ Week 4 — Software Design (Mục lục)

> [!abstract] Folder này có gì?
> Nhập môn **thiết kế phần mềm**: quá trình thiết kế, abstraction, **SOLID**, **coupling & cohesion**, và các cách tiếp cận thiết kế (top-down, bottom-up, structured vs OOD).

**Điều hướng:** ⬆ [[00-index|🏠 Vault Home]] · ← [[w3/00-index|W3]] · → [[w5/00-index|W5]]

## 📚 Danh sách

| # | Note | Nội dung |
|---|---|---|
| 01 | [[w4/01-overview\|Intro to Software Design]] | Quá trình thiết kế, Abstraction, SOLID, Coupling & Cohesion, tổng kết nguyên tắc |
| 02 | [[w4/02-design-approaches\|Software Design Strategies]] | Top-down vs Bottom-up, Structured / Function-oriented, OOD, Design Patterns, so sánh |

## 🧭 Bản đồ

```mermaid
flowchart LR
    P["Quá trình thiết kế<br/>Build → Measure → Learn"] --> A["Abstraction"] --> S["SOLID"] --> CC["Coupling ↓<br/>Cohesion ↑"]
    CC --> AP["Design approaches<br/>Top-down · Bottom-up"]
    AP --> OOD["Structured vs OOD"]
    OOD ==> W5["W5: Design Patterns"]
    style S fill:#1F618D,stroke:#154360,color:#ffffff
    style CC fill:#1E8449,stroke:#145A32,color:#ffffff
    style W5 fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

## 🔗 Liên kết
- SOLID & low coupling là nền tảng của mọi pattern → [[w5/00-index|W5 – Design Patterns]]
- Coupling giữa module / service → [[w2/06-backend-architecture-style|W2 – Backend Styles]]
