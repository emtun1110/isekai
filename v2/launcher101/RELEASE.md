## ISEKAI Launcher 1.0.1 chính thức • build 055 • BAT 9.1

Bản 0.3.55 cập nhật launcher trên nền 0.3.54. Giữ nguyên mã gameplay, VFX và bộ mod. Dùng cùng phiên bản cho host và client.

### Cách cập nhật

1. Thoát Minecraft và dừng host bằng lệnh `stop`. Giữ một bản sao riêng của world, saves, config, options và bộ YSM trước khi cập nhật.
2. Tải một BAT mới bên dưới. Chọn **CAP-NHAT-BOTH.bat** khi vừa chơi vừa host trên máy này, **CAP-NHAT-CLIENT.bat** khi chỉ chơi hoặc **CAP-NHAT-SERVER.bat** khi chỉ host.
3. Mở BAT, chọn thư mục cài hiện có. Với host, chọn thư mục cha chứa `Server`. Chạy Kiểm tra, xem đúng thư mục và dung lượng, sau đó chọn cập nhật. Không giải nén gói cài mới đè lên bản đang chơi.
4. Nếu thấy báo thiếu model hoặc bản sao lỗi, kiểm tra chi tiết và ưu tiên khôi phục thử vào thư mục riêng. Không xóa bản sao cũ.

### Bảy lỗi đã xử lý

- Thống nhất thư mục hiển thị, kiểm tra, sao lưu và cài đặt. Chặn kế hoạch đã đổi đích hoặc phiên bản.
- Nút sửa dùng cùng quy trình xác nhận và chọn lại thư mục. Yêu cầu xác nhận khi kế hoạch có mod ngoài danh sách.
- Đối chiếu nội dung bản sao với SHA-256. Tách bản cũ thiếu mã kiểm tra, bản hỏng và bản xác minh được.
- Phát hiện tệp hỏng hoặc thiếu trong bộ 58 model đã nhận diện, kiểm tra trước và sau cài đặt. Máy nhận đồng bộ từ host không cần cài thêm bộ riêng.
- Đọc tên world tiếng Việt theo UTF-8 và chuỗi escape trong server.properties.
- Tách phiên bản launcher, mã bản dựng, phiên bản game và số kỹ thuật BAT.
- Dọn tệp mặc định tạm khi thoát, giữ kho tải dở.

### Sao lưu và hỗ trợ

- Kiểm tra dung lượng theo dữ liệu hiện có. Tra cứu lịch sử, ghi chú cập nhật và xuất báo cáo chẩn đoán.
- Khôi phục thử hoặc chọn riêng thiết lập và model. World được giải nén sang thư mục mới để kiểm tra, không tự thay world đang chơi. Bản sao cấu hình không thay cho bản sao world.
- Gói công khai không chứa 58 model cá nhân. Launcher không thể tự tạo lại dữ liệu đã mất nếu không còn bản sao. Kiểm tra tệp không xác nhận khả năng hiển thị trên hai máy trong game.
