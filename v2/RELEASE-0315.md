# ISEKAI 0.3.15 — Rà soát toàn hệ thống

Bản nâng cấp và sửa lỗi sau đợt kiểm tra sâu 0.3.14. Không đặt lại nhân vật, tiến độ, thế giới hay trang bị.

- Cân lại giá thu mua vật phẩm thường theo nguồn mua và công thức chuyển đổi, ở cả cửa hàng mới và cũ. Giữ cơ chế bảo vệ ưu đãi ngày, giá trị trang bị hiếm và giá trị đầu tư hợp lệ vào trang bị.
- Bảo vệ bậc và dữ liệu trang bị khi nâng vật liệu tương thích. Chặn chuyển đổi Runic không tương thích và ghép sửa đồ gây mất dữ liệu; sửa bằng đe với vật liệu phù hợp vẫn dùng được. Cơ chế phân rã cũ nhận diện trang bị đã rèn, có ngọc và trang bị quý.
- Với trang bị Vọng Tinh cũ đã chuyển thành Runic đúng họ, cầm món đó và dùng `/khue khoiphucdo` để xem trước; chỉ khôi phục khi bạn xác nhận. Giữ dữ liệu món, cất dữ liệu hiệu ứng Runic gốc vào phần lưu trữ để không kích hoạt sức mạnh chồng; hiệu ứng Runic không còn hoạt động, không hoàn vật liệu. Món không khớp dữ liệu được bảo vệ thay vì tự đổi.
- Giữ đúng cấp, sao, chỉ số và nguồn thưởng của quái ngoài thế giới chính khi biến đổi tự nhiên tương thích. Bổ sung cân bằng sát thương hỏa cầu và phép đã xác nhận nguồn; không nhân chồng sát thương, không thay đổi quái trong Tháp Vọng Tinh hoặc đòn tấn công của người chơi.
- Đồng bộ phần thưởng người đủ điều kiện tham chiến nhưng mất kết nối khi đội thắng tầng, bao gồm kiện đồ boss, mảnh rèn, quyền mở khóa và tiến độ phù hợp; bảo vệ nhận thưởng lặp và thư cũ.
- Cân bằng Tháp Vọng Tinh sau T2500 để tiếp nối độ khó, HP thực tế, pha boss, cơ chế phản kích và tổ đội 1–5 người thay vì tụt đột ngột.
- HUD hiển thị đủ Mana và hồi chiêu, giữ thanh G gọn riêng. Cửa sổ xác nhận bán đồ quý không chồng giao diện, có thể đóng phiên thu mua ngay cả trước khi nhận phản hồi. Cập nhật nhãn phím N và phiên bản.

Dùng `CAP-NHAT-BOTH.bat` hoặc BAT tương ứng máy khách/máy chủ; thoát game và dừng máy chủ trước khi chạy. Giữ bản sao thế giới và cấu hình. Dùng cùng phiên bản client/server.
