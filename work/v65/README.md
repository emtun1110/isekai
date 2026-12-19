# Isekai 1.1.2-beta.6.5

Bản vá độc lập trên JAR chính thức 6.4 tại commit ee0ed33. Minecraft 1.20.1, Forge 47.4.28, Java 17, ECJ 3.38.0.

## Build

Đặt Java 17 tại work/j17, ECJ tại work/ecj.jar và JAR 6.4 tại work/run/b64.jar. Giải nén Server Local 6.4 vào work/run, cài Forge Server trong work/run/Server để có libraries. Giữ rpgleveling-1.3.2.jar trong Server/mods. Chạy trong work/v65 trên thư mục build sạch.

    python3 build.py
    bash hudcheck
    bash smoke
    bash seed.sh

JAR sử dụng là work/run/b65.jar. Hai JAR full65.jar và seed64.jar có mã kiểm thử, tuyệt đối không dùng cho server thật. Bash hudcheck vẽ 24 bố cục Java2D. Để thử nâng cấp, dùng server thử riêng, chỉ lắng nghe 127.0.0.1. Sau khi đồng ý Minecraft EULA, dùng seed64.jar làm mod Isekai duy nhất với JVM -Dseed64=true để tạo mẫu trong world thử 6.4. Chạy save-all flush rồi stop. Sao chép world và dùng full65.jar thay seed64.jar, bỏ cờ seed. Đợi UPGRADE PASS, REGRESSION PASS, COMBAT PASS, COMMUNITY PASS và BASIC PASS async parks, kiểm tra không có FAIL. Test lưu NBT nhân vật giả trong dữ liệu world để kiểm tra đọc qua hai phiên bản, không mô phỏng đăng nhập tài khoản.

## Đóng gói

Tải các gói phát hành chính thức v1.1.2-beta.6.4 vào work/run/base64 dưới tên client.mrpack, local.zip, team.zip và online.zip. Chạy bash packs.sh trong work/v65. Script kiểm tra SHA-256 đầu vào, thay JAR, cập nhật metadata, kiểm tra ZIP và manifest. Không chạy Python với -O. Mã nguồn chỉ gồm phần vá và các khai báo kiểu client, không bao gồm mã Minecraft hoặc các mod bên thứ ba.

Từ thư mục gốc dùng `bash build65.sh` hoặc `bash build65.sh packs`. Thư mục đầu ra là output/Beta65. [Cách chơi](../../CHOI-BETA65.md).

## Kiểm tra tính tương thích

Test seed64 được biên dịch độc lập từ tests/seed/Upgrade.java trên 6.4. Khi thử full65 lần đầu, kiểm tra thêm DATA64 SAVED. Chạy save-all flush, stop và mở lại chính world thử với full65 để kiểm tra RELOAD64 PASS. Không dùng test trên dữ liệu thật.

Phần đảo và kỹ năng tinh linh nằm ở PactHall.java. PactSearch.java quản lý tin tuyển tạm thời. PactJourney.java xử lý việc ngày, mốc thành tựu và thời gian sự kiện. Dữ liệu mới ghi thêm dưới pact6 và isekai_pact6, không đổi khóa cũ.

## Tinh bàn

PactIndex định nghĩa mẫu lệnh và chỉ mục tìm kiếm. Chạy python3 catalogue.py khi cần trích xuất lại các nút cố định từ reference. PactAtlas xử lý chuyển trang, xem lại và gửi lệnh. PactLayout lưu tùy chọn trên client. PactSigil dựng biểu tượng pixel. PactWire.Book trả trang khi có yêu cầu /khue atlas N, không gửi danh mục mỗi tick. Client và server cùng dùng 6.5. Không có thay đổi cấu trúc lưu world trong 6.5.

HudCheck dùng stubs và Java2D để thử 24 kích thước, 18 nhóm, tìm kiếm, xét tham số và nhận trang mẫu. Kiểm tra thêm ATLAS PASS 17 pages ở server thử nghiệm. Không đóng gói stubs, test hoặc cấu hình thử vào JAR.
