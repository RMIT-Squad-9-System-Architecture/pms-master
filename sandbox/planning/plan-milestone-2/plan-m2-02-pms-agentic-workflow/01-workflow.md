---
id: PLAN-PMS-M2-02
tags: [planning, milestone-2, pms, agent-workflow, pps]
aliases: [PMS Workflow]
status: Draft
created: 2026-12-27
updated: 2026-12-28
---
# 🔁 Workflow

> [!abstract] TL;DR
> Contract là đầu vào, mỗi card là một phiên agent và một PR, mỗi module một team chủ. Người quyết giao việc, đổi contract, merge và deploy; agent viết test, code và review nháp. Phải mở quyền `pms-service` cho Squad 10 trước, nhưng phải gỡ runner và token deploy của repo đó trước khi mở.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/00-index|PLAN-PMS-M2-02]] · Next → [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]]

## 1. Hiện trạng (kiểm ngày 27/12)

| #   | Điều thấy được                                                                                                                                                                                                                                                                                                                  | Hệ quả cho workflow                                                                                            |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------- |
| H1  | `pms-service` chỉ có khung (app, endpoint status), chỉ một branch `main`                                                                                                                                                                                                                                                        | Bốn module bắt đầu từ số không, cần lõi chung trước                                                            |
| H2  | `pms-service` là repo private; collaborator chỉ có thành viên Squad 9 (tài khoản PMS plan ghi là Squad 4 chỉ có quyền đọc). Không có lời mời đang chờ                                                                                                                                                                           | Team 19, Team 20, Squad 4 không clone hay push được phần của họ                                                       |
| H3  | CI của `pms-service` chạy trên runner tự host ở Máy 3 của PP (`PP_RUNNER`; runner cấp org, group `pp-runners` cho phép `pms-service` theo [PLAN-M2-18](https://github.com/RMIT-Squad-9-System-Architecture/pps-provider-portal-master/blob/main/sandbox/planning/plan-milestone-2/plan-m2-18-cicd-pipeline-fallback/01-problem-and-design.md) D8), repo có secret `PPS_DEPLOY_DISPATCH_TOKEN`, không có branch protection | Ai có quyền write thì chạy được code trên Máy 3, đọc được token, và đẩy tag `pms-v*` để deploy Máy 5           |
| H4  | `pms-master` là repo public, người của các squad đã là collaborator, có `AGENTS.md`, contract 5 phần và backlog PLAN-PMS-M2-01 (PB-01 → PB-34)                                                                                                                                                                                  | Đây là chỗ đặt onboarding và task card cho mọi squad                                                           |
| H5  | Backlog đó ghi mỗi module một dòng (PB-23 → PB-26), chưa chia nhỏ                                                                                                                                                                                                                                                               | Chia ở [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index\|Task Breakdown]] |
| H6  | Plan M2 của PP không có task nào cho Booking Relay                                                                                                                                                                                                                                                                              | Thêm BR-01 → BR-10 (phần thanh toán BR-06, BR-08 → BR-10 do Squad 4); thu và hoàn tiền phía chủ phòng của Team 17 là PP9-01, PP9-02                                                                                             |

## 2. Việc chặn: mở quyền `pms-service` an toàn (PQ-3501)

> Đã chốt ngày 28/12: giữ runner và token deploy, cấp thẳng quyền write. Phần dưới giữ làm lịch sử.

Làm theo đúng thứ tự:

1. Owner của org gỡ `pms-service` khỏi runner group `pp-runners`. Chỉ xóa biến `PP_RUNNER` là chưa đủ: người sửa được workflow vẫn gọi được runner của group.
2. Xóa biến `PP_RUNNER` của riêng `pms-service`, để CI chạy trên runner của GitHub. Quota phút dự kiến reset khoảng 01/01 ([PLAN-M2-18](https://github.com/RMIT-Squad-9-System-Architecture/pps-provider-portal-master/blob/main/sandbox/planning/plan-milestone-2/plan-m2-18-cicd-pipeline-fallback/01-problem-and-design.md) §1); trước đó reviewer chạy `./mvnw verify` trên máy mình.
3. Bỏ bước "Deploy to Machine 5" trong `ci.yml` và xóa secret `PPS_DEPLOY_DISPATCH_TOKEN`. Squad 9 deploy tay: `gh workflow run deploy.yml -R RMIT-Squad-9-System-Architecture/pps-deploy -f service=pms -f tag=pms-vX.Y.Z`.
4. Cấp quyền write cho **một PIC mỗi team** cần push.

Cái giá: deploy PMS thêm một bước tay, và CI của các squad dùng chung 2.000 phút mỗi tháng của org.

## 3. Nơi đặt đồ

| Repo | Ai đọc được | Để gì |
|---|---|---|
| `pms-master` | Mọi người (public) | Contract, PMS plan, onboarding, task card, bảng trạng thái, câu hỏi về contract |
| `pms-service` | Người được cấp quyền | Code, `AGENTS.md` và `CLAUDE.md` cho agent, Compose local, fixture từ ví dụ contract |
| Repo portal của từng squad | Squad đó | Phần gọi PMS của portal, theo cách làm riêng của squad |
| `pps-provider-portal-master` | Mọi người | Chỉ plan của Team 17 |

Plan này (workflow, onboarding, agent kit, task card) nằm ở `pms-master` từ 2026-12-28. Theo `AGENTS.md` của `pms-master`, nội dung chưa được mọi squad xác nhận vẫn ghi "Đề xuất".

## 4. Vòng làm một task

```mermaid
flowchart TB
    A["1. Card sẵn sàng<br/>phụ thuộc xong, có PIC"] --> B["2. Agent đọc AGENTS.md,<br/>card, mục contract"]
    B --> C{"3. PIC duyệt<br/>kế hoạch ngắn"}
    C --> D["4. Viết test từ ví dụ contract,<br/>rồi code trong module mình"]
    D --> E["5. mvnw verify<br/>và chạy thử với Kafka local"]
    E --> F["6. Phiên agent mới<br/>review K1 đến K10"]
    F --> G{"7. Người của Squad 9<br/>review và merge"}
    G --> H["8. Cập nhật card,<br/>issue, bảng trạng thái"]
    D -.->|"contract mơ hồ"| Q["Dừng, ghi câu hỏi,<br/>chuyển người giữ contract"]
    style C fill:#8A5300,stroke:#5c3700,color:#ffffff
    style G fill:#8A5300,stroke:#5c3700,color:#ffffff
    style D fill:#0047AB,stroke:#00224F,color:#ffffff
    style H fill:#12693A,stroke:#0b4526,color:#ffffff
    style Q fill:#B3261E,stroke:#7a1913,color:#ffffff
```

## 5. Ai quyết, ai làm

| Việc                        | Agent                               | Người                                                   |
| --------------------------- | ----------------------------------- | ------------------------------------------------------- |
| Giao card, đặt hạn          | Không                               | Họp team, ghi vào biên bản                              |
| Kế hoạch của một card       | Soạn                                | PIC duyệt trước khi code                                |
| Test, code, tài liệu module | Làm                                 | PIC đọc diff và kết quả test                            |
| Đổi contract                | Chỉ soạn đề xuất                    | Mỗi squad bị ảnh hưởng approve trên PR của `pms-master` |
| Review                      | Phiên mới, không phải phiên đã viết | Người của Squad 9 approve (đề xuất: Bách)               |
| Merge, tag, deploy          | Không                               | Squad 9                                                 |
| Secret, máy, broker         | Không đọc, không sửa                | Chủ máy của squad đó                                    |

## 6. Theo dõi

- Một card = một issue trên GitHub Project **của team làm card đó** (lecturer yêu cầu task giao qua Project). Card là bản cho agent đọc, issue là bản để chấm.
- Bảng trạng thái chung: một file `status.md` cạnh các card trong `pms-master`: ID, team, PIC, trạng thái (⚪ 🟡 🔴 🟢), link PR, ngày.
- Biên bản và retro đăng ở cột Documentation và "Retrospective Meeting" của Project, không lưu trong repo.
- Bằng chứng teamwork cho report: PR theo squad, kết quả E2E, biên bản.

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/04-agent-kit|Agent Kit]]
- [PR Review Checklist K1 → K10](https://github.com/RMIT-Squad-9-System-Architecture/pps-provider-portal-master/blob/main/technical-documents/codestyles/01-pr-review-checklist.md)
