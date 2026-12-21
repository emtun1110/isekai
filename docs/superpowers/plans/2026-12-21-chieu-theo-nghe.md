# Chiêu theo nghề Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans. Steps are verified with red/green tests.

**Goal:** Thay hệ chiêu theo nhánh dùng chung bằng các bộ chiêu riêng theo nghề.
**Architecture:** Danh mục thuần Java dùng mã bộ/chiêu ổn định; máy chủ chọn bộ, kiểm giao dịch và thực thi; menu nhận chi tiết do máy chủ tính.
**Tech Stack:** Minecraft 1.20.1, Forge 47.4.28, Java 17, ECJ.
**Spec:** docs/superpowers/specs/2026-12-21-chieu-theo-nghe-design.md

## Global Constraints
Không đẩy main; giữ NBT cũ và nguyên Cây 400 ô; chỉ bấm mới dùng SP; mô tả khớp thi triển.
## Review Focus
Nghề khác/stale request; thiếu SP/cấp; luân chuyển chuyên môn; nhỏ màn hình; cooldown, đồng đội và vật cản.

### 1. Danh mục mới và quy tắc mua
- [ ] Viết `v2/tests/PactJobSkillsCheck.java`: 32 bộ độc lập, 5 chiêu, mốc cấp tăng, nghề sai hoặc sai bậc không mua, phân biệt thiếu cấp và SP.
- [ ] Chạy javac/Java 17, xác nhận RED.
- [ ] Tạo `PactJobSkills`: `kit(int base,int job)`, `Skill`, `Effect`, `check(Skill,int rank,int expected,int level,int sp)`; xác minh GREEN.
### 2. Chuyển nguồn học và thi triển
- [ ] Viết kiểm thử giao dịch và Forge cho từng điều kiện cùng 4 nghề mẫu; dùng `PactJobCombat` và điểm gọi hiện hữu của Pact.
- [ ] Đưa NBT mới vào không làm mất dữ liệu cũ; định danh nghề trong yêu cầu học; nối bấm phím/chiêu cuối, giữ giới hạn mục tiêu và hiệu ứng nhóm; kiểm thử lại.
### 3. Trang kỹ năng
- [ ] Viết bài UI: chỉ thấy nghề hiện tại, đọc chiêu khóa, thao tác mua từ thẻ chi tiết và gán phím không đóng màn.
- [ ] Kết nối `PactAtlas`, payload `PactSkillInfo`, giao dịch qua `PactWire`; chạy kiểm thử UI và Forge trên bản ghép.
### 4. An toàn bản thử
- [ ] Kiểm lại XP, Cây 400 ô, ba bộ gán phím, phản hồi thiếu mana, ping và HUD; nếu đường nào chưa thử thì ghi riêng; lưu bản vá, không đẩy main.
