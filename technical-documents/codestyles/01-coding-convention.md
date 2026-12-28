---
tags: [technical-documents, code-style, pms]
aliases: [Coding Convention, Quy ước code pms-service]
status: Draft
created: 2026-12-28
updated: 2026-12-28
---
# 📏 Coding Convention của pms-service

> [!abstract] Phạm vi
> Quy ước code chung để code của các team trong `pms-service` đọc như một. Ranh giới module, các tầng, message, migration, test và secret đã có trong [AGENTS.md của pms-service](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/blob/main/AGENTS.md), không chép lại ở đây.

**Điều hướng:** ⬆ [Code Styles](00-index.md)

## 1. Format

- Java thụt bằng **tab**, file UTF-8, xuống dòng LF, theo code đang có.
- Đích là [Spring Java Format](https://github.com/spring-io/spring-javaformat). Code trên `main` **chưa được format lại** và CI chưa kiểm, nên **chưa chạy formatter cho cả project**: lệnh đó sửa cả file của module khác.
- Không đổi format của dòng mình không sửa.

## 2. Đặt tên

| Thứ | Quy ước | Ví dụ |
|---|---|---|
| Package | `com.roomscanner.pms.<module>.{consumer,service,domain,repository}` | `search.consumer` |
| Handler nhận message | `<Việc>Handler` | `CityListHandler` |
| Service, repository | `<Tên>Service`, `<Tên>Repository` | `ListingService` |
| Lớp test | `<Lớp>Tests` | `CityListHandlerTests` |
| Migration | `V<n>__mo_ta.sql` trong thư mục của module | `V3__listing_index.sql` |
| Bảng và cột | `snake_case` | `shared_room.room_id` |

## 3. Ngôn ngữ và kiểu dữ liệu

- Tên trong code, comment, log, commit message và PR viết bằng tiếng Anh.
- Thời điểm dùng `Instant` (UTC). Tiền dùng `BigDecimal`, không dùng `double`.
- Log không ghi thông tin của khách.

## 4. Branch, commit, PR

- Branch: `feature/<team>/<phase>`, tách từ `main`. `<team>` là `team-17` đến `team-20` hoặc `squad-4`; `<phase>` là `phase-1` đến `phase-3`. Ví dụ `feature/team-18/phase-1`.
- Commit: `feat:`, `fix:`, `test:`, `docs:`, `chore:`.
- Commit có mã card. Mở PR vào `main` khi xong một card hoặc cả phase; tiêu đề ghi mã các card, ví dụ `feat(search): LS-01 list cities`.

## 5. Review

Theo [PR Review Checklist K1 đến K10](https://github.com/RMIT-Squad-9-System-Architecture/pps-provider-portal-master/blob/main/technical-documents/codestyles/01-pr-review-checklist.md). Người của Squad 9 approve rồi mới merge.

## 🔗 Liên kết kiến thức
- [Code Styles](00-index.md)
- [Task Breakdown PMS](../../sandbox/planning/plan-milestone-2/plan-m2-02-pms-agentic-workflow/02-task-breakdown/00-index.md)
