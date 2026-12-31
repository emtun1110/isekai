# Divine Boss Overhaul MAX · client preview 0.3.55

Nhánh phát triển trên main 9c5984c8b9894d5244f2ec6f090525ec2191cb5f. Không đổi số phiên bản, không cập nhật máy chủ, không phát hành.

## MAX III · Blockbench 4.12.6 và GeckoLib Forge 4.8.6

Kế thừa MAX II 4eaccf647859c84ddab17a71895c05ce94fa779f. Thêm một lớp chi tiết có khớp ở năm mốc 500–2500. 744 khối qua 27 nhóm, mỗi boss có texture 256×256 và một chu kỳ chuyển động hai giây. Không thay thân Java hoặc logic chiến đấu. Mức chi tiết 3 vẽ đủ, mức 2 bỏ một số nhóm, mức 1 và 0 dùng MAX II. Dùng dữ liệu GeckoLib đã nạp, nội suy các khóa quay Z tuyến tính riêng cho từng lần vẽ. Không sửa khớp dùng chung giữa các thực thể.

Mở studio.js trong môi trường phát triển Blockbench. Hàm divineStudio(k) tạo dự án mới theo chỉ số từ 0 tới 4. Có thể chỉnh file .bbmodel trong gói bàn giao. Dữ liệu chạy nằm trong assets. Khi xuất lại cần giữ tên, các trục quay Z, nhóm phẳng, tâm từng hộp tại trung điểm, UV theo ô 64, clip animation.divine.pulse và khóa ở giây 0, 1, 2. Với hộp không xoay thiếu pivot, thêm origin + size / 2 trước khi lưu. Tệp animation tách riêng khỏi dự án. GeoTest đọc cả năm bộ bằng GeckoLib thật và kiểm tra UV, chuyển động, giảm chi tiết. Chưa đo FPS, chưa kiểm tra trực tiếp khi Forge áp dụng mixin hoặc các lớp giáp khác.

## Phạm vi

Mỗi mốc 50 tầng có thân mới dùng khung xương riêng, các boss còn lại dùng lớp trang trí trên cơ thể gốc. Các mốc 5 tầng đến 2500 dùng 500 cấu hình theo tầng. Từ 2505 trở đi dùng quy tắc vô tận với số tầng nguyên dương mà client nhận được. Không tạo thêm boss ở tầng thường. Không thay AI, phần thưởng, hitbox, chỉ số, mạng hoặc tệp thế giới.

| Mốc ưu tiên | Số mốc trong 2500 tầng | Hiển thị |
|---|---:|---|
| 500 | 5 | Dấu ấn riêng, đổi hình mỗi 5 phase |
| 100 còn lại | 20 | Ba tầng cánh ở mức cao, phù hiệu và vũ khí lơ lửng |
| 50 còn lại | 25 | Hai tầng cánh, phù hiệu, giáp và vũ khí trang trí |
| 10 còn lại | 200 | Vương miện, giáp, cánh và chi tiết theo tầng |
| 5 còn lại | 250 | Bộ giáp nhẹ và cánh đơn |

Các mức trên chỉ điều khiển tạo hình. Máy chủ vẫn quyết định boss nào xuất hiện. Divine MAX II sử dụng DivineSovereign cho năm mốc đặc biệt, thay toàn bộ khuôn thân chung. T500 là linh thú bốn chân mang cung trăng, T1000 là nữ tư tế hoa với quyền trượng, T1500 là rồng thân rắn mang song câu, T2000 là cỗ máy đồng hồ cầm lưỡi hái, T2500 là thần sáu tay cầm sáu kiếm. Các mốc khác giữ DivineBody cũ. 25 hình thái thay đổi chi tiết của năm thiết kế theo phase.

- Boss thường dạng người dùng các khớp đầu, thân, tay và chân. Boss thường dạng khác giữ khung xương gốc, chỉ thêm vương miện, cánh, vòng và phụ kiện. Các bộ phận được tạo từ lăng trụ vát, dùng chung atlas 256×3264 gồm một hàng cơ bản và 50 hàng hoa văn, mỗi hàng bốn vật liệu. Lớp MAX III dùng GeckoLib sẵn có, không thêm shader.
- Chỉ kích hoạt sau tín hiệu boss hợp lệ trong phòng tháp. Dùng lại kiểm tra UUID, thế giới, vị trí, tuổi tín hiệu tối đa 480 tick và cài đặt CAST. Không đổi bộ đếm. Không có tín hiệu hoặc thực thể tàng hình thì không vẽ. Tầng vượt giới hạn số nguyên phụ thuộc mã tầng hiện có trong gói tin.
- Bốn mức chi tiết theo khoảng cách 16/32/48/96 block. Ngoài 96 block hoặc density >= 2 tắt lớp mới. Lite và mật độ giảm giới hạn mức 1. Có 2–3 boss vừa hoạt động cùng phòng thì tối đa mức 2, từ 4 trở lên tối đa mức 1. Chế độ tĩnh giữ nguyên tư thế trang trí.
- Đây là biến thể tạo từ quy tắc chung. Chưa có 500 model điêu khắc thủ công, bộ hoạt ảnh thủ công riêng từng boss hoặc phim giới thiệu. Không làm lại quái thường.

