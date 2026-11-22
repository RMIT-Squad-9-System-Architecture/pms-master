---
tags: [moc, w1]
aliases: [Custom Hook Index]
---
# 🧩 Custom Hook — Mục lục

> [!abstract] Folder này có gì?
> **Custom hook** — đóng gói logic + state để tái sử dụng giữa các component.

**Điều hướng:** ⬆ [[w1/06-react-learning/04-react-hooks/00-index|🪝 React Hooks]]

## 📚 Danh sách

| # | Note | Nội dung |
|---|---|---|
| 01 | [[w1/06-react-learning/04-react-hooks/05-custom-hook/00-overview\|Custom Hook overview]] | Bản chất, vấn đề giải quyết, 2 quy tắc bắt buộc |

## 🧭 Bản đồ

```mermaid
flowchart LR
    L["Logic + State lặp lại"] --> H["useXxx()"]
    H --> C1["Component A"]
    H --> C2["Component B"]
    style H fill:#1F618D,stroke:#154360,color:#ffffff
```
