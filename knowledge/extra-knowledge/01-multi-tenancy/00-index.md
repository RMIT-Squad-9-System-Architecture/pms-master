---
tags: [moc, multi-tenancy]
aliases: [Multi-tenancy, Kiến trúc đa người thuê]
---
# 🏢 Multi-tenancy — Mục lục

> [!abstract] Chủ đề này nói về gì?
> Multi-tenancy là thiết kế một nền tảng phục vụ nhiều khách hàng/tổ chức (tenant), đồng thời kiểm soát ranh giới dữ liệu, cấu hình và tài nguyên. Các ghi chú đi từ khái niệm và mô hình phân vùng dữ liệu đến trách nhiệm của từng vai trò.

**Điều hướng:** ⬆ [[extra-knowledge/00-index|🏠 Extra Knowledge]]

## 📚 Danh sách

| # | Note | Nội dung |
|---|---|---|
| 01 | [[extra-knowledge/01-multi-tenancy/01-overview\|Overview]] | Bản chất, lợi ích, chi phí và các vấn đề cốt lõi |
| 02 | [[extra-knowledge/01-multi-tenancy/02-types of multi-tenancy\|Các mô hình multi-tenancy]] | Pool, bridge và silo theo mức cô lập dữ liệu |
| 03 | [[extra-knowledge/01-multi-tenancy/03-system-architect\|System Architect]] | Nhận diện tenant, phân vùng dữ liệu, tài nguyên và thiết kế tổng thể |
| 04 | [[extra-knowledge/01-multi-tenancy/04-developer\|Developer]] | Truyền tenant context, cô lập truy cập, migration và kiểm thử |
| 05 | [[extra-knowledge/01-multi-tenancy/05-project-manager\|Project Manager]] | Onboarding, phân cấp dịch vụ, phục hồi và rollout tính năng |
| 06 | [[extra-knowledge/01-multi-tenancy/06-tech-sales\|Tech Sales]] | Bảo mật, TCO, tuân thủ và chứng minh khả năng mở rộng |

## 🧭 Bản đồ kiến thức

```mermaid
flowchart TB
    O["Khái niệm & trade-off"] --> T["Mô hình phân vùng"]
    T --> A["System Architect"]
    T --> D["Developer"]
    A --> P["Project Manager"]
    D --> P
    P --> S["Tech Sales"]
```

## 🔗 Liên kết kiến thức
- [[extra-knowledge/00-index|Extra Knowledge]]
- [[w9/03-cloud-computing/03-cloud-architecture-and-service-models|Cloud architecture & SaaS]]
- [[w1/03-c4-model/00-index|C4 Model]]