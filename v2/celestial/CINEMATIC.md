# Celestial Forge — xưởng hiệu ứng điện ảnh (phần tinh chỉnh sau 5/5)
24-12-2026

## Bổ sung
- Alt+V: 6 tab xem trước trực tiếp, bậc I–XII tăng/giảm, phát lại/dừng/tiếp, 3 mức chuyển động Tĩnh/Mượt/Điện ảnh tách khỏi 4 preset đồ họa. Chế độ hiệu lực hiển thị theo thiết lập hạt Minecraft. Lưu cấu hình cũ (mode/layers) và trường motion mới.
- Mesh kiếm khí, pháp trận và kết giới được hiển thị có bề mặt và ánh màu, không chỉ điểm rời. Mô phỏng trong menu dùng đúng mesh hình học của game và cùng công thức tiến độ/ánh sáng; vòng xem trước chậm lại để dễ quan sát.
- In-game ribbon xuất hiện dần, chạy sáng theo vệt, giữ dư ảnh và tan; mode Đẹp tối đa 12 tick, cân bằng 8; giữ 10 cảnh tối đa, giới hạn hạt 112/56/24, số vertex mỗi cảnh cũ. Pháp thuật thường thêm vòng nhỏ tại nơi trúng đòn, không thêm G giả hoặc phạm vi trúng. Cánh bậc cao có nhịp, bước lệch, bank và flex mạnh hơn ở mode hiệu lực Điện ảnh; không đổi hitbox, vật lý, bay, mana, NBT, server hoặc protocol.
- Sửa fixture Windows Update0321Test canonical hóa thư mục temp (Windows short-path); giữ nguyên kiểm tra canonical nghiêm ngặt của updater và toàn bộ bài bảo toàn dữ liệu. Build/Forge/Linux trước đó đã đạt; Windows run 51539407591 dừng trước publish do Sai Server; chưa phát hành 0.3.21.

## Kiểm thử
- ECJ không lỗi; 352.200 mẫu chuyển động clip vào mesh ban đầu, 768 cấu hình, khả năng đọc cấu hình 0.3.21 cũ, giới hạn mật độ và pháp trận hit nhỏ PASS.
- Candidate mới kiểm 9.504 model cơ bản, 2.016 trạng thái và 764 model legacy; bản thử UI đã vào world Forge, Alt+V mở, chọn Đẹp rồi Dừng. Kiểm tiếp trên bản clean cuối, kiểm lại cổng release Forge/Windows trước phát hành.
