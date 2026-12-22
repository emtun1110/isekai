# Thiên Giới Khởi Nguyên • Phần 3/5 • Săn boss

Dùng cùng bản thử nghiệm 0.2.0 trên cả client lẫn server và một bản sao world. Hướng dẫn bảo toàn dữ liệu ở [phần 1](THAP-01.md). Các đợt nhiệm vụ trong [phần 2](THAP-02.md) không thay đổi.

## Các mốc săn

Trong mỗi chương, tầng kết thúc bằng 5 có thủ lĩnh. Các mốc tròn chục từ 10 đến 90, trừ 50, trong chương có boss cấp cao. Tầng 50 của mỗi chương có đại boss. Tổng cộng có 50 thủ lĩnh, 40 boss cấp cao, 5 đại boss, 4 chúa tể và Origin. Tinh Đế ở tầng 500 được nâng cấp riêng.

| Tầng | Boss | Đòn riêng và cách né | Kiếm |
|---|---|---|---|
| 500 | Tinh Đế | Song Nguyệt · Về một trong hai vùng tròn có tâm cách giữa phòng 6 ô về Đông hoặc Tây | Nguyệt Ảnh |
| 600 | Aelia | Mắt Bão · Đến góc Đông Bắc hoặc Tây Nam, cách hai trục ít nhất 2 ô | Thiên Phong |
| 700 | Dravon | Long Mạch · Đi về Bắc hoặc Nam từ 3 đến 7 ô | Long Hỏa |
| 800 | Nihil | Kính Vỡ · Tránh cả hai đường chéo, chênh lệch khoảng cách đến hai trục ít nhất 3 ô | Hư Kính |
| 900 | Solenne | Cổng Trời · Đi về một góc, cách cả hai trục ít nhất 4 ô | Thần Lôi |
| 1.000 | Origin | Nhật Thực · Đứng cách tâm 6–9 ô và cách cả hai trục hơn 1 ô | Khởi Nguyên |

Từ pha 3, đòn riêng xuất hiện ở lần niệm nguyên tố thứ hai của pha và lặp lại sau ba lần niệm. Riêng Origin, mỗi pha giữ lại ít nhất 1 HP trước ngưỡng chuyển pha cho đến khi ấn đầu tiên kết thúc. Khi tiếp tục từ checkpoint, cảnh báo giữ số giây còn lại. Origin có 20 pha, luân phiên sáu hệ theo thứ tự Nguyệt, Phong, Hỏa, Hư, Lôi và Băng. Trận đánh giữ tổng 40 đợt.

### Origin • Phần 3.1

- P1–5 luyện né ấn. P6–10 đổi hướng giữa tâm, vành ngoài và hai trục.
- P11–15 ghép hai hệ. Đứng ngoài vùng an toàn sẽ chịu cả hai hiệu ứng.
- P16–19 cần ít nhất một thành viên trong vùng an toàn khi ấn nổ để phá kết giới. Nếu trượt, chờ lượt ấn tiếp theo.
- P20 mở Phán Quyết bằng vùng Nhật Thực. Đứng cách tâm 6–9 ô và cách cả hai trục hơn 1 ô.

## Chiến đấu

- Theo dõi cảnh báo năm giây, đọc điều kiện vị trí và tìm hạt sáng xanh ở phía an toàn của đường biên. Tất cả khoảng cách của đòn nguyên tố tính từ tâm phòng.
- Né đúng cho kháng sát thương ba giây và mở cơ hội phản công trong bốn giây. Đánh vào lúc này để tích vết nứt giáp. Ba lần phản công hợp lệ làm boss choáng hai giây.
- Khi đổi pha, xem thông báo về hiệu ứng boss kháng và điều kiện gây thêm 12% sát thương. Khoảng cách ở điểm yếu tính từ boss. Không cần đổi nghề để vượt qua.
- Hình thể nền vẫn là quái của bộ mod. Mô hình vương miện, cánh hoặc sừng đi theo boss, đổi ba dạng theo pha và co giãn theo chiêu. Gói client phải chứa tài nguyên mới. Âm thanh sử dụng thư viện Minecraft.

## Nhật ký và trang bị

Mở **M → Tháp Vọng Tinh → Tiến độ → Nhật ký săn boss**. Nhật ký ghi các mốc đã thắng có đóng góp từ phần 3, kể cả khi nhận kết quả hợp lệ qua thư sau khi mất kết nối. Thắng lại cùng mốc không tăng tổng. Các lần luyện tập và Vô Tận không ghi vào nhật ký. Thành tích cũ và ấn cũ vẫn giữ riêng.

Mở **Luyện & quà → Nhận kiếm boss** ngoài trận, khi không giao dịch. Mỗi lần xác nhận nhận một kiếm theo thứ tự tầng đã mở. Túi đầy thì dọn một ô và thử lại. Mỗi kiếm chỉ nhận một lần. Kiếm tăng 8% sát thương cận chiến lên boss cốt truyện từ tầng 500, hoặc 15% khi đúng chương. Người sử dụng cần có chiến thắng tương ứng trong nhật ký.

## Cần kiểm tra với client thật

Kiểm tra góc nhìn, độ sáng, vị trí mô hình khi boss di chuyển và điểm báo an toàn ở nhiều mức đồ họa. Thử đội 2–5 người khi mất kết nối, khi đồng đội gục và khi vào lại giữa cảnh báo. Đối chiếu nhật ký với từng người sau khi chiến thắng. Không dùng BAT hoặc world chính trong thử nghiệm.
