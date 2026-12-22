# Phần 5/5 • Tinh Vân và Mây Đào

0.2.0 là bản thử. Không chạy BAT cập nhật để lấy bản thử vì BAT đọc Latest trên GitHub. Dùng instance và thư mục máy chủ riêng. Dừng server bằng stop, sao lưu toàn bộ thư mục server, thế giới và hồ sơ client trước khi nâng. Muốn quay lại, khôi phục cả bản sao cùng phiên bản, tránh mở world mới bằng mod cũ.

## Thưởng

Mỗi nhân vật nhận thưởng kỷ lục chung cho solo và tổ đội. T1–500 nhận 1 mảnh, T501–600 nhận 3, T601–700 nhận 4, T701–800 nhận 5, T801–900 nhận 6, T901–999 nhận 8. T1000 nhận 100, 2 phiếu và danh hiệu lần đầu. Phòng đặc biệt và mùa có thưởng riêng.

Từ T1001, mức thử nghiệm là 3 mảnh, thêm 1 sau mỗi 100 tầng, tối đa thêm 5. Tầng đỏ thêm 1 hoặc thử thách rủi ro thêm 2. Kỷ lục Vô tận trước 0.2.0 trên T500 được lưu riêng, chiến dịch mới tiếp tục từ T501.

## Chi phí thử nghiệm

- Giao thương → Lò rèn. Cầm trang bị để xem trước. T500 thức tỉnh giá 12 mảnh, giáp giảm 1% sát thương từ quái mỗi món. Vũ khí nhận 2% lực, tiến hóa T700 giá 30 lên 5%, chế Thần Khí T1000 giá 80 lên 9%. Các mức thay thế nhau.
- Trang trại → Bếp Tinh Vân hoặc Linh thú → Trang viên Tinh Vân. Chọn thú rảnh. T501, 601, 701, 801, 901 mở lần lượt năm món và nhiệm vụ. Mỗi món dùng một đào mật và 2–6 nông sản. Giao một lần để nhận một tim, một hạt quý và 15 XP đảo.
- Nâng thú lần lượt tốn 5, 10, 15, 20, 25 mảnh. Hộ chủ giá 15 từ T601, yêu cầu bậc 2. Áo Tinh Vân giá 10 từ T701. Dư âm giá 25 khi nghề đạt T801, kéo dài dấu chiêu đầu từ 6 lên 8 giây.

## Trước khi phát hành

Thử ba BAT trên Windows, ngắt mạng khi tải và phục hồi. Hai người dùng hai máy cùng vượt boss, kiểm tra HUD, giá, thưởng, linh thú, thoát rồi vào lại. So sánh đồ, tiền, kỹ năng, kỷ lục với hồ sơ đã sao lưu. Chỉ sau khi đạt mới phát hành đồng bộ và tải lại từ Latest.

Giữ cấu hình RPG trong ZIP server. Cả 0.1.21 và 0.2.0 dùng `Server/config/rpgleveling/player.toml` với `maxLevel = 500`. Nếu thiếu tệp, mod tự tạo giới hạn 100 và điểm cây kỹ năng sẽ khác. Trình cập nhật giữ cấu hình riêng. Hãy đối chiếu bản sao trước khi khôi phục tệp.
