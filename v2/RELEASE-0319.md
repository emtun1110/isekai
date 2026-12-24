# ISEKAI 0.3.19 • Vũ khí và hiệu ứng

## Thiết kế
- Mẫu trang bị Vọng Tinh và di vật được dựng bằng khối 3D native: 764 mẫu trạng thái, 536 bảng vật liệu riêng, gồm cung/nỏ có trạng thái kéo và khiên có trạng thái đỡ. Kiểu dáng từ I–IV đơn giản, V–VIII tinh xảo, IX–XII có chi tiết chạm khắc và đá trang trí; giáp đến X.
- 48 kết cấu mũi tên mảnh, đuôi ngắn theo hướng bay thật; các hiệu ứng G và đòn đánh riêng theo nhóm vũ khí, đỡ đòn khiên thực tế, 12 âm thanh phụ nguyên bản. Các kỹ năng, cơ chế trúng/trượt, mana và hồi chiêu giữ nguyên.
- Giáp native có mặt nạ mở mặt, các mảng bạc/xanh, viền vàng mảnh, 80 kết cấu giáp và 48 điểm nhấn phát sáng thưa, thêm chi tiết khối ở mặt giáp đang mặc. 12 kết cấu cánh. Trang bị có dữ liệu model riêng, màu nhuộm hoặc khiên hoa văn được giữ nguyên. Nỏ hiển thị đúng tiến độ kéo kể cả có Nạp nhanh; hiệu ứng phù phép native và hoa văn giáp do người chơi chọn được ưu tiên. Các biểu tượng nhỏ trong GUI giảm chi tiết dưới một điểm ảnh, còn model cầm tay, vật phẩm rơi và xem phóng lớn giữ hình đầy đủ.
- Có thể giảm hiệu ứng bằng thiết lập hạt của Minecraft (Tất cả / Giảm / Tối thiểu). Hiệu ứng VFX mới chỉ gửi cho tối đa năm người ở gần cùng khu vực; ưu tiên hiệu ứng của chính người chơi, tôn trọng giới hạn hiển thị, không hiện người đang ẩn. Điều chỉnh riêng hiệu ứng vật phẩm hiếm của ISEKAI để tránh chồng hai hệ hạt; không thay đổi cấu hình Loot Beams của người chơi.
- Giữ nguyên cơ chế chiến đấu, sát thương, tỷ lệ và ID độ hiếm, nâng cấp, ngọc, NBT, nhiệm vụ, phần thưởng, túi đồ, tháp và dữ liệu thế giới. Hệ chữ số La Mã và Tinh Vân Hub của 0.3.18 vẫn giữ nguyên.

## Cập nhật
- Cần cập nhật **cả Client lẫn Server** lên 0.3.19 vì dữ liệu mạng hiệu ứng được bổ sung (protocol 204). Không cần tạo thế giới mới hay xóa nhân vật.
- Nếu chơi và host trên cùng máy, dùng CAP-NHAT-BOTH.bat; nếu dùng hai máy riêng thì dùng file tương ứng cho mỗi máy. Bộ file client/server và các bản Smart đầy đủ được phát hành kèm SHA256.txt.
- Java 17, Minecraft 1.20.1, Forge 47.4.28 như bản trước. Sao lưu thế giới trước khi cập nhật; không chạy đồng thời quá trình cập nhật với server đang mở.
