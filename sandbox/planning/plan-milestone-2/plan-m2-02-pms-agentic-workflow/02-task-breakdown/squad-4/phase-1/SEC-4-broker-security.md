---
tags: [planning, milestone-2, pms, task-card, pps]
task: SEC-4
team: squad-4
pic: "Khong Quoc Khanh, Le Nguyen Khuong Duy"
status: ⚪
depends: []
due: "30/12"
created: 2026-12-27
updated: 2026-12-28
---
# 🔧 SEC-4 Bật TLS, SCRAM và ACL trên broker Squad 4

> [!abstract] Mục tiêu
> PMS nối được broker Squad 4 mà dữ liệu khách không đi dạng rõ.

**Điều hướng:** ⬆ [Squad 4](../00-index.md) · [Task Breakdown](../../00-index.md)

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Hạ tầng | Khong Quoc Khanh, Le Nguyen Khuong Duy | 30/12 | Không |

## Đọc

P1 §4.2; PMS plan PM16

Mở: [P1](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/01-search-operations.md), [PMS plan](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/design-rationales/01-pms-plan.md).

## Việc cần làm

1. Đổi listener cho PMS sang SASL/SCRAM qua TLS (hiện theo PMS plan là SASL/PLAIN, không TLS).
2. ACL chỉ `pms.*`; chỉ nhận từ địa chỉ Máy 5.
3. Gửi Squad 9 địa chỉ, cổng, CA qua kênh riêng.
4. Đồng bộ NTP.

## Definition of Done

**Riêng card này**

- [ ] PMS nối được qua TLS.
- [ ] User PMS không đọc được topic của CP Squad 4.
- [ ] Kết nối không TLS bị từ chối.

**Chung**

- [ ] Có lệnh kiểm kèm kết quả dán vào issue.
- [ ] Không secret, IP nào trong repo.
- [ ] Tên biến mới ghi vào registry DevOps.
- [ ] Cập nhật trạng thái card và issue.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## Ghi chú

- PMS dùng SASL/SCRAM-SHA-512 qua TLS, consumer group `pms`, và tự tạo topic (3 partition) nên user cần quyền tạo, đọc, ghi trên `pms.*`, gồm cả topic `<topic>.dlt` của listing, booking và reservation. Gửi Squad 9 địa chỉ, cổng, user, mật khẩu và file CA qua kênh riêng.

## 🔗 Liên kết kiến thức
- [Definition of Done chung](../../01-definition-of-done.md)
- [Agent Kit](../../../04-agent-kit.md)
