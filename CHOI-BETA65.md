# ISEKAI 1.1.2 Beta 6.5 • Tinh bàn Khế Ước

Minecraft 1.20.1 · Forge 47.4.28 · Java 17 · [Tải trên GitHub](https://github.com/emtun1110/isekai/releases/tag/v1.1.2-beta.6.5)

## Chơi bằng chuột

Nhấn **M**. Chọn một trong 18 nhóm hoặc gõ ngay để tìm theo tên hay lệnh, bỏ dấu và bỏ dấu gạch chéo. Ví dụ, gõ `trao bang`, chọn Trao bang chủ, nhập tên, bấm Tiếp tục rồi kiểm tra tên trước khi bấm Xác nhận. Enter chọn kết quả đầu trang hoặc chuyển sang xem lại. Bước cuối cần bấm chuột. Chuột phải hoặc Esc quay lại, dấu × đóng. Cuộn hoặc nhấn < > để lật trang. Trò chơi vẫn chạy khi mở menu.

- **K** mở kỹ năng. Ở khung đủ rộng, các chiêu đã chọn nghề xếp thành ba nhánh. Rê chuột xem cấp, điểm và hồi chiêu. **Z X C V R** dùng chiêu trực tiếp.
- **P** mở đội, **J** nhiệm vụ, **G** bang, **B** kho, **H** đánh dấu, **U** bật hoặc tắt HUD. Nếu trùng phím, đổi trong Controls, mục Isekai Beta 6.
- **Boss raid** có các mức khó và nút mua phòng thủ. Khi dùng mẫu hai số, nhập chẳng hạn `2 3` cho raid 2 mức 3.
- **Kho • thư** dùng tay chính để gửi. Khi rút, để trống tay và nhập số ô. Kiểm tra đồ cầm tay trước khi tặng, rèn hoặc gửi.
- **Hội cũ** có các lối tắt cố định, trang Hội Vọng Tinh và ô Mã hành động Hội cho tham số động. Một số lựa chọn tiếp tục bằng cửa sổ hoặc tin nhắn cũ. Có thể gõ lệnh như trước. Phạm vi là gameplay của Isekai qua `/khue`, `/sao`, `/hoi` và `/vi`. Lệnh quản trị và mod khác nằm ngoài danh mục.
- **Tùy chỉnh** cho phép đổi Lite, Standard, Fancy, độ rộng, nền và ẩn từng phần. Chọn Kéo vị trí HUD rồi kéo bốn khung và nhấn Esc để lưu. Cấu hình riêng từng máy ở `config/isekai-hud65.properties`. Sau khi đổi độ phân giải có thể khôi phục bố cục.
- Nếu cần mẹo vật phẩm chi tiết hoặc đang dùng giao diện cũ, dùng `/khue menu 1` tới `/khue menu 17`. Server kiểm tra quyền, nguyên liệu, cấp và thời gian hồi khi nhận lệnh. Mở lại trang để lấy trạng thái mới.

## Nâng cấp từ 6.4

1. Ra khỏi Raid, Tháp và minigame, hoàn tất giao dịch. Chạy `save-all flush` và `stop`. Chờ dừng hẳn. Sao lưu toàn bộ server và hồ sơ client trước khi thử.
2. Giải nén ZIP 6.5 cùng chế độ vào thư mục mới. Local chỉ cho máy chủ, Team cho nhóm riêng tin cậy qua Tailscale. Không mở công khai hai chế độ tắt xác thực này. Online yêu cầu xác thực Minecraft.
3. Chép **bản sao** nguyên thư mục world, gồm playerdata, data, dimensions, serverconfig và level.dat. Giữ level-name, tài khoản, UUID, tên và chế độ xác thực. Chuyển config và danh sách người chơi, quyền quản trị, friends.properties nếu dùng. Giữ mods, SHA256.txt và CHAY-SERVER.bat của gói mới.
4. Nhập Client.mrpack vào hồ sơ Prism mới. Nếu chơi đơn, chép bản sao world vào saves. Chỉ dùng một JAR Isekai. Đọc và chỉ chấp nhận EULA nếu đồng ý. Chờ Done và WARM total.
5. Kiểm tra vị trí, đồ, xu, Sao, nghề, kỹ năng, kho bang, đảo, thú và hợp đồng trước khi chuyển hẳn. Khôi phục bằng toàn bộ bản sao cũ khi cần. Không mở world đã nâng bằng JAR 6.4.

[Hướng dẫn cộng đồng 6.4](CHOI-BETA64.md) · [Dựng từ mã nguồn](work/v65/README.md)
