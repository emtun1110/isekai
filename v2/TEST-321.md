# ISEKAI 3.2.1 • Cứu đồng đội

JAR SHA-256 `33a40be0f73eee5bc3b91943ee91292d5767117da37a7fbfbedba259e7382cc7`

## Kết quả trên Forge 47.4.28 và Java 17

- RESCUE321 PASS. Ba nhân vật mô phỏng trong chiều không gian của tháp. Gọi hàm xử lý sát thương chí mạng của mod, kiểm tra trạng thái gục, giữ cứu 59 tick rồi ngắt, giữ lại đủ 60 tick, hồi 35% máu và chuyển quan sát sau 1.200 tick.
- Kiểm tra người gục không thuộc danh sách đang đánh nhưng vẫn thuộc tổ đội. Khi thắng, danh sách đưa vào bước trao thưởng giữ người có tham chiến dù đang xem và loại người đứng im. Khi cả đội gục, phòng kết thúc, mốc đã lưu còn nguyên.
- Kiểm tra hồi quy BOSS310, ASCENT320, LUCK300, FORGE300, STORE310, UPGRADE300 và HUD300 đều đạt. verify.py kiểm tra 604 hàm, 50.000 lựa chọn bố cục, 116 biến thể thư và 48 công thức rèn.
- Thử nghiệm mô phỏng thao tác giữ phím, chuyển chế độ và camera. Chưa kiểm tra bằng hai client thật, trao thưởng qua mạng, độ trễ hoặc hình ảnh cột sáng. Môi trường thử nghiệm không liên lạc được dịch vụ xác thực Mojang.
- Server dùng JAR phát hành khởi động thành công, 20 TPS khi trống, dừng với mã 0. IronsLib ghi lỗi RejectedExecutionException khi xử lý phản hồi lúc tắt server thử nghiệm.
