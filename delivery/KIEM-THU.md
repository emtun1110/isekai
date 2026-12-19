# Kiểm thử Isekai 1.1.2 Beta 6.3

Minecraft 1.20.1, Forge 47.4.28, Java 17, Linux. Server thử chỉ lắng nghe 127.0.0.1. Không dùng world cá nhân.

- Nâng cấp từ 6.2 với NBT ServerPlayer mẫu lưu trong world. Đọc lại 517 Sao, nghề, kỹ năng, tiến độ hợp đồng 11, mã 413, đảo bang 79 và 7 kim cương trong kho. Thử riêng JAR phát hành trên bản sao không có mã kiểm thử.
- Kiểm tra 24 thứ tự 3 ô khác nhau, trùng ô, hết hạn, hủy tụ lực, giới hạn MP, hồi HP thực tế và độ dài danh sách 16 cặp. Chưa thử đủ 16 cặp với người chơi thật.
- Kiểm tra mỗi vùng có điểm nguy hiểm, điểm an toàn và cảnh báo giảm hiệu ứng khi dịch mục tiêu qua 225 vị trí. Mô phỏng báo đòn, né và tăng nhịp cho 10 boss. Chưa đánh trọn mọi Raid.
- Kiểm tra tọa độ 12.672 điểm hiệu ứng hữu hạn, tên 12 động tác có trong Better Combat và 24 bố cục Java2D. Chưa đánh giá trực quan trên client Minecraft.
- Hai server thử chạy đồng thời. Khi khởi tạo đảo có cảnh báo chậm khoảng 2–2,54 giây. TPS dưới đây là mẫu khi không có người chơi, chưa đo tải nhiều người.
- Có cảnh báo đổi phiên bản mod, lỗi tải khóa công khai Mojang và kết nối ngoài của Iron’s Lib. Chưa xác nhận đăng nhập Online hoặc cài trực tiếp trên Windows/Prism.
- Đọc lại ZIP và xác minh JAR, metadata, cấu hình xác thực, checksum trong từng gói. Toàn bộ 436 mục trong JAR phát hành trùng nội dung tương ứng của JAR kiểm thử. Các lớp test chỉ được thêm vào JAR kiểm thử.

## Kết quả chạy

```
[01:33:45] [Server thread/INFO] [STDOUT/]: [vn.isekai.Basic:start:31]: BASIC party OK
[01:33:45] [Server thread/INFO] [STDOUT/]: [vn.isekai.Regression:run:35]: REGRESSION PASS
[01:33:45] [Server thread/INFO] [STDOUT/]: [vn.isekai.Check63:test:74]: COMBAT PASS 24 chains, 16 pairs, 10 hazards, 12672 points, cancel, mana, healing
[01:33:45] [Server thread/INFO] [STDOUT/]: [vn.isekai.Basic:start:36]: BASIC menu OK
[01:33:46] [Server thread/INFO] [STDOUT/]: [vn.isekai.Basic:start:45]: BASIC rooms OK
[01:33:46] [Server thread/INFO] [STDOUT/]: [vn.isekai.Basic:start:58]: BASIC HUD 30 quests 18 branches OK
[01:33:46] [Server thread/INFO] [STDOUT/]: [vn.isekai.Upgrade:start:36]: UPGRADE PASS
[01:34:27] [Server thread/INFO] [STDOUT/]: [vn.isekai.Basic:loaded:87]: BASIC PASS async parks [16, 2, 3, 6, 10]
[01:34:06] [Server thread/INFO] [minecraft/MinecraftServer]: ThreadedAnvilChunkStorage: All dimensions are saved
[01:34:10] [Server thread/INFO] [minecraft/MinecraftServer]: ThreadedAnvilChunkStorage: All dimensions are saved
PASS ISEKAI-1.1.2-beta.6.3-Client.mrpack
PASS Isekai-1.1.2-beta.6.3-Server-local.zip
PASS Isekai-1.1.2-beta.6.3-Server-team.zip
PASS Isekai-1.1.2-beta.6.3-Server-online.zip
2078d22daae72698464a30345efc089704b6751e691a7d0735a730365809de60  seedworld62/data/isekai_pact6.dat
2078d22daae72698464a30345efc089704b6751e691a7d0735a730365809de60  final63/data/isekai_pact6.dat
```
