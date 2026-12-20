Chỉ sửa trình cập nhật. Giữ nguyên gameplay, HUD, tỷ lệ quay và world.

- **CAP-NHAT-BOTH.bat** cập nhật Client và Server trên cùng máy.
- **CAP-NHAT-CLIENT.bat** chỉ cập nhật Client.
- **CAP-NHAT-SERVER.bat** chỉ cập nhật Server.

Đóng game, dùng `stop` để dừng server và sao lưu world trước khi chạy. Ba BAT 3.8.3 tự nhận bản mới khi mở. Nếu lần cập nhật chung trước bị ngắt, hãy chạy lại BOTH.

Bản 3.8.4 khôi phục cả hai bên trước khi cho phép cập nhật riêng sau sự cố, đưa file mới tạo vào bản sao khi hoàn tác, phát hiện mod Forge trùng ID dù đổi tên và kiểm tra SHA-256 của CHAY-SERVER.bat. Khi sửa, bộ mod cũ và file khởi động đã tùy chỉnh được chuyển vào ISEKAI-backup.
