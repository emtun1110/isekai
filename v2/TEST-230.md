# 2.3.0 • Kiểm thử

JAR phát hành có SHA-256 `e7e23b749c5581374653951bfb709a105aef7e721c8ca71b4405648cd5b252c3`. Gói thử output/probe.jar chứa mã kiểm thử riêng.

- `python3 v2/verify.py` phân tích 372 hàm bằng bộ lệnh Minecraft 1.20.1, 0 lỗi. Kiểm tra 50.000 lựa chọn phòng với 30 mẫu cùng các liên kết của 48 loại quà.
- `bash v2/tests/run.sh` mô phỏng HUD bằng Java2D trên 24 kích thước. Kiểm tra điều hướng, khung sau đổi độ phân giải, tham số, chặn xác nhận giá cũ, phản hồi trang trễ, tìm kiếm và loại nút kho trùng. Đã chuyển thanh thể lực vào vùng thông báo để tránh đè thanh vật phẩm.
- Forge localhost mở bản sao world 2.2.2. Người chơi mô phỏng Check222 đọc 337 Tinh sa, dựng 17 trang động. JAR phát hành mở và lưu bản sao riêng, vẫn có 337 Tinh sa và SHA-256 của data/isekai_pact6.dat trùng bản gốc.
- Trên bản sao dùng một lần với JVM -DtestAuction230=true và probe.jar, thử giữ 5, từ chối lặp giá và phiên cũ, tăng lên 10 chỉ giữ thêm 5. Bài này thay đổi số dư, không chạy trên server thật.
- Gọi hàm dựng lần lượt 5 phòng qua console trên server thử, ghi nhận các mẫu 9, 3, 8, 25, 22 và năm thủ vệ. Kiểm tra HP qua dữ liệu thực thể. Hạ thủ vệ tháp qua console, đồng hồ tầng về 0. Chưa mô phỏng toàn bộ trận với người chơi thật.
- Các gói kiểm tra CRC, danh sách mod, xác thực, giới hạn người và SHA-256. Có lỗi mạng tới dịch vụ khóa Mojang và IronsLib trên máy thử. Chưa thử tài khoản Online, FPS client, mô hình 3D trong Minecraft hay độ cân bằng với đội 5 người.
- Lúc chạy nhiều server thử và tải vùng hầm, mẫu đầu đạt 18,685 TPS. Khởi động lại riêng JAR phát hành, đo sau 25 giây không có người chơi đạt 20 TPS, 1,688 ms/tick. Đây là mẫu ngắn, không dự đoán FPS hoặc tải thật.
