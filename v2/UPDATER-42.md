# ISEKAI Smart Updater 4.2 · Celestial Forge
**Bản thử UI; không thay thế release 0.3.21.**

- Cả ba BAT (CLIENT, SERVER, BOTH) có phong cách Celestial Forge, màn hình tiến trình Swing bố cục 6 bước (kết nối, chọn bản, tải gói, xác minh, cập nhật, hoàn tất).
- Hiển thị gói hiện tải, MiB, phần trăm, tốc độ và thời gian dự kiến; khi không biết kích thước, hiển thị trạng thái không xác định thay vì phần trăm sai. Console vẫn cập nhật được nếu thiếu GUI hoặc dùng môi trường automation.
- Giữ nguyên logic xác thực SHA-256, chọn Smart/full, lock, temporary staging, backup, transaction, rollback, tự cập nhật, journal, kiểm tra mod và bảo toàn save. UI chỉ bổ sung báo trạng thái.
- `/preview` hoặc một trong ba `XEM-TRUOC-*.bat` chỉ chạy mô phỏng local; không mở GitHub, không tạo trạng thái updater, không chọn thư mục game, không thay file/dữ liệu. Cửa sổ sẽ tự đóng khi hết mô phỏng; BAT dừng ở pause. Preview chỉ cần Java 17, PowerShell giống BAT gốc.
- `ISEKAI_UI=plain` giữ chế độ console, không popup. Preview có đánh dấu rõ mô phỏng. Gói CAP-NHAT-*.bat mới chỉ dùng test trước khi đưa chính thức vào release mới, vì cơ chế self-update đang dùng Latest 0.3.21.
- Build: `python v2/updater.py`, `python v2/combined.py CAP-NHAT-BOTH.bat`, `python v2/updater42-preview.py <thu_muc_BAT>`. 
- Local: 101 mẫu % và edge cases PASS; Java fixture Update/Pair v0.3.20→0.3.21 pass host/client, repair, backup, rollback, cập nhật lặp lại. Màn hình tiến trình thực của Java Swing đã được chụp ở chế độ preview, không phải mockup. Windows CI chạy với gói public đã kiểm SHA, cả 3 BAT, self-updater và bảo toàn save.

Không chỉnh release/tag/main v0.3.21; nhánh QA chỉ có quyền read. 
