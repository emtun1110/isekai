# ISEKAI 0.1.16 • Giftcode và Smart Updater 4.1

Đóng Minecraft, dùng `stop` để dừng server. Sao lưu toàn bộ world cùng `Server/giftcode.txt`. Chạy BAT 0.1.15 như cũ bằng Java 17. Dùng **BOTH** nếu cùng máy, hoặc **CLIENT** và **SERVER** ở từng máy. Cập nhật cả hai phía. Hai gói Smart dành cho BAT.

Ba BAT tự nhận bản mới. BAT Server và BOTH nhận diện mod rời `isekaicode` kể cả khi đã đổi tên, chuyển bộ mod cũ vào bản sao lưu khi sửa. Không chép lại Giftcode-1.0.0.jar. Các mod riêng khác cũng được chuyển vào sao lưu khi thay bộ mod.

## Nhập và tạo mã

Người chơi mở chat bằng T, gõ `/giftcode LEHOI`. Mỗi UUID nhận một lần mỗi mã trong world. Tên mã không phân biệt hoa thường.

Quản trị viên thêm từng dòng vào `Server/giftcode.txt` cạnh server.properties, lưu UTF-8. Dòng bắt đầu bằng # bị tắt. Lệnh tiếp theo đọc lại nếu file thay đổi. Xem log server để biết dòng lỗi.

```text
TANTHU=2000xu,2vecaocap
LEHOI=5000xu,5vethuong,2vecaocap|luot=50|han=01/01/2028 00:00
VIPCU=10000xu|luot=50|dadung=30
```

- TANTHU không giới hạn số người hoặc hạn dùng. Mỗi loại vé tối đa 1.000.000, cần đủ chỗ trong ví.
- LEHOI dành cho 50 người đầu tiên, ngừng lúc 00:00 ngày 01/01/2028 giờ Việt Nam. Có thể bỏ riêng luot hoặc han.
- VIPCU dành cho mã cũ đã có tổng cộng 30 người nhận. Còn tối đa 20 lượt. `dadung` là mức tối thiểu của tổng đã dùng, gồm cả lượt 0.1.15. Nếu bộ đếm đã là 35, chỉ còn 15 lượt. Giữ tùy chọn này trên dòng mã. Không cộng lặp mỗi lần đọc. Mod rời không có tổng lượt, quản trị viên cần điền số đã biết nếu muốn tính cả giai đoạn đó.

Tên mã dùng 1–48 chữ cái tiếng Anh, số, dấu gạch ngang hoặc gạch dưới. Mỗi loại quà chỉ ghi một lần. Muốn phát đợt mới hãy dùng tên mới.

## Lưu và phục hồi

Giữ UUID, dữ liệu người chơi, bộ đếm cũ và tệp `isekai-giftcode.log` trong thư mục world. Sao lưu chúng cùng thời điểm, không xóa nhật ký. Từ 0.1.16, server ghi UUID, mã và số lượt trước khi cộng quà. Khi nạp lại nhật ký, server chặn nhận trùng và đối chiếu bộ đếm khi dùng mã. Nếu nhật ký bị ghi dở, server dừng phát quà để quản trị viên kiểm tra. Nếu mất điện sau ghi nhận nhưng trước khi lưu ví, hãy đối chiếu và bù thủ công để tránh phát trùng. Khôi phục toàn bộ world từ bản cũ cũng đưa nhật ký về thời điểm đó.
