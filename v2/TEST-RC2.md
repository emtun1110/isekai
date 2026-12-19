# Thử nghiệm RC 2 trên Forge 47.4.28

Máy chủ riêng Minecraft 1.20.1 dùng Java 17, gói Server Local, cổng chỉ mở ở 127.0.0.1. Các phép thử dùng world mới, hai nhân vật Forge FakePlayer và lệnh console. Mod tạo nhân vật thử nằm riêng, không đóng vào JAR phát hành. Không dùng tài khoản người chơi thật.

## Những lỗi đã tái hiện

- RC 1 nhận sự kiện hạ boss không ổn định trong phép thử với FakePlayer. Gọi trực tiếp hàm nhận thưởng hoạt động. RC 2 nghe thêm LivingDeathEvent, kiểm tra người gây sát thương và dùng cùng hàm kết thúc trận. Hàm đặt đồng hồ về 0 trước khi phát thưởng.
- Lệnh rời đảo có thể để nhân vật ở lại Vân Mây. RC 2 chuyển sang Overworld trước khi tìm chỗ đáp và cho hiệu ứng rơi chậm dự phòng. Điểm về ở gần 0,0.

## Các bước thử

1. Mở world RC 1, ghi 137 tinh sa vào tài khoản kiểm tra, gọi Vua Bão, ép hết giờ và kiểm tra sân trống. Lưu bằng `save-all flush`, tắt server và sao chép world. Mở lại và đối chiếu 137. Phục hồi bản sao để thử RC 2.
2. Khởi tạo hai nhân vật với 12 tinh sa. A rèn +1 còn 6, gỡ nhãn khởi tạo và kiểm tra vẫn còn 6. A trả 5 và B trả 10 cho một khối ngọc lục bảo. Khi chốt, B còn 2, có đúng một khối và A vẫn còn 6.
3. Bán xấp hai viên và một viên có dữ liệu riêng đều bị từ chối. Bán một viên thường nâng số dư A lên 11. Đặt tầng 20, chuyển sinh về 0 nhận 25. Đặt kỷ lục 12 và đẩy đồng hồ đến cuối mùa. A nhận thêm 10 và kỷ lục mùa về 0.
4. Dùng lệnh damage với nguồn player_attack để hạ boss. Kiểm tra tầng và ví hai nhân vật, gọi lại hàm kết thúc trận để phát hiện thưởng trùng. Trong lần thử trước khi chỉnh lối ra, hai nhân vật đạt tầng 8, có Vân Kiếm, số dư 101 và 57. Đây là thử logic bằng lệnh, không đo cân bằng chiến đấu.

## Giới hạn

Log có lỗi kết nối dịch vụ khóa Mojang và dịch vụ bên ngoài của IronsLib. Có cảnh báo chậm tick khi khởi tạo thử nghiệm. Chưa xác minh đăng nhập online, màn hình client, chơi nhiều giờ, tải đông người, nâng world 6.5 đang chơi hoặc chạy script PowerShell trên Windows. Giữ bản sao lưu riêng, không dùng RC 2 làm bản duy nhất của world chính.

## Lưu và khôi phục

Sau khi dừng server và mở lại world, hai bảng điểm vẫn ghi tầng 8 và số dư 101, 57. Nhân vật A giữ chuyển sinh 1 và rèn +1. Đã kiểm tra dữ liệu scoreboard. Chưa xác nhận toàn bộ NBT nhân vật bằng cách đăng nhập lại từ client.

## Cách kiểm tra lại trong game

Trên bản sao, dùng hai tài khoản và lệnh `/trigger i2 set 20` để vào đảo, `/trigger i2 set 22` để tham gia. Một người mở trận bằng `/trigger i2 set 23`. Cả hai đứng trong bán kính 48 khối, hạ boss rồi so sánh tầng và số dư. Chờ ít nhất một giây giữa các thao tác. Lệnh `/trigger i2 set 21` đưa về Overworld. Khi thử bằng client thật, kiểm tra thêm vị trí hạ cánh, sát thương khi rơi và giao diện M.

## Kết quả trên JAR cuối

SHA-256 `a7f819df7410090084756935760c5ab5165327472b4033870d05b1c697b38c88`.

- Đạt 18 kiểm tra tự động với hai FakePlayer mới. Sau 8 trận bằng lệnh, cả hai ở tầng 8, đều có Vân Kiếm, ví 101 và 57. Gọi lặp hàm kết thúc sau trận đầu không tăng thưởng.
- Cả hai dùng trigger 21 và về minecraft:overworld ở Y=82 trong world thử. Chưa kiểm tra các seed khác.
- Đọc lại được số dư và tầng của hai cặp nhân vật thử trước. Không dùng world chính.
- Kiểm tra ngoại tuyến đạt 135 hàm, dimension, advancement, cấu trúc JAR và các điều kiện bảo vệ. Đã đóng gói Client và Server Local, kiểm tra ZIP, phiên bản mrpack và danh sách SHA-256 của server.
