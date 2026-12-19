# ISEKAI 1.1.2 Beta 6 • Hội Mạo Hiểm – Khế Ước Đồng Hành

## Vào chơi

Dùng Java 17, Minecraft 1.20.1 và Forge 47.4.28. Tất cả máy chơi nhập cùng MRPACK vào hồ sơ mới trong Prism. Mỗi máy chủ chỉ cần một ZIP, giải nén vào thư mục trống. Đã có JAR trong modpack. Chạy CHAY-SERVER.bat trên Windows, chỉ chấp nhận EULA nếu đồng ý. Chờ thông báo WARM total sau Done. Để dừng dùng stop.

- Team cho nhóm tin cậy qua Tailscale. Mỗi người một máy, kết nối cùng mạng riêng. Trong Server/server.properties thay dòng server-ip=127.0.0.1 bằng IP Tailscale của host. Lấy IP từng máy bằng tailscale ip -4. Thêm từng dòng TenTrongGame=100.88.10.11 vào Server/friends.properties, thay tên và IP thật, kể cả chủ máy. Giữ đúng chữ hoa thường. Mọi người kết nối IP Tailscale của host, cổng 25565. Chỉ cho phép thành viên đã chọn truy cập TCP 25565.
- Local chỉ chơi trên máy host qua 127.0.0.1. Team và Local tắt xác thực Minecraft, không công khai cổng, không chia sẻ thư mục máy chủ hay bản lưu.
- Online dùng xác thực tài khoản Minecraft. Giữ đúng chế độ xác thực và tên nhân vật khi chuyển world.

## Nâng từ Beta 5

Dừng server cũ và sao lưu toàn bộ trước. Chép **bản sao** thư mục world và config sang Server của gói mới. Giữ level-name cũ, nếu tên khác world hãy chép đúng thư mục và sửa level-name. Kiểm tra lại danh sách bạn, whitelist và quyền OP. Dùng script, mods, file SHA256 và cấu hình mạng của bản mới. Chỉ thay file JAR trong bộ cũ sẽ khiến script kiểm tra hash báo sai. Nếu cần quay về, dùng nguyên bản sao trước khi nâng cấp. Không cần reset nhân vật hay tạo lại thế giới.

**Bản thử nghiệm.** Hãy thử trên bản sao, giữ bản gốc ngoại tuyến. Kiểm tra cấp, xu, Sao, kho, vị trí và quyền từng người trước khi dùng lâu dài. Không hạ phiên bản trên world đã chơi Beta 6. Chuyển hết nhân vật ra khỏi Raid, Tháp và dừng giao dịch trước khi chuyển bản. Đọc [hướng dẫn Beta 5](CHOI-BETA5.md) để dùng /sao như cũ.

## Bắt đầu

Gõ `/khue` khi đang sinh tồn, tay không mở rương. Các lệnh dưới đây đều thêm tiền tố `/khue `. Mỗi người tự chọn nghề. K mở cây, J nhiệm vụ, P tổ đội, G bang, U hồ sơ, B kho, H đánh dấu. Z X C V R thi triển. Đổi phím ở Controls nếu xung đột. Alt + V vẫn dành cho Mây Đào. Dùng lệnh khi phím không hoạt động.

