# Kiểm thử Beta 6.5 • 22f933b

- Biên dịch Java 17 hai lần thu cùng SHA-256 JAR d504330f3c5bba47e0e8b1b0438d3dd6e5127b2d0644dd2bb0986c85db95bbfe. Gói phát hành không chứa các lớp kiểm thử.
- Server thử 6.4 lưu mẫu NBT nhân vật và bang trong world riêng. Bản kiểm thử 6.5 đọc đúng 517 sao, nghề, kỹ năng bậc 3, tiến độ 11, vé 413, đảo 79 và 7 kim cương trong kho. Phiên kiểm thử mở lại đọc được chế độ thú, việc ngày, danh vọng và điểm sự kiện.
- Server kiểm thử đạt REGRESSION, COMBAT, COMMUNITY, UPGRADE và ATLAS (tạo 17 trang cho người chơi mô phỏng). BASIC và RELOAD64 đạt trong phiên kiểm thử trước khi hoàn thiện biểu tượng. Có cảnh báo trễ tick lúc khởi động khi chạy nhiều server cùng lúc.
- Server Local với JAR phát hành mở bản sao world mẫu, báo 20 TPS, 16,852 ms/tick khi không có người chơi và lưu xong các chiều. SHA-256 data/isekai_pact6.dat trước và sau giống nhau, 27d56a57ba405b42ca09371355a9d408c0c96e36b6b420a9097e962d78c209fd.
- HudCheck mô phỏng Java2D ở 24 kích thước 240–640 × 170–290, thử 18 nhóm, tìm không dấu, xác nhận trao bang, dữ liệu trang mẫu và định dạng đầu vào. Chưa đo FPS, thử trực tiếp client Minecraft, từng nút hoặc tải đông người.
- Đã kiểm tra ZIP, manifest, mã băm, JAR và thiết lập xác thực của bốn gói. Các server thử chỉ lắng nghe localhost. Máy thử gặp lỗi kết nối dịch vụ khóa Mojang và IronsLib. Chưa thử đăng nhập Online.
- Dữ liệu thử là mẫu, không phải world thực của người dùng. Sao lưu đầy đủ trước khi nâng.
