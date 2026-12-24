# ISEKAI · Celestial Forge 2/5 — nhánh thử nghiệm

Gốc `501ea802d833511c542c86cd245e6afe3326aadb`. Tạo lại từ mã nguồn đợt 1. Không phát hành, không thay đổi main, không ghi dữ liệu biến thể lên đồ cũ.

## Phạm vi

- `v2/celestial_art.py` sinh tệp JSON khi đóng gói, dùng atlas của ISEKAI. 33 nhóm × 24 chỉ số thiết kế theo thứ tự CelestialForge.DESIGNS × 12 bậc, cộng 2.016 trạng thái kéo cung, nạp nỏ và đỡ khiên. 24 biến thể dùng chung nền hình khối của mỗi nhóm, khác hình học tay chắn, độ cong, vòng, họa tiết và cấu trúc tùy loại. Mỗi bậc có thay đổi hình học. Không tính một bậc là một biến thể.
- PactGearModelClient chỉ đăng ký 19 nhóm có vật phẩm Tháp hiện hành. 14 nhóm chưa có đường cấp đồ Tháp được đóng gói dự phòng. Giữ model gốc cho trang bị mod thông thường, vật phẩm có CustomModelData, khiên có họa tiết và giáp nhuộm. Không tự cấp vật phẩm mới.
- 764 đường dẫn cũ được giữ để dự phòng và dùng cho giáp, cánh, phụ kiện. Giáp giữ I–X. Từ bậc V có thêm chi tiết gắn theo khớp của người chơi. Không thay hitbox. Cánh mới là hình khối vật phẩm, cánh mặc vẫn dùng chuyển động và lớp nền Elytra có sẵn.
- Đợt này không đổi kỹ năng, kinh tế, menu, VFX hay lệnh cập nhật. Không dùng JAR thử trên máy chủ đang chơi.

## Dựng lại độc lập

Tại gốc repo, dùng bản sao client v0.3.20 nguyên gốc, Python 3.11+, ECJ 3.38, Java và thư viện đã cài Minecraft 1.20.1 Forge 47.4.28 (gồm client SRG). Thay các đường dẫn trong ví dụ. Tạo tệp mới bên ngoài thư mục mod.

```sh
python v2/celestial/studio_build.py base.jar game/libraries overrides/mods ecj-3.38.0.jar preview.jar
python v2/celestial/check_models.py preview.jar
python v2/celestial/studio_build.py base.jar game/libraries overrides/mods ecj-3.38.0.jar qa.jar --studio
```

Chỉ dùng qa.jar thay cho Isekai trong một bản sao client cô lập. Chế độ này viết các bảng kiểm kê vào thư mục game và thay hình ảnh màn hình tạm dừng khi bật trưng bày. Dùng world thử riêng, không mở map thật. Ghi một số 0–5 vào studio.txt ở thư mục game, vào world, nhấn Esc, chờ một giây và nhấn F2. Đặt -1 hoặc xóa studio.txt để hiện lại menu. Không nhấp khi bảng đang phủ các nút. Đối chiếu bảng bằng `python v2/celestial/verify.py overrides`. Không đưa Audit hay CelestialStudioQA vào bản phát hành.

## Giới hạn

Đã thử client với server tích hợp. Chưa kiểm thử dedicated server, máy cấu hình thấp, shader, tổ đội hay từng tổ hợp bằng mắt. Môi trường kết xuất phần mềm không có thiết bị âm thanh. Các dịch vụ mạng ngoài không phản hồi và Iron’s Spellbooks có cảnh báo template_open_spell_book_model trên cả bản gốc. Kiểm tra hình học phân biệt tập tọa độ và phép xoay, không đánh giá được độ đẹp hay phát hiện tất cả va chạm.

## Lượt xác minh 24/12/2026

- Nguồn 3a11a92, Minecraft Java 1.20.1, Forge 47.4.28, 64 tệp mod, world QA ForgeStudio. Kết xuất phần mềm ở 1480 × 890, GUI 2. Chỉ thay JAR trong bản sao.
- Kiểm tra ZIP và hình học qua check_models.py đạt 9.504 + 2.016 + 764. So sánh byte của 16.072 mục với bản chạy thử khớp, JAR thử có thêm hai lớp Audit và CelestialStudioQA.
- Server tích hợp đạt CF PASS. Đối chiếu registry, tower, special và families với đợt 1 thành công. 3.086 ID, 202 vũ khí/khiên, 121 vũ khí Simply Swords, 6 nguyên liệu và 41 đồ đặc biệt.
- Client nạp 8.252 model gồm 7.488 trạng thái mới và 764 trạng thái cũ. 384/384 stack Tháp ở trạng thái nghỉ có model, NBT không thay đổi và khóa có trong danh mục được đối chiếu với model chính xác. Chụp F2 sáu bảng 0–5 và trang bị trong world. Đã thử kéo cung, đỡ khiên; cung ở góc nhìn chính diện còn bị che một phần. Chưa thử bắn nỏ đủ các bậc.
- World thử đã lưu khi thoát. Một lượt trung gian có cảnh báo ModernFix về BufferBuilder khi thoát world, chưa xác định nguyên nhân. Không kết luận về độ ổn định khi chơi dài.
