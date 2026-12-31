---
tags: [moc, technical-documents, devops, pms]
aliases: [DevOps and Deployment Configuration]
---
# DevOps - Mục lục

> [!abstract] Phạm vi
> Nơi lưu quy trình build/deploy và registry các biến kiểm soát triển khai. Chỉ ghi biến đã xác định từ thiết kế hoặc cấu hình thực tế; không bịa tên/giá trị và không lưu secrets.

**Điều hướng:** ⬆ [[technical-documents/00-index|Technical Documents]]

## 📚 Danh sách

Các biến dưới đây đã được xác nhận trong cấu hình `pms-service`. Việc cấp quyền trên broker thật được kiểm tra riêng theo NET-10.

| # | Tài liệu | Nội dung |
|---|---|---|
| NET-10 | [[technical-documents/devops/01-net-10-squad-10-broker|Squad 10 broker access for PMS]] | Cấp quyền, bàn giao cấu hình và kiểm tra từ Máy 5. |

## 📋 Deploy variable registry

Trước lần deploy đầu tiên, khai báo từng biến bằng các trường sau:

| Variable | Purpose | Environment/scope | Required | Source/owner | Value constraints/default | Secret? | Change impact |
|---|---|---|---|---|---|---|---|
| `PMS_KAFKA_SQUAD10_BOOTSTRAP_SERVERS` | Broker endpoints for the Squad 10 PMS connection | Shared PMS, Machine 5 | When Squad 10 is enabled | Squad 10 broker owner → Squad 9 deployment owner | Comma-separated `host:port`, matches the TLS certificate names. An empty value disables the connection. | Private configuration | Changes the destination broker. |
| `PMS_KAFKA_SQUAD10_USERNAME` | Dedicated PMS SCRAM principal | Shared PMS, Squad 10 connection | When enabled | Squad 10 broker owner | Matches the principal granted `pms.` topic access and group `pms`. | Private configuration | Changes the authenticated identity. |
| `PMS_KAFKA_SQUAD10_PASSWORD` | SCRAM-SHA-512 credential for the PMS principal | Shared PMS, Squad 10 connection | When enabled | Squad 10 broker owner and deployment secret manager | Inject at runtime through the approved secret store. | Yes | Rotate on the broker and update deployment together. |
| `PMS_KAFKA_SQUAD10_TRUSTSTORE` | PEM CA bundle for hostname-verified TLS | Shared PMS, Squad 10 connection | For the Squad 10 private CA | Squad 10 broker owner → Squad 9 deployment owner | Mounted file path inside PMS. | Private configuration | Update the mounted trust bundle when the CA changes. |

Không thêm dòng nếu biến chưa được xác nhận từ thiết kế hoặc cấu hình thực tế.

## 🔐 Quy tắc secrets

- Chỉ ghi tên secret, mục đích, nguồn quản lý và cách cấp quyền; không ghi giá trị thật.
- Giá trị nhạy cảm phải nằm trong secret manager hoặc cơ chế bảo vệ của nền tảng deploy.
- Không commit `.env` chứa credentials; chỉ tạo ví dụ cấu hình khi có yêu cầu và không dùng secret thật.

## 🔗 Liên kết kiến thức
- [[technical-documents/00-index|Technical Documents]]
- [[design-rationales/00-index|Design Rationales]]