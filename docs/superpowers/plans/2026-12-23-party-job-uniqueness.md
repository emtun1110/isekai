# Party job uniqueness implementation plan
**Goal:** Chặn hai bộ nghề giống nhau trong cùng tổ đội, giữ nguyên tiến độ.
**Architecture:** Một bộ kiểm tra ID nghề dùng chung cho Pact social và luồng Tháp cũ; xác minh phía máy chủ cả khi yêu cầu vào đội và khi thực sự vào trận.
**Spec:** docs/superpowers/specs/2026-12-23-party-job-uniqueness-design.md
- [ ] Test 32 ID, nghề trống, tên thăng chức, ID âm và ngoại lệ chưa xác định; Forge test nhận lời mời, chọn nghề, ghép đội và phòng.
- [ ] Thêm PactPartyJobs.java; dùng PactJobCombat.kit làm định danh, đọc playerdata chính thức đối với thành viên offline, không sửa dữ liệu.
- [ ] Tích hợp Pact.social, Pact.nghe/chuyen, kiểm tra đội Raid; bổ sung hook cho Isekai.act/gather/depart/join bằng patch chính xác, không cản hồi sinh.
- [ ] Biên dịch, test trước/sau, kiểm tra Forge; giữ nháp chờ duyệt phát hành.
