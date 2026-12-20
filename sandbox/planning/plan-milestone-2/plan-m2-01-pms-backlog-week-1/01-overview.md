---
id: PLAN-PMS-M2-01
tags: [planning, milestone-2, pms, migration, overview]
aliases: [PLAN-PMS-M2-01 Overview, Nguồn design PMS cần chuyển]
status: Draft
created: 2026-12-09
updated: 2026-12-09
---
# PLAN-PMS-M2-01 — Overview

> [!abstract] Tóm tắt
> Hiện `pms-master` có PMS Plan và ba phần contract, nhưng `technical-documents/c4/`, `technical-documents/sdd/`, `c4-rules/` và `technical-documents/devops/` vẫn trống. Design PMS đầy đủ hơn đang nằm rải rác trong repo của Team 17 (PP) và Team 18 (CP). Note này ghi căn cứ, lịch, nguyên tắc chuyển design và bảng nguồn → đích để giao task ở [[sandbox/planning/plan-milestone-2/plan-m2-01-pms-backlog-week-1/03-week-1-task-breakdown|Week 1 Task Breakdown]].

**Điều hướng:** [[sandbox/planning/plan-milestone-2/plan-m2-01-pms-backlog-week-1/00-index|🏠 PLAN-PMS-M2-01]] · Next → [[sandbox/planning/plan-milestone-2/plan-m2-01-pms-backlog-week-1/02-backlog|Backlog]]

## 1. Căn cứ

