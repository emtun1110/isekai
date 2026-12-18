# Phạm vi kiểm thử 1.1.2 beta 1

Môi trường Linux, Java 17, Forge 47.4.28, Minecraft 1.20.1, 43 mod. Không có người chơi thật. Máy chủ thử chỉ mở trên loopback. Không sử dụng thế giới cá nhân của người chơi.

- Thế giới sinh bằng bản 1.1.1, đặt điểm kiểm tra 111, lưu và tắt. Sao lưu khi đang mở bị chặn. Sao lưu khi tắt máy thành công.
- Bản thử có Probe dùng ServerPlayer trong tiến trình. Duyệt 216 món × 4 mức lô để tính sức chứa với 36 ô trống, kiểm tra riêng giới hạn đuốc. Không mua thực tế cả 864 tổ hợp.
- Mua vượt 36 ô, sai giá và lấp đầy túi sau khi mở phiếu đều không trừ xu. Giao dịch đầu và 200 vòng bổ sung gửi lại cùng mã xác nhận hai lần, mỗi lần mua hợp lệ trừ 12 xu và giao một chồng 64 đuốc. Từ 10.000 còn 7.588. Xóa chồng đuốc giữa các vòng. NBT nén ghi ra đĩa, đọc lại vào đối tượng mới, kiểm tra số dư, túi đầy và 64 đuốc ô đầu.
- JAR phân phối không chứa Probe. Máy chủ sạch đọc được điểm 111, đổi sang 112 và giữ 112 qua khởi động lại. Thư mục thử độc lập giải nén từ gói mới và khôi phục sao lưu cũ đọc được 111. TPS đo tức thời 20 khi máy chủ không có người chơi. Đây chưa phải thử tải.
- 45 mục SHA-256 của server, 58 mục SHA-512 của client và 43 mod dùng chung đã đối chiếu. Đã chạy công cụ Java và kiểm tra nội dung BAT trên Linux. Chưa chạy Windows, Prism, giao diện client hoặc nhiều người chơi. Dịch vụ khóa công khai Yggdrasil không kết nối được từ môi trường thử. Giữ xác thực bật.
- Chưa thử chơi nhiều ngày hoặc nâng cấp thế giới thực của bạn. Hãy giữ bản cũ và làm theo THU-NGHIEM.md trước khi chuyển máy chủ chính.

## Trích nhật ký thử
~~~
[18Dec2026 17:15:45.761] [Server thread/INFO] [STDOUT/]: [vn.isekai.Probe:run:20]: TEST start ready=true
[18Dec2026 17:15:45.769] [Server thread/INFO] [STDOUT/]: [vn.isekai.Probe:run:29]: TEST catalog=864
[18Dec2026 17:15:45.858] [Server thread/INFO] [STDOUT/]: [vn.isekai.Probe:run:58]: TEST loop 200 OK
[18Dec2026 17:15:45.873] [Server thread/INFO] [STDOUT/]: [vn.isekai.Probe:run:67]: TEST NBT OK
[18Dec2026 17:15:45.874] [Server thread/INFO] [STDOUT/]: [vn.isekai.Probe:run:68]: TEST PASS balance=7588
[18Dec2026 17:16:06.115] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: ThreadedAnvilChunkStorage: All dimensions are saved
[18Dec2026 17:14:26.982] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: checkpoint has 111 [isktest]
[18Dec2026 17:14:27.252] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: Overall: Mean tick time: 24.958 ms. Mean TPS: 20.000
[?2004l>   [17:14:27] [Server thread/INFO] [minecraft/MinecraftServer]: checkpoint has 112 [isktest]
>   [17:14:27] [Server thread/INFO] [minecraft/MinecraftServer]: Overall: Mean tick time: 33.346 ms. Mean TPS: 20.000
~~~
