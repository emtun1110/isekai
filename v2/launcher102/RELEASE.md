## ISEKAI 0.3.56 • Launcher 1.0.2 • BAT 9.3

### Cập nhật an toàn

1. Thoát Minecraft, nhập `stop` trên host và đợi lưu xong. Giữ bản dự phòng riêng của world, saves, config, options.txt và model trước khi cập nhật.
2. Nếu vừa chơi vừa host, dùng CAP-NHAT-BOTH.bat. Máy chỉ chơi dùng CLIENT, máy chỉ host dùng SERVER. Kiểm tra đúng thư mục trước khi xác nhận. Không giải nén bản cài mới đè lên bản cũ.
3. Cập nhật cả hai bên lên 0.3.56, dùng CHAY-SERVER.bat chính thức. Ngừng dùng file CHAY-HOST-RC1.bat của gói thử trước. Kiểm tra log sau khi mở host và chờ nạp hết các chiều.
4. Nếu thiếu world hoặc model, dừng và đối chiếu thư mục trước khi chơi tiếp. Bản công khai không chứa bộ model cá nhân.

### Thay đổi

- Công cụ sao lưu host đọc tên world tiếng Việt UTF-8 và chuỗi escape. Nếu tên không tồn tại mà có world khác, host dừng để tránh tạo nhầm bản đồ. Sao lưu bổ sung treasure.txt, user_jvm_args.txt và defaultconfigs nếu có.
- Launcher kiểm tra lại danh sách, kích thước và thời điểm sửa mod trước khi ghi. Đổi chế độ sẽ đặt lại thông tin cũ. Phục hồi có dự trù dung lượng, kiểm tra lại bản kê và kiểm tra bộ model riêng. Bản kê thiếu mã xác minh chỉ được phục hồi thử.
- Cài mới đổi phím Cataclysm X/C/V/Y lần lượt sang Insert/Home/End/F8 và TrashSlot T sang F9 để tránh trùng kỹ năng và chat. Bản cập nhật giữ options.txt hiện có. Nếu vẫn trùng, chỉnh trong Điều khiển. Giữ nguyên công thức sát thương, cân bằng, tiến trình, kỹ năng và VFX.

### Phạm vi kiểm thử

Kiểm thử logic, chiến đấu trên Forge với nhân vật mô phỏng, giao diện Windows, menu game, sao lưu và phục hồi. Chưa xác nhận hiển thị 58 model trên hai máy vật lý. YSM client không hỗ trợ môi trường máy ảo đã thử. Photon có thể ghi lỗi FXEditor khi nạp host. Kiểm tra thêm nếu server không vào được trạng thái Done.
