## ISEKAI 0.3.50 và BAT 8.3

- Astral điều chỉnh độ sáng và số đoạn dải sáng theo khoảng cách, giảm lớp trang trí sát máy quay và giảm cấp phát tạm. Giữ bốn mức /ivfx, Photon và các tín hiệu cảnh báo chính. Không thêm shader.
- Chỉ thay mã dựng hình ArtDirector, HeroConcept, Flow49 và thông tin phiên bản trong mod 0.3.49. Giữ logic chiến đấu, tiến trình, cửa hàng và đồng bộ YSM.
- BAT 8.3 giữ nguyên phím, options.txt, cấu hình HUD/VFX, cấu hình YSM trong world và maxLevel hợp lệ của host. Chỉ dùng SUA-RPG riêng khi chủ động muốn đặt lại giới hạn cấp 500.
- Trước khi thay mod, BAT lưu riêng cấu hình và tệp YSM hiện có vào ISEKAI-backups. Mỗi bản kê ghi phiên bản đích và SHA-256. Dữ liệu trùng dùng chung bản sao trong objects. Khi phát hiện sai lệch trong lúc cài, BAT thử khôi phục rồi hủy lượt cập nhật.

## Cập nhật

1. Thoát game và dừng host bằng stop. Sao lưu riêng world, saves, config, options.txt và dữ liệu người chơi. Giữ cả thư mục ISEKAI-backups. Bản sao cấu hình của BAT không bao gồm toàn bộ world.
2. Trong thư mục hiện có, dùng CAP-NHAT-BOTH.bat 8.3 cho cả hai hoặc CAP-NHAT-SERVER.bat và CAP-NHAT-CLIENT.bat riêng. Kiểm tra đúng đường dẫn. Người chơi khác cũng cập nhật client. Nếu BAT cũ chưa tự chuyển sang 8.3, tải BAT 8.3 từ bản phát hành này.
3. Kiểm tra cả hai bên hiện 0.3.50 trước khi mở lại host và vào game. Nếu có lỗi, dừng lại và giữ log cùng thư mục sao lưu.

Bộ 58 model riêng không nằm trong gói công khai. BAT đối chiếu các tệp có sẵn lúc bắt đầu, không tải lại model đã thiếu từ trước. Kiểm thử dựng hình và kiểm thử đăng nhập với dữ liệu mẫu không chứng nhận FPS trên máy cá nhân hoặc khả năng hiển thị từng model riêng.
