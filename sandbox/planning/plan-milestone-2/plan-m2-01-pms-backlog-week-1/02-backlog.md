---
id: PLAN-PMS-M2-01
tags: [planning, milestone-2, pms, backlog]
aliases: [PMS Backlog M2, Backlog PMS]
status: Draft
created: 2026-12-09
updated: 2026-12-09
---
# PLAN-PMS-M2-01 — Backlog PMS Milestone 2

> [!abstract] Tóm tắt
> Backlog có 34 hạng mục (PB-01 → PB-34) chia vào 7 epic: chuyển design, contract, infra, ứng dụng PMS, mock và test, Squad 4, vận hành và bằng chứng. Mỗi hạng mục ghi tuần phải xong theo lịch T1 → T5 và team đề xuất làm. Hạng mục của tuần T1 được tách thành task ở [[sandbox/planning/plan-milestone-2/plan-m2-01-pms-backlog-week-1/03-week-1-task-breakdown|Week 1 Task Breakdown]]. Người làm cụ thể là `[CẦN ĐIỀN]`.

**Điều hướng:** [[sandbox/planning/plan-milestone-2/plan-m2-01-pms-backlog-week-1/00-index|🏠 PLAN-PMS-M2-01]] · ← Prev [[sandbox/planning/plan-milestone-2/plan-m2-01-pms-backlog-week-1/01-overview|Overview]] · Next → [[sandbox/planning/plan-milestone-2/plan-m2-01-pms-backlog-week-1/03-week-1-task-breakdown|Week 1 Task Breakdown]]

## 1. Epic

| Epic | Tên | Tuần | Kết quả |
|---|---|---|---|
| E1 | Chuyển design PMS về `pms-master` | T1 → T2 | C4, SDD, rationale và C4 rules của PMS nằm trong repo này |
| E2 | Contract PMS v1.0 → v1.1 | T1, T4 | v1.0 merge ở G1; v1.1 cho Squad 4 ở T4 |
| E3 | Infra PMS (Máy 5, Kafka, mạng) | T1 → T3 | PMS chạy trên Máy 5 và nối được broker của mọi squad |
| E4 | Ứng dụng PMS (modular monolith, 4 module) | T1 → T2 | Bốn module chạy trên môi trường chung trước 22/12 (D04) |
| E5 | Mock và test tích hợp | T1 → T3 | Mock sinh từ spec; test tích hợp trên cloud trước 29/12 (D05) |
| E6 | Squad 4 tham gia PMS | T1 → T4 | Squad 4 tích hợp xong với v1.1 trước 05/01 (D07) |
| E7 | Vận hành và bằng chứng teamwork | T3 → T5 | Có alert, drill, bằng chứng đóng góp của từng squad cho report |

## 2. Backlog

Cột **Tuần** là tuần phải xong. Cột **Đề xuất làm** là team đề xuất, chưa phải người nhận việc.

### E1 — Chuyển design PMS

