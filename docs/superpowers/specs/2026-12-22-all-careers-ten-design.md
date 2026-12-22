# ISEKAI: Nâng cấp 31 bộ nghề còn lại theo chuẩn Ảnh Bộ

## Phạm vi
- Nền chuẩn main và tag 0.3.2, Ảnh Bộ (kit 26) không thay đổi thông số/cơ chế vừa phát hành; yêu cầu bổ sung: nâng riêng hình ảnh/âm thanh cả năm chiêu Ảnh Bộ, không hiện dấu trong lúc tàng hình.
- 31 bộ còn lại (155 chiêu) có 5 chiêu/10 bậc, lối đánh, chiêu cuối và hiệu ứng nhận diện riêng. Dùng ID nghề hiện có, không thay danh hiệu hoặc điều kiện nghề. Không thay boss, quái, Tháp, XP hay dữ liệu nhân vật.
- Cấp mở bậc 1: 5/25/50/100/150; bậc 10: 1000/1500/2000/2500/3000. Chi phí từng bậc 1/5/10/15/30/50/100/200/350/500. 1 SP/cấp.
- Mana kỹ năng chung: 100 + 5 mỗi 50 cấp, trần 200; hồi 5/s trước trần, 10/s sau khi đạt trần. Cây giảm hồi tối đa 15% lên mọi chiêu nghề, tính đúng một lần sau giảm riêng từng chiêu.
- Tôn trọng các chiêu và bậc đã học, phím gán, điểm đã chi, cấp, vật phẩm và world. Bậc cũ không bị khóa lại hay tính giá mới lần hai. Cần lưu sổ chi phí thực đã trả cho bậc cũ, không hoàn điểm giả. Phí reset SP bộ nghề 5.000 xu, điểm cây không bị ảnh hưởng.
- Chiêu cuối luôn mạnh nhất theo vai trò. Các chiêu khác có công dụng riêng, chiêu chủ lực có sát thương cao, chiêu lan hao mana và/hoặc hồi dài, khống chế/bảo vệ/hồi máu giới hạn thời lượng/giới hạn mục tiêu. Không PvP, đánh xuyên tường, đánh đồng đội, miễn sát thương vô hạn, đánh quái ngoài phòng hoặc sinh quái có thưởng giả.
- UI gọn, cấp/điểm/mana/hồi chiêu/điều kiện và giá bậc tiếp theo hiển thị đúng dữ liệu máy chủ. Có thời gian hiệu lực riêng khi cần. Không tăng tải server do hiệu ứng: hình ảnh chủ yếu phát từ client, hạn mức chung, không dùng thực thể giả có hitbox hoặc sinh thưởng.

## Kiến trúc đề xuất
Tách danh mục thông số theo vai trò, chiêu và bậc khỏi bộ chiêu hiện hành; giữ nguyên ID và tên nhận diện nếu đúng vai trò. Mỗi nghề có một vòng chơi riêng (tạo dấu/năng lượng, sử dụng và kết thúc); từng chiêu có kiểu nhắm mục tiêu, phạm vi, tác động, thời gian và VFX phù hợp. Dùng một lớp thực thi PvE có quy tắc phòng/LOS chung và một lớp trạng thái ngắn hạn, không sao chép 31 bộ máy chiến đấu hoàn toàn. Hoàn tất hướng đánh, tài nguyên và VFX riêng từng nghề, không chỉ đổi tên/màu. Ảnh Bộ không đi qua đường xử lý mới. Kiểm thử danh mục 1.550 bậc và hành vi Forge với tình huống nhóm 1–5, di chuyển/chết/thoát phòng/đổi nghề, migration và thử chơi client nếu có môi trường xác thực.
