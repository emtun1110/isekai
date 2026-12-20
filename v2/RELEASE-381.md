# ISEKAI 3.8.1 • Smart Updater 3.2

Giữ nguyên gameplay, HUD Đói/Giáp, tỷ lệ quay và định dạng dữ liệu của 3.8.0. Bản này nâng trình cập nhật và quy trình phát hành.

Chỉ cần chọn **một** BAT phù hợp trên Windows với Java 17 và PowerShell.

- [BOTH](https://github.com/emtun1110/isekai/releases/latest/download/CAP-NHAT-BOTH.bat) cập nhật Client và Server trên cùng máy. Lần đầu chọn hai thư mục rồi gõ Y. Lần sau mở lại để cập nhật. Dùng `CAP-NHAT-BOTH.bat /reset` khi muốn chọn lại.
- [CLIENT](https://github.com/emtun1110/isekai/releases/latest/download/CAP-NHAT-CLIENT.bat) cho người chơi.
- [SERVER](https://github.com/emtun1110/isekai/releases/latest/download/CAP-NHAT-SERVER.bat) cho máy chủ.

BAT riêng từ 3.7.4 và BAT chung 3.7.9 có thể tự nâng cấp. Giữ BAT ở nơi có quyền ghi. Khi mở, BAT kiểm tra GitHub Latest, so sánh SHA-256 và tự thay nếu nội dung thay đổi. Bản sao BAT nằm trong `%USERPROFILE%\.isekai\backups`.

Đóng Minecraft, gõ stop ở server và sao lưu world riêng trước khi chạy. Mod thêm thủ công sẽ chuyển vào thư mục ISEKAI-backup trong bản cài. Gói cài mới có sẵn BAT riêng tương ứng. BAT chung tải riêng từ Release.
