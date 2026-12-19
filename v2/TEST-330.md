# 3.3.0 • Kết quả thử nghiệm

Nền 3.2.1 `d139af1`. JAR 3.3.0 SHA-256 `5e0543d006732f7370d1aa70b029b231527db89722312819f8e47ff27589ad73`. Probe riêng thêm lớp kiểm thử, không nằm trong gói phát hành.

## Forge 47.4.28, Minecraft 1.20.1, Java 17

- RETURN330 PASS. Dùng hai ServerPlayer mô phỏng, một người gục mất kết nối trước khi boss vào pha 3. Kiểm tra giữ chỗ, phục hồi trạng thái, không nhận lại chỗ hai lần, mốc chung, áp dụng lại pha và trần HP. Gọi kết thúc hai lần và kiểm tra mỗi người chỉ tăng một chiến lợi phẩm. Thử hết hạn bằng đồng hồ giả lập và kiểm tra ngừng xử lý khi toàn đội vắng mặt. Kiểm tra 400 tick hồi cứu.
- AWAKE330 PASS. Kiểm tra +20, trượt có và không bảo hiểm, tăng cơ hội, ghép 3 ngọc, khảm và tháo đúng bậc, hiển thị giá. Lưu cùng đôi ủng cho hai bộ, khóa và phân loại túi, so sánh rồi đổi giáp.
- BACKUP330 PASS. Ghi sáu lần trên dữ liệu thử và đếm năm ZIP. Sao lưu riêng bản sao world trial222 từ 3.2.1 bằng Keeper, kiểm tra CRC, giải nén và khởi động bằng gói server riêng. Giữ 337 Tinh sa và kiểm tra tệp isekai_pact6.dat. Chỉ thay đổi EULA trên máy thử riêng.
- BOSS310, ASCENT320, RESCUE321, LUCK300, FORGE300, STORE310 và UPGRADE300 đều đạt.
- `python3 v2/verify.py` kiểm tra 604 hàm, 0 lỗi cú pháp, 50.000 lượt chọn bố cục, 116 loại thư và 48 công thức. `bash v2/tests/run.sh` kiểm tra HUD Java2D ở 24 kích thước và tạo probe.jar.
- Kiểm tra CRC hai gói, SHA-256, đồng nhất JAR, 63 mod client và 45 mod server bằng UpdateTest trên thư mục tạm, gồm giữ tệp world và chạy cập nhật lần thứ hai.

## Cân bằng thử nghiệm ở tầng 105

Mỗi giây giả lập gọi Titan.Life.take với sát thương mỗi người bằng phần nguyên HP cơ sở solo chia 90. Cứ 6 giây đánh trừ 12 HP nhân hệ số nhóm và làm tròn trên một nhân vật mẫu có 100 HP. Khi gục đặt lại 100 HP. Tính cả thời gian khóa chuyển pha.

| Người | HP sau chỉnh | Giây trước → sau | Lần gục mẫu trước → sau |
|---:|---:|---:|---:|
| 1 | 9.086 | 124 → 124 | 2 → 1 |
| 2 | 13.448 | 94 → 94 | 1 → 1 |
| 3 | 18.522 | 82 → 88 | 1 → 1 |
| 4 | 23.945 | 76 → 82 | 1 → 1 |
| 5 | 29.716 | 76 → 82 | 1 → 1 |

Đây là mô phỏng để so sánh thông số. Chưa kiểm tra kết nối mạng thật, tải đồng thời của năm client, hồi sinh trong trận thực, giao diện đồ họa, FPS hay chạy BAT bằng Windows. Máy thử không liên lạc được dịch vụ khóa Mojang và dịch vụ ngoài Iron's Lib. Sao lưu máy chủ thật riêng trước khi nâng.
