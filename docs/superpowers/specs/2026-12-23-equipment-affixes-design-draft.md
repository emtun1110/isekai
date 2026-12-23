# ISEKAI phần 3 – Trang bị độc nhất (thiết kế đã thống nhất hướng, chưa phát hành)

## Phạm vi
Dựa trên bản phần 2 đã kiểm thử/phát hành trước khi tích hợp. Mọi họ trang bị: vũ khí cận chiến, cung, trượng, giáp/mũ/quần/giày, khiên, phụ kiện hiện có; mở rộng mẫu thực sự khác nhau, không chỉ đổi màu. Vũ khí và khiên có kỹ năng chủ động G (tùy món); nội tại tự kích hoạt. Tất cả chỉ số có hiệu lực thực tế trong PvE, không chỉ là lore. G không chiếm ô nghề; bỏ vĩnh viễn phím tắt Bang hội, vẫn giữ mục trong M.

## Chỉ số ngẫu nhiên
Mỗi món có bậc hiếm gốc, bộ chỉ số cơ bản theo họ, và các dòng bổ sung được máy chủ chọn một lần lúc tạo/nhận. Món cũ được chuyển tương thích một lần, giữ nguyên tên, bậc hiếm, phù phép, độ bền, cấp cường hóa, khảm, khóa, dữ liệu người chơi và tỉ lệ rơi. Không đổi dòng khi đăng nhập, đổi tay, chết, chuyển world, nâng sao, sửa đồ hay cập nhật. Không biến trang bị thường thành thần khí ngẫu nhiên. Bậc cao có nhiều dòng hơn và biên độ mạnh hơn; giữ riêng bậc 1–12 vũ khí, 1–10 giáp hiện tại, không đánh đồng. Chỉ mở rộng bậc giáp có chủ ý sau khi cân bảng rơi.

- Cận chiến: công vật lý, chí mạng, sát thương chí mạng, tốc đánh, xuyên giáp, hút máu.
- Cung: công tầm xa, chí mạng, cự ly, nhịp đánh.
- Trượng: công phép, xuyên kháng phép, MP/MP hồi, hiệu ứng nguyên tố.
- Giáp: HP, giáp, kháng phép, giảm sát thương; giày thiên di chuyển.
- Khiên: đỡ đòn, kháng đẩy lùi, giảm sát thương, phản đòn giới hạn.
- Phụ kiện: tài nguyên, chất lượng hồi phục, công/thủ/hỗ trợ hợp họ.
Mỗi dòng có loại + giá trị hợp lệ duy nhất; không trùng dòng trên một món. Các tỷ lệ mạnh có cap theo tổng bộ mặc, không nhân chồng vô hạn với nghề, cây kỹ năng, Champions hoặc cường hóa. Tách vật lý/phép theo nguồn sát thương xác thực; không tạo hiệu lực giả.

## Độc nhất
9 họ vũ khí sẵn có: Bình Minh (kiếm khí/nhật ấn), Vũ Nguyệt (liên trảm), Lưu Quang (đâm xuyên giáp), Thiên Thạch (chấn động), Vân Hải (đâm thẳng), Dạ Khúc (thu hồn), Sao Băng (tinh tiễn), Sương Lam (băng ấn), Hồng Nguyệt (huyết ấn). Mỗi họ có khác biệt cơ chế, chỉ số, chiêu G, mana, thời gian hồi, hiệu ứng. Bậc cao có tăng cơ chế thực như nhịp chém, tầm, nội tại; không chỉ cộng số. Khiên có G phòng thủ; giáp/phụ kiện nội tại theo vai trò. G dùng tay chính ưu tiên, khiên tay phụ nếu không có G tay chính; hồi chiêu chung chống đổi đồ, server xác thực toàn bộ. Không đánh người chơi/NPC/pet, không tác động ra ngoài phòng Tháp.

## Hệ nâng cấp
Giữ các hệ rèn/giám định/khảm hiện có, gồm PactAwake nâng +20, hộp khảm, bảo hiểm và chi phí; không có reset tiến độ. Tích hợp tỷ lệ cộng theo cấp nâng đã có, không roll lại chỉ số. Tăng nội tại hoặc kỹ năng ở mốc nâng hợp lý; tránh tính trùng với hệ ATK cũ. Mẫu mới có đường nâng riêng nhưng không yêu cầu bỏ món đang dùng. Chưa chốt bảng số nâng/giá/drop mới; phải có bảng cân bằng dựa vào mã nguồn và kiểm thử thực chiến trước khi phát hành.

## Hình ảnh
Màu tên, nền tooltip, viền, hiệu ứng rơi/nhặt phân bậc. Chủ đề riêng mỗi họ, đọc rõ vùng đánh. Hiệu ứng phát ở client hoặc gói bounded, không spawn entity tồn tại lâu, có ngân sách hạt. Tooltip hiển thị đầy đủ các dòng thực, nguồn, nội tại, G, mana và cooldown, cả bậc 11–12.

## Kiểm thử
Kiểm thống kê xác suất/range trên nhiều seed, mọi họ/rarity và dữ liệu cũ. Test Forge: cấp phát, save/load, sửa/nâng/khảm, đổi đồ, cast G, mục tiêu, cooldown, mana, chống proc trùng, không PvP, cùng bộ 32 nghề; thử phản đòn/thủ và cap giáp. Client UI kiểm tra bố cục/tooltip/theme, ghi rõ nếu chưa thử client đăng nhập thật. Chỉ phát hành sau khi người dùng duyệt bản phần 3 riêng và CI 10 file, ba BAT, main đã kiểm tra.

## Thu mua & Giám định (người chơi đã duyệt)
Giá dựa trên loại, độ hiếm, độ bền, chất lượng affix, cường hóa, phù phép và số lượng; dao động ngẫu nhiên nhỏ nhưng cố định trong phiên giám định, không farm làm mới. Hầu hết đổi xu, trường hợp đặc biệt đổi tài nguyên hợp lý. Giám định được mọi thứ, món không giao dịch báo lý do. Hoàn đúng loại/bậc/số ngọc khảm, không tính hai lần. Bán nhiều món, số lượng và tổng tiền/nguyên liệu/ngọc hoàn, không tự chọn đồ đang mặc/khóa/nhiệm vụ; B7+ xác nhận đặc biệt. Kiểm tra lại stack/fingerprint, token, số lượng, tiền và giao dịch một lần ở server. Giá thấp hơn mua tương đương, không nhân tiền. Menu M → Cửa hàng → Thu mua & Giám định.

## Hiệu ứng đã chốt thêm 10:00
B5–B9 màu, khung thông tin, hào quang độc lập; B10 chữ đỏ và huyết quang, B11 xám đen với viền bạc/bóng tối, B12 tên bảy màu theo từng ký tự và hiệu ứng hào quang bảy màu, không chỉ đổi màu của cùng đòn. Hạn chế hạt ở client và giới hạn một số người gần đòn. Bậc thấp vẫn có tooltip riêng. Mở rộng 9 mẫu SimplySwords hiện có (claymore, cutlass, greataxe, halberd, glaive, warglaive, twinblade, sai, chakram) trong kho phần thưởng, giữ nguyên ID 1–15 và tỷ lệ độ hiếm/cycle nhóm. Mỗi mẫu có cơ chế và bộ chỉ số riêng.
