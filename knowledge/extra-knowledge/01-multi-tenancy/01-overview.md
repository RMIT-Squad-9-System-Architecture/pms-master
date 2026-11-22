---
tags: [knowledge]
aliases: [Overview]
---
# Overview

> [!abstract] Tóm tắt
> Ghi chú về **Overview**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/extra-knowledge/01-multi-tenancy/00-index|Mục lục thư mục]]

---

### 1- Khái niệm
Bản chất của **multi-tenancy** (kiến trúc đa người thuê) là một thiết kế phần mềm trong đó **một phiên bản (single instance) duy nhất** của ứng dụng và cơ sở hạ tầng ngầm chạy trên máy chủ, nhưng phục vụ **nhiều khách hàng hoặc tổ chức độc lập (tenant)** cùng lúc.

Mỗi tenant được đảm bảo tính cô lập hoàn toàn về 
- Dữ liệu.
- Cấu hình 
- Quyền truy cập.
*(Mặc dù họ đang chạy trên cùng một bộ code, bộ nhớ và CPU).*

Để dễ hình dung, hãy so sánh với mô hình nhà ở:

| Mô hình                    | TLDR                                                                                                                                               |
| -------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------- |
| Single-tenancy (Nhà riêng) | Mỗi khách hàng có một ngôi nhà với móng, điện, nước riêng biệt (app riêng, database riêng, server riêng). Bảo trì tốn kém nhưng độc lập hoàn toàn. |
| Multi-tenancy (Chung cư)   | Mỗi khách hàng có một ngôi nhà với móng, điện, nước riêng biệt (app riêng, database riêng, server riêng). Bảo trì tốn kém nhưng độc lập hoàn toàn. |
![[Pasted image 20261108120850.png]]

### 2-Pros and cons (Ưu và Nhước điểm)

| **Yếu tố**                | **Điểm mạnh (Pros)**                                                                                                            | **Điểm yếu (Cons)**                                                                                                                       |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------- |
| **Vận hành & Triển khai** | Chỉ cần update, patch lỗi và deploy một bộ source code duy nhất là tất cả khách hàng đều được cập nhật.                         | Logic code phức tạp. Mọi truy vấn, filter, global exception handler đều phải ngầm đính kèm logic kiểm tra `tenant_id`.                    |
| **Tài nguyên & Chi phí**  | Tối ưu hóa cực tốt chi phí cloud (AWS, Render...) do tận dụng tối đa RAM/CPU của server, không bị lãng phí tài nguyên rảnh rỗi. | Dễ gặp bài toán "Hàng xóm ồn ào" (Noisy neighbor) - một tenant query quá nặng có thể vắt kiệt CPU, làm chậm ứng dụng của các tenant khác. |
| **Khả năng mở rộng**      | Onboarding khách hàng mới diễn ra tức thì (thường chỉ là tạo thêm record), không cần spin-up hệ thống mới.                      | Việc restore dữ liệu cho riêng một khách hàng (nếu họ vô tình xóa nhầm) rất phức tạp nếu dùng chung Schema/Table.                         |
____


## 🔗 Liên kết kiến thức
- [[knowledge/extra-knowledge/01-multi-tenancy/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/extra-knowledge/01-multi-tenancy/00-index|M?c l?c th? m?c]]
