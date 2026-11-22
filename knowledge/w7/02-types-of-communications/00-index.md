---
tags: [moc, w7, communication]
aliases: [Types of Communication Index]
---
# 📂 Types of Communication — Mục lục

> [!abstract] Folder này có gì?
> Nền móng của cả tuần: mô hình **OSI**, 3 **điểm đồng bộ**, và **6 kiểu giao tiếp (a)→(f)** sinh ra từ 2 trục **Persistent/Transient** × **Sync/Async**.

**Điều hướng:** ⬆ [[w7/00-index|🗂️ Week 7]]

## 📚 Danh sách

| # | Note | Nội dung | Slide |
|---|---|---|---|
| 01 | [[w7/02-types-of-communications/01-osi-models\|🧅 OSI Model]] | 7 tầng, đóng gói / giải đóng gói | p.3 |
| 02 | [[w7/02-types-of-communications/02-osi-models-examples\|☕ Ví dụ OSI]] | Đặt cà phê qua app đi qua các tầng | — |
| 03 | [[w7/02-types-of-communications/03-synchronization-points\|⏱️ Synchronization points]] | 3 mốc client có thể dừng chờ | p.4 |
| 04 | [[w7/02-types-of-communications/04-persistent-communications\|💾 Persistent (a)(b)]] | Có kho lưu, B tắt vẫn không mất tin | p.5 |
| 05 | [[w7/02-types-of-communications/05-transient-asynchronous-communications\|📢 Transient Async (c) & Receipt (d)]] | Không kho lưu, B phải online | p.6 |
| 06 | [[w7/02-types-of-communications/06-transient-synchronous-communications\|📞 Transient Sync (e)(f)]] | Đợi B chấp nhận / đợi kết quả (RPC) | p.7 |
| 07 | [[w7/02-types-of-communications/07-comparison-6-types\|🧮 So sánh 6 kiểu]] | Bảng + cây quyết định + chart | tổng hợp |

## 🧭 Bản đồ

```mermaid
flowchart TB
    OSI["01-02 · OSI<br/>(nền tảng mạng)"] --> SP["03 · 3 điểm đồng bộ"]
    SP --> AX{"2 trục phân loại"}
    AX --> PER["04 · Persistent<br/>(a) (b)"]
    AX --> TR["05-06 · Transient<br/>(c) (d) (e) (f)"]
    PER --> CMP["07 · So sánh 6 kiểu"]
    TR --> CMP
    style AX fill:#935116,stroke:#6E2C00,color:#ffffff
    style PER fill:#1E8449,stroke:#145A32,color:#ffffff
    style TR fill:#922B21,stroke:#641E16,color:#ffffff
    style CMP fill:#1F618D,stroke:#154360,color:#ffffff
```
