---
tags: [moc, technical-documents, devops, pms]
aliases: [DevOps and Deployment Configuration]
---
# DevOps — Mục lục

> [!abstract] Phạm vi
> Nơi lưu quy trình build/deploy và registry các biến kiểm soát triển khai. Chỉ ghi biến đã xác định từ thiết kế hoặc cấu hình thực tế; không bịa tên/giá trị và không lưu secrets.

**Điều hướng:** ⬆ [[technical-documents/00-index|Technical Documents]]

## 📚 Danh sách

Chưa có quy trình hoặc deploy variables nào được xác nhận.

| # | Tài liệu | Nội dung |
|---|---|---|

## 📋 Deploy variable registry

Trước lần deploy đầu tiên, khai báo từng biến bằng các trường sau:

| Variable | Purpose | Environment/scope | Required | Source/owner | Value constraints/default | Secret? | Change impact |
|---|---|---|---|---|---|---|---|

Không thêm dòng nếu biến chưa được xác nhận từ thiết kế hoặc cấu hình thực tế.

## 🔐 Quy tắc secrets

- Chỉ ghi tên secret, mục đích, nguồn quản lý và cách cấp quyền; không ghi giá trị thật.
- Giá trị nhạy cảm phải nằm trong secret manager hoặc cơ chế bảo vệ của nền tảng deploy.
- Không commit `.env` chứa credentials; chỉ tạo ví dụ cấu hình khi có yêu cầu và không dùng secret thật.

## 🔗 Liên kết kiến thức
- [[technical-documents/00-index|Technical Documents]]
- [[design-rationales/00-index|Design Rationales]]