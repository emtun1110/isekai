# ISEKAI 0.0.4 • Tân làng Mây Đào

Thoát Minecraft, gõ `stop` và sao lưu toàn bộ world trước khi chạy BAT. Máy vừa host vừa chơi dùng CAP-NHAT-BOTH.bat. Bạn chơi cùng dùng CAP-NHAT-CLIENT.bat. Không cần tạo lại world. Giữ nguyên bản sao world trước khi nâng cấp nếu muốn quay lại.

## Chuyến đầu đến Tân làng

1. Đến làng Mây Đào cũ, đứng trên nền phẳng và gõ `/vuondao`.
2. Chọn **Khởi tạo Tân làng** ở hàng cuối. Cả nhóm chỉ cần khởi tạo một lần. Ở lại khu làng tới khi nhận thông báo. Nhấn đồng hồ để làm mới.
3. Bấm **Đến Tân làng**. Muốn quay lại, mở cùng bảng và bấm **Về làng cũ**. Khi điểm xuất phát bị chắn, hệ thống thử điểm đáp công cộng.
4. Nhấp phải vào cư dân để mở bảng. Rê chuột lên từng nút để xem giá và điều kiện. Khi đứng sát quầy, nút thỏi vàng mở ưu đãi mỗi ngày của quầy ấy.

## Cảnh quan và hoạt động

Bản này giữ nguyên khu cũ, thêm đảo chính và bốn đảo vệ tinh trong chiều Mây Đào. Dùng chung cấp đảo, luống, đồng hồ sự kiện và Đào Ngọc với 0.0.3.

| Điểm đến | X, Z | Hoạt động |
|---|---|---|
| Cổng làng | 0, −86 | Đi và về |
| Đền | 0, −123 | Cầu phúc từ cấp 40 |
| Thác | −26, −93 | Giao cá tuyết từ cấp 20 |
| Bến | 26, −94 | Bán 3 tinh thạch lấy 80 ngọc |
| Quầy trà | −5, −98 | Bán 1 trà lấy 42 ngọc |
| Quầy hoa | 5, −98 | Mua 1 hạt quý bằng 32 ngọc |
| Vườn phía tây | −10 đến −4, −92 đến −84 | Rê chuột trên bản đồ trong bảng để xem hàng cây của mình |
| Trang viên | 7, −89 | Nuôi và lai thú từ cấp 30 |
| Đảo hoa | 0, −69 | Dạo rừng đào |

Mười cư dân ở làng mới có tên tương ứng cư dân làng cũ. Họ di chuyển gần quầy, cầm dụng cụ làm việc, nghỉ ban đêm. Quà và thiện cảm dùng chung giữa hai bên. Mỗi quầy có một lượt ưu đãi riêng mỗi người mỗi ngày theo giờ Việt Nam.

Cây đổi hình qua ba giai đoạn. Trồng và thu qua bảng. Mỗi người được phân một hàng khi ở làng, tối đa năm hàng. Đi khỏi làng vẫn giữ thời gian và sản vật. Vườn chỉ đếm giờ khi có người hoạt động ở một trong hai làng.

Chọn **Thả thú** để thấy hình đại diện của thú đang chọn di chuyển trong sân. Chọn bố mẹ đầu tiên có ít nhất 3 tim rồi đổi sang thú khác cũng có 3 tim. Lai tốn 1 hạt quý. Sau 180 giây hoạt động, bấm lông vũ để nở. Con thừa hưởng một giống và đặc tính đã thức tỉnh của bố mẹ nếu có. Chăm 5 lần, mỗi lần cách nhau 60 giây và tốn 1 đào. Khi trưởng thành, thú con cộng 5 tim vào giống tương ứng và truyền đặc tính nếu giống đó chưa thức tỉnh. Đây là tiến trình của trang viên, không thêm ô triệu hồi vào danh sách thú chiến đấu.

Sáu sự kiện giữ lịch và phần thưởng từ [0.0.3](RELEASE-003.md). Mở bảng để xem vị trí theo từng làng. Hiệu ứng tại Tân làng gồm cánh đào, sao băng, lửa hồ ly, pháo hoa, sương thấp và ánh vàng. Hồ ly xuất hiện tại điểm sự kiện. Không nhận thưởng trùng bằng cách đi giữa hai làng.

## Giới hạn bảo vệ

Trước khi dựng, server quét 16 chunk trong vùng X −32…31, Z −128…−65, Y 273…305. Nếu có khối sẵn, quá trình dừng. Không xóa công trình để ép xây. Hệ thống chặn đặt và phá khối thông thường trong khu công cộng. Sao lưu riêng vẫn cần thiết vì lệnh quản trị, chất lỏng, vụ nổ và các mod khác có thể thay đổi địa hình. Cư dân và thú trang viên được thu hồi khi vắng người. Không giữ chunk cưỡng bức.
