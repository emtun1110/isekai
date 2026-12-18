> Bản mới tạo Beta 2. Xem CHOI-NHOM.md cho chế độ nhiều máy.

# Chơi trên chính máy chạy máy chủ

1. Giải nén ZIP của nhánh beta-1.1.2, mở thư mục chứa TAO-GOI-LOCAL.bat. Chép ISEKAI-1.1.1-Server-Clean.zip và ISEKAI-1.1.1-Client.mrpack từ [bản gốc](https://github.com/emtun1110/isekai/releases/tag/isekai) vào đây, giữ nguyên tên. Dùng Java 17 x64.
2. Chạy TAO-GOI-LOCAL.bat và đợi hai dòng OK. Chỉ dùng thư mục mới có tiền tố LOCAL-. Tệp TAO-GOI.bat cũ vẫn tạo cấu hình xác thực trực tuyến.
3. Giải nén ZIP máy chủ mới vào thư mục trống. Chạy CHAY-SERVER.bat, đọc và chấp nhận EULA nếu đồng ý. Lần đầu cần Internet để cài Forge. Đợi Done. Nhập MRPACK mới vào Prism Launcher. Dùng phiên bản Forge 47.4.28, Minecraft 1.20.1. Kết nối 127.0.0.1:25565 trên cùng máy. Gõ stop trong cửa sổ máy chủ sau khi chơi.
4. Máy chủ này không xác thực danh tính. Không chuyển tiếp cổng, dùng DDNS, đường hầm hay công khai qua mạng. Chỉ dùng trên máy riêng đáng tin cậy. Trình chạy kiểm tra địa chỉ vòng lặp và yêu cầu tắt RCON. Không dùng để host cho bạn bè.
5. Mỗi lần chơi giữ đúng tên, kể cả chữ hoa và chữ thường. Đổi tên hay chuyển từ xác thực online sang offline có thể đổi UUID và làm nhân vật trông như bị mất đồ. Chỉ thử với bản sao của thế giới vốn đã dùng offline. Đừng chép đè server.properties, mods hay bản gốc. Xem THU-NGHIEM.md về sao lưu. Với gói LOCAL giữ nguyên cấu hình chỉ chơi cùng máy.

## Kết quả máy chủ thử

Hai lần chạy Forge trên Linux, chỉ mở 127.0.0.1. Dùng hai đối tượng ServerPlayer mô phỏng theo UUID offline. PlayerDataStorage lưu dữ liệu rồi khôi phục trên tiến trình mới. ValleyOne còn 321 xu và 1 đuốc, ValleyTwo còn 456 xu và 6 đuốc. Chưa thử kết nối bằng launcher của bạn hoặc trên Windows. Dịch vụ khóa Mojang vẫn có thể báo lỗi ở môi trường thử. Kiểm tra 45 mục server, 58 mod client và 43 mod chung đã đạt. Trình chạy từ chối cấu hình 0.0.0.0 trong thử nghiệm.
