# ISEKAI 1.1.2 Beta 5 • Thế Giới Thức Tỉnh

## Vào chơi

Dùng Java 17, Minecraft 1.20.1 và Forge 47.4.28. Tất cả máy chơi nhập cùng MRPACK vào hồ sơ mới trong Prism. Mỗi máy chủ chỉ cần một ZIP, giải nén vào thư mục trống. Đã có JAR trong modpack. Chạy CHAY-SERVER.bat trên Windows, chỉ chấp nhận EULA nếu đồng ý. Chờ thông báo WARM total sau Done. Để dừng dùng stop.

- Team cho nhóm tin cậy qua Tailscale. Mỗi người một máy, kết nối cùng mạng riêng. Trong Server/server.properties thay dòng server-ip=127.0.0.1 bằng IP Tailscale của host. Lấy IP từng máy bằng tailscale ip -4. Thêm từng dòng TenTrongGame=100.88.10.11 vào Server/friends.properties, thay tên và IP thật, kể cả chủ máy. Giữ đúng chữ hoa thường. Mọi người kết nối IP Tailscale của host, cổng 25565. Chỉ cho phép thành viên đã chọn truy cập TCP 25565.
- Local chỉ chơi trên máy host qua 127.0.0.1. Team và Local tắt xác thực Minecraft, không công khai cổng, không chia sẻ thư mục máy chủ hay bản lưu.
- Online dùng xác thực tài khoản Minecraft. Giữ đúng chế độ xác thực và tên nhân vật khi chuyển world.

## Nâng từ Beta 4

Dừng server cũ và sao lưu toàn bộ trước. Chép **bản sao** thư mục world và config sang Server của gói mới. Giữ level-name cũ, nếu tên khác world hãy chép đúng thư mục và sửa level-name. Kiểm tra lại danh sách bạn, whitelist và quyền OP. Dùng script, mods, file SHA256 và cấu hình mạng của bản mới. Chỉ thay file JAR trong bộ cũ sẽ khiến script kiểm tra hash báo sai. Nếu cần quay về, dùng nguyên bản sao trước khi nâng cấp. Không cần reset nhân vật hay tạo lại thế giới.

## Buổi chơi đầu tiên

1. Vào chế độ sinh tồn, gõ /sao rồi bấm các dòng màu xanh trong chat. /hoi, /vi và /hoi may vẫn hoạt động. Sao ★ là tiền riêng của phần mới, không trừ xu hội. Hạ 5 quái ở thế giới chính được 1 ★. Chọn Kho báu để kiếm nhanh 4–8 ★.
2. Mỗi người chủ động bật Cứu hộ bằng /sao bat nếu muốn. Một người chọn Raid, các bạn còn lại dùng /sao vao trong 30 giây. Đứng trên đất ở thế giới chính và rời phương tiện trước khi vào. Thử Phế tích trước, mang thức ăn, khiên và vũ khí tầm xa.
3. Sống sót qua ba đợt trong 10 phút. Mỗi người còn hoạt động khi thắng được 12 ★. Mở /sao do 1 để chọn vũ khí, /sao do 2 để chọn bùa. Bấm tên món sẽ mua ngay. Cần ô trống ở thế giới chính.
4. Bật tinh linh cũ sau khi chọn nghề. Săn quái để tăng gắn bó. /sao pet mở tiến hóa. /sao ten 1 mở danh hiệu.

## Mười nhóm tính năng

### 1. Lễ hội
Hội đầu sau khoảng 3 phút có người online. Sau mỗi hội chờ ngẫu nhiên 30–60 phút có người. Một hội kéo dài 15 phút, tính theo tick. Gõ /sao hoi để tham gia, /sao tat để rời. Khi thoát cần tham gia lại. Khởi động lại đặt lại lịch.

| Hội | Cách chơi |
|---|---|
| Huyết Nguyệt | Tăng 15% sát thương nhận từ quái, thêm 1 ★ mỗi lần hạ quái ở thế giới chính |
| Mưa thiên thạch | Đào quặng lấy 2 ★, hồi 20 giây |
| Long Vương thức tỉnh | Gọi Ignaros vượt hồi chung một lần trong hội, thêm 4 ★ khi thắng |
| Thương nhân bí ẩn | Một di vật ngẫu nhiên giảm còn 5 ★ |
| Vết nứt không gian | Gấp đôi Sao khi thắng Raid |
| Mưa hoa đào | Câu cá nhận 2 ★, thu hoạch cây chín nhận 1 ★ mỗi 15 giây |
| Hải tặc xâm lược | Gọi Đô đốc vượt hồi chung một lần, thêm 6 ★ khi thắng |
| Đêm bách quỷ | Hạ xác sống ở thế giới chính nhận thêm 2 ★ |

