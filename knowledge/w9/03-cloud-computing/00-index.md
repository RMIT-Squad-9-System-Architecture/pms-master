---
tags: [moc, w9, cloud]
aliases: [Cloud Computing Index]
---
# 📂 Cloud Computing — Mục lục

> [!abstract] Folder này có gì?
> Cloud đến từ đâu (**Grid**, **Utility computing**), định nghĩa và **5 đặc tính bắt buộc**, lợi ích và **đánh đổi** (vendor lock-in…), kiến trúc front-end/back-end, các nhà cung cấp, và **3 mô hình dịch vụ SaaS / PaaS / IaaS**.

**Điều hướng:** ⬆ [[w9/00-index|🗂️ Week 9]] · ← [[w9/02-virtualization|Virtualization]] · → [[w9/04-rest-architecture|REST]]

## 📚 Danh sách

| # | Note | Nội dung | Slide |
|---|---|---|---|
| 01 | [[w9/03-cloud-computing/01-cloud-precursors\|⚡ Cloud Precursors]] | Grid computing và Utility computing: hai "tổ tiên" của cloud | p.10–12 |
| 02 | [[w9/03-cloud-computing/02-cloud-definition-and-characteristics\|📜 Definition & Characteristics]] | Định nghĩa, 5 đặc tính, lợi ích, đánh đổi | p.13–17 |
| 03 | [[w9/03-cloud-computing/03-cloud-architecture-and-service-models\|🏗️ Architecture & Service Models]] | Front-end/back-end, vendors, SaaS/PaaS/IaaS, ai quản lý cái gì | p.18–20 |

## 🧭 Bản đồ

```mermaid
flowchart LR
    V["🖥️ Virtualization"] --> G["⚡ Grid"]
    V --> U["💡 Utility"]
    G --> C["☁️ Cloud<br/>5 đặc tính"]
    U --> C
    C --> I["IaaS"] --> P["PaaS"] --> S["SaaS"]
    style C fill:#117A65,stroke:#0B5345,color:#ffffff
    style I fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style P fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style S fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

## 🔗 Liên kết
- Nền móng ảo hóa → [[w9/02-virtualization|Virtualization]]
- Triển khai container lên cluster → [[w11/00-index|W11 – Docker & Kubernetes]]