- `nghe 1–6` theo thứ tự Chiến binh, Pháp sư, Sát thủ, Cung thủ, Hỗ trợ, Triệu hồi sư. Nghề gốc và chuyển nghề cố định. Xem kỹ trước khi chọn.
- `menu 1` hiển thị ba cột kỹ năng. Nhấn sách nâng một cấp, mũi tên gắn vào phím của hàng đó. Hàng cuối là nội tại. Từ cấp 10 có tối đa 1 + phần nguyên của cấp/5 điểm, trần 30 mỗi bộ. Các mốc 10, 25, 50, 75 mở bốn hàng chủ động. Hàng 4 cần đúng chuyên môn. Bấm sao ở cấp 50 hoặc `chuyen 1–3`. R mở từ cấp 100. Cấp 300 tăng lực và thêm hiệu ứng cho tuyệt kỹ. Cấp 500 tiếp tục dùng hệ thống cũ.
- `hoc 1–15`, đánh số theo cột từ trên xuống. `gan 1–15`, `dung 1–16` với 16 là tuyệt kỹ. `bo 1–3` đổi bộ khi an toàn. Cầm một mảnh thạch anh tím và dùng `tay` để hoàn điểm bộ hiện tại. Mana tối đa 100, hồi 5 mỗi giây.
- Từ cấp 150 hạ 100 quái, riêng Kiếm sĩ dùng kiếm. Mỗi 30 quái nhận một mảnh hồn. Thắng tay đôi, đi `raid 10 1` để đối đầu phân thân, đủ cấp 200 dùng `thuc`. Theo dõi bằng `hoso`. Dùng `an 1–7` sau khi khám phá bí mật. Gợi ý gồm Hỏa Long, kiếm và bóng tối, nhiệm vụ, Ma Vương Thành, Đền Thời Gian, Huyết Nguyệt và thủ thành.
- `ren` khi cầm một mảnh giáp để khắc ấn nghề hiện tại. Mỗi mảnh đúng nghề đang mặc tăng 3% sát thương lên quái. Chi phí 5 Sao trừ cấp Lò rèn.

## Chơi nhóm

- `doi tao`, `doi moi Ten`, `doi nhan`, `doi huy`, `doi trao Ten`, `doi roi`. Tối đa 6 người. `chat nội dung`, `ping`, `tp Ten` rồi người đích dùng `dongy` trong 30 giây. Xem tọa độ ở P. `hud` bật/tắt trạng thái. Cứu bạn theo Beta 5 với `/sao cuu`.
- EXP tổ đội bổ sung khi hạ quái xét đóng góp gần đây trong phạm vi 32 ô. Hai người đánh cùng mục tiêu trong 3 giây kích hoạt cộng hưởng, mỗi loại hồi 12 giây. Ví dụ Băng Tiễn trước Trọng Kích. Bốn cặp bổ sung là Nước + Ánh sáng, Gió + Cung, Khiên + Trọng Kích và Độc + Bóng tối.
- J hoặc `menu 3` để đội trưởng nhận nhiệm vụ khi nhóm ở gần. `nv 1–30` gồm 10 loại × 3 bậc mục tiêu. `moi` đổi thứ tự, `huy` bỏ nhiệm vụ cá nhân. Giải cứu cần 4–6 người, Hỏa Long 3–5, hộ tống 2–4, còn lại 2–6. Hộ tống đi xa 48 ô, điều tra cách mốc trước 64 ô. Thưởng cá nhân cần tham gia.
- `raid N D` hoặc `menu 5`. Mỗi người cùng chọn số và độ khó trong 15 giây. N từ 1 tới 8 với mốc cấp 20, 40, 60, 80, 100, 120, 150, 200. D từ 1 tới 4 tương ứng Thường, Khó, Ác mộng, Thần thoại. `roi` rời trận. Sau thắng chờ 90 giây. Raid cũ của /sao vẫn giới hạn 5 người.
- `raid 9 1` mở phòng thủ Mây Đào cho tối đa 10 người, cùng vào trong 45 giây. `thuong 1–5` mua tháp, rào, lính, bẫy, thuốc. Giữ cổng Z13 qua 5 đợt. `raid 11 1` cho thành viên cùng bang.
- `bang tao TenBang` dùng 2–16 ký tự Latin, số hoặc gạch dưới. Mời, nhận, từ chối, trao quyền, rời giống lệnh doi. `bang bieu 1–4`, `bang gop 5`, `bang bangdiem`, `bang tuan`. Chủ bang đến Mây Đào dùng `bang nha`, sau khi xây cổng dùng `bang ve` trên đảo. G xây và dùng tiện ích. Đại sảnh giới hạn cấp các công trình khác.
- `menu 6` hoặc `choi 1–10`. Từng người cùng chọn trong 15 giây, đứng gần nhau trong thế giới chính hoặc Mây Đào. Đua thú, trốn tìm, câu cá, parkour, đấu chạm, bắn cung, sàn biến mất, ma sói, kho báu, đầu bếp. Đua và parkour cần tự chuẩn bị khu trống, mốc ở bốn hướng cách tâm 15 ô, parkour tăng 2 ô mỗi mốc. Ma sói dùng `vote Ten`. PvP dùng số lần chạm thay cho sát thương, hai người cùng đăng ký. Chọn nơi an toàn để tránh quái và nguy hiểm môi trường.

