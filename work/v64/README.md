# Isekai 1.1.2-beta.6.4

Bản vá độc lập trên JAR chính thức 6.3 tại commit 1931017. Minecraft 1.20.1, Forge 47.4.28, Java 17, ECJ 3.38.0.

## Build

Đặt Java 17 tại work/j17, ECJ tại work/ecj.jar và JAR 6.3 tại work/run/b63.jar. Giải nén Server Local 6.3 vào work/run, cài Forge Server trong work/run/Server để có libraries. Giữ rpgleveling-1.3.2.jar trong Server/mods. Chạy trong work/v64 trên thư mục build sạch.

    python3 build.py
    bash hudcheck
    bash smoke
    bash seed.sh

JAR sử dụng là work/run/b64.jar. Hai JAR full64.jar và seed63.jar có mã kiểm thử, tuyệt đối không dùng cho server thật. Bash hudcheck vẽ 24 bố cục Java2D. Để thử nâng cấp, dùng server thử riêng, chỉ lắng nghe 127.0.0.1. Sau khi đồng ý Minecraft EULA, dùng seed63.jar làm mod Isekai duy nhất với JVM -Dseed63=true để tạo mẫu trong world thử 6.3. Chạy save-all flush rồi stop. Sao chép world và dùng full64.jar thay seed63.jar, bỏ cờ seed. Đợi UPGRADE PASS, REGRESSION PASS, COMBAT PASS, COMMUNITY PASS và BASIC PASS async parks, kiểm tra không có FAIL. Test lưu NBT nhân vật giả trong dữ liệu world để kiểm tra đọc qua hai phiên bản, không mô phỏng đăng nhập tài khoản.

## Đóng gói

Tải các gói phát hành chính thức v1.1.2-beta.6.3 vào work/run/base63 dưới tên client.mrpack, local.zip, team.zip và online.zip. Chạy bash packs.sh trong work/v64. Script kiểm tra SHA-256 đầu vào, thay JAR, cập nhật metadata, kiểm tra ZIP và manifest. Không chạy Python với -O. Mã nguồn chỉ gồm phần vá và các khai báo kiểu client, không bao gồm mã Minecraft hoặc các mod bên thứ ba.

Từ thư mục gốc dùng `bash build64.sh` hoặc `bash build64.sh packs`. Thư mục đầu ra là output/Beta64. [Cách chơi](../../CHOI-BETA64.md).

## Kiểm tra tính tương thích

Test seed63 được biên dịch độc lập từ tests/seed/Upgrade.java trên 6.3. Khi thử full64 lần đầu, kiểm tra thêm DATA64 SAVED. Chạy save-all flush, stop và mở lại chính world thử với full64 để kiểm tra RELOAD64 PASS. Không dùng test trên dữ liệu thật.

Phần đảo và kỹ năng tinh linh nằm ở PactHall.java. PactSearch.java quản lý tin tuyển tạm thời. PactJourney.java xử lý việc ngày, mốc thành tựu và thời gian sự kiện. Dữ liệu mới ghi thêm dưới pact6 và isekai_pact6, không đổi khóa cũ.
