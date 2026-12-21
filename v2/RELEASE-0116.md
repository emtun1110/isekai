# ISEKAI 0.1.16 • Giftcode và Smart Updater 4.1

Đóng Minecraft, dùng `stop` để dừng server. Sao lưu toàn bộ world cùng `Server/giftcode.txt`. Chạy BAT 0.1.15 như cũ bằng Java 17. Dùng **BOTH** nếu cùng máy, hoặc **CLIENT** và **SERVER** ở từng máy. Cập nhật cả hai phía. Hai gói Smart dành cho BAT.

Ba BAT tự nhận bản mới. BAT Server và BOTH nhận diện mod rời `isekaicode` kể cả khi đã đổi tên, chuyển bộ mod cũ vào bản sao lưu khi sửa. Không chép lại Giftcode-1.0.0.jar. Các mod riêng khác cũng được chuyển vào sao lưu khi thay bộ mod.

## Lưu và phục hồi

Giữ UUID, dữ liệu người chơi, bộ đếm cũ và tệp `isekai-giftcode.log` trong thư mục world. Sao lưu chúng cùng thời điểm, không xóa nhật ký. Từ 0.1.16, server ghi UUID, mã và số lượt trước khi cộng quà. Khi nạp lại nhật ký, server chặn nhận trùng và đối chiếu bộ đếm khi dùng mã. Nếu nhật ký bị ghi dở, server dừng phát quà để quản trị viên kiểm tra. Nếu mất điện sau ghi nhận nhưng trước khi lưu ví, hãy đối chiếu và bù thủ công để tránh phát trùng. Khôi phục toàn bộ world từ bản cũ cũng đưa nhật ký về thời điểm đó.
