# ISEKAI 2.2.1 • Hầm Sao

Server cho tối đa 5 người và đã bật danh sách trắng. Sau khi hiện Done, gõ `whitelist add TenMinecraft` trong console cho từng tài khoản, gồm cả chủ máy. Xem bằng `whitelist list`. Nếu đã có whitelist.json, chép sang khi tắt server và rà lại các tên cũ.

- Nếu tất cả mất kết nối, đồng hồ phòng tạm dừng và hầm giữ tải tối đa 60 giây server chạy để cả nhóm vào lại. Sau đó lượt đóng. Chủ động bấm Rời hầm sẽ mất quyền nhận thưởng phòng đang đánh. Nếu cả nhóm chủ động rời thì đóng ngay.
- Trong Hầm Sao, server chặn phá và đặt khối thông thường, hạn chế phá địa hình do nổ và quái. Không cất đồ trong hầm.
- Ở Tháp Vân Mây, gia nhập tổ tháp và đánh trúng thủ vệ mỗi tầng. Khi thủ vệ bị hạ, bạn cần có mặt trong phạm vi 48 khối quanh tâm tháp. Sát thương phản đòn từ Gai không được tính ở cả tháp và hầm.
- Đồ đổi điểm, giáp bộ, phần thưởng nhiệm vụ và tháp được lưu trong hộp thư. Để trống ô túi đồ chính để tự nhận. Xem số phần đang chờ trong menu Kỷ nguyên. Server lên lịch lưu khi có thay đổi thưởng hoặc đấu giá, kiểm tra mỗi 1.200 tick. Vẫn dùng stop và sao lưu world trước khi cập nhật.

Minecraft Java 1.20.1 · Forge 47.4.28 · Java 17. Tải [hai gói cài đặt](https://github.com/emtun1110/isekai/releases/tag/v2.2.1). Chủ máy giải nén Server.zip vào thư mục mới và chạy CHAY-SERVER.bat. Mọi người import Client.mrpack vào instance mới. Chọn Host (localhost) hoặc Online (mtunz.ddns.net). Giữ xác thực online và chuyển tiếp TCP 25565 như 2.0.1.

Khi nâng cấp từ 2.0.1, 2.1.0, 2.1.1 hoặc 2.2.0, đợi hết phiên đấu giá và ra khỏi hầm, gõ stop, sao lưu cả thư mục rồi chép bản sao world vào server mới trước khi chạy. Giữ ops.json, whitelist.json và các thiết lập riêng nếu có. Để quay lại, dùng bản sao lưu cũ. Không chép JAR 2.0.0 vào gói mới.

## Một lượt cùng nhóm

- Mở M, tìm Hầm Sao hoặc nhập /trigger i2 set 60. Mỗi người ở Overworld bấm Sẵn sàng. Đứng trong 8 khối quanh người bấm Mở hầm. Chơi một mình cũng được. Mỗi lần bấm cách nhau ít nhất một giây.
- Server có một lượt chung cho 1–5 người, gồm 3 phòng khác nhau, mỗi phòng 180 giây. Dùng độ khó Normal hoặc Hard. Phòng được tạo lại mỗi lượt, không xây nhà hay cất đồ tại đây.
- 12 mẫu gồm Điện tro, Hồ băng, Vườn rêu, Mỏ thạch anh, Đầm lầy, Tháp canh, Tổ ong, Phế tích biển, Rừng đỏ, Thư viện cổ, Hẻm bazan và Đền hoàng hôn. Chú ý sàn nóng, băng, mật ong và cát linh hồn. Phòng cuối có thêm một trong ba vệ thần với 80 máu.
- Thanh phía trên túi đồ hiển thị số phòng, thời gian và trạng thái góp sức. Mỗi phòng tính riêng. Gây sát thương dương cho một quái hầm, dù rất ít, để nhận 3 tinh sa và 1 lần qua phòng khi nhóm dọn xong. Phòng cuối thêm 1 mảnh giáp. Không cần kết liễu. Hồi máu, đứng gần hoặc chỉ để thú đánh không được tính. Nếu đã đánh rồi mất kết nối, điểm vẫn được cộng khi nhóm vượt phòng.
- Vào lại khi nhóm còn trong lượt cũ sẽ tiếp tục ở phòng hiện tại. Nếu lượt đã đóng hoặc nhóm khác đã mở lượt mới, bạn sẽ về Overworld. Muốn chủ động về gần 0,0 dùng /trigger i2 set 63.

## Đấu giá

Mở M → Giao dịch. Mỗi lượt trả thêm 5 tinh sa. Giá dẫn đầu được tạm giữ, tự tăng giá chỉ trừ phần chênh lệch. Khi bị vượt giá, bạn nhận lại toàn bộ tiền giữ kể cả khi offline. Sau 60 giây server chạy, người thắng nhận 1 khối ngọc lục bảo. Nếu đang offline hoặc đầy túi, phần thưởng đợi đến khi bạn online và có ô trống.

## Giáp bộ, nghề và linh thú

- Giáp bộ (70) đổi một mảnh lấy một món tự chọn. Mặc 2/4 món Hỏa Vũ nhận Kháng lửa/Sức mạnh II. Sương Lam cho Thở nước/Hồi phục II. Mốc 4 giữ cả hai hiệu ứng. Có thể phối 2+2. Đợi tối đa vài giây khi thay đồ.
- Cây tiến hóa (80) đọc nghề gốc đã chọn ở M. Sau 1 phòng, chọn A hoặc B với 8 tinh sa. Sau 3 phòng, nâng bậc II với 18 tinh sa. Đặt lại nhánh mất điểm đã chi. Các nhánh bổ sung cho 18 chuyên môn hiện có.
- Chiến binh chọn sức mạnh hoặc kháng sát thương. Pháp sư chọn kháng lửa hoặc đào nhanh, bậc II thêm kháng sát thương. Sát thủ chọn tàng hình hoặc tốc độ, bậc II thêm nhảy cao. Cung thủ chọn nhìn đêm hoặc nhảy cao, bậc II thêm tốc độ. Hỗ trợ chọn hồi phục hoặc kháng sát thương, bậc II áp dụng cho người chơi trong 10 khối. Triệu hồi sư tăng sức mạnh hoặc hồi phục cho sói đã thuần trong 12 khối, bậc II hồi phục cho chủ.
- Phả hệ linh thú (90) dùng sau khi ấp linh thú. Lập hai dòng A/B với 6 tinh sa. Lai tốn 5, mỗi gen được chọn độc lập từ một trong hai dòng. Con có một gen vận động và một gen sinh tồn, tự cấp hiệu ứng cho nhân vật. Lai lại thay con cũ. Giữ con tốt bằng cách cho thay dòng A trước khi lai tiếp. Đổi dòng B tốn 4. Phả hệ lưu theo nhân vật, không sửa dữ liệu sói Minecraft.

## Build

Dùng Java 17 và ISEKAI_LIBRARIES như hướng dẫn trong v2/README.md. Chạy python3 v2/build.py không tham số, rồi python3 v2/verify.py. Chép JAR từ output/V2 sang v2. Chạy pack21.py từ thư mục chứa hai gói phát hành 2.0.1 để giữ cấu hình host và danh sách server.
