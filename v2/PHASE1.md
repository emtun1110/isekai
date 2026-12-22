# ISEKAI · Đợt 1 · bản kiểm thử cục bộ

Nguồn gốc là tag v0.3.3, commit 8aee614296787f9237690c136705696d70c4bd8a. JAR thử giữ metadata 0.3.3 để chạy bộ kiểm tra hiện hành. Không đưa JAR này vào bộ tự cập nhật hoặc ghi đè release cũ.

## Chạy thử an toàn

1. Tạo bản sao riêng của cả client và server 0.3.3. Sao lưu world, cấu hình, dữ liệu người chơi và JAR gốc trước khi mở.
2. Trong mỗi bản sao, chuyển JAR Isekai-0.3.3.jar gốc ra khỏi mods. Đặt duy nhất một JAR ISEKAI đợt 1 vào mods. Giữ nguyên các mod khác. Không cài probe.jar.
3. Chỉ thử trên bản sao. Khi quay lui, phục hồi cả dữ liệu và mod cùng phiên bản. Không mở bản sao đã đổi định dạng bằng bản cũ.

## Phạm vi

- Bảng v2/tests/phase1-hp.csv chép đủ 500 hàng từ trang 9–18 của PDF. Phương án A áp dụng một lần ở chế độ thường. Độ khó đỏ và rủi ro tính riêng. Chưa mở nội dung ba chương mới.
- T500 lưu ở P1/3/5/7/9. T1000 lưu ở P1/6/11/16. Giữ pha cũ khi chuyển dữ liệu. Bản ghi cũ thiếu HP lấy trần pha. Khôi phục HP chi tiết khi các thành viên cùng trận, cùng đội và cùng mốc. Lưu theo nhịp checkpoint, không cam kết giữ từng đòn giữa hai lần lưu.
- Titan.java được khôi phục từ lớp đã vá trong JAR gốc để thay trực tiếp logic HP. Routes cũ dùng cầu nối kiểm tra còn sống. Dữ liệu HP thật dùng long. Giao diện cũ dùng tỷ lệ, chuỗi HUD truyền thêm HP đầy đủ. Không chỉnh hệ số sát thương đội.
- AI theo dõi hoạt động gần đây, hỗ trợ, khoảng cách và tầm nhìn. Đánh giá lại sau 10 tick, ưu tiên giữ đích 40 tick và luân chuyển sau 120 tick nếu còn lựa chọn. Ảnh Bộ loại đích ngay. Vùng báo trước giữ nguyên tọa độ. Cần xem trực tiếp độ mượt và độ đọc được của HUD.

## Tái lập

Dùng Java 17 và thư mục phụ thuộc của workflow careers033. Chỉ dùng máy chủ thử localhost, cấu hình và world QA riêng. Bài thử ghi dùng world sạch vì quà LIMIT được tính theo tổng lượt của cả world. Bài đọc dùng lại đúng world vừa ghi.

```sh
python3 v2/build_harbor.py work/run/baseline-mod.jar work/run/Server
python3 v2/verify.py
bash v2/tests/run.sh
bash v2/tests/skill-tree-release.sh
ISEKAI_TEST_RESTART=write bash v2/test341.sh work/run/Server output/probe.jar --skill-tree
cp output/forge341.log output/write.log
ISEKAI_TEST_RESTART=read bash v2/test341.sh work/run/Server output/probe.jar --skill-tree
```

Kiểm tra các dòng PHASE1 FOCUS PASS, PHASE1 T500 + T1000 NBT PASS, PHASE1 64 BIT DISK PASS và RESTART021 DISK PASS. Bản ghi gốc v0.3.3 chưa có trường 64 bit nên chỉ cần mốc RESTART021 khi thử tương thích ngược.

Để dựng nhanh từ JAR phát hành gốc, dùng python3 v2/phase1.py đường-dẫn-jar-gốc work/run/Server. Cần work/ecj.jar đúng phiên bản của dự án. Script xác minh SHA-256 đầu vào. Bản build đầy đủ vẫn là đối tượng nghiệm thu.
