# Giftcode 3.0 — cấu hình máy chủ
Mở `Server/giftcode.txt` (UTF-8). Không cần chỉnh trong game. Mỗi dòng là một mã; dòng bắt đầu # là chú thích; mã không phân biệt chữ hoa/thường. Không sửa/xóa nhật ký thế hệ 3 để tái nhận quà.
## Ví dụ (chỉ minh họa; không tự kích hoạt)
```text
NOEL2026 = 500 xu, 2 vethuong, 1 vecaocap, 16 minecraft:diamond | luot=50 | han=25/12/2026 23:59
QUA_KIEM = 1 tower:1@XII/24+20#2:3
MAYMAN = random(16 minecraft:iron_ingot;8 minecraft:gold_ingot;1 tower:7@V)
QUA_RIENG = 1 simplyswords:iron_katana | nguoinhan=TenMinecraft
TAT_MA = 1 xu | tat=1
```
- `số_lượng namespace:id`: ID vật phẩm gốc đăng ký thật, gồm các mod. Nhận đúng đặc tính gốc của vật phẩm, không tự gán độ hiếm không tồn tại.
- `số_lượng tower:ID@BẬC/BIẾN_THỂ+CẤP_RÈN#NGỌC:BẬC_NGỌC`: trang bị Vọng Tinh. Ví dụ 1 XII, mẫu 24, rèn +20, ngọc Lam cấp III. Có thể bỏ từng phần tùy chọn sau bậc; biến thể 1–24 chỉ áp dụng khi món hỗ trợ Celestial. Ngọc 1 Hồng, 2 Lam, 3 Lục; cấp 1–3; rèn 0–20 nếu món hỗ trợ. Hệ thống tự tạo đúng vật phẩm nền tương ứng bậc, giữ hệ chỉ số và nội tại gốc.
- `random(a;b;c)`: chọn một trong các món, có thể dùng chung với các quà cố định.
- `luot=50`: tối đa 50 lần nhận trên server; mỗi người một lần. Nếu bỏ thì không giới hạn số người. `han=dd/MM/yyyy HH:mm` giờ Việt Nam; `nguoinhan=TenMinecraft;UUID` để giới hạn; `tat=1` tạm khóa.
- `dadung` cũ được chấp nhận nhưng bỏ qua khi chuyển thế hệ; số lượt thế hệ 3 lưu bền trong nhật ký riêng. Không chỉnh số lượt bằng tay.
- `/giftcatalog` (admin hoặc console) tạo `giftcode-items.txt` danh sách ID thật và mã dòng. `/giftreload` kiểm tra cấu hình; mã lỗi không tiêu hao lượt. Tệp có hiệu lực khi đọc lại, không cần restart.
- Người chơi: phím N → Giftcode • Quà tặng, hoặc `/giftcode MÃ`. `/giftmail` nhận quà còn trong thư (kho đầy sẽ không rơi xuống đất), `/gifthistory` xem thống kê và mã đã nhận.
## Reset và sao lưu
Chuyển từ thế hệ 2 sang 3: mọi mã cũ được tính lại lượt từ 0; người từng nhận được dùng lại đúng một lần nếu mã vẫn hợp lệ. Giữ `giftcode.txt`, lịch sử cũ và ledger `world/isekai-giftcode.log` để hồi phục quà đang chờ. Các lần cập nhật tương lai tiếp tục dùng `world/isekai-giftcode-v3.log` và dấu nhận trong player.dat; không reset lại. Không xóa/sửa ledger hoặc khôi phục lệch world/player.dat. Sao lưu toàn bộ world + giftcode.txt trước cập nhật.
