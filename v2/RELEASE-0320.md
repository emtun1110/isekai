# ISEKAI 0.3.20 • Ổn định và bảo toàn dữ liệu

## Sửa lỗi sau đợt rà soát 0.3.19
- Tinh Vân Hub, menu Sổ dị giới và phím chiêu thức dùng gói thao tác chuyên biệt có giới hạn, thay cho gửi dồn lệnh chat trong thao tác bình thường. Vẫn kiểm tra phiên mua bán, vật phẩm, báo giá, khóa, trạng thái nhân vật và hồi chiêu ở máy chủ. Lệnh chat cũ vẫn dùng được.
- Bảo vệ 21 kiếm chương nhận một lần từ T500 đến T2500 khỏi thao tác bán, phân rã hoặc dùng làm nguyên liệu ghép phá hủy. Trang bị đặc biệt mua bằng Sao có cảnh báo/xác nhận riêng khi bán; giữ giá hiện có. Các cách phù phép và sửa an toàn giữ dữ liệu hợp lệ vẫn dùng được.
- Mũi tên/nỏ ghi đúng vũ khí thực sự khai hỏa, kể cả sử dụng tay phụ; dữ liệu mũi tên đã lưu được giữ nguyên. Không thay đổi sát thương/đặc tính của từng loại vũ khí.
- Giữ các phiếu thưởng tháp hợp lệ theo từng lần vượt và từng người, không để phiếu cũ cần xử lý chặn phiếu mới. Phiếu cũ chưa rõ trạng thái được giữ thận trọng; không phát đền trùng. Dữ liệu tên cũ chỉ được chuyển khi định danh lịch sử và điều kiện an toàn xác thực được; nếu không, giữ dữ liệu để kiểm tra thủ công.
- Một số đòn phép định sẵn của quái thường ở thế giới chính được tính theo cấp thực tế như các đòn đã hỗ trợ. Quái cấp thấp giữ sát thương gốc, không tăng hàng loạt sát thương người chơi/boss/tháp. Quái slime chia tách hiển thị đúng cấp của con mới; tên do người chơi đặt được giữ.
- Sửa chữ chồng ở HUD tháp, xem trước HUD, nội dung dài của trang bị và chỉ dẫn phím/menu theo các đường dẫn hiện dùng. Bậc cũ trong hộp thư/xưởng sao hiển thị số La Mã mà không sửa NBT đã lưu. Hiệu ứng trang bị hiếm được luân phiên công bằng trong giới hạn cũ, không tăng số hạt.
- Giữ nguyên 764 mẫu trang bị, tất cả kết cấu khuôn hình và 12 tài nguyên âm thanh của 0.3.19; không đưa bản thiết kế hình ảnh mới vào bản sửa lỗi này. Cơ chế XP Thăng Hoa, tỷ lệ độ hiếm, kinh tế và chức năng khác không được nâng/hạ tùy tiện.

## Cập nhật
- Cần cập nhật **cả Client và Server** lên 0.3.20 (protocol205). Không cần tạo thế giới mới hay xóa nhân vật.
- Dừng server và sao lưu trước khi cập nhật. Nếu host và chơi cùng máy dùng CAP-NHAT-BOTH.bat; nếu ở hai máy dùng file tương ứng. Java17, Minecraft1.20.1, Forge47.4.28 giữ nguyên. Các bản đầy đủ, Smart và SHA256.txt được phát hành kèm.
