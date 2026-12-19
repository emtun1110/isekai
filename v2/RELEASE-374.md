# ISEKAI 3.7.4 • Smart Updater 3.0

Tải một lần BAT mới cho mỗi phía đang dùng. BAT 3.7.3 ngoài thư mục game chưa tự thay chính nó. Đặt BAT mới ở nơi có quyền ghi như Desktop, có thể đổi tên và giữ đuôi .bat. Dùng Windows, Java 17 và PowerShell.

Mỗi lần mở, BAT kiểm tra SHA256.txt của bản chính thức mới nhất trên GitHub. Nếu BAT của đúng phía đã thay đổi, chương trình tải, kiểm tra SHA-256, sao lưu cạnh tệp gốc với đuôi .bak, thay tại chỗ và chạy lại. Nếu bản mới không khởi động được, trình cập nhật thử phục hồi bản cũ. Nếu bị mất điện, có thể đổi đuôi bản sao lưu về .bat để chạy lại. Lỗi cập nhật game sau khi BAT khởi động thành công được xử lý riêng.

Đóng game, gõ stop ở server và sao lưu riêng world trước khi nâng. Chọn thư mục game, gõ Y để cập nhật hoặc Enter để hủy bước cập nhật game. Chọn 0 để nhập đường dẫn khác. Mod riêng chuyển vào ISEKAI-backup trong bản cài. Chủ máy vừa chơi vừa host chạy từng BAT. Cài mới dùng Client.mrpack và Server.zip.

Giữ gameplay, tỷ lệ quay và định dạng dữ liệu 3.7.3. Không thay world, nhân vật hay cấu hình cá nhân. Tự cập nhật cần kết nối GitHub và định dạng phát hành tương thích.
