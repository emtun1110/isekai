# Kiểm thử 3.7.2

Nền 3.7.1 `7f698aa`, Forge 47.4.28, Minecraft 1.20.1, Java 17. Qua 18 nhóm kiểm thử trên server thử riêng.

- ALBUM372 gọi đường xử lý sổ cũ với B12, B11 rồi B1–B10. Ghi nhận lại không nhân đôi 2 mảnh, không mất món. Kiểm tra mốc bộ gốc, thành tựu, đồng bộ hai lần khi thiếu huy chương và giữ quyền lợi nhân vật đã nhận thưởng. Kiểm tra 13 mẫu ở cả hai bậc mới qua điều kiện giao dịch, chỉ số và nâng cấp. Phân rã vũ khí thử B11 và B12 nhận đúng 24 và 26 mảnh.
- RESUME372 mô phỏng 5 nhân vật, mỗi người quay 10 lượt Thiên giới. Sao chép trạng thái sau khi trừ vé, nhận một món rồi nạp lại dữ liệu để nhận 9 món còn lại. Kiểm tra nhận trùng và 100.000 lượt gọi xử lý khi không còn đơn chờ.
- ORBIT360 và PRICE370 kiểm tra 10.000 giá trị đầu vào mỗi vòng trang bị, giá và thanh toán. Đối chiếu giá vé, các bảng trọng số và định dạng lưu lượt quay với 3.7.1. Giữ nguyên giá và tỷ lệ.
- Kiểm thử HUD Java2D ở 24 kích thước với bản tin rút gọn. Kiểm tra 604 hàm, 50.000 lượt chọn bố cục, 116 biến thể thư, 48 công thức và chợ 365 ngày. Đồng bộ 63 mod client và 45 mod server trong thư mục thử.
- Dùng bản sao world trial222 đã chạy 3.7.1, phục hồi ZIP sao lưu bằng gói server sạch 3.7.2. Điểm thử vẫn 337, dữ liệu isekai_pact6.dat trùng từng byte sau khi dừng. Máy chủ không tải đạt 20 TPS, 2,060 ms/tick tại lúc đo.

Chưa đo FPS client, chạy BAT trực tiếp trên Windows, giao dịch giữa tài khoản thật, mất điện lúc ghi, tải nhiều người qua mạng hoặc vận hành nhiều ngày. Log thử riêng có lỗi kết nối dịch vụ Mojang và IronsLib. World thử không chứa hồ sơ người chơi thực. Luôn sao lưu trước khi nâng.
