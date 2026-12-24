# ISEKAI — Rương Báu Dị Giới
Bản 0.3.23 (client và server cùng phiên bản). Sao lưu world, giftcode.txt và treasure.txt trước khi cập nhật; không xóa dữ liệu player/nhật ký Giftcode.
## Người chơi
Cầm Rương Báu và chuột phải. Xem trước bậc/loại, bấm **Xác nhận mở**. Rương chạy hoạt ảnh, hiển thị trang bị thực tế; chỉ bấm **Nhận** khi hiệu ứng kết thúc. Mọi rương đều quay ngẫu nhiên đúng một món; không có rương chọn món. Giữ Shift và rê chuột lên món đồ để xem chỉ số, tránh che nút Nhận mặc định. Khi chưa xác nhận có thể thoát, sau khi xác nhận không bỏ qua hoặc đổi kết quả. Nếu ngắt kết nối, dùng lại rương để tiếp tục; mã rương đã dùng chỉ nhận một lần. Nếu mất vật phẩm rương chưa nhận, /treasuremail khôi phục, rương trùng ID không thể nhân quà. /giftmail lấy quà từ thư.
- Rương chỉ kiếm bằng phần thưởng; không bán hoặc mua bằng xu.
- Quái thù địch sinh tự nhiên đủ điều kiện ở thế giới chính: 3% rơi rương; không tính spawner, quái triệu hồi, quái scripted, fake player hoặc trận luyện tập. Người giết hợp lệ nhận rương dành riêng. Boss sự kiện và boss Tháp mới có rương riêng.
- Mốc hoàn thành nhiệm vụ ngày/tuần/tháng, thư hội/hợp đồng và sự kiện được thưởng rương theo quy tắc. Giữ thưởng cũ.
- Rương trang bị có vũ khí, khiên, trang sức, cánh, giáp theo kho vật phẩm hợp lệ. Giáp gốc I–X; rương XI–XII chọn từ dòng trang bị Vọng Tinh tương thích, không tự tạo giáp cấp giả.
## Quản trị (chỉnh ngoài game)
Server tự tạo **treasure.txt** ở thư mục chạy nếu chưa có. Giữ file hiện tại khi update. Mỗi dòng định nghĩa rương:
```
gift_v = V | pool=all | group=gift2026_v
armor_v = V | pool=armor
mystery = 5000;2800;1400;580;175;40;4;1;0;0;0;0 | pool=all
```
- Bậc La Mã I–XII, hoặc 12 trọng số nguyên không âm, ít nhất một trọng số >0. Hiển thị xác suất theo tỉ lệ tổng trọng số.
- pool: all, weapon, armor, accessory, shield, wings hoặc số dòng 1–36 ngăn bằng dấu phẩy. 33–36 là mũ, áo, quần, giày; không chọn giáp ở XI/XII. Chỉ mở ngẫu nhiên một món, không có tuyển chọn. `group` dùng cho nhóm rương một món sẽ không trùng loại, hết nhóm hợp lệ thì không tự reroll.
- /treasurereload kiểm tra rồi nạp lại; mã rương đã cấp giữ nguyên cấu hình tại thời điểm cấp. File lỗi không áp dụng.
- Giftcode: `1 chest:gift_v` thay một trang bị trực tiếp bằng rương cố định V. Xem giftcode-7-example.txt, tổng 10000 xu, 30 vé thường, 10 vé cao cấp, 3 rương V. Không sửa lịch sử nhận mã: không reset với update. 
- /giftreload kiểm tra giftcode; /giftcatalog liệt kê ID rương. Không đưa trực tiếp ID isekai:treasure_chest vào giftcode vì token phải có quyền sở hữu.
