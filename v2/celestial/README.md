# Celestial Forge · Đợt 1/5

Mốc 270f043, bản server v0.3.20, Minecraft 1.20.1, Forge 47.4.28, Simply Swords 1.56.0.
SHA-256 ZIP server `23a667ef7098e1209d77b4e87bce104745855b351956b32f51521851988bdc60`.

## Cách đọc kiểm kê

Các tệp TSV UTF-8 không có hàng tiêu đề. Các bảng có phần giao nhau, không cộng số dòng thành tổng số món.

| Tệp | Các cột theo thứ tự | Phạm vi |
|---|---|---|
|registry.tsv|ID, lớp Java, mã nhóm cũ, độ bền tối đa|3.086 ID đã đăng ký, kể cả khối và nguyên liệu|
|items.tsv|ID, nhóm đề xuất, mã nhóm cũ|456 ID đã phân loại gồm 395 ID hệ cũ nhận diện, 55 ID bổ sung và 6 nguyên liệu Simply Swords|
|tower.tsv|vtGear, tên, vtGrade, ID nền|32 dòng × 12 bậc, có dùng chung ID|
|families.tsv|mã, tên, nội tại, chiêu G, bậc model tối đa|46 nhóm cũ, giáp hiện dừng ở X|
|special.tsv|khóa NBT, giá trị, ID nền|kiếm chương và đồ mua bằng Sao|

Mã nhóm cũ bằng 0 nghĩa là vật phẩm mặc định chưa được hệ thuộc tính cũ nhận diện. Phân nhóm mới là lựa chọn thiết kế theo ID đầy đủ, có thể rà lại các món lai khi dựng hình. Forge cung cấp ID và lớp, không xác nhận ý nghĩa thẩm mỹ. Dữ liệu NBT tùy biến của người chơi và mod ngoài gói không có trong kiểm kê. Simply Swords có 75 vũ khí thuộc 5 dòng vật liệu × 15 kiểu, 46 vũ khí còn lại và 6 nguyên liệu.

## Giao diện cho đợt 2

`CelestialForge.catalog()` tạo 33 nhóm vũ khí/khiên × 24 chủ đề × 12 bậc. 792 cặp nhóm–chủ đề, 9.504 khóa. Mỗi khóa có tên bậc La Mã và giai đoạn 1–3. Đây là chỗ dành cho model, chưa có 792 thiết kế đồ họa. 202 ID vũ khí/khiên chia sẻ các nhóm này. Giáp, cánh, công cụ, phụ kiện, túi, sách phép và đồ cưỡi được kiểm kê riêng.

`preview(stack)` chỉ đọc dữ liệu, ưu tiên nhận dạng Tháp và seed đã có. Không gán NBT, tự đổi đồ, sửa chỉ số, cấp chiêu hay thay model gốc. Đồ chưa có seed dùng lựa chọn ổn định theo nhóm hoặc dòng Tháp. Bậc dựa trên hệ cũ, chưa cấp bậc cao cho đồ ngoài Tháp. Loại trừ đồ đặc biệt được bảo vệ. Đợt 2 cần kiểm chứng hình dáng riêng từng dòng, góc nhìn, hoạt ảnh và khả năng tương thích model gốc. Đợt 3 mới xử lý kỹ năng và kinh tế.

## Chạy lại

Dùng Java 17, ECJ 3.38.0 và server thử riêng đã cài Forge, EULA đã chấp thuận, server-ip=127.0.0.1 và level-name=celestialQA. Chạy từ gốc repo khi server đã dừng.

```bash
bash v2/celestial/check.sh /path/to/Server /path/to/ecj.jar
python3 v2/celestial/verify.py /path/to/Server
```

Script chèn lớp kiểm thử và danh mục vào bản sao JAR 0.3.20, phục hồi JAR khi thoát. Kiểm tra trực tiếp bản sao stack, ID đặc biệt, bậc, tính duy nhất của khóa và tính ổn định trước/sau đổi vật liệu. Không dùng trên world đang chơi. Chạy verify.py không đối số để kiểm tra riêng các bảng lưu trong Git.
