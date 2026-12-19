# Isekai Beta 6.4 • Kết quả kiểm thử

Minecraft 1.20.1, Forge 47.4.28, Java 17, Linux. Server thử riêng trên 127.0.0.1. Không sử dụng world người chơi thật.

- Tạo và lưu world bằng 6.3 với dữ liệu NBT mẫu từ ServerPlayer. Bản 6.4 đọc được 517 Sao, nghề, kỹ năng, tiến độ hợp đồng 11, mã hợp đồng 413, đảo 79 và 7 kim cương trong kho.
- Khởi động lại bản thử 6.4, đọc được tiến độ ngày, chế độ thú, điểm đảo, đóng góp sự kiện và hợp đồng cũ. Kiểm tra riêng bằng JAR phát hành trên một bản sao 6.3 khác không có người đăng nhập. Tệp data/isekai_pact6.dat trùng SHA-256 trước và sau. Đây là kiểm tra mẫu, không bảo đảm mọi world đã tùy biến.
- Kiểm tra 365 lượt chọn ngày, đổi ngày 00:00 VN, thưởng tự động một lần, không xóa hợp đồng và chọn danh hiệu. Kiểm tra 3 vòng sự kiện với hai mã người góp sức, hết hạn và nhận thưởng chờ.
- Kiểm tra đăng tuyển, xin vào, phê duyệt, xác nhận lời mời, hết hạn. Kiểm tra 4 mốc đảo, giới hạn điểm và quỹ, tạo 5 đảo thử. Thử Hộ chủ và Tiếp sức với đối tượng tinh linh mẫu, giữ điểm gắn bó và hồi chiêu dùng chung. Chưa thử Dẫn đường trên client thật.
- Chạy lại kiểm thử chiến đấu, hồi quy 6.2, các menu và 24 kích thước HUD Java2D. Không chạy thực tế Prism hoặc file BAT trên Windows. Chưa thử nhóm người chơi thật, mọi tương tác khối và đăng nhập Online. Kết nối lấy khóa công khai Mojang và dịch vụ ngoài của Iron’s Lib báo lỗi.
- TPS là mẫu không người chơi. Có cảnh báo chậm khoảng 2 giây khi dựng đảo. Đã kiểm tra 441 mục JAR phát hành khớp bản thử tương ứng, không đưa lớp kiểm thử vào JAR phát hành. Kiểm tra CRC, phiên bản, manifest, JAR và chế độ xác thực của các gói.

## Trích kết quả chạy

```
[01:44:58] [Server thread/INFO] [STDOUT/]: [vn.isekai.Regression:run:35]: REGRESSION PASS
[01:44:58] [Server thread/INFO] [STDOUT/]: [vn.isekai.Check63:test:74]: COMBAT PASS 24 chains, 16 pairs, 10 hazards, 12672 points, cancel, mana, healing
[01:44:58] [Server thread/INFO] [STDOUT/]: [vn.isekai.Check64:test:75]: COMMUNITY PASS daily, contract, achievements, events, offline award, party consent, island, spirit, menus
[01:44:59] [Server thread/INFO] [STDOUT/]: [vn.isekai.Upgrade:start:36]: UPGRADE PASS
[01:44:59] [Server thread/INFO] [STDOUT/]: [vn.isekai.Upgrade:start:50]: DATA64 SAVED
[01:45:02] [Server thread/WARN] [minecraft/MinecraftServer]: Can't keep up! Is the server overloaded? Running 2001ms or 40 ticks behind
[01:45:52] [Server thread/INFO] [STDOUT/]: [vn.isekai.Basic:loaded:89]: BASIC PASS async parks [16, 2, 3, 6, 10]
[01:46:44] [Server thread/INFO] [STDOUT/]: [vn.isekai.Upgrade:start:43]: RELOAD64 PASS
[01:46:19] [Server thread/INFO] [minecraft/MinecraftServer]: ThreadedAnvilChunkStorage: All dimensions are saved
[01:46:23] [Server thread/INFO] [minecraft/MinecraftServer]: ThreadedAnvilChunkStorage: All dimensions are saved
c4d61926fcb9825c2137397b16307e0e6156626e2e2a703045394ab30dac90fa
PASS ISEKAI-1.1.2-beta.6.4-Client.mrpack
PASS Isekai-1.1.2-beta.6.4-Server-local.zip
PASS Isekai-1.1.2-beta.6.4-Server-team.zip
PASS Isekai-1.1.2-beta.6.4-Server-online.zip
497afcb0f64f991fe3ba27dffb6dd1869fd1f00ac6e998ffec458750d271e77b  seedworld63/data/isekai_pact6.dat
497afcb0f64f991fe3ba27dffb6dd1869fd1f00ac6e998ffec458750d271e77b  release64/data/isekai_pact6.dat
```
