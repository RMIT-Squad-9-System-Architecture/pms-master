---
tags: [technical-documents, external-systems, pms, cps]
aliases: [Team 19 trả lời tin 31 về rating]
status: received
created: 2026-12-15
updated: 2026-12-15
---
# Team 19 trả lời tin 31 về rating giữa hai CP

> [!abstract] Tóm tắt
> Team 19 đồng ý toàn bộ tin 31: mỗi CP giữ review và tính điểm cho khách mình, Rating Sharing hỏi CP nguồn qua `pms.rating.summaries`; nhận `pms.rating.reviews` (10 review mỗi trang, mới nhất trước, PMS chỉ chuyển, không lưu) và điểm gộp theo `reviewCount` cho khách sạn của chính squad mình; nhận cả bốn điểm còn mở (10 phút, 24 giờ giữ nguyên `asOf`, thiếu nguồn không thành 0) để chốt ở buổi họp squad 16/12/2026; đồng ý cách áp cho Squad 4. Ý mới duy nhất: khách sạn chưa có review hiện "No reviews yet", không hiện 0 sao.

**Điều hướng:** ⬆ [[technical-documents/external-systems/phase-4-payment-contract-details/answers/00-index|Trả lời của Phase 4]]

**Nguồn:** bình luận của @s4045608 (Team 19) trên commit 419ede4 (tin 31), 2026-12-15 15:57 (giờ Việt Nam): https://github.com/RMIT-Squad-9-System-Architecture/pms-master/commit/419ede4fc41cc3e2b7a3dcae058f41ef92da4635#commitcomment-215298340. Nội dung dưới đây giữ nguyên văn.

---

@ddl0620

Team 19 agrees with the proposed direction, with the following feedback.

1. Rating ownership

Each CP stores its own customers' reviews and calculates their rating summaries. Rating Sharing retrieves these summaries from each source CP through pms.rating.summaries.

2. Proposed additions
- Review texts: We support pms.rating.reviews, with 10 reviews per page, newest first. PMS should relay public review content without storing it. This requires an extension to our current contract, which only supports rating summaries.
- Combined ratings: We support displaying a combined rating for a squad's own shared providers, weighted by reviewCount. This requires an additional CP-to-PMS request. If PMS is unavailable, CP can display its local rating and indicate that some sources are missing.

3. Four open points

We suggest the following for discussion on 16 December.

| Point | Team 19's proposal |
|---|---|
| Rating ownership | Each CP calculates ratings from its own customers' reviews. |
| Refresh strategy | Refresh on demand when a summary is missing or older than 10 minutes. |
| Stale data | Retain the last valid summary for up to 24 hours, preserving its original `asOf` timestamp. |
| Partial results | Return available summaries and flag missing sources. Never treat an unavailable source as zero reviews. |

4. Squad 4

We agree with Team 18's approach. PMS retrieves ratings from CP Squad 9 and CP Squad 10 only. PP Squad 4 displays the results without storing or calculating ratings. Providers with no reviews should display "No reviews yet" instead of a zero-star rating.

---

## 🔗 Liên kết kiến thức
- [[technical-documents/external-systems/phase-4-payment-contract-details/answers/31-team-18-ratings-to-team-19|Tin 31 của Team 18]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/answers/29-team-19-pms-answer|Tin 29 của Team 19]]
- [[design-rationales/01-pms-plan|Kế hoạch PMS]]
- [[technical-documents/external-systems/phase-4-payment-contract-details/answers/00-index|Trả lời của Phase 4]]