| Nguồn | Điều dùng trong plan này |
|---|---|
| [[assignment-requirements/milestone-2/01-milestone-2-overview\|Milestone 2 Overview]] | Hạn nộp: 18:00 thứ Tư 13/01/2027. Các squad phải cùng xây PMS |
| [[design-rationales/01-pms-plan\|PMS Plan]] §4 → §10 | Chia module, Kafka, hosting Máy 5, mock, các open point với Squad 10 |
| PLAN-M2-03 Squad Milestone Plan (repo `pps-provider-portal-master`) | Lịch 5 tuần T1 → T5, cổng G1 → G5, bảng phụ thuộc D01 → D12, quy tắc contract-first |
| PLAN-M2-04 Sprint 3 Backlog (repo `pps-provider-portal-master`) | Task contract PMS S3-09 → S3-13 đã có issue trên board PP (#236 → #240) |
| Biên bản Squad meeting 2026-12-09 (repo `pps-provider-portal-master`, Sprint 3) | Squad 4 tham gia PMS. Luồng integrate tuần này: Squad 4 → Squad 9 → Squad 4 → Squad 10 (đề xuất, chờ chốt trong họp) |
| [[AGENTS\|Project Rules]] §3, §4 | Chỉ ghi "Đã chốt" khi mọi squad xác nhận; cập nhật registry DevOps trước khi deploy |

## 2. Lịch 5 tuần (theo PLAN-M2-03, đề xuất)

| Tuần | Ngày | Mục tiêu phần PMS | Cổng |
|---|---|---|---|
| T1 | 09/12 → 15/12 | Design PMS chuyển về `pms-master`, contract v1.0 merge, mock chạy được, có khung infra PMS | G1, 15/12 |
| T2 | 16/12 → 22/12 | Bốn module PMS chạy trên môi trường chung (D04) | G2, 22/12 |
| T3 | 23/12 → 29/12 | PMS deploy trên Máy 5, có observability (D05) | G3, 29/12 |
| T4 | 30/12 → 05/01 | Contract v1.1 cho Squad 4, Squad 10 không bị vỡ (D07, D08) | G4, 05/01 |
| T5 | 06/01 → 13/01 | Đóng băng, gom bằng chứng teamwork cho report. Nhận việc trễ tới hết ngày 09/01 | G5, 09/01 |

## 3. Nguyên tắc chuyển design

1. **`pms-master` là nguồn duy nhất của design PMS.** Sau khi chuyển, repo PP và CP chỉ giữ link tới `pms-master` hoặc một bản sao có ghi nguồn. Riêng contract thì mỗi squad vẫn giữ một bản trong repo của mình theo lời thầy ngày 23/11.
2. **Chỉ chuyển design của bản thân PMS**: các module trên Máy 5, dữ liệu và luồng giữa các squad. Design nội bộ của một portal thì giữ ở repo của team đó, ví dụ PMS Integration Service của PP (C4 05, rationale 12).
3. **Giữ nguyên trạng thái phê duyệt.** Nội dung PP hoặc CP đã chốt nội bộ thì sang đây vẫn ghi là "Đề xuất của Squad 9", trừ khi Squad 10 (và Squad 4 với phần liên quan) đã xác nhận. Ghi rõ nguồn và ngày của từng nội dung.
4. **Viết lại theo khung vault của `pms-master`.** Không copy nguyên văn sổ PQ hay walkthrough nội bộ. Mã PQ, K, D18-x giữ lại làm trích dẫn.
5. **Sơ đồ Squad 4 phải thấy được.** Khi vẽ lại L1 và L2, thêm Squad 4 vào dạng "đang tích hợp", không sửa luồng đã chốt với Squad 10.

## 4. Nguồn → đích

Viết tắt: **PP** = `pps-provider-portal-master`, **CP** = `cps-customer-portal-master`, **D18** = PP `sandbox/planning/plan-milestone-1/plan-m1-02-system-design-walkthrough/d18-pms-shared-design/`.

| # | Nguồn | Nội dung | Đích trong `pms-master` | Task |
|---|---|---|---|---|
| M1 | PP `design-rationales/integration-design-rationales/02-pms-shared-design-rationale.md` | PM1 → PM13: host, module, Kafka, dữ liệu, gói PMS | Gộp phần chưa có vào `design-rationales/02-pms-shared-design-rationale.md` | W1-02 |
| M2 | PP `design-rationales/integration-design-rationales/04-pms-shared-design-d18-rationale.md` | D18: booking chưa biết kết quả, hủy khi create đang chạy, rating theo provider, `PARTNER_COLLECTED` | Cùng file với M1, mỗi quyết định một mục | W1-02 |
| M3 | CP `design-rationales/01-decisions-log.md`, các mục K về PMS (K57, K67, K70, K78 → K91) | Điều kiện và quyết định của Team 18 | Trích dẫn trong file của M1, không copy cả log | W1-02 |
| M4 | D18 `03-pms-landscape-view.excalidraw.md` | Toàn cảnh PMS và các squad | `technical-documents/c4/01-context-pms.excalidraw.md` + `.md` | W1-03 |
| M5 | [[design-rationales/01-pms-plan#5. Kafka and topics (PM4, PM5)\|PMS Plan §5]] (mermaid), PP C4 `02-container-view-3-booking-pms` | Container PMS, PostgreSQL, broker của từng squad | `technical-documents/c4/02-container-pms.excalidraw.md` + `.md` | W1-04 |
| M6 | D18 `04-partner-booking-view.excalidraw.md`, PP C4 `09-5-sequence-pms-create` | Luồng đặt phòng của squad kia | `technical-documents/c4/04-dynamic-partner-booking.excalidraw.md` | PB-06 (T2) |
| M7 | D18 `05-pms-field-trace.md`, [[design-rationales/01-pms-plan#3. What the PMS stores (PM6, PM7, PM8)\|PMS Plan §3]] | PMS lưu gì, field đi từ đâu | `technical-documents/sdd/01-pms-data-model.md` | W1-05 |
| M8 | CP `c4-rules/01` → `04` | Quy tắc C4 theo convention của thầy, cách vẽ Excalidraw | `c4-rules/01-c4-rules.md`, ghi "Đề xuất" cho tới khi các squad thống nhất | W1-06 |
| M9 | CP `technical-documents/external-systems/01` → `03` | Bản sao contract PMS của CP, đang lệch bản `pms-master` 15 → 18 dòng | Không chuyển: đối chiếu và ghi `pms-master` là bản gốc | W1-07 |
| M10 | PP `design-rationales/architecture-design-rationales/11-deployment-view-rationale.md` (V9), rationale 09 (observability) | Compose mỗi máy, thứ tự bật máy, Ops Agent, alert 30 phút | `technical-documents/devops/01-pms-variable-registry.md` và deployment view (PB-08, T2) | W1-15 |
| M11 | PP C4 `05-component-pms-integration-service`, rationale 12 | Design nội bộ của PP | **Không chuyển**, giữ ở PP (nguyên tắc 2) | — |

## 5. Điểm mới khi có Squad 4

| # | Điểm | Ảnh hưởng | Xử lý |
|---|---|---|---|
| N1 | PMS Plan §5 cho PMS nối tới broker của **từng squad**. Có Squad 4 thì PMS nối ba broker | Máy 5 có thêm user, CA và firewall rule; thêm một mock broker để test | Hỏi Squad 4 dùng Kafka ở đâu, có SASL/TLS không (W1-20) |
| N2 | Máy 5 là e2-medium, 4 GB | Thêm consumer cho broker thứ ba, thêm dữ liệu listing | Đo ở GĐ2; nếu thiếu thì đề xuất nâng máy (PB-28) |
| N3 | `squadCode` và `cityCode` hiện chỉ có giá trị cho Squad 9 và Squad 10 | Squad 4 cần mã squad và danh sách city | Đưa vào input của Squad 4 (bước 1 của luồng integrate) |
| N4 | Module PMS đã chia cho 4 team. Lecturer chấm "the team that develops the feature" | Squad 4 cần phần việc để có điểm PMS | Đưa ra ở G1; mặc định Squad 4 làm phần đổi của v1.1 (PB-31) |

## 🔗 Liên kết kiến thức
- [[design-rationales/01-pms-plan|PMS Plan]]
- [[technical-documents/pms-contract/00-index|PMS Contract]]
- [[technical-documents/c4/00-index|C4 Architecture]]
- [[technical-documents/sdd/00-index|Software Design Description]]
- [[c4-rules/00-index|C4 Rules]]
