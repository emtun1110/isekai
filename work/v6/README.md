# Khế Ước Đồng Hành

Từ gốc repo chạy `bash build.sh` với môi trường Beta 5 mô tả trong README chính. Cần thêm rpgleveling-1.3.2.jar từ gói Server Beta 5 ở work/run/v5/mods/. Script gốc dựng liên tiếp Beta 3, 4, 5, 6.

Để dựng riêng Beta 6, đặt JAR Beta 5 chính thức ở work/run/b5.jar. Giữ work/run/Server/libraries của Forge 47.4.28, Java 17 ở work/j17 và ECJ 3.38.0 ở work/ecj.jar. Trong work/v6 chạy `python3 build.py`. Đầu ra là ../run/b6.jar. Thư mục stubs chỉ khai báo kiểu client để ECJ biên dịch với thư viện server. Không phát hành các lớp stub.

Pact.java xử lý lệnh, sự kiện Forge, cây nghề, nhóm, phòng và kho. PactKeys.java chỉ nạp phía client. Dữ liệu nhân vật ở PlayerPersisted/isekai/pact6 và dữ liệu chung ở data/isekai_pact6.dat. Phòng dùng bốn ô tại X 1736, 1768, 1800, 1832 ở tầng Y149 trong chiều Tháp. Không dùng khu này cho công trình riêng. Không chạy hai phiên bản mod cùng lúc.

Đóng gói trong work/v6 với `ln -s ../repo repo`, `ln -s ../ecj.jar ecj.jar` và hai tệp ISEKAI-1.1.1-Server-Clean.zip, ISEKAI-1.1.1-Client.mrpack từ release isekai. Đặt Java 17 vào PATH. Chạy `mkdir -p ../../output/Beta6 && python3 release.py && bash packs.sh`.

Chỉ chạy `bash smoke` để tạo full6.jar trên server thử nghiệm riêng với bản sao world dùng một lần. Bài kiểm tra tạo nhân vật, thay đổi phòng, tạo quái và dữ liệu nhóm. Không đưa JAR thử vào bản chơi.
