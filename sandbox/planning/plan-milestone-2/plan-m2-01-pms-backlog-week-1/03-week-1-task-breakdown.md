---
id: PLAN-PMS-M2-01
tags: [planning, milestone-2, pms, sprint-3, task-breakdown]
aliases: [PMS Week 1 Task Breakdown, Task tuần 1 PMS]
sprint: Sprint 3
sprint-start: 2026-12-09
sprint-end: 2026-12-15
status: Draft
created: 2026-12-09
updated: 2026-12-09
---
# PLAN-PMS-M2-01 — Task tuần 1 (09/12 → 15/12/2026)

> [!abstract] Tóm tắt
> Tuần 1 có 21 task, tổng 49 giờ đề xuất (35.5 giờ là việc mới, 13.5 giờ đã có trong Sprint 3 của PP), chia 4 nhóm: chuyển design (W1-01 → W1-08), contract (W1-09 → W1-14), infra (W1-15 → W1-18) và Squad 4 (W1-19 → W1-21). Mọi task xong ở **G1 ngày 15/12**. Các task contract trùng với task S3-09 → S3-13 trên board PP: ở đây chỉ ghi link tới issue, không tạo thêm issue. Assignee và reviewer là `[CẦN ĐIỀN]`.

**Điều hướng:** [[sandbox/planning/plan-milestone-2/plan-m2-01-pms-backlog-week-1/00-index|🏠 PLAN-PMS-M2-01]] · ← Prev [[sandbox/planning/plan-milestone-2/plan-m2-01-pms-backlog-week-1/02-backlog|Backlog]]

## 1. Mục tiêu tuần (cổng G1 phần PMS)

| # | Kết quả ngày 15/12 | Task |
|---|---|---|
| G1.a | Rationale, C4 L1, C4 L2 và bản nháp data model của PMS nằm trong `pms-master` | W1-01 → W1-05 |
| G1.b | Có bản đề xuất C4 rules chung; `pms-master` được ghi là bản gốc của contract | W1-06 → W1-08 |
| G1.c | Contract v1.0 (cả phần Ratings) có approve của cả 3 squad và đã merge; mock chạy được | W1-09 → W1-14 |
| G1.d | Có registry biến, VM Máy 5 (nếu D09 đã gỡ), khung PMS chạy được trên local, thiết kế quyền Kafka | W1-15 → W1-18 |
| G1.e | Squad 4 có quyền vào repo và đã gửi input đầu tiên | W1-19 → W1-21 |

## 2. Task

Cột **Backlog** trỏ tới [[sandbox/planning/plan-milestone-2/plan-m2-01-pms-backlog-week-1/02-backlog|Backlog]]. Cột **Phụ thuộc** dùng mã D của PLAN-M2-03 §4 (repo PP).

### 2.1. Chuyển design PMS

| ID | Task | Backlog | Đề xuất làm | Assignee | Reviewer | Hạn | Effort | Phụ thuộc |
|---|---|---|---|---|---|---|---|---|
| W1-01 | Rà và xác nhận bảng nguồn → đích ở Overview §4 | PB-01 | Team 17 | [CẦN ĐIỀN] | 1 người Team 18 | 10/12 | 1 h | — |
| W1-02 | Viết `design-rationales/02-pms-shared-design-rationale.md`: phần của PP rationale 02, 04 chưa có trong PMS Plan, trích mục K của CP, trạng thái theo từng squad | PB-02 | Team 17 + Team 18 | [CẦN ĐIỀN] | Squad 10 | 12/12 | 3 h | W1-01 |
| W1-03 | Vẽ C4 L1 toàn cảnh PMS từ D18 landscape view, thêm Squad 4 | PB-03 | Team 17 | [CẦN ĐIỀN] | Team 18 | 12/12 | 3 h | W1-01 |
| W1-04 | Vẽ C4 L2 container PMS: monolith, PostgreSQL, broker của từng squad, Máy 5 | PB-04 | Team 17 | [CẦN ĐIỀN] | Team 18 | 13/12 | 3 h | W1-03 |
| W1-05 | Viết nháp `technical-documents/sdd/01-pms-data-model.md` từ PMS Plan §3 và D18 field trace | PB-07 | Team 18 | [CẦN ĐIỀN] | Team 17 | 14/12 | 3 h | W1-01 |
| W1-06 | Đề xuất `c4-rules/01-c4-rules.md` từ C4 rules của CP; mở PR cho các squad duyệt | PB-09 | Team 18 | [CẦN ĐIỀN] | Mỗi squad 1 người | 14/12 | 2 h | — |
| W1-07 | So bản sao contract ở CP và PP với `pms-master`, sửa chỗ lệch, ghi `pms-master` là bản gốc | PB-10 | Team 18 | [CẦN ĐIỀN] | Team 17 | 11/12 | 1 h | — |
| W1-08 | Cập nhật các `00-index.md`, trạng thái trong AGENTS.md, viết handoff chuyển design | PB-01 | Team 17 | [CẦN ĐIỀN] | Team 18 | 15/12 | 1 h | W1-02 → W1-07 |