## Thân mới và chuyển động

DivineBody điều khiển đầu, thân, hai tay và chân theo thời gian, vận tốc và tín hiệu chiêu. Năm mốc 500–2500 có động tác riêng cho song nguyệt, mầm sáng, móng vuốt, kim đồng hồ và vương miện. Năm nhóm cử động bổ sung dùng độ lệch góc và nhịp riêng theo mốc. Các tầng trên 2500 dùng lại hoa văn theo chu kỳ. Khi đổi phase, các chi tiết sáng chuyển vị trí trong 12 tick. Nếu nhận được khung tử trận, các mảnh tách ra và thu nhỏ trong tối đa 20 tick. Trạng thái dùng khóa yếu theo thực thể.

Chỉ thay thân ở đường vẽ LivingEntityRenderer đã kiểm tra. Renderer riêng bỏ qua đường này, boss bị gỡ tức thì hoặc không có tín hiệu sẽ không có đủ hiệu ứng. Các layer trang bị gốc vẫn hoạt động và có thể xuyên thân mới. HookTest kiểm tra chữ ký và lệnh trong bytecode Forge, chưa xác nhận xung đột mixin khi chạy đủ modpack.

## Dựng và thử trên bản sao riêng

Chạy từ gốc repo với Python 3, Java hỗ trợ đích 17, ECJ 3.38.0, ASM 9.7 và thư viện client Forge 1.20.1-47.4.28 đã cài đầy đủ. Kiểm tra SHA-256 của ECJ, ASM và mod trong build.py trước khi chạy. Dùng mod từ overrides/mods của Smart-Client.zip 0.3.55. Đầu ra phải chưa tồn tại.

```bash
python3 v2/divine/build.py Isekai-0.3.55.jar client/libraries ecj.jar asm.jar preview.jar geckolib-forge-1.20.1-4.8.6.jar
python3 v2/divine/verify.py preview.jar client/libraries ecj.jar geckolib-forge-1.20.1-4.8.6.jar
```

Build lấy điều kiện hợp lệ từ PactBossFxClient.actorPose rồi ghép duy nhất phương thức divine vào class gốc bằng ASM để bảo toàn các hook Astral. body.mixin chuyển lời gọi vẽ thân gốc sang DivineBody ở mốc lớn. Các tầng khác vẫn gọi thân gốc và vẽ phụ kiện trước khi phục hồi tư thế. Chỉ đưa mã client và texture vào JAR. Tên tài nguyên divine53.png giữ nguyên từ lần dựng thử trên 0.3.53. Kiểm tra CRC và đối chiếu từng mục còn lại. Nếu đổi nền cần rà soát lại chữ ký, lớp mixin và điều kiện nhận tín hiệu trước khi cập nhật hash.

## Kiểm chứng và bàn giao

JAR thử Divine MAX III trên 0.3.55 có SHA-256 c37d287f1a2966884470c142147a01682dc0dc6190f8c1f7637540051c6e1c05. Cả 13 bài trong verify.py đạt. PlanTest kiểm tra 16.261 mẫu gồm 500 mốc, 25 dạng đặc biệt, các mốc 2505–50000 và biên int. RenderTest dùng PoseStack và HumanoidModel thật với VertexConsumer kiểm đếm, 8.495.616 đỉnh, gồm 960 mẫu toàn thân và 60 tư thế tay phân biệt tại các mốc 50–3000. PlanTest kiểm tra thêm 25 dạng với 4 mức chi tiết, 3 mức chuyển động và 2 thời điểm, gồm phân biệt hình học và bất biến khi tắt chuyển động. Kiểm thử headless không đo FPS.

Trước khi nhập vào quy trình phát hành, thử client Forge trong thế giới thật với đồng đội. Kiểm tra che mặt, cắt xuyên giáp gốc, cánh va tường, góc nhìn gần, đổi phase, vào lại phòng, boss đột biến, báo vùng nguy hiểm, FPS và mức dùng bộ nhớ. Kiểm tra cả lúc chưa nhận gói tin và sau 480 tick im lặng. Chỉ thay bản sao mod trong client thử, không để hai JAR cùng mod ID. Chưa cập nhật workflow phát hành.
