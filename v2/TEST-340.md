# ISEKAI 3.4.0 • Kiểm thử và giới hạn

Nền 3.3.0 `6de3046`. JAR mới có SHA-256 `410e39f19a7e8ed65b7736d355ff9b87502dd694efcb4894ac529410617cdc44`.

## Kết quả

- Đạt 11 nhóm kiểm thử trên Forge 47.4.28, Minecraft 1.20.1, Java 17. Các lớp mô phỏng người chơi chỉ nằm trong JAR kiểm thử.
- CHECKPOINT340 kiểm tra chuyển mốc 3.3.0, tách đơn và đội, giữ mốc tầng 55 và 105, mốc boss ngắn và dài, lưu pha cho người mất mạng, không cộng thời gian cũ vào hạn trận, không phát đồ trước khi ghi nhận thắng, gọi nhận lại, xử thua quá hạn và trường hợp người quan sát ngoại tuyến khiến phòng chờ. Kiểm tra 30 giây ân hạn dùng chung qua nhiều lần ngắt, cứu nhanh và thưởng tuần một lần. Bài thử gọi trực tiếp các hàm xử lý, gồm mô phỏng xác nhận thắng.
- RESCUE321 và RETURN330 kiểm tra giữ phím, ngắt cứu, hồi máu, chuyển quan sát, hồi cứu 400 tick, vào lại, hết hạn giữ chỗ, mốc chung và HP khi phục hồi pha.
- Đạt BOSS310, ASCENT320, AWAKE330, BACKUP330, LUCK300, FORGE300, STORE310 và UPGRADE300. Bổ sung kiểm tra xóa ô giáp trống và thay đổi mã báo giá.
- `python3 verify.py` trong v2 kiểm tra 604 hàm, 50.000 lượt chọn bố cục, 116 biến thể thư và 48 công thức. `bash v2/tests/run.sh` từ gốc kiểm tra HUD Java2D ở 24 kích thước, cảnh báo boss, trạng thái đội và từ chối báo giá cũ.
- CRC hai gói, JAR đồng nhất, SHA-256 và UpdateTest đạt. Đồng bộ 63 mod client, 45 mod server trên thư mục tạm và thử cập nhật lại.
- Nâng bản sao trial222 từ 3.3.0, phục hồi ZIP sao lưu bằng gói server phát hành và dừng sạch. Điểm Check222 vẫn là 337, tệp isekai_pact6.dat khớp từng byte với bản 3.3.0 trong lượt khởi động gói sạch. Thử ghi mốc và thưởng bằng nhân vật mô phỏng ở lượt kiểm thử riêng. Server sạch đo 20 TPS, trung bình 2,778 ms mỗi tick lúc không có người chơi. Chỉ bật EULA trong môi trường thử riêng.

## Giới hạn

Chưa thử Windows BAT trực tiếp, FPS client Minecraft, nhóm người chơi thật hoặc mất điện trong lúc ghi. World thử không chứa hồ sơ người chơi thực. Log có lỗi kết nối dịch vụ khóa Mojang và IronsLib, chưa kiểm tra đăng nhập trực tuyến. Mốc và thư chờ phụ thuộc vào lần lưu world, không khôi phục nguyên phiên sau khi khởi động lại. Sao lưu cả world trước khi nâng cấp.