### 2.2. Contract PMS

| ID | Task | Backlog | Đề xuất làm | Assignee | Reviewer | Hạn | Effort | Phụ thuộc |
|---|---|---|---|---|---|---|---|---|
| W1-09 | Quy ước PR và version (= PP S3-12, #239) | PB-13 | Team 17 | [CẦN ĐIỀN] | Mỗi squad | 11/12 | 1.5 h | D11 |
| W1-10 | Viết phần Ratings của contract (`04-ratings-operations.md`) | PB-12 | Team 18 | [CẦN ĐIỀN] | CP Squad 10 | 13/12 | 3 h | — |
| W1-11 | Bộ seed ID chung (= PP S3-13, #240) | PB-14 | Cả 3 squad | [CẦN ĐIỀN] | [CẦN ĐIỀN] | 14/12 | 2 h | D03 |
| W1-12 | Contract v1.0: OpenAPI và JSON Schema, PR mở trước 11/12 (= PP S3-09, #236) | PB-11 | Squad 9 | [CẦN ĐIỀN] | Mỗi squad ≥ 1 người | 15/12 | 6 h | W1-09, W1-10, W1-11, D12 |
| W1-13 | Mock PMS sinh từ spec v1.0 (= PP S3-10, #237) | PB-28 | Squad 9 | [CẦN ĐIỀN] | [CẦN ĐIỀN] | 15/12 | 4 h | W1-12 |
| W1-14 | Chốt open point 2, 3, 4, 6, 8 với Squad 10 ở kickoff 10/12; ghi kết quả vào PMS Plan §10 | PB-15 | Squad 9 | [CẦN ĐIỀN] | Squad 10 | 10/12 → 15/12 | 1.5 h | — |

### 2.3. Infra PMS

| ID | Task | Backlog | Đề xuất làm | Assignee | Reviewer | Hạn | Effort | Phụ thuộc |
|---|---|---|---|---|---|---|---|---|
| W1-15 | Viết `technical-documents/devops/01-pms-variable-registry.md`: URL broker, user Kafka, DB, URL PMS và mock, truststore; chỉ ghi tên biến | PB-17 | Team 17 | [CẦN ĐIỀN] | Chủ tài khoản C | 13/12 | 2 h | — |
| W1-16 | Tạo VM Máy 5: e2-medium, IP tĩnh, Docker, NTP, Ops Agent | PB-18 | Chủ tài khoản C | [CẦN ĐIỀN] | Team 17 | 15/12 | 2 h | D09 🔴 (PQ-105, 106, 111 bên PP) |
| W1-17 | Khung PMS: repo code, 4 package module, mỗi module một schema, Compose `machine-5`, health endpoint, chạy local bằng một lệnh | PB-22 | Team 17 | [CẦN ĐIỀN] | Team 18 | 15/12 | 5 h | W1-15 |
| W1-18 | Thiết kế quyền Kafka cho PMS: user SCRAM, ACL `pms.*`, danh sách topic, ai tạo topic trên broker nào. Làm ở T2 (PB-19) | PB-19 | Team 17 | [CẦN ĐIỀN] | Team 18 | 14/12 | 2 h | W1-14 (open point 3, 4) |

### 2.4. Squad 4

| ID | Task | Backlog | Đề xuất làm | Assignee | Reviewer | Hạn | Effort | Phụ thuộc |
|---|---|---|---|---|---|---|---|---|
| W1-19 | Add GitHub account của Squad 4 vào organization và `pms-master` | PB-30 | Squad 9 | [CẦN ĐIỀN] | — | 11/12 | 0.5 h | Squad 4 gửi danh sách |
| W1-20 | Nhận input của Squad 4 (dữ liệu, yêu cầu, `squadCode`, city, Kafka ở đâu) và đánh giá sơ bộ ảnh hưởng (Overview §5) | PB-31 | Squad 9 | [CẦN ĐIỀN] | Squad 10 | 15/12 | 2 h | Squad 4 gửi input |
| W1-21 | Checklist G1 phần PMS trên issue | — | Team 17 | [CẦN ĐIỀN] | Team 18 | 15/12 | 0.5 h | Mọi task trên |

**Tổng effort đề xuất:** 49 giờ: chuyển design 17 h, contract 18 h, infra 11 h, Squad 4 3 h. Trong đó 13.5 h (W1-09, W1-11, W1-12, W1-13) đã tính trong Sprint 3 của PP, nên việc mới của tuần là 35.5 h.

## 3. Thứ tự và đường găng

```mermaid
flowchart LR
    W01["W1-01 Nguồn → đích"] --> W02["W1-02 Rationale"]
    W01 --> W03["W1-03 C4 L1"] --> W04["W1-04 C4 L2"]
    W01 --> W05["W1-05 Data model"]
    W06["W1-06 C4 rules"]
    W07["W1-07 Bản gốc contract"]
    W09["W1-09 Quy ước PR"] --> W12["W1-12 Contract v1.0"]
    W10["W1-10 Ratings"] --> W12
    W11["W1-11 Seed ID"] --> W12
    W12 --> W13["W1-13 Mock"]
    W14["W1-14 Open point"] --> W18["W1-18 Quyền Kafka"]
    W15["W1-15 Registry"] --> W17["W1-17 Khung PMS"]
    W16["W1-16 VM Máy 5"]
    W02 --> W08["W1-08 Index, handoff"]
    W04 --> W08
    W05 --> W08
    W06 --> W08
    W07 --> W08
    W08 --> W21["W1-21 Cổng G1"]
    W13 --> W21
    W17 --> W21
    W16 --> W21
    W18 --> W21
    W20["W1-20 Input Squad 4"] --> W21
    style W12 fill:#1F618D,stroke:#154360,color:#ffffff
    style W16 fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style W21 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

| Đường găng | Lý do | Nếu trễ |
|---|---|---|
| W1-10 → W1-12 → W1-13 | Contract v1.0 thiếu phần Ratings thì không merge được. Squad 10 và Squad 4 code theo v1.0 từ 16/12 | Merge v1.0 không có Ratings, thêm Ratings ở v1.1 (chỉ thêm, không vỡ) |
| W1-16 | Bị chặn bởi D09 bên PP | Chạy khung PMS ở local (W1-17); VM dời sang T2, vẫn kịp D05 ngày 29/12 |
| W1-20 | Phụ thuộc Squad 4 gửi input | Đánh giá ở T2; mốc nhận yêu cầu đổi PMS là 22/12 |

## 4. DoD từng task

DoD chung: theo `obsidian-skills/`; merge qua PR có review; index của thư mục và thư mục cha cập nhật cùng đợt; nội dung chưa được mọi squad xác nhận thì ghi "Đề xuất" và tên squad đề xuất (AGENTS §3).

| ID | DoD riêng |
|---|---|
| W1-01 | ☐ Mỗi dòng có nguồn, đích và task ☐ Chỗ không chuyển có lý do |
| W1-02 | ☐ Không chép lại phần đã có trong PMS Plan, chỉ link tới ☐ Có bảng trạng thái của từng squad ☐ Thêm vào `design-rationales/00-index.md` |
| W1-03 | ☐ File `.excalidraw.md` + `.svg` + note `.md` ☐ Theo C4 rules (W1-06) ☐ Squad 4 ghi "đang tích hợp" |
| W1-04 | ☐ Như W1-03 ☐ Mỗi broker một hộp, ghi giao thức và cổng ☐ Khớp PMS Plan §5, §6 |
| W1-05 | ☐ Mỗi bảng có owner module ☐ Ghi field nào không bao giờ lưu (PMS Plan §3) ☐ Thêm vào `technical-documents/sdd/00-index.md` |
| W1-06 | ☐ Mỗi quy tắc có nguồn ☐ Ghi "Đề xuất" tới khi đủ approve ☐ PR có reviewer của mỗi squad |
| W1-07 | ☐ Danh sách chỗ lệch ghi trong PR ☐ Bản sao ở CP và PP có dòng nguồn trỏ về `pms-master` |
| W1-08 | ☐ AGENTS.md chỉ cập nhật trạng thái có bằng chứng ☐ Handoff trong `sandbox/handoffs/handoffs-milestone-2/` |
| W1-09 → W1-13 | ☐ DoD như S3-09 → S3-13 ở PLAN-M2-04 (repo PP) ☐ Phần Ratings có ví dụ dùng seed ID chung |
| W1-14 | ☐ Kết quả từng open point ghi trong PMS Plan §10 kèm ngày và người xác nhận |
| W1-15 | ☐ Mỗi biến có tên, mục đích, phạm vi, bắt buộc hay không, owner, có phải secret không ☐ Không có giá trị secret |
| W1-16 | ☐ Ghi IP, cấu hình máy, lịch bật/tắt trong registry ☐ NTP và Ops Agent chạy |
| W1-17 | ☐ `docker compose up` chạy PMS + PostgreSQL ☐ Health endpoint trả lời ☐ RAM tổng dưới 4 GB ☐ README có các bước |
| W1-18 | ☐ Bảng user, ACL, topic, retention, ai tạo ☐ Có cách làm cho broker thứ ba (Squad 4) |
| W1-19 | ☐ Squad 4 mở được repo và PR |
| W1-20 | ☐ Input của Squad 4 lưu link trong plan ☐ Ghi N1 → N4 ở Overview §5 là đã rõ hay còn mở |
| W1-21 | ☐ Đủ 5 mục G1.a → G1.e ☐ Mục nào chưa qua có lý do và ngày mới |

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-01-pms-backlog-week-1/01-overview|Overview]]
- [[sandbox/planning/plan-milestone-2/plan-m2-01-pms-backlog-week-1/02-backlog|Backlog]]
- [[design-rationales/01-pms-plan|PMS Plan]]
- [[technical-documents/pms-contract/00-index|PMS Contract]]
- [[technical-documents/devops/00-index|DevOps Documentation]]
