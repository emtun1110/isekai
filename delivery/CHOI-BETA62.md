# ISEKAI 1.1.2 Beta 6.2 • Hướng dẫn nâng từ 6.1

Minecraft 1.20.1, Forge 47.4.28, Java 17. Cả nhóm dùng cùng phiên bản 6.2.

## Giữ world và nhân vật

1. Rời Raid, Tháp, minigame và hoàn tất giao dịch. Chụp lại thông tin cấp, Sao, xu và kho. Chạy save-all flush rồi stop. Đợi server dừng hẳn và sao lưu toàn bộ thư mục server 6.1 cùng hồ sơ client.
2. Giải nén gói server 6.2 cùng chế độ vào thư mục mới. Chép bản sao toàn bộ thư mục world cũ gồm playerdata, data, dimensions, serverconfig và các tệp level.dat. Giữ nguyên level-name, chế độ xác thực, tài khoản, tên nhân vật và UUID. Chuyển config, whitelist.json, ops.json, danh sách cấm và friends.properties nếu có. Giữ mods, SHA256.txt và CHAY-SERVER.bat của gói mới. Không chép đè bản gốc.
3. Giữ cấu hình kết nối cũ phù hợp chế độ. Local chỉ cho máy chủ, Team cho mạng riêng tin cậy. Không mở công khai hai chế độ tắt xác thực này. Online yêu cầu tài khoản Minecraft. Chỉ đồng ý EULA nếu đã đọc và chấp nhận.
4. Nhập Client.mrpack vào hồ sơ Prism mới. Nếu chơi đơn hãy sao chép thư mục saves của world vào hồ sơ mới. Nếu tự quản lý mod, thay JAR 6.1 bằng JAR 6.2, chỉ giữ một JAR Isekai. Không thay riêng JAR trên server có kiểm tra SHA256 của gói cũ.
5. Đợi Done và WARM total. Kiểm tra vị trí, túi đồ, cấp, nghề, kỹ năng, Sao, xu, kho bang và nhiệm vụ trước khi chuyển hẳn. Khi cần quay lại, dừng server và khôi phục nguyên bản sao 6.1. Không mở world đã nâng cấp bằng phiên bản cũ.

## Thay đổi

- Sàn biến mất giải phóng sân kể cả khi tất cả cùng rơi. Trốn tìm và Ma sói dừng khi người giữ vai trò chính rời. Ma sói chỉ nhận phiếu trong trận, loại phiếu người rời và không loại ai khi hòa.
- Kiểm tra giới hạn 4 tháp, 4 lính, 12 mô hình trước khi thu Sao. Thuốc không tính vào giới hạn. Chỉ tính cứu dân khi ở trong 3 ô của dân làng còn sống từ đợt 2. Cứu một lần mỗi phòng, các nhóm có hợp đồng phù hợp và tham gia được tính khi thắng.
- Dọn hợp đồng hủy, hết hạn và lời mời cũ. Không để người đã hủy làm hỏng nhiệm vụ bất tử của đội. Tẩy kỹ năng xóa phím gán của bộ hiện tại. Dịch chuyển ngắn dừng ở ô an toàn cuối trước vật cản.
- U bật/tắt HUD, hồ sơ qua /khue menu 8. HUD đọc phím đã gán, chia đôi cột tổ đội ở màn hình thấp. Nếu U trùng phím mod khác, đổi trong Controls.
- Gom thành viên đội một lần mỗi lượt cập nhật HUD, giảm xử lý hiệu ứng khi hết ngân sách hạt, chia nhỏ kiểm tra mặt bằng đảo. Giữ khóa lưu isekai_pact6 và pact6. Không chuyển đổi toàn bộ world. Trận, lời mời và giao dịch tạm không được bảo đảm qua lần tắt server.
