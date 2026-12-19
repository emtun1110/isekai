# ISEKAI 2.0.0 • Kết quả kiểm thử

Phạm vi phát hành chính thức gồm mod Forge cho bộ ISEKAI 6.5 và công cụ tạo Client, Server Local. Khi so từng tệp trong JAR với RC 2, chỉ META-INF/mods.toml thay đổi để ghi phiên bản 2.0.0. Giữ nguyên dữ liệu và cơ chế đã thử trên RC 2.

## Kiểm tra lại bản phát hành

- Forge 47.4.28 và Java 17 đã chạy JAR 2.0.0 trên world thử từ RC 2. Hai nhân vật cũ có đúng tầng 8 và số dư 101, 57.
- Đạt 18 kiểm tra tự động dùng hai Forge FakePlayer mới, bao gồm rèn, chống phát lại tiền, chốt đấu giá, bán kim cương, chuyển sinh, đổi mùa và vào Vân Mây. Mod hỗ trợ kiểm thử được đặt riêng ngoài gói cài.
- Dùng lệnh damage với nguồn player_attack để hạ boss. Hai nhân vật đạt tầng 8, đều nhận Vân Kiếm, có 101 và 57 tinh sa. Gọi lặp hàm kết thúc không tăng thưởng. Cả hai về Overworld ở Y=82 trong world thử.
- Đọc thành công cấu hình dimension, advancement và 135 hàm. Kiểm tra ZIP, manifest Client, SHA-256 server và điều kiện bảo vệ trong JAR đều đạt.
- Xem thêm [kịch bản thử trên RC 2](TEST-RC2.md).

## Giới hạn

Chưa kiểm tra client đồ họa, PowerShell trên Windows, tải kéo dài, nhiều tài khoản thật hoặc nâng trực tiếp từ world 6.5 của người chơi. Kết nối tới dịch vụ khóa Mojang và dịch vụ ngoài của IronsLib bị lỗi trong môi trường thử cục bộ. Không dùng cấu hình Server Local cho Internet. Giữ bản sao world trước khi nâng cấp.

## SHA-256

JAR phát hành và các gói tạo trên Linux bằng build.py. Gói tạo bằng PowerShell có thể khác mã băm ZIP do cách nén.

    Isekai-2.0.0.jar 09cfd7b83785a78da6988524005c839ab972e023df8b3d1b5f2a5d8e13e7bd1e
    ISEKAI-2.0.0-Client.mrpack 63cc41e0a5363c0583fa95cfc5532b0ce2512b7ceb0b415dacaaf5abfdbf3168
    Isekai-2.0.0-Server-local.zip 43ce5f721d4c35cccebed23999faf398cd7a8cbd82e6be0c15a4dd87eddb1ccc
