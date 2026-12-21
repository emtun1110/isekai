# ISEKAI 0.1.15 • Giftcode tích hợp

**Người chơi** mở chat bằng T, gõ `/giftcode LEHOI` rồi nhấn Enter. Thay LEHOI bằng mã quản trị viên đã mở. Mỗi nhân vật (UUID) nhận một lần mỗi mã. Chữ hoa và chữ thường đều được.

**Quản trị viên** mở `Server/giftcode.txt` cạnh `server.properties`. Server tự tạo tệp mẫu khi khởi động nếu chưa có. Thêm mỗi mã một dòng, lưu UTF-8. Có hiệu lực ngay khi nhập mã tiếp theo. Dòng bắt đầu bằng # bị tắt.

```text
TANTHU=2000xu,2vecaocap
LEHOI=5000xu,5vethuong,2vecaocap|luot=50|han=01/01/2028 00:00
```

- TANTHU cho 2.000 xu và 2 vé cao cấp. Không giới hạn số người, không hết hạn.
- LEHOI cho 5.000 xu, 5 vé thường và 2 vé cao cấp. Chỉ 50 người đầu tiên nhận thành công trong world. Mã ngừng từ 00:00 ngày 01/01/2028 giờ Việt Nam.
- Bỏ `|luot=50` để không giới hạn số người. Bỏ `|han=01/01/2028 00:00` để không hết hạn. Dùng ngày/tháng/năm và giờ 24 tiếng. Muốn dùng hết ngày 31/12 thì đặt 00:00 ngày 01/01 năm sau.
- Tên mã dài 1–48 ký tự gồm chữ tiếng Anh, số, dấu gạch dưới hoặc gạch ngang. Tránh trùng tên. Mỗi loại quà ghi một lần, số lượng và lượt là số nguyên dương tối đa 9 chữ số. Ví vé đầy sẽ không mất lượt nếu không nhận được quà.

**Nâng cấp** đóng Minecraft, gõ `stop` trên server và sao lưu world cùng giftcode.txt. Dùng Java 17. Chạy CAP-NHAT-BOTH.bat nếu cùng máy, hoặc CLIENT và SERVER ở từng máy. Hai gói Smart dành cho BAT. Cài thủ công thì chuyển Giftcode-1.0.0.jar ra ngoài Server/mods trước khi chạy. Không cài lại mod rời.

Giữ tệp mã cũ, world và UUID cũ để giữ lịch sử. Mod rời chỉ ghi nhận theo người chơi. Tổng lượt bắt đầu đếm từ 0.1.15, kể cả với mã cũ. Người đã nhận vẫn bị chặn. Sửa quà, xóa rồi thêm lại cùng tên không đặt lại lịch sử. Dùng tên mới cho đợt phát quà mới.
