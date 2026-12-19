# Kiểm thử ISEKAI 3.2.0

JAR SHA-256 `f9a7ecf504cb88876256c54fc66eef80543a68a394757fa14e59c380b7a773a3`

- Java 17 và Forge 47.4.28. Build thành công, còn cảnh báo biên dịch. verify.py kiểm tra 604 hàm, 50.000 lựa chọn bố cục, 116 biến thể thư và 48 công thức rèn. HUD300 PASS ở chế độ headless.
- Trên server thử nghiệm cô lập, Upgrade222 kiểm tra số đợt của 500 tầng, tên và máu 100 boss, chặn sát thương vượt pha, chỉ số chiêu hợp lệ, chuyển qua từng pha tới khi hết máu. ASCENT320 PASS, BOSS310 PASS, LUCK300 PASS, FORGE300 PASS, STORE310 PASS, UPGRADE300 PASS.
- Mô phỏng người chơi có tham chiến tại trạm nghỉ tầng 500. Đã kiểm tra 8 lượt đếm, chặn chọn hai lần, đọc lại mốc 29 và xóa khi thắng, giới hạn hút máu và hết hạn sau 20 tick.
- Bản phát hành không kèm lớp thử nghiệm khởi động thành công, 20 TPS khi trống, 0/5 người. Không kết nối được dịch vụ ngoài Yggdrasil và IronsLib trong môi trường thử nghiệm.
- UpdateTest cài và chạy lại trên hai thư mục tạm. So sánh từng byte của 63 mod client và 45 mod server, kiểm tra bản sao mod cũ và giữ dữ liệu người dùng.
- Chưa chơi thực tế bằng client đồ họa, chưa kiểm tra qua mạng công cộng, tổ đội thật hoặc nhấn BAT trên Windows. Cần kiểm tra độ che khuất của cánh, thời lượng chiến đấu, người hỗ trợ không gây sát thương và khôi phục mốc sau khi khởi động lại máy chủ.
