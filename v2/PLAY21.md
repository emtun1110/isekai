# ISEKAI 2.1.1 • Hầm Sao

Khi người cuối cùng rời hầm hoặc mất kết nối, server đóng lượt và gỡ giữ tải trong vòng 20 tick. Nếu còn người trong hầm, lượt chơi vẫn tiếp tục.

Minecraft Java 1.20.1 · Forge 47.4.28 · Java 17. Tải [hai gói cài đặt](https://github.com/emtun1110/isekai/releases/tag/v2.1.1). Chủ máy giải nén Server.zip vào thư mục mới và chạy CHAY-SERVER.bat. Mọi người import Client.mrpack vào instance mới. Chọn Host (localhost) hoặc Online (mtunz.ddns.net). Giữ xác thực online và chuyển tiếp TCP 25565 như 2.0.1.

Khi nâng cấp từ 2.0.1 hoặc 2.1.0, gõ stop, sao lưu cả thư mục rồi chép bản sao world vào server mới trước khi chạy. Giữ ops.json, whitelist.json và các thiết lập riêng nếu có. Để quay lại, dùng bản sao lưu cũ. Không chép JAR 2.0.0 vào gói mới.

## Một lượt cùng nhóm

- Mở M, tìm Hầm Sao hoặc nhập /trigger i2 set 60. Mỗi người ở Overworld bấm Sẵn sàng. Đứng trong 8 khối quanh người bấm Mở hầm. Chơi một mình cũng được. Mỗi lần bấm cách nhau ít nhất một giây.
- Cả server dùng chung một lượt tối đa 5 người. Từng phòng có 180 giây. Điện tro có cột nóng, Hồ băng trơn và Vườn rêu có cột gỗ. Mẫu phòng được chọn ngẫu nhiên và đổi sau mỗi trận. Phòng ba thêm Ravager. Dùng độ khó Normal hoặc Hard. Hầm được tạo lại mỗi lượt, không xây nhà hay cất đồ tại đây.
- Dọn một phòng nhận 3 tinh sa. Dọn phòng cuối nhận thêm một mảnh giáp mỗi người. Hoàn thành hoặc rời hầm sẽ về gần 0,0 Overworld. Nếu cần thoát, dùng /trigger i2 set 63.

## Giáp bộ, nghề và linh thú

- Giáp bộ (70) đổi một mảnh lấy một món tự chọn. Mặc 2/4 món Hỏa Vũ nhận Kháng lửa/Sức mạnh II. Sương Lam cho Thở nước/Hồi phục II. Mốc 4 giữ cả hai hiệu ứng. Có thể phối 2+2. Đợi tối đa vài giây khi thay đồ.
- Cây tiến hóa (80) đọc nghề gốc đã chọn ở M. Sau 1 phòng, chọn A hoặc B với 8 tinh sa. Sau 3 phòng, nâng bậc II với 18 tinh sa. Đặt lại nhánh mất điểm đã chi. Các nhánh bổ sung cho 18 chuyên môn hiện có.
- Chiến binh chọn sức mạnh hoặc kháng sát thương. Pháp sư chọn kháng lửa hoặc đào nhanh, bậc II thêm kháng sát thương. Sát thủ chọn tàng hình hoặc tốc độ, bậc II thêm nhảy cao. Cung thủ chọn nhìn đêm hoặc nhảy cao, bậc II thêm tốc độ. Hỗ trợ chọn hồi phục hoặc kháng sát thương, bậc II áp dụng cho người chơi trong 10 khối. Triệu hồi sư tăng sức mạnh hoặc hồi phục cho sói đã thuần trong 12 khối, bậc II hồi phục cho chủ.
- Phả hệ linh thú (90) dùng sau khi ấp linh thú. Lập hai dòng A/B với 6 tinh sa. Lai tốn 5, mỗi gen được chọn độc lập từ một trong hai dòng. Con có một gen vận động và một gen sinh tồn, tự cấp hiệu ứng cho nhân vật. Lai lại thay con cũ. Giữ con tốt bằng cách cho thay dòng A trước khi lai tiếp. Đổi dòng B tốn 4. Phả hệ lưu theo nhân vật, không sửa dữ liệu sói Minecraft.

## Build

Dùng Java 17 và ISEKAI_LIBRARIES như hướng dẫn trong v2/README.md. Chạy python3 v2/build.py không tham số, rồi python3 v2/verify.py. Chép JAR từ output/V2 sang v2. Chạy pack21.py từ thư mục chứa hai gói phát hành 2.0.1 để giữ cấu hình host và danh sách server.
