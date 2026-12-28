---
tags: [project-rules, pms]
aliases: [PMS Project Rules, PMS Agent Instructions]
---
# PMS — Project Rules

> [!abstract] Phạm vi
> Quy định cấu trúc, trạng thái dự án và cách làm việc trong repository master của Property Management System (PMS) dùng chung. PMS do các squad cùng làm với nhau. Các quy định này áp dụng cho mọi contributor của mọi squad tham gia và mọi tác nhân tự động.

**Điều hướng:** [[00-index|🏠 Project Index]] · [[obsidian-skills/00-index|Obsidian Skills]]

## 1. Trạng thái dự án

| Hạng mục | Trạng thái hiện tại |
|---|---|
| Cách tổ chức | PMS làm chung giữa squad với squad, không phải giữa hai team trong một squad. Câu trả lời nhận ngày 2026-11-22, chi tiết tại [[assignment-requirements/pms-requirements/01-pms-requirements\|PMS Requirements]] |
| Squad tham gia | Hai squad cùng thuộc region APAC nhưng khác sub-region. Mục 1 của hai SRS viết: "the RoomScanner squad collaborates with another squad serving a different subregion". Squad 9 (RoomScanner): Team 17 Provider Portal và Team 18 Customer Portal, sub-region Đông Nam Á, bán phòng ở Việt Nam và Thái Lan. Squad đối tác: Squad 10, gồm Team 19 và Team 20, sub-region Đông Á, bán phòng ở Hàn Quốc và Nhật Bản (lead Team 18 ghi ngày 2026-11-24; Squad 10 xác nhận qua tin nhắn riêng với lead Team 18 ngày 2026-11-29). Ngày 2026-12-10 Squad 9 báo giảng viên cho phép Squad 4 tham gia chỉ với Provider Portal (câu trả lời chung về việc chỉ một portal tham gia ở thread 18 ngày 2026-12-08, PMS Requirements mục 1.3; thread không nêu tên Squad 4); cách tham gia mới là đề xuất ([[design-rationales/01-pms-plan#13. Squad 4 joins with its Provider Portal\|PMS plan mục 13]]), Team 18 đã review trên PR #12, Squad 4 xác nhận ở mức thiết kế trên PR #16 ngày 2026-12-17, Squad 10 chưa xác nhận |
| Contract PMS giữa các squad | Chưa có. Provider Portal SRS mục 2.9 yêu cầu các squad thống nhất field, identifier, operation được phép và trách nhiệm triển khai |
| Milestone 1 | Active |
| Milestone 2 | N/A |
| Repository ứng dụng | [`pms-service`](https://github.com/RMIT-Squad-9-System-Architecture/pms-service) (private): mã Shared PMS, tách khỏi thư mục `pms-service/` của repo này ngày 2026-12-17, giữ lịch sử commit. Clone vào `codebase/pms-service`; `codebase/` được Git ignore |
| DevOps variable registry | Chưa khai báo biến triển khai; cập nhật tại `technical-documents/devops/` trước khi cấu hình deploy |

Chỉ cập nhật trạng thái khi có bằng chứng trong tài liệu hoặc xác nhận của người dùng. Không tự suy diễn tiến độ, quyết định đã duyệt, squad đối tác, đóng góp thành viên hay trạng thái triển khai.

## 2. Cấu trúc thư mục và trách nhiệm

| Thư mục | Trách nhiệm |
|---|---|
| `assignment-requirements/` | Lưu yêu cầu assignment và nguồn chính thức. Phải tuân thủ nghiêm ngặt; ưu tiên tối đa hóa điểm theo rubric tại `milestone-1/01-milestone-1-overview.md` và `milestone-2/01-milestone-2-overview.md`. Không sửa nội dung PDF nguồn. |
| `assignment-requirements/pms-requirements/` | Nguyên văn mọi đoạn yêu cầu nói về PMS và các câu trả lời của lecturer về PMS. Thêm câu trả lời mới vào đây kèm ngày nhận và nguồn. |
| `c4-rules/` | Quy tắc bắt buộc khi thiết kế, vẽ, review và giải thích sơ đồ C4 của PMS. Chỉ ghi quy tắc đã được các squad tham gia thống nhất, kèm nguồn và ngày chốt. |
| `communications-chanel/` | Trình bày cách các squad liên lạc (kênh, mục đích, quy ước). Dùng làm insight cho report và teamwork evidence; cập nhật khi các squad đổi kênh hoặc cách phối hợp. Không lưu nội dung tin nhắn riêng tư. |
| `codebase/` | Chứa các repository ứng dụng sẽ được clone vào sau này. Thư mục này bị ignore toàn bộ; không đưa mã ứng dụng vào repository master. |
| `design-rationales/` | Lưu các quyết định/đề xuất thiết kế kỹ thuật. Mọi prompt thể hiện ý định thay đổi kỹ thuật phải được ghi lại tại đây; phân biệt rõ đề xuất của một squad với quyết định đã được các squad duyệt. |
| `documents/` | Lưu tài liệu phi kỹ thuật của dự án, ví dụ tài liệu stakeholder. |
| `group-contract/` | Lưu cam kết, cách chia trách nhiệm và quy trình phối hợp giữa các squad. |
| `group-contract/pool/` | Theo dõi điểm/đóng góp từng thành viên cùng tiêu chí và bằng chứng; không tự chấm hoặc ghi điểm nếu chưa có căn cứ/xác nhận. |
| `knowledge/` | Lưu kiến thức vận dụng cần tham khảo, đánh giá và cân nhắc trong dự án. Bộ kiến thức theo tuần giống bộ trong vault của hai team Squad 9. |
| `meeting-minutes/` | Không dùng để lưu biên bản. Thầy trả lời ngày 23/11: "the meeting minutes and retrospective meetings must be included in the corresponding column of your GitHub Project, NOT inside your GitHub repository (the code base) or any other platform". Biên bản họp PMS nằm trong issue ở cột Documentation trên GitHub Project của team ghi biên bản. Folder giữ lại để không gãy liên kết. |
| `obsidian-skills/` | Chuẩn tài liệu bắt buộc. Mọi tài liệu viết hoặc chỉnh sửa trong dự án phải strictly follow các quy định tại đây. |
| `sandbox/` | Lưu planning theo milestone/task và handoffs. Handoff có thể ngắn gọn, nhưng phải liên kết tới tài liệu liên quan; khi tạo rationale mới, thêm liên kết tới rationale trong handoff thích hợp. |
| `technical-documents/` | Lưu tài liệu kỹ thuật, kiến trúc, SRS/technical updates và các thay đổi kỹ thuật. Mọi thay đổi code/thiết kế kỹ thuật phải cập nhật tài liệu liên quan tại đây. |
| `technical-documents/devops/` | Registry các biến/cấu hình kiểm soát build, environment và deploy, gồm máy dùng chung cho PMS theo DEP-U05. Với mỗi biến cần ghi tên, mục đích, môi trường/phạm vi, bắt buộc hay tùy chọn, nguồn/owner, quy tắc giá trị và có phải secret hay không. Không commit giá trị secret. |
| `templates/` | Lưu các mẫu tài liệu dùng cho công việc dự án; bổ sung mẫu khi có nhu cầu thực tế, không tạo placeholder. Mẫu biên bản họp nằm tại `templates/01-meeting-minutes/` và dùng làm khung cho biên bản đăng trên board. |

Mọi thư mục dùng để chứa tài liệu Markdown phải có `00-index.md` làm mục lục. Thư mục chỉ chứa code, PDF hoặc media không bắt buộc có index; các thư mục nội dung hiện chưa có tài liệu vẫn chỉ có index, không tạo placeholder.

## 3. Quy tắc bắt buộc khi viết tài liệu

**Strictly follow `obsidian-skills/` khi tạo hoặc chỉnh sửa bất kỳ tài liệu nào trong dự án — không có ngoại lệ.** Trước khi viết, đọc `obsidian-skills/04-vault-conventions.md`; nếu dùng Mermaid hoặc chart, đồng thời làm theo `03-mermaid-guidelines.md`, `01-obsidian-charts.md` và/hoặc `02-obsidian-chartsview.md`.

- Note nội dung phải theo thứ tự: frontmatter, một H1, callout `[!abstract]` tóm tắt, điều hướng, nội dung, và `## 🔗 Liên kết kiến thức`.
- `00-index.md` là mục lục, không phải note nội dung: có frontmatter `tags: [moc, ...]`, H1, abstract, link lên index cha và bảng danh sách các note/thư mục con.
- Dùng wikilink đường dẫn đầy đủ theo quy ước vault; cập nhật index của thư mục và index cha khi thêm, đổi tên hoặc xóa tài liệu.
- Mermaid phải tương thích với Obsidian và đảm bảo tương phản chữ/nền theo guidelines. Chart phải khai báo đúng cú pháp plugin; radar dùng thang 1–5 và `beginAtZero: true`.
- Biên bản họp giữ nội dung raw; không diễn giải lại quyết định hay phát biểu. Biên bản nằm trong mô tả issue trên board, nên không có frontmatter: loại họp, kênh họp và các squad dự họp ghi trong bảng thông tin buổi họp.
- **Biên bản họp PMS dùng khung của `templates/01-meeting-minutes/01-meeting-minutes-template.md`** nhưng dán toàn văn vào issue ở cột Documentation trên GitHub Project của team ghi biên bản, không lưu file trong repo này (câu trả lời của thầy ngày 23/11). Giữ đủ các mục của mẫu; mục nào không có nội dung thì ghi "Không", không xóa mục.
- Một nội dung về PMS (field, identifier, operation, topic, trách nhiệm, máy deploy) chỉ được ghi là "Đã chốt" khi mọi squad tham gia đã xác nhận. Trước đó ghi là đề xuất và nêu squad đề xuất.
- Khi viết report hoặc tài liệu teamwork có nhắc tới cách các squad phối hợp, đối chiếu và trích dẫn `communications-chanel/`; nếu thực tế khác tài liệu, hỏi người dùng trước khi cập nhật.
- **Code trong `pms-service`** theo [[technical-documents/codestyles/01-coding-convention|Coding Convention]]. Áp dụng cho người và agent. Branch đặt theo `feature/<team>/<phase>`.

- **Nhắc khi làm việc cho Team 19, Team 20 hoặc Squad 4** (hạn 29/12). Người của team gửi riêng cho Squad 9, không ghi vào repo, PR, issue, card và không dán cho agent: Team 20 và Squad 4 gửi địa chỉ, cổng, user, mật khẩu, CA của broker (user của PMS cần quyền tạo, đọc, ghi trên `pms.*`, gồm `.dlt`, và consumer group `pms`); Team 19 gửi origin của `successUrl` (test, demo, production).

## 4. Quy trình cập nhật và lưu vết

1. Với yêu cầu/ý định thay đổi kỹ thuật, tạo hoặc cập nhật rationale trong `design-rationales/`; ghi bối cảnh, quyết định/đề xuất, lựa chọn thay thế, trade-offs, tác động quality attributes và trạng thái phê duyệt của từng squad.
2. Cập nhật các tài liệu liên quan trong `technical-documents/` cùng đợt với thay đổi code/thiết kế. Ghi rõ nguồn yêu cầu và liên kết rationale; không khẳng định điều chưa được xác minh.
3. Với planning hoặc giao việc, ghi kế hoạch trong `sandbox/planning/`; khi chuyển công việc/tạo rationale cần handoff trong `sandbox/handoffs/` với link tới tài liệu liên quan.
4. Trước khi deploy, cập nhật variable registry trong `technical-documents/devops/`; không đặt secret thật trong tài liệu, source code hoặc repository.
5. Đối chiếu mọi thiết kế/triển khai với yêu cầu chính thức và rubric, đặc biệt các đoạn đã gom trong `assignment-requirements/pms-requirements/`; ưu tiên phương án có bằng chứng cho functional requirements, architecture requirements, trade-offs, teamwork và khả năng giải trình trong presentation.

## 5. Milestone Tracking

| Index | Status |
|---|---|
| Milestone-1 | Active |
| Milestone-2 | N/A |

## 🔗 Liên kết kiến thức
- [[00-index|Project Index]]
- [[obsidian-skills/00-index|Obsidian Skills]]
- [[assignment-requirements/pms-requirements/01-pms-requirements|PMS Requirements]]
- [[assignment-requirements/milestone-1/01-milestone-1-overview|Milestone 1 Overview and Rubric]]
- [[technical-documents/devops/00-index|DevOps Documentation]]
- [[c4-rules/00-index|C4 Rules]]
- [[communications-chanel/00-index|Communications Channel]]
- [[templates/01-meeting-minutes/01-meeting-minutes-template|Meeting Minutes Template]]
