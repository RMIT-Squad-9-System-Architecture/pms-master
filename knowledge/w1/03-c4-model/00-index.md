---
tags: [moc, w1]
aliases: [C4 Model Index]
---
# 🗺️ C4 Model — Mục lục

> [!abstract] Folder này có gì?
> Mô hình **C4** — vẽ kiến trúc theo 4 mức zoom: Context → Container → Component → Code, cùng sơ đồ bổ trợ và quy ước nét vẽ.

**Điều hướng:** ⬆ [[w1/00-index|📚 Week 1]]

## 📚 Danh sách

| # | Note | Nội dung |
|---|---|---|
| 01 | [[w1/03-c4-model/c4-01-overview\|C4 Overview]] | Ẩn dụ bản đồ, 5 phần tử, cây quyết định |
| 02 | [[w1/03-c4-model/c4-02-L1-system-context\|L1 — System Context]] | Thông số sơ đồ, ví dụ Internet Banking, in/out scope |
| 03 | [[w1/03-c4-model/c4-03-microservice-ownership\|Microservice: System hay Container?]] | Vẽ theo quyền sở hữu |
| 04 | [[w1/03-c4-model/c4-04-L2-container\|L2 — Container]] | Tiêu chí breakdown, container là gì, FAQ |
| 05 | [[w1/03-c4-model/c4-05-L3-component\|L3 — Component]] | Component là gì theo từng ngôn ngữ |
| 06 | [[w1/03-c4-model/c4-06-L4-code-and-supplementary\|L4 — Code & sơ đồ bổ trợ]] | Code, Dynamic, Deployment diagram |
| 07 | [[w1/03-c4-model/c4-07-design-process-and-practice\|Design process & bài tập]] | Quy trình 6 bước, checklist ký hiệu |
| 08 | [[w1/03-c4-model/c4-08-line-types\|Line types]] | Nét liền = sync, nét đứt = async |

## 🧭 Bản đồ

```mermaid
flowchart LR
    O["Overview"] --> L1["L1 Context"] --> L2["L2 Container"] --> L3["L3 Component"] --> L4["L4 Code"]
    L1 -.-> MS["Microservice ownership"]
    L4 --> P["Design process"]
    LT["Line types"] -.-> L2
    style L1 fill:#1F618D,stroke:#154360,color:#ffffff
    style L2 fill:#1E8449,stroke:#145A32,color:#ffffff
    style L3 fill:#935116,stroke:#7E5109,color:#ffffff
    style L4 fill:#6C3483,stroke:#4A235A,color:#ffffff
```

## 🔗 Liên kết
- Hướng dẫn vẽ Component chi tiết → [[w1/04-component-guide/00-index|Component Guide]]
- Chọn phương thức giao tiếp cho từng mũi tên → [[w7/08-c4-communication-cheat-sheet|W7 – Always-go khi vẽ C4]]
- Hiểu lầm thường gặp → [[w2/04-misconceptions-in-c4-modeling|W2 – C4 Misconceptions]]
- Cheat sheet Lab 1 → [[cheat-sheet/00-index|Cheat Sheets]]
