# ISEKAI 0.1.13 • Bản ổn định

Đóng Minecraft, dừng server bằng `stop` và sao lưu toàn bộ world trước khi nâng cấp. Dùng Java 17, cập nhật cả hai phía. Máy vừa chơi vừa host chạy **CAP-NHAT-BOTH.bat**. Máy chỉ chơi dùng CLIENT, máy chủ riêng dùng SERVER. Hai gói Smart dành cho BAT.

- Mây Đào kiểm tra lại vụ trước khi trừ ngọc, chặn lai giống khi một trong hai thú đang thám hiểm. Phản hồi thao tác cũ không mở lại bảng đã đóng.
- Mũi tên mới giữ thông tin vũ khí khi tải lại vùng. Mũi tên cũ thiếu thông tin không lấy chỉ số từ vũ khí đang cầm.
- Tháp kiểm tra kỷ lục cũ khi đánh lại tầng thấp. Khi nhận thư thắng boss, thành viên đủ điều kiện có thể đóng góp cho cùng bang trong cùng mùa, tối đa một lần mỗi bang mỗi trận. Không hồi tố thư cũ thiếu dữ liệu bang.
- Xóa phản hồi HUD khi ngắt kết nối. Giữ ping tổ đội, cây kỹ năng, gameplay và tỷ lệ quay.
- Ba BAT tự cập nhật, không thêm menu. SERVER và BOTH kiểm tra thêm SHA256.txt và backup/Backup.class của server. BOTH tránh đọc lại toàn bộ mod khi bộ cài đã đúng. Giữ bản sao chứa mod không xác minh được, kể cả khi trùng tên mod chính thức. Có thể tốn thêm dung lượng.
