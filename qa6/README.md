# ISEKAI Celestial Hub 6.0 · Preview
- Giao diện gồm 6 menu: Tổng quan, So sánh phiên bản, Cập nhật, Sửa chữa, Lịch sử, Cài đặt.
- So sánh chỉ đọc: phiên bản Client/Server, SHA-256 của mod, tệp thiếu/khác/ngoài danh sách từng tên, BAT đã xác minh của GitHub, tự chọn Smart/Full, dung lượng nếu máy chủ trả Content-Length.
- Quét không cài đặt, không tự sửa mod hoặc ghi dữ liệu game. Khi cập nhật, tính lại gói và sử dụng quy trình khóa/sao lưu/xác minh cũ. Không hạ bản. BAT 6.0 vẫn tương thích Java 17 và giữ /check, /preview, /plain, /reset.
- Mở BAT bình thường cập nhật như 5.0; muốn quét trước hãy tắt “Kiểm tra khi mở” và chọn So sánh phiên bản. /preview chạy dữ liệu minh họa và không cần mạng; khi chạy CI /preview hiển thị console.
- Preview branch only; no publication. Latest is unchanged.
- Test: python v2/build5.py; qa6/live.py runs on Windows CI with exact 0.3.23 and 0.3.24 releases. qa6/Preview.java renders mock screenshots; these are not live install checks.
