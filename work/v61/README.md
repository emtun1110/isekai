# Isekai 1.1.2-beta.6.1

## Dựng lại

Chạy `bash build.sh` từ gốc với các thư viện Forge, Java 17 và RPG Leveling theo hướng dẫn của Beta 6. Để dựng riêng bản cập nhật, cần Python 3, Bash, work/j17/bin/java (Java 17), work/ecj.jar (3.38.0), work/run/Server/libraries của Forge 1.20.1-47.4.28, work/run/v5/mods/rpgleveling-1.3.2.jar và work/run/b6.jar từ release v1.1.2-beta.6. Chạy `python3 build.py` trong work/v61 trên thư mục sạch. Đầu ra ở ../run/b61.jar. Script kiểm tra SHA-256 Beta 6 và chỉ thay họ lớp Pact cùng phiên bản trong mods.toml. Thư mục stubs khai báo kiểu client để ECJ kiểm tra chữ ký. JAR phát hành không chứa các lớp stub hay test.

Đóng gói bằng Java 17 trên PATH trong work/v61. Tạo liên kết `ln -s ../repo repo` và `ln -s ../ecj.jar ecj.jar`. Đặt ISEKAI-1.1.1-Client.mrpack và ISEKAI-1.1.1-Server-Clean.zip từ release isekai cạnh release.py. Chạy `mkdir -p ../../output/Beta61 && python3 release.py && bash packs.sh`. Pack.java được sinh tự động, dùng thư mục sạch để dựng lại.

## Kiểm tra

Sau build chạy `bash hudcheck` để thử bố cục ngoài Minecraft bằng Java2D. Chạy `bash smoke` để dựng ../run/full61.jar dùng duy nhất trên server thử riêng với bản sao world dùng một lần. Bài thử thay đổi dữ liệu, tạo đảo, nhân vật và quái. Đợi BASIC PASS rồi dừng bằng stop. Tuyệt đối không phân phối bản test.

## Các thành phần

- PactWire chuyển trạng thái và hoạt ảnh một chiều qua kênh isekai:pact61. Server quyết định điểm, mục tiêu và hồi chiêu. PactOverlay vẽ HUD. PactKeys và PactMotion chỉ dùng phía client.
- PactArt vẽ hiệu ứng cách hai tick, giới hạn 16 nguồn và 180 lần gửi mỗi bước. PactGuide tạo gợi ý cùng chức năng chia đồ.
- PactPark dựng đảo trong isekai:maydao, tầng 279, Z 16 và X bằng 1040 + 64 × chỉ số đảo. Các sân dùng 0–9, hội quán 10, nhà hội từ 16. Mỗi lần xử lý một đảo, chờ chunk sẵn sàng, kiểm tra khu trống, chỉ đặt vào không khí và giải phóng vé tải. Chỉ sàn thi đấu được gỡ kính rồi hoàn trả. Không dùng vùng này cho nhà riêng.
- PactMatch điều khiển sân. PactField xử lý các điều kiện hợp đồng và NPC. Dữ liệu cũ ở PlayerPersisted/isekai/pact6 và data/isekai_pact6.dat được tái sử dụng. Trạng thái trận ngắn hạn nằm trong RAM.
