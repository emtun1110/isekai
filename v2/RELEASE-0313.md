# ISEKAI 0.3.13 • Vũ khí, chiến đấu và Thu mua

- Bổ sung tám vũ khí Tháp, mỗi loại có đủ 12 bậc: Cung Tuyết Linh, Cung Lôi Vũ, Cung U Minh, Kiếm Nhật Thực, Kiếm Tinh Hà, Trượng Phượng Viêm, Trượng Lôi Vực và Nỏ Hắc Tinh. Bốn dòng giáp mới (Mũ Tinh Vệ, Giáp Huyền Vũ, Quần Long Giáp, Giày Vân Hành) thuộc trang bị mới tạo từ B5 trở lên, không đổi giáp cũ.
- Tổng 46 họ trang bị, khác nội tại và điều kiện chiến đấu. Giữ 12 bậc vũ khí, 10 bậc giáp; từ B5 có ngoại hình riêng cho trang bị được nhận diện, B9–12 có hình/màu/hiệu ứng nổi bật. Vũ khí bổ sung cũng có ngoại hình khác từ bậc thấp.
- 592 mẫu vật phẩm/biểu tượng và trạng thái kéo cung; 48 kết cấu mũi tên và 48 kết cấu viền sáng giáp. Hiệu ứng vệt đạn, kiếm khí, phép, ánh sáng trang bị được giới hạn trong ngân sách hiệu ứng; không thay cơ chế đạn hoặc model có sẵn của mod khác, có dự phòng khi tài nguyên không tải.
- G không tốn Mana và chỉ xuất hiện ở món có chiêu. Hồi chiêu dùng chung và không thể lách bằng đổi đồ: khi đang hồi, đổi sang vũ khí mới phải chờ giá trị lớn hơn giữa thời gian còn lại và toàn bộ hồi chiêu của vũ khí mới; không bị giảm khi đổi ngược, tháo đồ hoặc trang bị thụ động. Đổi khi đã sẵn sàng không tự tạo hồi chiêu.
- Tooltip và chi tiết trang bị trong Sổ Dị Giới hiển thị độ bền còn lại/tối đa/phần trăm, cảnh báo màu khi thấp. Đồ không hao mòn hoặc thực sự Unbreakable hiển thị riêng; không thay hao mòn.
- Bảo toàn kho đồ, vật phẩm cũ (kể cả giáp chưa giám định), bậc, seed/affix, rèn, ngọc, phù phép, hao mòn, tiến độ, hồi chiêu đã lưu và xác suất bậc thưởng. Các nhóm phần thưởng có thêm mẫu để nhận; đơn đã trả theo nhóm cũ giữ danh sách cũ.
- Giữ Mana nghề, quái/Champions, Tháp và các tính năng đã có; client/server cần cùng bản.

## Thu mua & Giám định
- Túi 27 ô + thanh nhanh 9 ô phản chiếu đúng vị trí, mô hình, NBT, số lượng và tooltip thật. Các vị trí đang trang bị hiển thị để đối chiếu, không bán được.
- Bấm chọn một món hoặc Ctrl chọn nhiều, định giá và tổng xu tự động. Một nút Bán; có vật phẩm B5+ phải xem danh sách quý và xác nhận lần nữa. Bảo vệ tay đang cầm, tay phụ, trang bị, khóa, nhiệm vụ và vật phẩm chứa đồ.
- Giá bậc hiếm cao được nâng có giới hạn; tính phẩm/affix, rèn, phù phép, độ bền thực và trần mua lại chống vòng lặp kiếm xu. Hoàn ngọc khi bán món có ngọc, máy chủ xác thực chính xác vật phẩm, số lượng, giá, phiên và thời điểm trước khi bán; không thể bấm hai lần để bán lặp.
- Túi cập nhật sống riêng cho từng người. Gói dữ liệu chia nhỏ nếu nhiều NBT; không hiển thị túi dở dang và từ chối an toàn nếu một món có dữ liệu quá lớn, không mất vật phẩm.

Tắt game/server rồi sao lưu world trước khi cập nhật.
