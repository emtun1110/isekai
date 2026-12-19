# ISEKAI 3.7.5 • Smart Updater 3.1

Đang dùng BAT 3.7.4? Giữ nguyên tên và vị trí, chạy lần lượt từng BAT trong thư mục có quyền ghi. BAT 3.7.3 trở về trước cần tải BAT mới. Dùng Windows, PowerShell và Java 17. Đóng Minecraft, dừng server bằng stop và sao lưu riêng world trước khi nâng.

- Chọn 1 cho thư mục đã nhớ, S để quét lại, 0 để dán đường dẫn. Xác nhận bằng Y. Nếu đang ở bản mới nhất, Enter để bỏ qua hoặc R để sửa bộ mod.
- Phân biệt hai phía bằng dấu nhận diện, cấu trúc thư mục và mod. Tự tạo lại Server/backup. Khi xác định được gameDir của instance khác thì không chặn nhầm. Nếu thiếu thông tin, hãy đóng các tiến trình Minecraft cùng loại.
- Khóa riêng từng phía trước khi cập nhật. Kiểm tra phiên bản BAT, SHA-256, danh sách gói và trạng thái khởi động. Kiểm tra dung lượng, thử lại khi lỗi mạng, báo tiến độ.
- Từ 3.1, giữ ba bản sao BAT gần nhất mỗi phía trong %USERPROFILE%\.isekai\backups. Lần chuyển từ 3.0 vẫn có thể để lại .bak cạnh BAT cũ. Nhật ký lỗi ở %USERPROFILE%\.isekai\updater.log.
- Nếu bị gián đoạn trong lúc thay bộ mod, giữ nguyên thư mục và chạy lại cùng BAT để thử phục hồi. Mod cũ nằm trong ISEKAI-backup-… tại bản cài. Không xóa bản sao lưu khi chưa kiểm tra xong.

Cài mới bằng Client.mrpack và Server.zip. Giữ gameplay, tỷ lệ quay, định dạng lưu và world 3.7.4.
