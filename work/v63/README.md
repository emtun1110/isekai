# Isekai 1.1.2-beta.6.3

Bản vá độc lập trên JAR chính thức 6.2 tại commit a75ea38. Minecraft 1.20.1, Forge 47.4.28, Java 17, ECJ 3.38.0.

## Build

Đặt Java 17 tại work/j17, ECJ tại work/ecj.jar và JAR 6.2 tại work/run/b62.jar. Giải nén Server Local 6.2 vào work/run, cài Forge Server trong work/run/Server để có libraries. Giữ rpgleveling-1.3.2.jar trong Server/mods. Chạy trong work/v63 trên thư mục build sạch.

    python3 build.py
    bash hudcheck
    bash smoke
    bash seed.sh

JAR sử dụng là work/run/b63.jar. Hai JAR full63.jar và seed62.jar có mã kiểm thử, tuyệt đối không dùng cho server thật. Bash hudcheck vẽ 24 bố cục Java2D. Để thử nâng cấp, dùng server thử riêng, chỉ lắng nghe 127.0.0.1. Sau khi đồng ý Minecraft EULA, dùng seed62.jar làm mod Isekai duy nhất với JVM -Dseed62=true để tạo mẫu trong world thử 6.2. Chạy save-all flush rồi stop. Sao chép world và dùng full63.jar thay seed62.jar, bỏ cờ seed. Đợi UPGRADE PASS, REGRESSION PASS, COMBAT PASS và BASIC PASS async parks, kiểm tra không có FAIL. Test lưu NBT nhân vật giả trong dữ liệu world để kiểm tra đọc qua hai phiên bản, không mô phỏng đăng nhập tài khoản.

## Đóng gói

Tải các gói phát hành chính thức v1.1.2-beta.6.2 vào work/run/base62 dưới tên client.mrpack, local.zip, team.zip và online.zip. Chạy bash packs.sh trong work/v63. Script kiểm tra SHA-256 đầu vào, thay JAR, cập nhật metadata, kiểm tra ZIP và manifest. Không chạy Python với -O. Mã nguồn chỉ gồm phần vá và các khai báo kiểu client, không bao gồm mã Minecraft hoặc các mod bên thứ ba.

Từ thư mục gốc dùng `bash build63.sh` hoặc `bash build63.sh packs`. Thư mục đầu ra là output/Beta63. [Cách chơi](../../CHOI-BETA63.md).