## Vật phẩm

- `ruong`, `tui`, `thu`, `kho` lần lượt cho kho riêng, túi nguyên liệu, thư, kho bang. Thêm 0 để gửi vật đang cầm, thêm số ô để rút khi tay trống. `bang quyen Ten` bật hoặc tắt quyền rút kho bang. `gui Ten` gửi vật cho nhân vật đã đăng nhập Beta 6. `loc` cầm vật mẫu để tự nhặt vào túi, tay trống để tắt.
- `khoa` đảo khóa giao dịch của trang bị, `so` so giáp, `luu 1–3` đánh dấu giáp đang mặc, `mac 1–3` đổi với đồ đã đánh dấu trong hành trang. `public` cho phép xem, `xem Ten` xem giáp, `roll` tung 1–100 để nhóm chia đồ thủ công. `numbers` bật số sát thương, `fps` giảm hạt kỹ năng. `ngu` biểu quyết 30 giây, cần quá nửa và ít nhất một người đang ngủ.

## Phạm vi và kiểm tra

Đây là bản thử nghiệm đầu tiên của Beta 6, còn các khác biệt với bản thiết kế.

- 90 ô gồm 72 chủ động và 18 nội tại. Kỹ năng cùng nhánh dùng chung một số hiệu ứng và cách chọn mục tiêu. Thức tỉnh, nghề ẩn và mốc 300 chủ yếu cho hiệu ứng bổ trợ. Thử thách dùng chung khung Kiếm Thánh. Chưa có chuỗi NPC, sách cổ riêng, hoạt ảnh riêng cho từng kỹ năng, liên kết trực tiếp Iron’s Spells hoặc Better Combat. Trang bị là 18 loại ấn trên giáp sẵn có.
- Có 12 công thức cộng hưởng. Hai kỹ năng cần cùng mục tiêu đầu tiên. Nhận diện đóng góp theo cửa sổ thời gian, EXP thêm áp dụng cho phần thưởng Beta 6. Chưa có thống kê đầy đủ từng kỹ năng. Raid sử dụng phòng Tháp chung kiểu kiến trúc. Trụ và van đại diện bằng mục tiêu có tên. Bóng tối là vùng trong phòng. Cơ chế chuông cảnh báo và chỉ hướng dùng chữ.
- Thủ Mây Đào mô phỏng trong phòng riêng, tháp và lính tính bằng sức tấn công, rào bằng điểm chắn. Nhà hội là điểm hẹn do chủ bang chọn. Nâng cấp được quản lý bằng menu. Chưa sinh công trình mới trong world.
- 30 lựa chọn nhiệm vụ là 10 loại với ba bậc. Giải cứu dùng trận thủ thành, cổ vật dùng mốc hoàn thành Raid, hộ tống và điều tra theo khoảng cách. Minigame tính điểm trên địa hình có sẵn, sàn biến mất bằng loại người giẫm lại ô cũ, kho báu theo mốc, bắn cung dùng quái di động. Chưa có bản đồ riêng hoặc cơ chế tự chia vật phẩm.
- Giao diện dùng menu rương, thanh trạng thái và tin nhắn. Chưa có HUD đồ họa đầy đủ theo mẫu. Phòng dùng lại theo nhu cầu, không giữ chunk bằng vé tải riêng. Giới hạn mỗi người một hộ vệ. Hạn chế hạt trong phạm vi 16 ô và giảm giao diện khi tick chậm.

Forge 47.4.28 mở và lưu bản sao world thử Beta 5. Nhân vật mô phỏng kiểm tra lập, mời, nhận, chuyển và rời nhóm, tạo menu, lưu một món đồ, tạo bốn phòng và các loại boss. 100 lượt cập nhật 10 nhân vật mô phỏng mất tổng 11,29 ms, chỉ kiểm tra hồi mana và xử lý nền. Mẫu ngắn server không người chơi ghi 20 TPS, trung bình 38,469 ms/tick ngay sau khởi động. Có lỗi tải khóa Yggdrasil. Chưa kiểm thử client đồ họa, đăng nhập Online, tải thực 4–10 người, toàn bộ chuỗi trận hay dữ liệu người chơi thật.
