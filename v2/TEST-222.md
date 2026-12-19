# Kiểm thử 2.2.2

- Java 17, Forge 47.4.28. JAR phát hành có SHA-256 `0b4ae1cd2385fe0d265873d865833832a4c60539f7bfcd7646def4cf9143f8fd`.
- verify.py kiểm tra 314 hàm với bộ phân tích lệnh Minecraft, 0 lỗi. Đạt 20.736 tổ hợp chọn phòng và kiểm tra liên kết 48 loại quà, điều kiện thưởng và dọn hầm.
- tests/run.sh chạy HudCheck với lớp từ JAR, mô phỏng Java2D ở 24 kích thước. Kiểm tra 24 nhóm, tìm kiếm, xóa tiêu đề trang cũ, định dạng số, rút ô 0, raid sai, xác nhận chuyển bang và vị trí tương đối.
- World thử nghiệm localhost 2.2.1 có điểm i2coin của Check222 bằng 337. Sau nâng lên 2.2.2, nhân vật mô phỏng đọc được 337, tạo được cả 17 trang động. Đã sửa lỗi khởi tạo danh sách người chơi khi mở trang sớm. Nhân vật thử ghi tin nhắn ra console vì không có kết nối client.
- JAR phát hành riêng trên bản sao world 2.2.1 đọc đúng số dư, lệnh save-all flush và stop hoàn tất. SHA-256 của data/isekai_pact6.dat trùng trước và sau. Mẫu đo lúc không có người chơi đạt 20 TPS, 14,108 ms/tick. Chưa thử tải đủ 5 người hoặc đo FPS.
- Gói cài đặt kiểm tra CRC, một JAR Isekai đúng phiên bản, danh sách mod, mã băm server, online-mode=true, white-list=false, max-players=5. Client và server cần cùng phiên bản.
- Máy thử có lỗi kết nối dịch vụ khóa Mojang và IronsLib. Chưa thử đăng nhập Minecraft thật, mọi nút hoặc từng giao dịch nhiều người. Dùng bản sao để kiểm tra dữ liệu thực trước khi chuyển hẳn.
