# Kiểm thử 3.1.0

- Java 17, Forge 47.4.28. Build bằng build.py và bộ thư viện, stubs ghi trong TEST-300.md. JAR SHA-256 `446bab5d0fb1e67ec3b5b9842ffe372856d9b1484270551b08592539cf60fb08`.
- verify.py kiểm tra 604 hàm, 50.000 lượt chọn bố cục, 116 loại thư và 48 công thức xưởng.
- tests/run.sh dựng Java2D giả lập ở 24 kích thước, kiểm tra các nhóm, phím, lựa chọn giá, glyph, gói mở Linh thú và các trang xác nhận. Không thay thế kiểm thử client Minecraft thật.
- Forge localhost với probe riêng chạy BOSS310, LUCK300, FORGE300, STORE310 và UPGRADE300. Kiểm 100 tên và lượng máu boss mỗi 5 tầng đến 500, mua 5 gói, từ chối 0/65, quay 10 lượt bằng xu rồi 5 bằng vé. Chạy lại gói server 45 mod không có probe, kiểm tra thư tồn và stop.
- UpdateTest chạy Java trên thư mục tạm cho từng gói, từ chối sai SHA-256, chuyển mod thừa vào sao lưu, so từng byte mod, kiểm tra world và cấu hình mẫu còn nguyên, chạy lặp không thay đổi. Chưa chạy giao diện BAT trong Windows.
- Môi trường thử dùng loopback, không xác minh được dịch vụ khóa Mojang hoặc Iron’s Lib. Chưa đo FPS, đăng nhập từ Internet hoặc tải 5 người thật.
