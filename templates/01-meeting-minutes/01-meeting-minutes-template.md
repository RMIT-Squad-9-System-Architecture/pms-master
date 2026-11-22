---
tags: [meeting-minutes, pms]
aliases: [<Loại họp> <YYYY-MM-DD>]
date: YYYY-MM-DD
time: "HH:mm–HH:mm"
meeting-type: <Stand-up | Team meeting | Squad meeting | Cross-squad meeting | Sprint review | Retrospective | Lecturer meeting>
channel: <Microsoft Teams | Messenger Squad Group | Messenger Team Group | Offline>
milestone: <Milestone-1 | Milestone-2>
sprint: <Sprint N>
facilitator: <Tên>
note-taker: <Tên>
github-board-uploaded: false
---
# 📝 <Loại họp> — YYYY-MM-DD

> [!abstract] Tóm tắt
> <1–3 câu: mục đích cuộc họp và kết quả chính.>

**Điều hướng:** [[meeting-minutes/00-index|🏠 Meeting Minutes]] · ← Prev [[meeting-minutes/<file-trước>|<Buổi trước>]]

## 1. Thông tin cuộc họp

| Hạng mục | Nội dung |
|---|---|
| Ngày / giờ | YYYY-MM-DD, HH:mm–HH:mm |
| Loại họp | <Stand-up / Team / Squad / Cross-squad / Sprint review / Retrospective / Lecturer> |
| Kênh | <Microsoft Teams / Messenger / Offline> |
| Có mặt | <Tên 1>, <Tên 2>, … |
| Vắng (lý do) | <Tên — lý do> hoặc "Không" |
| Chủ trì / Thư ký | <Tên> / <Tên> |

## 2. Agenda

1. <Nội dung 1>
2. <Nội dung 2>

## 3. Stand-up: Did / Do / Blocks

Bắt buộc với stand-up (TW-S04): mỗi thành viên một dòng, ghi đúng lời thành viên báo cáo.

| Thành viên | Did (đã làm) | Do (sẽ làm) | Blocks (vướng mắc) | GitHub task |
|---|---|---|---|---|
| <Tên> | <…> | <…> | <… hoặc "Không"> | <#issue / link> |

## 4. Nội dung thảo luận

<Ghi raw: ai nói gì, vấn đề nào được nêu. Không diễn giải lại.>

## 5. Quyết định

| # | Quyết định | Người đề xuất | Trạng thái | Rationale liên quan |
|---|---|---|---|---|
| 1 | <…> | <Tên> | <Đã chốt / Cần xác nhận> | <[[design-rationales/...]] hoặc "—"> |

## 6. Action items

| # | Việc cần làm | Người phụ trách | Deadline | Effort | GitHub task |
|---|---|---|---|---|---|
| 1 | <…> | <Tên> | YYYY-MM-DD | <giờ / story point> | <#issue / link> |

## 7. Blockers cần escalate

<Blocker ảnh hưởng tích hợp với team đối tác hoặc cần báo Lecturer/Course Coordinator; "Không" nếu không có.>

## 8. Hậu kiểm

- [ ] Upload biên bản lên GitHub Project Board trong vòng 24 giờ (TW-S04) — đổi `github-board-uploaded: true`
- [ ] Tạo/cập nhật GitHub task cho mọi action item (assignee, deadline, effort)
- [ ] Ghi rationale vào `design-rationales/` nếu có quyết định kỹ thuật
- [ ] Thêm biên bản vào [[meeting-minutes/00-index|Meeting Minutes index]]

## 🔗 Liên kết kiến thức
- [[meeting-minutes/00-index|Meeting Minutes]]
- [[communications-chanel/00-index|Communications Channel]]
- [[sandbox/planning/00-index|Planning]]