### 2. Săn trùm
/sao boss mở danh sách. Chọn nơi trống xa nhà và tránh nơi dễ cháy. Các trùm dùng sinh vật có sẵn. Ignaros dùng Blaze và lửa, Morgana hút máu, Boreas làm chậm, Rook đẩy lùi, Umbra gây bóng tối. Khi dưới nửa máu, chu kỳ kỹ năng giảm từ 9 xuống 6 giây. Tối đa một trùm thế giới trong 5 phút. Mỗi người đánh trúng còn hoạt động trong 40 ô khi trùm chết được 8 ★. Hồi chung 180 giây, người gọi hồi riêng 120 giây.

### 3. Hai mươi di vật
Mỗi món giá 12–20 ★ trước giảm giá. Vũ khí tính theo tay chính lúc sát thương lên quái, bùa theo tay phụ. Có tác dụng ở thế giới chính và Raid mới. Vật phẩm dùng mẫu Minecraft, vẫn có độ bền hoặc công dụng gốc. Không ăn hoặc đặt bùa làm nguyên liệu nếu muốn giữ chúng.

- Kiếm Huyết Nguyệt, Rìu Phá Thành, Thương Băng Giá, Đoản Đao Độc, Kiếm Lửa, Chùy Sấm, Cung Thiên Tinh, Dao Hồi Mệnh, Rìu Khai Chiến, Kiếm Kết Liễu.
- Khiên Thời Gian, Mắt Đêm, Ngọc Đại Dương, Bùa Dung Nham, Lông Vũ, La Bàn Gió, Ấn Thợ Mỏ, Hạt Phượng Hoàng, Đá Hộ Mệnh, Tim Rừng.

### 4. Cứu đồng đội
Mặc định tắt. /sao bat bật hoặc tắt. Khi bị quái đánh chí mạng ở thế giới chính hoặc Raid và có người chơi sinh tồn trong 20 ô, người gục được chờ 15 giây. Đến trong 4 ô rồi /sao cuu để hồi 40% máu. Hồi cơ chế 5 phút. Nếu hết giờ sẽ chết. Không áp dụng cho PvP, dung nham, rơi hoặc đòn không do mob gây ra.

### 5. Ba Raid
/sao raid mở phòng 1–5 người, /sao vao tham gia, /sao roi rút lui. Phế tích Lôi Thần làm chậm ở giữa, Lâu đài Huyết Nguyệt gây tối và hút máu, Hang Hỏa Long đốt ở rìa. Có một nhóm hoạt động mỗi lúc, tối đa sáu quái mới mỗi đợt. Ba đấu trường mới nằm riêng trong dimension Tháp. Hồi sau chiến thắng 120 giây. Vị trí trở về lưu trước khi dịch chuyển. Nếu mất kết nối trong Raid, khi vào lại hệ thống sẽ thử đưa bạn về. Raid đang đánh không lưu qua lần tắt máy.

### 6. Kho báu và ba bí mật
/sao kho nhận tọa độ, đi tới trong 5 ô theo cả X và Z, bấm lại để nhận 4–8 ★ và ngọc lục bảo hoặc kim cương. Rương ảo không đặt block. Hồi 180 giây. /sao an xem manh mối và kiểm tra điều kiện của ba mật thư ở thế giới chính. Mỗi mật thư thưởng 10 ★ một lần.

### 7. Giao dịch
Cả hai đứng trong 5 ô ở thế giới chính và cầm món muốn đổi trên tay chính. /sao doi rồi chọn tên. Kiểm tra cả số lượng và thông tin vật phẩm khi rê chuột trước khi cùng xác nhận. Đổi toàn bộ hai chồng, không gửi trước. Đổi đồ cầm, đi xa hoặc quá 45 giây sẽ không thể hoàn tất giao dịch cũ. /sao huy để hủy.

### 8. Tiến hóa
Năm bậc từ Trứng sao đến Thiên linh. Tiến độ chung cho tinh linh đang theo bạn, không sinh thêm thú. Cần lần lượt 10, 20, 30, 40 điểm gắn bó và 2, 3, 4, 5 ★. Mỗi bậc thêm 2% sát thương lên quái khi có tinh linh, bậc 3 hồi 1 máu khi hạ quái, bậc 4 thêm 1 ★ mỗi 5 quái.

### 9. Ba mươi danh hiệu
/sao ten 1, /sao ten 2 và /sao ten 3. Mười nhóm thành tích, mỗi nhóm có ba mốc. Chọn danh hiệu đủ điều kiện, tên trong menu cập nhật ngay, danh sách Tab có thể cần vào lại. /sao chon 0 tháo danh hiệu. Thành tích mới bắt đầu tính từ Beta 5.

### 10. Menu
/sao là bảng tương tác ngay trong chat. Nếu chat bị ẩn, bật lại trong cài đặt Minecraft. Tất cả nút đều có lệnh tương ứng. Bản mới không thay HUD và menu Beta 4.

## Phạm vi thử
Kiểm tra cơ bản trên bản sao world thử nghiệm Beta 4 với Forge Local, chưa có client thật. Chưa thử đủ một Raid, giao dịch hai máy, cứu hộ thực tế, mọi tổ hợp trang bị, hoặc hàng giờ nhiều người chơi. Không có benchmark TPS mới. Không tắt cưỡng bức server khi đang lưu.
