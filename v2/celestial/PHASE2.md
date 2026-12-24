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

## Tiếp nối đợt 2 — checkpoint b5dc609 (24/12/2026)

Đã lấy tiếp 3bf9137 (14 nhóm, cánh có khớp) thay vì dựng lại. Thêm mặt vát cánh có pháp tuyến riêng và ánh sáng theo góc, khảm pha lê/viền kim loại bậc cao, họa tiết hai mặt trên nhóm phù hợp; ghi cấu hình tủ ngoại hình theo ID bằng tệp tạm và chuyển nguyên tử nếu hệ thống hỗ trợ. 14 nhóm không phải trang bị Tháp được chọn qua `/celestial style <1–24> <1–12>` và `/celestial reset`, chỉ cục bộ client, không cấp đồ hay thay chỉ số. Mọi mẫu gốc vẫn là mặc định.

### Kiểm thử lượt tiếp nối (nguồn b5dc6099db1263690d40e54bd3e65b72a1f082ac)

- Bản nền client/server 0.3.20 khớp SHA256 phát hành; world riêng ForgeStudio-Dot, Java 17, Minecraft 1.20.1, Forge 47.4.28. 64 tệp mod, màn hình Forge báo 74 mod đã nạp (kể cả dependency trong JAR). Forge client patched jar khớp SHA1 của installer.
- Hai JAR được dựng độc lập: preview và QA. check_models.py đạt 9.504 model cơ bản, 2.016 pose kéo/nạp/đỡ và 764 mẫu nền. 16.075 mục preview khớp byte với QA, QA có đúng hai lớp kiểm thử thêm. Preview không xóa bất kỳ mục nào của JAR nền 0.3.20; thay ba class trình diễn và 152 model cũ được nâng cấp, thêm 11.520 model mới và sáu mục class/TSV.
- Forge server tích hợp CF PASS: 9.504 khóa, 202 ID thiết bị, 121 vũ khí Simply Swords, 6 nguyên liệu. verify.py PASS: 3.086 ID registry, 202 ID vũ khí/khiên, 41 bản ghi đặc biệt; 384 tổ hợp đồ Tháp giữ NBT và nhận model. CF EXTENDED states=11520 selected=4032 controls=14; đủ 12.284 model được bake. 8 bảng F2 thật gồm 6 bảng nhóm cũ + 2 bảng 14 nhóm mới.
- Worn-wing bậc IV/VIII/XII, cúi và trên không đã được chụp F2 (lượt này chưa xác nhận cờ FallFlying); cánh Elytra thường và cánh có CustomModelData vẫn dùng mẫu gốc. Thử chọn/reset ngoại hình rìu thực tế; SelectedItem sau reset giữ nguyên ID, số lượng, Damage, ikGearSeed37, ikGearLines37. Thử kéo cung XII, nạp/bắn nỏ XII; Charged 1b chuyển 0b, seed và dòng thuộc tính không đổi. Lượt QA lưu được toàn bộ chiều không gian và thoát game.
- Preview SHA256: `5c3d6dca0280cf4a868229d253184f439646a8f0cc3a7ce53515113cfb7265f8`. Chưa gộp main, chưa phát hành Latest mới. Không dùng dữ liệu chơi thật. Tiếp theo kiểm lại bản preview sạch trên world QA đã lưu, bao gồm lựa chọn ngoại hình sau khi khởi động lại.
- Chưa chứng nhận dedicated server, kết nối nhiều máy, shader, thiết bị cấu hình thấp, tất cả 12.284 model bằng mắt hay tất cả hoạt ảnh của từng mod. Các ảnh chụp QA là ảnh F2, không phải bản concept/ảnh giả lập.

### Preview sạch và lựa chọn 14 nhóm sau khởi động lại

- Lượt b5dc609 clean preview không chứa Audit/CelestialStudioQA đã khởi động Forge, mở lại world QA đã lưu; rìu đã chọn đúng ngoại hình, tệp preferences khớp byte trước/sau restart. Reset về mẫu gốc, SelectedItem trước/sau reset giữ đúng tag. Kiểm thử lệnh style/reset thực tế trên một ID đại diện từng nhóm: **14/14 đạt**. CustomModelData được từ chối chọn mẫu theo đúng cơ chế ưu tiên gốc. Đã thử chọn/reset thêm minecraft:trident, chưa xác minh đủ hành vi đạn sau khi ném. Không tự cấp đồ Tháp cho 14 nhóm mở rộng.
- Cung XII kéo thực tế; nỏ XII nạp/bắn xác thực Charged 1b → 0b, seed và dòng thuộc tính không đổi. Khiên XII được dùng đỡ trong client sạch. Lượt preview lưu tất cả chiều không gian và thoát game.

### Bổ sung chuyển động cánh theo yêu cầu (nguồn 6d20ea2625c54101a395b2a4cc0eb454422634cc)

- Giữ nguyên thiết kế hình khối và vật liệu đã duyệt. Motion theo từng nhân vật với bộ nhớ yếu; trộn dáng đứng/cúi/lượn bằng thời gian, chuyển động nhịp bước và tốc độ, độ nghiêng phản hồi khi đổi hướng, độ cong nhẹ đầu lông. Không chỉnh hitbox, quyền bay, vận tốc vật lý hay chỉ số; không truyền mạng hoặc ghi dữ liệu người chơi. Giữ các đường fallback mẫu gốc đã kiểm tra.
- `WingMotionCheck.java` PASS: chuyển pose mượt, phản hồi đổi hướng, góc đi qua ±180°, tốc độ, reset khi tuổi entity đổi, bỏ qua frame lặp, không phụ thuộc bước thời gian ở tốc độ 20/80 lần cập nhật mỗi giây. Các byte class đã kiểm thử khớp JAR mới. `check_models.py` PASS vẫn đủ 9.504 + 2.016 + 764. So với preview b5dc609 đã kiểm thử, JAR mới chỉ sửa `CelestialPlumes.class`, `PactGearWingsMixin.class` và thêm `CelestialPlumes$Motion.class`; không đổi byte mọi tài nguyên/model khác.
- Forge 47.4.28 chạy lại bằng JAR mới, mở world QA đã lưu. Chụp F2 đứng/cúi và góc ba phần tư, quay 13 giây đứng → cúi → đi/chạy → đứng yên. Thử gliding thực tế ở Survival; `FallFlying: 1b` được xác minh trước và sau clip 8 giây, có đổi hướng thực tế. Góc nhìn từ sau khi nằm ngang cho thấy cánh mỏng hơn do phối cảnh; chưa kiểm chứng mọi góc hoặc mọi skin. Đã lưu tất cả chiều không gian sau lượt thử. Không phát hiện lỗi Celestial/Mixin nghiêm trọng trong các lượt này.
- JAR preview cuối SHA-256 `44142ebbc52c78e778d620bdd1786fc5c2bd4a74ac560f076808c9d3217d4921`. Chỉ dùng bản sao Prism client / world test. Không đưa lên server đang chơi, không phát hành. Latest v0.3.20; main tại 270f043b00fe5c87ec68bd0c15b6d751354c1313.
- Giới hạn: chưa xác nhận dedicated server, nhiều người thật, shader và skin tùy chỉnh, máy yếu, toàn bộ model bằng mắt hoặc từng khả năng đặc thù của các mod. Forge có cảnh báo ngoài ISEKAI về kết nối dịch vụ/thiết bị âm thanh ở môi trường QA và template của Iron's Spellbooks; không kết luận đã sửa các mod khác. Clip quay thật không âm thanh.
