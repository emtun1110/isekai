# Kiểm thử Isekai 1.1.2-beta.6.2

Forge 47.4.28 và Java 17. Bản thử nghiệm cục bộ, chỉ lắng nghe 127.0.0.1.

- Tạo world 6.1, lưu mẫu NBT từ ServerPlayer giả, mở bản sao với 6.2. Kiểm tra 517 Sao, nghề cơ bản và chuyên môn, cấp kỹ năng 3, tiến độ 11, mã hợp đồng 413, đảo bang 79 và một ô chứa 7 kim cương. Đây là thử nghiệm lưu và đọc NBT, chưa kiểm thử đăng nhập tài khoản thật.
- Bản JAR phát hành mở, lưu và dừng trên một bản sao 6.1 khác. Tệp data/isekai_pact6.dat của mẫu trước và sau có cùng SHA-256 132529066f6c8bf298187bae0061f597f43350caeed2d30d418be9e5464d71b6.
- Kiểm thử Java2D ở bốn chiều rộng 240, 320, 480, 640 và sáu chiều cao 170, 180, 200, 210, 240, 290. Không thay thế kiểm thử với client Minecraft thật.
- Mẫu TPS khi không có người chơi. Chưa đo tải đồng thời hay đăng nhập Online. Dịch vụ khóa Mojang và dịch vụ ngoài của Iron's Lib báo lỗi kết nối. Chưa thử từng tương tác cứu dân, dịch chuyển, phím tùy chỉnh trên client thật.
- Gói cài lấy từ 6.1, kiểm tra lại JAR, metadata, cấu hình xác thực, manifest và CRC. Không chạy trực tiếp Prism hoặc tập lệnh Windows trong môi trường Linux.

## Trích kết quả chạy

```
[01:10:43] [Server thread/INFO] [STDOUT/]: [vn.isekai.Upgrade:start:28]: UPGRADE SEEDED
[01:12:43] [Server thread/INFO] [STDOUT/]: [vn.isekai.Basic:start:31]: BASIC party OK
[01:12:43] [Server thread/INFO] [STDOUT/]: [vn.isekai.Regression:run:35]: REGRESSION PASS
[01:12:43] [Server thread/INFO] [STDOUT/]: [vn.isekai.Basic:start:35]: BASIC menu OK
[01:12:44] [Server thread/INFO] [STDOUT/]: [vn.isekai.Basic:start:44]: BASIC rooms OK
[01:12:44] [Server thread/INFO] [STDOUT/]: [vn.isekai.Basic:start:57]: BASIC HUD 30 quests 18 branches OK
[01:12:44] [Server thread/INFO] [STDOUT/]: [vn.isekai.Upgrade:start:36]: UPGRADE PASS
[01:13:16] [Server thread/INFO] [STDOUT/]: [vn.isekai.Basic:loaded:86]: BASIC PASS async parks [16, 2, 3, 6, 10]
[01:13:48] [Server thread/INFO] [minecraft/MinecraftServer]: ThreadedAnvilChunkStorage: All dimensions are saved
[01:13:53] [Server thread/INFO] [minecraft/MinecraftServer]: ThreadedAnvilChunkStorage: All dimensions are saved
PASS ISEKAI-1.1.2-beta.6.2-Client.mrpack
PASS Isekai-1.1.2-beta.6.2-Server-local.zip
PASS Isekai-1.1.2-beta.6.2-Server-team.zip
PASS Isekai-1.1.2-beta.6.2-Server-online.zip
```
