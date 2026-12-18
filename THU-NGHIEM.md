> Beta 2 dùng Pack.jar biên dịch kèm vn/isekai/Friends.class. Xem CHOI-NHOM.md và tools/BETA2.md. Các bước dựng lại Pack.jar bên dưới chỉ áp dụng Beta 1.

# ISEKAI 1.1.2 beta 1 • Thử trên bản sao

Bản vá Vạn Bảo ẩn số lô vượt sức chứa túi chính. Vẫn tính theo ô trống, chưa ghép vào chồng dở. Gói máy chủ có sao lưu trước khi mở lại thế giới bằng CHAY-SERVER.bat. Dùng Minecraft 1.20.1, Forge 47.4.28, Java 17 x64. Sổ tay PDF đi kèm vẫn là tài liệu 1.1.1.

## Tạo bộ cài trên Windows

1. Giải nén toàn bộ ZIP của nhánh beta-1.1.2. Giữ Pack.jar và Isekai-1.1.2-beta.1.jar cạnh TAO-GOI.bat.
2. Chép hai tệp gốc [từ Release isekai](https://github.com/emtun1110/isekai/releases/tag/isekai) vào cùng thư mục, giữ nguyên tên ISEKAI-1.1.1-Server-Clean.zip và ISEKAI-1.1.1-Client.mrpack. Không giải nén hai tệp này. Cần Java 17 trong PATH hoặc JAVA_HOME.
3. Chạy TAO-GOI.bat, chờ cả hai dòng OK. Mỗi lần chạy tạo thư mục mới. Nếu báo lỗi, bỏ qua thư mục dở và kiểm tra tên, phiên bản, dung lượng đĩa và Java. Không dùng riêng JAR với CHAY-SERVER.bat cũ vì tên và mã kiểm tra đã đổi.
4. Giải nén ZIP máy chủ mới vào thư mục riêng. Trong Prism Launcher chọn Add Instance → Import và chọn MRPACK mới. Đừng chép đè hồ sơ cũ.

## Chuyển thế giới thử

- Dùng stop trên máy cũ, đợi tiến trình thoát rồi sao lưu toàn bộ bộ cũ ra nơi riêng. Chép bản sao của world (hoặc thư mục level-name), config và các tệp quản trị như whitelist.json, ops.json, banned-players.json, banned-ips.json vào Server mới. Đối chiếu server.properties về tên thế giới, xác thực, danh sách cho phép và cổng. Giữ nguyên online-mode để tránh thay đổi UUID. Không chép đè mods, SHA256.txt và trình chạy mới.
- Thử riêng với server-ip=127.0.0.1 trước. Chạy CHAY-SERVER.bat, đọc điều khoản EULA và chỉ đồng ý nếu chấp nhận. Đợi Done rồi vào localhost. Kiểm tra vị trí, trang bị, xu hội, xu Tân Cảng, tháp và công trình. Với máy chủ dành cho bạn bè, chỉ mở lại sau khi đã kiểm tra xác thực và whitelist.
- Vào Vạn Bảo ngoài tháp, chọn Đuốc. Với 36 ô trống chỉ có 1, 5, 10 lô. Với 4 ô trống chỉ có 1 lô. Mở lại chi tiết sau mỗi lần đổi túi. Kiểm tra bán hàng và nút quay về khi đầy túi. Mua một lô, đối chiếu 64 đuốc và tiền. Thử lại sau khi thoát, vào lại và khởi động lại máy chủ. Thử hai người cùng giao dịch, qua ngày mới và đi tháp trước khi chuyển cả nhóm.

## Sao lưu và khôi phục

- CHAY-SERVER.bat sao lưu trước khi mở thế giới đã tồn tại, không sao lưu định kỳ lúc đang chơi. Nếu đang khóa map hoặc sao lưu lỗi, trình chạy dừng. Thế giới mới chưa có thì bỏ qua. Dùng stop mỗi lần kết thúc phiên, sao chép thêm ra ổ riêng, theo dõi dung lượng vì không tự xóa bản cũ.
- ZIP trong ISEKAI-backups cạnh Server gồm thế giới, cấu hình và một số tệp quản trị. Giữ kín vì có thể có dữ liệu người chơi và mật khẩu. Giữ riêng bộ cài đúng phiên bản vì ZIP không chứa mods. Không hỗ trợ đường dẫn thế giới lồng nhiều cấp hoặc liên kết tượng trưng.
- Để phục hồi, dừng máy chủ, giải nén bộ cài cùng phiên bản vào thư mục mới. Giải nén ZIP sao lưu vào Server của bản mới tạo, kiểm tra level-name, các tệp quản trị và quyền truy cập trước khi chạy. Không trộn hai thư mục world. Nếu muốn về 1.1.1 hãy dùng nguyên bản sao trước nâng cấp.

## Kiểm tra kỹ thuật

Pack.jar chỉ xử lý tệp cục bộ. Dựng lại bằng JDK 17 trong thư mục chứa mã nguồn với lệnh `javac -encoding UTF-8 -d classes Pack.java Backup.java` rồi `jar --create --file Pack.jar --main-class Pack -C classes .`. Chạy `python verify.py THU_MUC_GOI_MOI` để đối chiếu bộ cài. Mã bản vá riêng trong patch, chạy `python build.py DUONG_DAN_JAR_GOC` từ patch. Chưa có toàn bộ dự án ForgeGradle.
