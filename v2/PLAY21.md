# ISEKAI 2.2.2 • Tinh bàn Hầm Sao

Server cho tối đa 5 người, tắt whitelist mặc định. Ai có tài khoản Minecraft Java hợp lệ, bộ mod tương thích và kết nối được tới server đều có thể tham gia. Giữ thiết lập whitelist hiện tại nếu bạn đang giới hạn nhóm chơi.

- Nếu tất cả mất kết nối, đồng hồ phòng tạm dừng và hầm giữ tải tối đa 60 giây server chạy để cả nhóm vào lại. Sau đó lượt đóng. Chủ động bấm Rời hầm sẽ mất quyền nhận thưởng phòng đang đánh. Nếu cả nhóm chủ động rời thì đóng ngay.
- Trong Hầm Sao, server chặn phá và đặt khối thông thường, hạn chế phá địa hình do nổ và quái. Không cất đồ trong hầm.
- Ở Tháp Vân Mây, gia nhập tổ tháp và đánh trúng thủ vệ mỗi tầng. Khi thủ vệ bị hạ, bạn cần có mặt trong phạm vi 48 khối quanh tâm tháp. Sát thương phản đòn từ Gai không được tính ở cả tháp và hầm.
- Đồ đổi điểm, giáp bộ, phần thưởng nhiệm vụ và tháp được lưu trong hộp thư. Để trống ô túi đồ chính để tự nhận. Xem số phần đang chờ trong menu Kỷ nguyên. Server lên lịch lưu khi có thay đổi thưởng hoặc đấu giá, kiểm tra mỗi 1.200 tick. Vẫn dùng stop và sao lưu world trước khi cập nhật.

Minecraft Java 1.20.1 · Forge 47.4.28 · Java 17. Tải [hai gói cài đặt](https://github.com/emtun1110/isekai/releases/tag/v2.2.2). Chủ máy giải nén Server.zip vào thư mục mới và chạy CHAY-SERVER.bat. Mọi người import Client.mrpack vào instance mới. Chọn Host (localhost) hoặc Online (mtunz.ddns.net). Giữ xác thực online và chuyển tiếp TCP 25565 như 2.0.1.

Khi nâng cấp từ 2.0.1, 2.1.0, 2.1.1, 2.2.0, 2.2.1 hoặc R2, đợi hết phiên đấu giá và ra khỏi hầm, gõ stop, sao lưu cả thư mục rồi chép bản sao world vào server mới trước khi chạy. Giữ ops.json, whitelist.json và các thiết lập riêng nếu có. Để quay lại, dùng bản sao lưu cũ. Không chép JAR 2.0.0 vào gói mới.

## Tinh bàn 2.2.2

Nâng đồng bộ hai gói. Giữ nguyên tài khoản, chế độ xác thực, thư mục world đầy đủ gồm cả data, playerdata, dimensions, level.dat và serverconfig. Đảm bảo level-name đúng thư mục đã sao chép. Không ghi đè trực tiếp lên server cũ.

- M mở 24 nhóm, sáu mục đầu là Hầm Sao, Tháp Vân Mây, Hộp thư, Đấu giá, Yêu thích và Gần đây. Gõ tìm không dấu. Nhấn chuột giữa vào nút cố định để ghim hoặc bỏ ghim. Vạch vàng đánh dấu mục đã ghim. Lịch sử lưu tối đa 24 mẫu lệnh trên máy, không lưu tên hoặc tin nhắn đã nhập. Một số bảng chi tiết vẫn mở trong chat.
- Thanh trên cho biết nghề, cấp, HP, MP, cấp XP Minecraft và điểm kỹ năng. Rời chuột khỏi nút để xem ví và tình trạng phiên đấu giá. Mở Nhân vật để xem hiệu ứng. Thư gồm số phần thưởng và quà đấu giá chờ nhận. Để trống ô để nhận tự động.
- B mở kho. Chọn Rút ô và nhập số từ 1, tay chính phải trống. Rương và túi tối đa 27, thư 9, kho bang 9–54 theo nâng cấp và quyền. Nút gửi đồ riêng vẫn dùng lệnh cũ với số 0. Từ chối nhập 0 khi rút.
- K, P, J, G lần lượt mở kỹ năng, đội, nhiệm vụ và bang. U bật HUD. Tùy chỉnh → Kéo vị trí HUD → Esc lưu vị trí tương đối. Kéo lại một lần để chuyển vị trí cũ sang cách lưu mới. Chế độ Fancy có vòng hồi chiêu.
- Trong Hầm Sao, thanh trên cùng hiện giây, phòng, số quái gần và tỷ lệ máu của mục tiêu có máu tối đa lớn nhất. Trong Tháp, theo dõi thời gian và cảnh báo tăng tốc hoặc hồi máu tùy loại thủ vệ. Raid Khế Ước có ưu tiên khi hai thanh cùng hoạt động.
- Yêu cầu /trigger i2 được xét mỗi 2 tick, tương đương 100 ms tại 20 TPS, chưa kể ping. Nhịp đếm giờ và thưởng vẫn là 20 tick. Server xác thực giao dịch khi xử lý. Kiểm tra giá trước khi trả thêm.

## Một lượt cùng nhóm

- Mở M, tìm Hầm Sao hoặc nhập /trigger i2 set 60. Mỗi người ở Overworld bấm Sẵn sàng. Đứng trong 8 khối quanh người bấm Mở hầm. Chơi một mình cũng được. Đợi server phản hồi trước khi bấm tiếp.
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

Cần rpgleveling-1.3.2.jar trong thư mục mods cạnh libraries. Sau khi build, dùng bash v2/tests/run.sh để kiểm tra GUI. output/probe.jar chỉ dành cho server thử riêng trên bản sao có người chơi mẫu Check222 với 337 Tinh sa. Không phát hành JAR thử.
