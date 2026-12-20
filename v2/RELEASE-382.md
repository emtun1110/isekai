# ISEKAI 3.8.2 • Smart Updater 3.3 và HUD

Đóng game, dùng stop để dừng server và sao lưu world riêng. Mở BAT 3.8.1 đang có để tự nâng cấp trên Windows với Java 17 và PowerShell. Gói cài mới dùng Client.mrpack hoặc Server.zip. Giữ nguyên luật chơi, tỷ lệ quay và dữ liệu world.

## Chọn một trình cập nhật
- [BOTH](https://github.com/emtun1110/isekai/releases/latest/download/CAP-NHAT-BOTH.bat) dành cho người vừa chơi vừa host. Trong cửa sổ tương tác, sau 5 giây tự chọn cập nhật. Chọn 2 để kiểm tra và sửa, 3 để khôi phục một bên từ thư mục sao lưu, 4 để đổi đường dẫn, 5 để xem nhật ký. Xác nhận thư mục lần đầu. BOTH kiểm tra và sửa cả khi số phiên bản đã đúng.
- [CLIENT](https://github.com/emtun1110/isekai/releases/latest/download/CAP-NHAT-CLIENT.bat) và [SERVER](https://github.com/emtun1110/isekai/releases/latest/download/CAP-NHAT-SERVER.bat) cho từng phía. Y để nâng phiên bản, R để sửa bộ mod khi được hỏi.
- MODS.txt và SHA256.txt được dùng tự động. Kiểm tra từng JAR chính thức, tổng dung lượng dự phòng từng ổ, tiến độ và tốc độ tải. Khi sửa hoặc nâng cấp, mod tự thêm chuyển vào thư mục ISEKAI-backup. Khôi phục mod không khôi phục world.
- Trình cập nhật đối chiếu nhật ký với đúng bản sao lưu. Từ 3.3, khi bị gián đoạn lúc thay BAT, mở lại đúng tệp để kiểm tra. Nếu tệp không thể khởi chạy, dùng bản sao trong %USERPROFILE%\.isekai\backups hoặc tải BAT tương ứng.
- Lỗi mạng và khóa tệp có thể ngăn khôi phục. Khi đó giữ nguyên bản sao và xem %USERPROFILE%\.isekai\updater.log.

## Bố cục HUD
Trong HUD chung, bật Né để tự tránh các bảng khi thả Đói/Giáp. Viền đỏ báo chồng lấn khi kéo. Tự xếp đặt lại ô bố cục hiện tại và khung Đói/Giáp, Mặc định đặt lại cả ba ô và cài đặt chung trong bản nháp. Hỗ trợ hoàn tác, làm lại và căn lưới 4 pixel cho Đói/Giáp.

Xuất ghi bản nháp vào config/isekai-hud-export.properties và thay bản xuất trước. Nhập đọc vào bản nháp. Chỉ Lưu mới áp dụng. Cửa sổ quá nhỏ dùng thanh thức ăn gốc.
