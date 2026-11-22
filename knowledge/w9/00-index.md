---
tags: [moc, w9, cloud, rest, redis]
aliases: [W9 Index, Week 9 - Cloud & REST]
---
# 🗂️ Week 9 — Cloud Computing, REST Architecture & Redis (Mục lục)

> [!abstract] Tuần này học gì? (đọc câu này trước)
> W6–W8 đã chia hệ thống thành nhiều microservice và cho chúng nói chuyện với nhau. Tuần này trả lời 3 câu hỏi tiếp theo:
> 1. **Chạy các service đó ở đâu?** → **Virtualization** rồi **Cloud** (thuê tài nguyên theo nhu cầu, trả tiền theo mức dùng).
> 2. **Client gọi service bằng "ngôn ngữ chung" nào?** → **REST** (stateless, URI, GET/POST/PUT/DELETE).
> 3. **Làm sao trả lời nhanh khi tải lớn?** → **Caching** với **Redis** (database trong RAM).

**Điều hướng:** ⬆ [[00-index|🏠 Vault Home]] · ← [[w8/00-index|W8]] · → [[w11/00-index|W11]]

> 📄 Nguồn: `learning-materials/w9/` gồm In-class *10.1 Cloud Architecture and REST Architecture* (29 trang), Pre-class bản rút gọn (21 trang) và *mar07-redis.pdf* (36 trang).

---

## 📚 Danh sách (đọc theo thứ tự)

| # | Note | Trả lời câu hỏi | Slide |
|---|---|---|---|
| 01 | [[w9/01-overview\|Overview — cheat sheet]] | Toàn bộ tuần tóm trong 1 trang | cả bộ |
| 02 | [[w9/02-virtualization\|🖥️ Virtualization]] | Một máy vật lý chạy nhiều "máy" bằng cách nào? Process VM khác VMM ra sao? | In-class p.3–9 |
| 03 | [[w9/03-cloud-computing/00-index\|📂 Cloud Computing]] | Cloud từ đâu ra, có 5 đặc tính gì, SaaS/PaaS/IaaS khác nhau chỗ nào? | In-class p.10–20 |
| 04 | [[w9/04-rest-architecture\|🌐 REST Architecture]] | REST có những ràng buộc gì? Vì sao stateless dễ scale? Over/under-fetching là gì? | In-class p.21–26 |
| 05 | [[w9/05-caching-and-redis/00-index\|📂 Caching & Redis]] | Cache là gì, Redis lưu dữ liệu thế nào, bền vững và nhân bản ra sao? | In-class p.27–29 + Redis deck |

## 🧭 Bản đồ kiến thức

```mermaid
flowchart LR
    V["🖥️ Virtualization<br/>chia 1 máy thành nhiều máy"] --> PRE["⚡ Grid + Utility<br/>(tiền thân)"]
    PRE --> CL["☁️ Cloud Computing<br/>SaaS · PaaS · IaaS"]
    CL --> APP["🧩 Microservices<br/>chạy trên cloud"]
    APP --> REST["🌐 REST API<br/>client ↔ service"]
    REST --> CACHE["⚡ Cache (Redis)<br/>trả lời nhanh hơn DB"]
    style V fill:#1F618D,stroke:#154360,color:#ffffff
    style CL fill:#117A65,stroke:#0B5345,color:#ffffff
    style REST fill:#935116,stroke:#7E5109,color:#ffffff
    style CACHE fill:#922B21,stroke:#641E16,color:#ffffff
```

## 🧗 Lộ trình học đề xuất

```mermaid
flowchart TB
    A["1 · Overview<br/>nắm khung"] --> B["2 · Virtualization<br/>nền móng của cloud"]
    B --> C["3 · Cloud<br/>precursors → định nghĩa → service models"]
    C --> D["4 · REST<br/>6 ràng buộc + tradeoff"]
    D --> E["5 · Caching → Redis<br/>data model → kiến trúc"]
    style A fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style E fill:#1E8449,stroke:#145A32,color:#ffffff
```

> [!tip] Nhớ cả tuần bằng 3 hình ảnh đời thường
> - 🏢 **Cloud** = **thuê văn phòng chia sẻ** (co-working) thay vì tự xây tòa nhà: cần thêm bàn thì thuê thêm, dùng bao nhiêu trả bấy nhiêu.
> - 📮 **REST** = **gửi đơn ở bưu điện theo mẫu chuẩn**: mỗi lá đơn tự đủ thông tin (stateless), nhân viên nào cũng xử lý được.
> - 🗒️ **Redis cache** = **tờ giấy note dán màn hình**: thông tin hay dùng thì ghi sẵn ra, khỏi mở tủ hồ sơ (database) mỗi lần.

## 🔗 Liên kết chéo
- REST là kiểu giao tiếp **Transient Sync** → [[w7/02-types-of-communications/00-index|W7 – Types of Communication]] · [[w7/03-rpc|W7 – RPC]]
- REST đi qua API Gateway → [[w6/02-api-gateway/00-index|W6 – API Gateway]]
- Container hóa và triển khai lên cloud → [[w11/00-index|W11 – Docker & Kubernetes]]
- Pattern chịu lỗi khi gọi REST → [[w8/00-index|W8 – Circuit Breaker, SAGA]]