| ID | Hạng mục | Tuần | Đề xuất làm | Nguồn |
|---|---|---|---|---|
| PB-01 | Kiểm kê design PMS ở PP, CP và bảng nguồn → đích | T1 | Team 17 | [[sandbox/planning/plan-milestone-2/plan-m2-01-pms-backlog-week-1/01-overview#4. Nguồn → đích\|Overview §4]] |
| PB-02 | Rationale PMS dùng chung: gộp PP rationale 02, 04 và các mục K của CP | T1 | Team 17 + Team 18 | M1 → M3 |
| PB-03 | C4 L1 toàn cảnh PMS (thêm Squad 4) | T1 | Team 17 | M4 |
| PB-04 | C4 L2 container PMS | T1 | Team 17 | M5 |
| PB-05 | C4 L3 component của 4 module | T2 | Team của từng module | PMS Plan §4 |
| PB-06 | Dynamic view: đặt phòng của squad kia | T2 | Team 17 + Team 18 | M6 |
| PB-07 | SDD: data model PMS | T1 (nháp), T2 (đủ) | Team 18 | M7 |
| PB-08 | Deployment view Máy 5 | T2 | Chủ tài khoản C | M10 |
| PB-09 | C4 rules chung cho sơ đồ PMS | T1 | Team 18 | M8 |
| PB-10 | Đối chiếu bản sao contract ở PP, CP với `pms-master` | T1 | Team 18 | M9 |

### E2 — Contract PMS

| ID | Hạng mục | Tuần | Đề xuất làm | Nguồn |
|---|---|---|---|---|
| PB-11 | Contract v1.0: OpenAPI và JSON Schema có ví dụ (PP S3-09, #236) | T1 | Squad 9, mỗi squad ít nhất 1 reviewer | PLAN-M2-03 §6 |
| PB-12 | Phần Ratings của contract (chưa viết) | T1 | Team 18 | [[design-rationales/01-pms-plan#10. Open points for the meeting with Squad 10\|PMS Plan §10.7]] |
| PB-13 | Quy ước PR và version cho `pms-master` (PP S3-12, #239) | T1 | Team 17 | D11 |
| PB-14 | Bộ seed ID chung (PP S3-13, #240) | T1 | Cả 3 squad | D03 |
| PB-15 | Chốt open point 2, 3, 4, 6, 8 với Squad 10 | T1 | Squad 9 + Squad 10 | PMS Plan §10 |
| PB-16 | Contract v1.1 cho Squad 4, có changelog | T4 | Squad 9 | D06, D07 |

### E3 — Infra PMS

| ID | Hạng mục | Tuần | Đề xuất làm | Nguồn |
|---|---|---|---|---|
| PB-17 | Registry biến DevOps của PMS (không ghi secret) | T1 | Team 17 | AGENTS §4 |
| PB-18 | Tạo VM Máy 5: e2-medium, IP tĩnh, Docker, NTP, Ops Agent, lịch bật/tắt | T1 | Chủ tài khoản C | D09 🔴 |
| PB-19 | Quyền Kafka cho PMS ở broker Squad 9: user SCRAM, ACL `pms.*`, chỉ nhận từ IP Máy 5, CA | T2 | Team 17 | PMS Plan §5 |
| PB-20 | Mạng giữa các squad: Máy 5 ↔ broker Squad 10 và Squad 4 | T2 | Squad 9 + Squad 10 + Squad 4 | Open point 3 |
| PB-21 | Tạo topic `pms.*`, `.dlt`, `pms.booking.outcome` giữ ít nhất 7 ngày, trên mỗi broker | T2 | Squad sở hữu broker | Open point 4 |

### E4 — Ứng dụng PMS

| ID | Hạng mục | Tuần | Đề xuất làm | Nguồn |
|---|---|---|---|---|
| PB-22 | Khung modular monolith: 4 package module, mỗi module một schema PostgreSQL và Flyway riêng, Compose `machine-5` có giới hạn RAM | T1 | Team 17 | PMS Plan §4, §6 |
| PB-23 | Module Booking Relay | T2 | Team 17 | PMS Plan §4 |
| PB-24 | Module Listing Search | T2 | Team 18 | PMS Plan §4 |
| PB-25 | Module Listing Publication (nếu trễ: bản tối thiểu của Team 17) | T2 | PP Squad 10 | PMS Plan §4 |
| PB-26 | Module Rating Sharing (nếu trễ: bản tối thiểu của Team 18) | T2 | CP Squad 10 | PMS Plan §4 |
| PB-27 | CI/CD PMS: build image, deploy lên Máy 5, nạp secret | T2 → T3 | Team 17 | — |

### E5 — Mock và test tích hợp

| ID | Hạng mục | Tuần | Đề xuất làm | Nguồn |
|---|---|---|---|---|
| PB-28 | Mock PMS và mock portal của squad kia, sinh từ spec v1.0 (PP S3-10, #237); đo RAM Máy 5 khi có broker thứ ba | T1 (mock), T3 (đo) | Squad 9 | PMS Plan §9 |
| PB-29 | Deploy PMS lên Máy 5 và test tích hợp trên cloud | T3 | Squad 9, các squad cùng test | D05 |

### E6 — Squad 4

| ID | Hạng mục | Tuần | Đề xuất làm | Nguồn |
|---|---|---|---|---|
| PB-30 | Onboarding: add GitHub account, cập nhật AGENTS.md và communications channel | T1 | Squad 9 | Biên bản 09/12 |
| PB-31 | Squad 4 gửi input → Squad 9 đánh giá → PR thay đổi PMS | T2 (input trước 22/12) → T4 | Squad 4 + Squad 9 | Luồng integrate 09/12 |
| PB-32 | Squad 10 chạy regression với v1.1 | T4 | Squad 10 | D08 |

### E7 — Vận hành và bằng chứng

| ID | Hạng mục | Tuần | Đề xuất làm | Nguồn |
|---|---|---|---|---|
| PB-33 | Log có `correlationId`, alert khi một key chờ quá 30 phút; drill tắt mock chủ phòng | T3 → T4 | Chủ tài khoản C + Team 17 | Plan §12, D18-6 |
| PB-34 | Bằng chứng teamwork: communications channel, `group-contract/pool/`, ai làm module nào | T5 (cập nhật liên tục) | Mỗi squad | AGENTS §2 |

## 3. Tuần → hạng mục

```mermaid
flowchart LR
    T1["T1 09/12 → 15/12<br/>PB-01→04, 07, 09→15<br/>17, 18, 22, 28, 30"] --> T2["T2 16/12 → 22/12<br/>PB-05→08, 19→21<br/>23→27, 31"]
    T2 --> T3["T3 23/12 → 29/12<br/>PB-27, 29, 33"]
    T3 --> T4["T4 30/12 → 05/01<br/>PB-16, 31→33"]
    T4 --> T5["T5 06/01 → 13/01<br/>PB-34, đóng băng"]
    style T1 fill:#1F618D,stroke:#154360,color:#ffffff
    style T2 fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style T3 fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style T4 fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style T5 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-01-pms-backlog-week-1/01-overview|Overview]]
- [[sandbox/planning/plan-milestone-2/plan-m2-01-pms-backlog-week-1/03-week-1-task-breakdown|Week 1 Task Breakdown]]
- [[design-rationales/01-pms-plan|PMS Plan]]
- [[technical-documents/pms-contract/00-index|PMS Contract]]
