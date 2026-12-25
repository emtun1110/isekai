# ISEKAI 0.3.26 — Rà soát và cân bằng

Căn cứ bản chính thức 0.3.25, giữ dữ liệu nhân vật, world, giftcode, trang bị và cấu hình hiện tại; không reset.

- Chặn giftcode cấp rương nhóm đã hết loại trước khi sử dụng mã. Các rương đã cấp cũ bị kẹt được phục hồi mà không nhận quà hai lần.
- Lịch sử rương lưu biên nhận gọn, giữ nguyên phần thưởng chưa nhận. Giới hạn an toàn vẫn tồn tại; không xoá lịch sử.
- Xác nhận rương đã nhận không liên tục ghi lại player.dat.
- Giữ rương chỉ kiếm từ nguồn thưởng, giữ tỷ lệ rơi 3% quái đủ điều kiện; bổ sung cơ hội cực hiếm ở rương quái, sự kiện và boss Tháp từ tầng 10.000, ghi rõ giáp tối đa X trong hệ rương.
- Danh mục 12 nhóm có đường dẫn hiện hành; thư Xưởng Sao cũ hiện đúng và nhận một lần; phím do người chơi gán Alt được xử lý, Alt+V vẫn là bảng hiệu ứng.
- Nhiệm vụ quặng tính khai thác tự nhiên, không tính quặng đặt lại kể từ lúc nâng cấp; không thay đổi Silk Touch/drops. Quặng đặt từ trước nâng cấp chưa có lịch sử nguồn.
- G dùng chung hồi chiêu dựa trên lần tung chiêu, không hao mana nghề, đổi qua vũ khí hồi lâu hơn không reset đồng hồ.
- Thưởng XP/Ascension chia có phần tối thiểu cho đóng góp thực sự, không tăng tổng quỹ; Tháp vô tận tăng áp lực bằng nhịp hồi giữa các đòn ở tầng rất cao, không thay thời gian cảnh báo.
- BAT 6.1 giữ nguyên, client và server phải cùng 0.3.26.

**Trước khi cập nhật:** Tắt client/server và sao lưu world, playerdata, cấu hình, tệp giftcode và treasure. Phiên bản này chuyển định dạng lịch sử rương khi lưu lại; không chạy 0.3.25 trên world đã được 0.3.26 chuyển đổi. Nếu cần hạ phiên bản, phục hồi cả bản sao world trước nâng cấp (không chỉ đổi JAR).
