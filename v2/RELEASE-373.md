# ISEKAI 3.7.3 • Smart Updater 2.0

Giữ nguyên gameplay và tỷ lệ quay 3.7.2. Cài mới bằng Client.mrpack hoặc Server.zip. Bản đã cài chỉ cần tải lại BAT mới cho mỗi phía, kể cả khi đang có BAT cũ.

1. Đóng Minecraft, gõ `stop` ở server và sao lưu riêng world. Dùng Windows, Java 17 và PowerShell.
2. Chạy `CAP-NHAT-CLIENT.bat` hoặc `CAP-NHAT-SERVER.bat` ngay từ Downloads. Người vừa chơi vừa host chạy lần lượt cả hai.
3. Kiểm tra đường dẫn và phiên bản, nhập số. Nếu thiếu bản cần tìm, chọn 0 rồi dán đường dẫn thư mục chứa `mods` của client hoặc `CHAY-SERVER.bat` của server. Khi danh sách trống, dán trực tiếp.
4. Gõ Y để cập nhật. Enter để hủy. Khi đã đúng phiên bản, chỉ gõ R nếu cần cài lại bộ mod chuẩn.

Tìm kiếm có giới hạn độ sâu và số thư mục trên mỗi ổ. Hỗ trợ các vị trí phổ biến của Prism Launcher, Modrinth, TLauncher và .minecraft. Cần bản ISEKAI có JAR hợp lệ. Thư mục cập nhật thành công được nhớ riêng cho từng phía trong `%USERPROFILE%\.isekai`.

Trình cập nhật kiểm tra tiến trình, SHA-256 và nội dung gói. Bộ mod cũ, kể cả mod tự thêm, được chuyển vào `ISEKAI-backup-…` trong thư mục đã chọn. Nếu thay tệp thất bại, chương trình thử khôi phục. Nếu mất điện hoặc bị khóa tệp, kiểm tra bản sao lưu trước khi mở lại. World, nhân vật, saves, cấu hình cá nhân và server.properties nằm ngoài phạm vi thay thế.
