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

**Điều hướng:** ⬆ [PLAN-PMS-M2-02](00-index.md) · ← Prev [Onboarding](03-onboarding.md) · Next → [Pending Questions](05-pending-questions/00-index.md)

## 1. `AGENTS.md` của `pms-service`

Agent đọc [AGENTS.md trên `main`](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/blob/main/AGENTS.md).

## 2. Mẫu task card

Card đã viết sẵn ở [Task Breakdown](02-task-breakdown/00-index.md), mỗi ID một file `<ID>-<slug>.md`. Card mới giữ cùng khung: frontmatter `task`, `team`, `pic`, `status`, `depends`, `due`; các mục Mục tiêu, Đọc, Việc cần làm, Definition of Done (checkbox), Ghi chú, Câu hỏi.

## 3. Card nên đọc trước để hiểu khung

| Loại | Card |
|---|---|
| Code trong `pms-service` | [LP-02](02-task-breakdown/team-20/phase-2/LP-02-withdraw.md) |
| Hạ tầng | [PC-08](02-task-breakdown/team-17/phase-1/PC-08-squad9-broker-user.md) |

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
- [Workflow](01-workflow.md)
- [PR Review Checklist K1 → K10](https://github.com/RMIT-Squad-9-System-Architecture/pps-provider-portal-master/blob/main/technical-documents/codestyles/01-pr-review-checklist.md)
