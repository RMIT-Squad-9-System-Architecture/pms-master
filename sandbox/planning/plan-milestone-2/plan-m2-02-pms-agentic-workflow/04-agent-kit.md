---
id: PLAN-PMS-M2-02
tags: [planning, milestone-2, pms, agent-workflow, template, pps]
aliases: [PMS Agent Kit]
status: Draft
created: 2026-12-27
updated: 2026-12-27
---
# 🧰 Agent Kit

> [!abstract] TL;DR
> Dùng chung cho mọi squad, tool nào cũng đọc được: `AGENTS.md` của `pms-service`, khung task card, ba prompt.

**Điều hướng:** ⬆ [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/00-index|PLAN-PMS-M2-02]] · ← Prev [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/03-onboarding|Onboarding]] · Next → [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/05-pending-questions/00-index|Pending Questions]]

## 1. Nháp `AGENTS.md` cho `pms-service`

Đặt cạnh nó một `CLAUDE.md` chỉ có dòng `@AGENTS.md`: `pms-service` được clone bên trong `pms-master`, và Claude Code chỉ đọc thẳng `AGENTS.md` khi không có `CLAUDE.md` nào ở thư mục đó hay thư mục cha.

```md
# pms-service: rules for people and coding agents

Shared PMS of Squad 9, Squad 10 and Squad 4. Spring Boot, Java 21.
The contract lives in pms-master (technical-documents/pms-contract) and is the source of truth.

## Modules: change only yours
| Package   | Module              | Owner   |
|-----------|---------------------|---------|
| common    | Shared core         | Team 17 |
| listing   | Listing Publication | Team 20 |
| search    | Listing Search      | Team 18 |
| booking   | Booking Relay       | Team 17 |
| booking.payment | Payment part of Booking Relay | Squad 4 |
| rating    | Rating Sharing      | Team 19 |

A change to common/ or to the shared listing table is its own pull request, reviewed by every
team that reads it.

## Before writing code
1. Read the task card and only the contract sections it names.
2. State the acceptance cases and a short plan. Wait for the person to approve.

## While working
- Tests first, from the examples in the contract (src/test/resources/contract).
- Database changes go through Flyway, in your module's schema only.
- A module never imports another module's classes and never writes another module's tables.
- Every rule of contract part 4 (payment) in Booking Relay lives in booking.payment; booking calls
  it through an interface.
- search and booking read listings only through the read-only view that listing owns.
- Consumers must be safe when the same message arrives twice.
- Never invent a field, topic or error code. If the contract is unclear, stop and write the
  question in the card.

## Never
- Read, print or commit secrets, IP addresses or keys.
- Push to main, create a tag, or deploy.
- Use an em-dash in code, comments, commit messages or documents.

## Done
./mvnw -B -ntp verify passes, the card's cases pass, the PR template is filled, and the report
says what was run, with its output, and what was not done.
```

## 2. Mẫu task card

Card đã viết sẵn ở [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index|Task Breakdown]], mỗi ID một file `<ID>-<slug>.md`. Card mới giữ cùng khung: frontmatter `task`, `team`, `pic`, `status`, `depends`, `due`; các mục Mục tiêu, Đọc, Việc cần làm, Definition of Done (checkbox), Ghi chú, Câu hỏi.

## 3. Card nên đọc trước để hiểu khung

| Loại | Card |
|---|---|
| Code trong `pms-service` | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-20/LP-02-withdraw\|LP-02]] |
| Portal | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-18/CP9-03-create-booking\|CP9-03]] |
| Hạ tầng | [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/team-17/PC-01-repo-access\|PC-01]] |

## 4. Prompt

### 4.1. Onboarding

```text
Đọc AGENTS.md. Tôi thuộc <team>. Chưa sửa gì. Cho tôi biết: module của tôi nhận message nào,
trả message nào, cần đọc mục nào của contract, card nào đang chờ, và điều gì trong contract còn
mở làm card đó bị chặn.
```

### 4.2. Làm một card

```text
Đọc AGENTS.md rồi làm card <ID> ở <đường dẫn>. Trước khi code, liệt kê các ca phải đúng và kế
hoạch ngắn rồi chờ tôi duyệt. Viết test từ ví dụ contract trước. Chỉ sửa trong phạm vi của card.
Gặp chỗ contract không nói thì ghi câu hỏi vào card và dừng.
```

### 4.3. Review (phiên mới, không phải phiên đã viết)

```text
Review diff của branch này so với main theo card <ID> và các khía cạnh: khớp contract, ranh giới
module, giao dịch và message trùng, bảo mật, test, vận hành. Chỉ báo lỗi kèm file, dòng và tình
huống gây sai. Không sửa code.
```

## 🔗 Liên kết kiến thức
- [[sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/01-workflow|Workflow]]
- [PR Review Checklist K1 → K10](https://github.com/RMIT-Squad-9-System-Architecture/pps-provider-portal-master/blob/main/technical-documents/codestyles/01-pr-review-checklist.md)
