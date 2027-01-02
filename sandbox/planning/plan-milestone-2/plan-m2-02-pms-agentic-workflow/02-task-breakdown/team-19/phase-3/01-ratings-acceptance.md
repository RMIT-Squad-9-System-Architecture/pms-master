---
id: PLAN-PMS-M2-02
tags: [planning, milestone-2, pms, rating, acceptance]
status: Draft
created: 2027-01-01
updated: 2027-01-02
---

# Nghiệm thu Rating Sharing liên portal

> [!abstract] Phạm vi
> Checklist Phase 3 của Team 19 cho PMS-API-16 đến 20. Đây là kế hoạch kiểm thử kèm liên kết bằng chứng source/fixture theo từng mốc, không phải biên bản nghiệm thu liên portal, không phải card mới và không thay đổi hợp đồng hay trạng thái card.

**Điều hướng:** ⬆ [Phase 3](00-index.md) · [Team 19](../00-index.md) · [Definition of Done](../../01-definition-of-done.md)

## 1. Điều kiện để chạy

- [ ] Ghi SHA và image digest của PMS, hai Customer Portal và Provider Portal được chọn, cùng pin [P5](../../../../../../../technical-documents/pms-contract/05-rating-operations.md), [P3 §11](../../../../../../../technical-documents/pms-contract/03-provider-portal-operations.md) và [P1](../../../../../../../technical-documents/pms-contract/01-search-operations.md). Đối chiếu pin và phê duyệt với [CP #98](https://github.com/ISYS3462-Squad10HN/customer/issues/98) và [CP #267](https://github.com/ISYS3462-Squad10HN/customer/issues/267). P5 vẫn là đề xuất; việc Team 19 đã review thiết kế, đề xuất của Squad 10 được theo dõi tại CP #98 và hoạt động trên fixture không thay cho xác nhận contract giữa các squad.
- [ ] Squad 9 và các owner liên quan xem xét đúng commit; CI chạy `./mvnw -B -ntp verify` với PostgreSQL/Kafka. Không dùng kết quả build, fixture hoặc replay offline thay cho biên bản chạy liên portal: theo yêu cầu assignment, mock không được tính là PMS liên squad. [CP #398](https://github.com/ISYS3462-Squad10HN/customer/pull/398) chỉ là replay offline.
- [ ] Team 18 chấp thuận view của RS-01, nối vào Listing Search và xác nhận cách báo nhu cầu refresh. Thay dữ liệu thiếu mặc định bằng truy vấn view chỉ đọc chưa tự tạo refresh. Theo dõi thay đổi và SHA ở nơi review mã nguồn được phép truy cập.
- [ ] Owner xác nhận đúng broker/ACL cho hai nguồn khách hàng Squad 9 và Squad 10; chỉ thêm Provider Portal Squad 4 vào lượt chạy khi đội đó xác nhận phạm vi. Kiểm cấu hình topic theo P5 §4, gồm cả hai topic phản hồi review có delete retention một giờ. Chủ broker xử lý cấu hình và bí mật qua kênh riêng; không đưa credential, giá trị IP hay dữ liệu khách thật vào bằng chứng.
- [ ] Dùng provider và review tổng hợp trong môi trường Testing đã được cho phép. Có ít nhất một provider đang chia sẻ, một provider không chia sẻ và một provider bị rút listing trong bài kiểm. Xác nhận luồng LS-02, danh tính nguồn và người chịu trách nhiệm thu hồi cấu hình thử sau khi chạy.

## 2. Đối chiếu phạm vi và quyết định trước khi chạy

| Nguồn công khai | Nội dung áp dụng | Còn phải xác nhận |
|---|---|---|
| [PMS #19, review Team 19](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/19#pullrequestreview-6405985704) và [ghi nhận của Team 18](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/19#issuecomment-7883951927) | Tách topic người hỏi/nguồn, chỉ tính review của khách của từng CP, điểm có trọng số và HALF_UP, phân biệt thiếu nguồn với zero, nhãn preset công khai và điểm con độc lập. P3 §11 đã liên kết P5. | P5 vẫn Proposed; Team 17 xác nhận P3 §11, topic/retention; Team 20 và Squad 4 xác nhận phần của mình. Không coi review thiết kế là vận hành đã nghiệm thu. |
| [PMS #25](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/25) và P1 §7 | `ANY` giữ thứ tự snapshot; giá trị rating đọc lại theo từng trang. Không gộp lại rating đã được PMS tính cho provider nước ngoài. | Team 18 ghép view, kiểm đúng thứ tự, giới hạn và lỗi khi listing cuối cùng bị rút. |
| [CP #267](https://github.com/ISYS3462-Squad10HN/customer/issues/267), [CP #98](https://github.com/ISYS3462-Squad10HN/customer/issues/98) | Bốn luồng PMS-API-17 đến 20 có gate adoption riêng; pin nguồn, pin runtime và bằng chứng trên broker thật là ba việc khác nhau. | CP xác nhận đủ cả vai nguồn và người hỏi, mapping browser, listener và quyền theo đúng pin. |
| [CP #268](https://github.com/ISYS3462-Squad10HN/customer/issues/268), [PP #165](https://github.com/ISYS3462-Squad10HN/provider/issues/165) | Feed review trực tiếp CP–PP là phạm vi riêng, không phải PMS-API-18/20 hoặc PMS-API-16. | Không lấy demo/mock cục bộ hoặc kết quả của feed trực tiếp để đánh dấu các case liên PMS đạt. |

- Mốc chung Phase 3 là 03/01 theo [biên bản kickoff](https://github.com/ISYS3462-Squad10HN/customer/issues/441). CP #267 có mục tiêu 04/01; xác nhận cửa sổ chạy liên PMS và người phụ trách sớm. Nếu không kịp, ghi rõ hạn chế, case chưa chạy và lịch tiếp theo thay vì đóng card ngày 03/01.
- Xác nhận cho mỗi phiên: đúng môi trường non-production, principal và quyền hạn tối thiểu được owner duyệt, mỗi trao đổi có đúng một responder thật hoạt động. Không dùng dữ liệu cũ của fixture hoặc tự fallback từ đối tác thật sang mock. Mọi chuyển cấu hình và khôi phục phải do owner cho phép; các chi tiết truy cập chỉ trao đổi ở kênh riêng.

## 2a. Mã nguồn và bằng chứng đã ghi nhận ngày 02/01/2027

Các PR triển khai thuộc `pms-service`, còn tài liệu và kế hoạch thuộc `pms-master`. Mốc dưới đây là bằng chứng lịch sử tại SHA được ghi, không thay cho CI và review của head mới hay phê duyệt merge.

| Phase / Card | PR | Phạm vi và bằng chứng còn thiếu |
|---|---|---|
| 1 / RS-01 | [#24](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/24) | Rating migration, view chỉ đọc, refresh theo nhu cầu và gộp có trọng số. Sửa xử lý lệch đồng hồ có giới hạn, giữ nguyên `asOf` nguồn. Tại [`db673ae1`](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/commit/db673ae1090799c34abb9b3e38341807e7cfd59c), kiểm lại provider còn chia sẻ ngay trước khi enqueue, giữ retry đã phát hợp lệ và chỉnh lớp consumer; kiểm Java tập trung đã đạt, CI Docker [đang chờ](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/actions/runs/53320007475). Cần review lại revision cuối. |
| 2 / RS-02, shared core | [#26](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/26) | Transport review tạm thời, rollback/savepoint, replay bằng partition/offset và chẩn đoán không ghi payload. [#25](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/25) đã được thay thế, không merge cả hai. Team 17 approve `23ce4bce`; head [`f5d015f2`](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/commit/f5d015f22725f612b77e6135dff9738d28a131da) đã qua kiểm tập trung, [CI đang chạy](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/actions/runs/53316092157), cần kiểm revision cuối. |
| 2 / RS-02 và RS-03 | [#27](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/27) | Relay và partner summary; đã sửa xử lý nhiều request hết hạn, đồng thời và giới hạn thời gian gửi kết quả. Tại [`e1b29872`](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/commit/e1b298720a03dd941b7679a443e9ea3abe4168bb), xoay con trỏ retry công bằng theo thứ tự UTC, không thêm migration; test relay chuẩn bị/rút listing qua handler LP-01/02 trong transaction, chỉ đọc `listing.active_listing`. Biên dịch, test tập trung và SQL regression trên PostgreSQL 14 dùng một lần đã đạt. CI xanh tại revision trước [`42de1013`](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/actions/runs/53316091770); [CI revision mới](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/actions/runs/53320226189), full Docker/broker và review revision mới vẫn cần. |
| 3 / shared handoff | [#32](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/32) | Kiểu `SearchRatingDemand` ở common tại [`467ba71c`](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/commit/467ba71c53ab7e1dc490f1796fb94799c440744e); không thêm Kafka topic hay contract field; [CI đang chờ](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/actions/runs/53318421637). Chờ Team 17/18 xác nhận chủ sở hữu và điểm phát tín hiệu thực tế. |
| 3 / rating integration | [#33](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/33) | Worker sau commit, giới hạn hàng đợi/concurrency, không chặn Search. Head [`13ce74ef`](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/commit/13ce74ef702ff91bcc190b0bd5be5b13272b89e0) gồm #27 `e1b29872` và #32; test dùng LP-01 thay cho ghi bảng listing trực tiếp và giới hạn override broker ở loopback trong fixture. Biên dịch Java 21 và test event/listener/guard tập trung đã đạt. Chạy broker cục bộ mới dừng trước ACK LP-01 do lỗi coordinator, chưa có kết quả E2E; [CI Docker đang chờ](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/actions/runs/53320368175). Chưa thay thế reader thiếu rating trong Listing Search thật. |

- Thứ tự review/merge được Team 17 đề nghị: #26 → #24 → #27; chỉ merge khi kiểm đúng revision và Squad 9 phê duyệt. #26 và #32 là PR common riêng; Team 17 và tất cả team đọc phần common thay đổi phải review theo AGENTS.md. #32 cần Team 18 xác nhận điểm phát tín hiệu; #33 giữ base `main` theo quy ước branch, không merge trước các prerequisite riêng; sau khi ghép, kiểm diff còn lại, CI và review K1–K10. [#15](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/pull/15) của Team 18 đã được Team 17 approve tại `17bf81f` và [CI xanh](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/actions/runs/53299735442), vẫn chưa merge tại mốc này. Đây là thay đổi LS-03 và baseline LS-02, không phải nối view hay phát event; cần kiểm lại baseline sau merge. Test amenity lặp vẫn có thể không ổn định và hiệu năng tên dài còn được theo dõi.
- [Bằng chứng triển khai tại `ce5682a2`](https://github.com/RMIT-Squad-9-System-Architecture/pms-service/blob/ce5682a258385a668f61c40e47ba88bd60c8014e/docs/team-19-ratings-acceptance.md) ghi test journey tại `be9df5f` với PostgreSQL và hai Kafka broker; test phát event thay Search và dùng portal fixture. CP source adapter tại `05b0b49c` đã xử lý dữ liệu review tổng hợp; đây không phải chạy hai CP và PP đã triển khai, không chứng minh ACL/retention môi trường chia sẻ.
- Chính sách thời gian chưa đồng nhất: PMS #24 chấp nhận lệch đồng hồ nguồn tối đa 5 giây theo review Team 17, không đổi `asOf`, nhưng CP #577 tại `1e7ea3a6` vẫn từ chối timestamp sau thời điểm nhận tại CP. Hai owner phải thống nhất chính sách và kiểm trường hợp tại biên thời gian trên cả hai bên trước khi activation; không sửa timestamp nguồn hay nới rule của CP đơn phương. Đây là câu hỏi tích hợp, không phải thay đổi P5.
- CP: các PR [#547](https://github.com/ISYS3462-Squad10HN/customer/pull/547), [#548](https://github.com/ISYS3462-Squad10HN/customer/pull/548), [#549](https://github.com/ISYS3462-Squad10HN/customer/pull/549), [#550](https://github.com/ISYS3462-Squad10HN/customer/pull/550) đã merge phạm vi đề xuất/source/UI. Reader [#577](https://github.com/ISYS3462-Squad10HN/customer/pull/577) đang review và chưa kích hoạt; [#557](https://github.com/ISYS3462-Squad10HN/customer/pull/557) chỉ cung cấp responder fixture Testing. Giữ gate #98/#267 trước khi mở transport/route.

## 3. Case matrix

| Phần | Lượt kiểm thực tế | Kết quả cần thấy |
|---|---|---|
| RS-01, PMS-API-17 | Tìm provider mới qua Listing Search, đọc đồng thời, sau đó đọc lại khi nhận được bảng điểm. Kiểm P5 §11 #1–5. | Lần đọc lạnh không đợi broker. Hai nguồn thiếu là `null` cùng `missingSources`; chỉ “chưa có review” khi cả hai trả 0. Một refresh đang chạy cho mỗi provider/nguồn, và sau câu trả lời hợp lệ thì đọc lại được điểm. |
| RS-01, phép gộp và nguồn | Dùng đúng ví dụ P5 §11 #1: 4.0/10 và 4.6/30; thử zero/zero, zero/missing, missing/missing; gửi lại row cùng nguồn và phản hồi không đúng nguồn. | Điểm 4.5 từ 40 review; mỗi nguồn đúng một lần, `asOf` gộp là cũ nhất của các row hợp lệ; missing không thành zero. CP hiển thị rating do PMS gộp cho provider nước ngoài, không cộng thêm review bản địa. |
| RS-01, fresher reply | Sau một timeout, kích hoạt lượt đọc mới; đưa phản hồi hợp lệ, còn mới của correlation cũ vào trước khi PMS nhận lượt gửi hoặc retry mới từ hàng đợi. Đọc lại sau 10 phút. | Lượt chưa được nhận từ hàng đợi không gửi nếu dữ liệu đã đủ mới; không tự refresh chỉ vì quá 10 phút mà không có lần đọc. Correlation từng gửi vẫn nhận được phản hồi mới hơn và không bị ghi lùi `asOf`. |
| RS-01, source outage | Dừng có kiểm soát một nguồn; thử cache 2 giờ, 25 giờ, rồi cho nguồn quay lại. | Dữ liệu còn dùng được giữ nguyên `asOf`; dữ liệu quá 24 giờ thành missing, không thành 0. Nguồn còn lại tiếp tục hoạt động. Đo chờ 3 giây, resend sau thêm 1 giây, chờ tiếp 3 giây (tổng 7 giây) trên broker thật, không suy từ timer cục bộ. |
| RS-02, PMS-API-18/20 | Hai CP đổi vai nguồn/người hỏi. Tạo, sửa, ẩn/xóa review; giữ opaque cursor khi thêm review giữa hai trang; kiểm preset-only, score rời, nội dung giống HTML; dừng nguồn trong khi xem đánh giá. P5 §11 #6–9, #11. | Không lặp/bỏ qua review cũ khi sang trang, thay đổi thấy trong tối đa 60 giây; nội dung giống HTML hiện dưới dạng văn bản. Nguồn mất phản hồi khoảng 7 giây trả `RATING_SOURCE_UNAVAILABLE` và nêu nguồn; vẫn thấy review bản địa của portal. |
| RS-02, ràng buộc dữ liệu | Dùng marker tổng hợp khác nhau cho hai chiều, thử lỗi trả về, retry, rollback và listing rút trước khi trả kết quả. Kiểm outbox, dedup store, log và DLT bằng kết quả đã khử dữ liệu nhạy cảm. | Không lưu nội dung review hoặc opaque cursor thô vào DB/log/DLT; mỗi trang chỉ giữ để chuyển tiếp. Metadata định tuyến có thể giữ fingerprint SHA-256 của cursor trong thời gian trao đổi, chỉ để kiểm tra resend trùng; không lưu cursor gốc, nội dung review hoặc dựng lại cursor từ fingerprint. Không chuyển ID khách, booking ID, email hay số điện thoại. Không phát trang của provider không còn chia sẻ. Không chấp nhận reply đến muộn/correlation sai. |
| RS-03, PMS-API-19 | CP hỏi batch có provider đang chia sẻ và không chia sẻ, một nguồn mất phản hồi. P5 §11 #10. | Bỏ dòng của squad đang hỏi, bỏ provider không chia sẻ ở cả hai mảng; trả dữ liệu khả dụng và `missingSources` trong khoảng 3 giây; không sử dụng local PP transport làm bằng chứng PMS. |
| RS-03, PMS-API-16 | PP hỏi 1 đến 100 provider do mình sở hữu, batch sai ownership hoặc chưa chia sẻ; chạy lại khi thiếu nguồn. | Cả hai nguồn khi đủ; batch không hợp lệ trả `INVALID_REQUEST` với `details.providerIds`, mất nguồn không kéo cả batch thành unavailable. PP chỉ hỏi lúc hiển thị, không giữ bản sao; dữ liệu của provider không thuộc PP không bị lộ. |
| CP hiển thị kết quả | CP chủ provider có 4.2 từ 20 review và nhận 4.8 từ 5 review nguồn khác qua PMS-API-19; thử khi PMS không trả lời. | 4.3 từ 25 review (điểm local làm tròn một chữ số trước khi gộp); nếu mất PMS thì giữ điểm local và thông báo thiếu nguồn. Provider không chia sẻ chỉ hiển thị điểm local, không gắn nhãn thiếu rating liên PMS. |
| Bàn giao LS-02 | Qua request search/detail thật, chạy `ANY` có hơn 50 ứng viên xếp hạng, trang nhỏ hơn giới hạn; đọc trang tiếp theo, thử lỗi và rollback, rút listing cuối cùng. | Chỉ provider thực sự xuất hiện trong trang/detail thành nhu cầu refresh; giữ thứ tự snapshot, không báo nhu cầu từ lỗi/rollback; search không đợi nguồn CP, hướng tới 1 giây. Khi listing cuối bị rút không trả lại provider như còn chia sẻ. |

## 4. Bàn giao Team 18

- Lấy provider ID và bộ trường `overallAverage`, `reviewCount`, `asOf`, `missingSources` qua view chỉ đọc do Rating Sharing công bố. Provider chưa có dòng cần left join/fallback thành thiếu cả hai nguồn, không đổi thành zero. Chỉ cấp quyền đọc view, không đọc hoặc ghi bảng của Rating Sharing.
- Cùng thống nhất một tín hiệu nội bộ mang batch UUID của provider thực sự được trả về trong trang search thành công hoặc detail, giới hạn theo trang (tối đa 50). Không phát nhu cầu cho toàn bộ ứng viên xếp hạng `ANY`, truy vấn view, trang rỗng hay lỗi. Đây là phương án tích hợp đề xuất, cần owner phê duyệt, không thêm topic hay field mới.
- Đề xuất phát tín hiệu ở bước cuối của handler sau khi dựng câu trả lời thành công, trong transaction xử lý request; Rating Sharing chỉ nhận để xếp hàng refresh sau commit. Kiểm rằng không có refresh sau lỗi hoặc rollback. Không import service giữa module, không biến truy vấn view thành ghi, không để Search chờ Kafka; không thay đổi snapshot thứ tự của trang đang đọc.
- Khi đọc view, kiểm giá trị decimal, tổng review count theo phạm vi kiểu dữ liệu đã thống nhất và `asOf` cũ nhất. Không mặc định null thành zero; nếu chưa thống nhất kiểu dữ liệu hoặc thông báo thiếu nguồn thì ghi câu hỏi cho owner thay vì đổi contract.
- Team 18 xác nhận case “cold → fresh” qua đầu vào tìm kiếm thật, không chỉ gọi service của Rating Sharing trực tiếp trong test. Nếu view hoặc demand chưa được nối, ghi rõ Phase 3 chưa đạt và giữ card mở.

## 5. Biên bản để chốt

- Ghi người chạy/người xác nhận, thời điểm, pin chính xác, môi trường, case pass/fail/chưa chạy, log/correlation đã khử dữ liệu nhạy cảm và ảnh hai phía. Tách bằng chứng source, CI, replay offline và live Testing.
- Chỉ báo đạt sau khi hai CP kiểm cả hai vai, PP kiểm PMS-API-16, Team 18 xác nhận view/demand, owner xác nhận ACL/retention, và review độc lập của Squad 9 xong. Khi thiếu đối tác hoặc không có signed Testing, ghi blocker/owner; không đóng card/issue hay mở tính năng tự động.
- Ghi đường xử lý lỗi và cách tắt đường thử nghiệm, giữ luồng portal hiện tại; không deploy hoặc thay đổi broker thật từ checklist này.

## 🔗 Liên kết kiến thức

- [[technical-documents/pms-contract/05-rating-operations|P5: Rating operations]]
- [[technical-documents/pms-contract/03-provider-portal-operations|P3: Provider Portal operations]]
- [[technical-documents/pms-contract/01-search-operations|P1: Listing Search operations]]
- [[design-rationales/01-pms-plan|PMS Plan]]
- [[assignment-requirements/pms-requirements/01-pms-requirements|Yêu cầu PMS của assignment, mục 1.3 và 2.2]]
- [RS-01](../phase-1/RS-01-summary-copy.md) · [RS-02](../phase-2/RS-02-review-relay.md) · [RS-03](../phase-2/RS-03-partner-summaries.md)
- [P5 review #19](https://github.com/RMIT-Squad-9-System-Architecture/pms-master/pull/19)
- [CP #441: kế hoạch và phân công](https://github.com/ISYS3462-Squad10HN/customer/issues/441) · [CP #267: nghiệm thu PMS ratings](https://github.com/ISYS3462-Squad10HN/customer/issues/267)
