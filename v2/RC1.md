# ISEKAI 0.2.0 RC1

Bản thử trên nhánh feature/sky-1000, giữ số gói nội bộ 0.2.0 để thử đường nâng cấp. Chưa phát hành lên Latest.

- Tháp trên T500 đồng bộ thời gian báo đòn và kết giới trong cùng pha cho người đã tham chiến, kể cả người đang giữ chỗ khi mất kết nối. Không gia hạn 72 giờ khi chỉ cập nhật bộ đếm.
- Hồi máu bổ sung cho đồng đội trong phòng tính theo máu thực nhận. Tự hồi và hồi vượt trần không tạo công.
- Boss chết khi người còn trong phòng chưa có công vẫn gửi thưởng qua cơ chế thư cũ cho người đủ điều kiện còn giữ chỗ. Giới hạn giữ chỗ vẫn là 5 phút.
- Áo Tinh Vân lưu theo từng thú, mặc lại miễn phí từ T701. Màu 4 cũ được ghi nhận khi đổi màu. Không thể suy ra quyền đã mất từ trước nếu dữ liệu không còn màu 4.
- Mô hình trang trí boss được kiểm tra lệch nhau theo phòng mỗi 5 giây và gắn lại nếu mất.
- Ba BAT dùng cùng quy tắc giữ bản sao hợp lệ gần nhất theo danh sách MODS.txt từng bản. Bản không xác minh được và bản có mod riêng giữ lại để kiểm tra thủ công.

## Thử lại trước khi phát hành

Chạy bộ kiểm thử Forge theo THAP-05, thêm CleanTest, Update020Test và Pair020Test với hai thư mục gói 0.1.21 và 0.2.0 đã xác minh. Dùng bản sao thư mục chơi để thử ba BAT trên Windows. Với hai máy thật, thoát khi Origin báo đòn, phá kết giới, vào lại theo thứ tự đảo ngược và so thời gian. Thử chỉ hồi đồng đội, thử đứng yên và thử nhận thư hai lần. Theo dõi TPS, FPS và bộ nhớ trong phiên dài trước khi phát hành.
