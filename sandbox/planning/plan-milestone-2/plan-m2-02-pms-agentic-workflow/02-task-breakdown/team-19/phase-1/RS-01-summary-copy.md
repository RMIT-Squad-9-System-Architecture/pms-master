---
tags: [planning, milestone-2, pms, task-card, pps]
task: RS-01
team: team-19
pic: "Vinh Le"
status: ⚪
depends: []
due: "30/12"
created: 2026-12-27
updated: 2026-12-28
---
# 🧩 RS-01 Bản sao điểm rating và cách gộp (PMS-API-17)

> [!abstract] Mục tiêu
> PMS giữ điểm mới nhất của mỗi nguồn và không bao giờ biến nguồn thiếu thành 0.

**Điều hướng:** ⬆ [Team 19](../00-index.md) · [Task Breakdown](../../00-index.md)

| Loại | PIC | Hạn | Cần trước |
|---|---|---|---|
| Code trong `pms-service` | Vinh Le | 30/12 | Không |

## Đọc

P5 §3, §4, §5, §11; PMS plan PM15

Mở: [P5](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/technical-documents/pms-contract/05-rating-operations.md), [PMS plan](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/blob/main/design-rationales/01-pms-plan.md).

## Việc cần làm

1. Bảng (`providerId`, `partnerSquadCode`, điểm, số review, `asOf`); không lưu review.
2. Hỏi CP nguồn khi chưa có hoặc `asOf` cũ hơn 10 phút; nhiều người đọc cùng lúc dùng chung một request; chờ 3 giây, gửi lại sau 1 giây, chờ thêm 3 giây.
3. Dùng tối đa 24 giờ; `asOf` cũ hơn không ghi đè bản mới hơn.
4. Gộp theo P5 §3.4: tổng số, trung bình có trọng số bằng decimal, làm tròn nửa lên 1 chữ số, `missingSources`.
5. Mở view chỉ đọc cho Listing Search.

## Definition of Done

**Riêng card này**

- [ ] Test case 1 đến 5 của P5 §11 đạt.
- [ ] Tắt một CP: nguồn còn trong hạn 24 giờ vẫn dùng, quá hạn vào `missingSources`.
- [ ] Team 18 approve view.

**Chung**

- [ ] `./mvnw -B -ntp verify` xanh, kết quả dán vào PR.
- [ ] Chỉ sửa package và migration của module mình.
- [ ] Mỗi hành vi ở trên có test viết từ fixture; message trùng được xử lý một lần.
- [ ] Không secret, IP, em-dash trong diff.
- [ ] Một phiên agent khác review theo K1 đến K10, người của Squad 9 approve và merge.
- [ ] Cập nhật trạng thái card và issue.

## Câu hỏi

Agent ghi chỗ contract không nói rõ vào đây rồi dừng. Chưa có.

## 🔗 Liên kết kiến thức
- [Definition of Done chung](../../01-definition-of-done.md)
- [Agent Kit](../../../04-agent-kit.md)
