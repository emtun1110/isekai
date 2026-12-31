# ISEKAI 0.3.54 – Ổn định Ultimate
- Mây Đào: chặn nâng nhà khi footprint không an toàn; đối chiếu toàn bộ block, hoàn tác khi ghi lỗi, chỉ trừ tài nguyên khi thành công. Bảo vệ block người chơi tự đặt trùng trang trí; từ chối thao tác cũ và giữ quyền khách.
- Menu N: vùng bấm khớp nút, khoảng trống / số trang không còn đổi lựa chọn; bỏ bấm nhầm khi dữ liệu cập nhật. Tối ưu cấp phát HUD và xử lý số/cấu hình, không đổi cách hiển thị hay luật.
- Kế thừa gameplay Tháp 0.3.53, 32 nghề, 160 chiêu, Launcher 1.0.0 và toàn bộ model boss cũ. Không reset cấp, vật phẩm, world, quyền đã mua, settings/model riêng.

## Bằng chứng QA
- 23/24 job ứng viên QA đạt, 160/160 lần bấm phím nghề thật có phản hồi server, MP, cooldown và ảnh; 5 GUI Scale; chơi đơn/đôi, relog và lưu đồ sau restart; 821 chiều rộng và 12.000 trường hợp số/cấu hình tương đương; nhà Mây Đào, chặn footprint, không trừ sai, restart kiểm số dư/block.
- Ba cặp như nhau trên đồ họa phần mềm CI: FPS toàn phiên menu/HUD +3,46%, +10,43%, +4,05%; riêng thời gian mở menu +1,99%, +8,32%, +3,12%; cấp phát render thread giảm 24,7–30%. Không phải cam kết FPS trên GPU máy thật.
- 5 client bản trước tối ưu HUD: 8 phút chiến đấu ~20 TPS, MSPT p95 14,36–18,65 ms; lúc vào boss p95 53,48 ms. Bài 5 client ứng viên cuối bị hủy do runner/timeout, không có log, không khẳng định đã đạt. Bài 4 client ứng viên cuối theo dõi riêng.
- Bài tải dài đang/đã chạy riêng, không là điều kiện phát hành theo quyết định chủ dự án. 58 model YSM thật giữa hai máy chưa được kiểm riêng (đã hoãn); không phát tán tài nguyên riêng.

## Cập nhật
Tắt game/server bằng lệnh stop, giữ bản sao world và thiết lập, chạy BAT Launcher đã có, chọn cập nhật và đảm bảo hai bên cùng phiên bản 0.3.54. Không tải lại toàn bộ nếu Smart đủ.
