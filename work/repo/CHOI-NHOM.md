# ISEKAI 1.1.2 Beta 2 • Vừa host vừa chơi

Dùng cho nhóm bạn tin cậy trên mạng riêng Tailscale. Mỗi người chơi dùng một máy. Máy host chạy cả server lẫn client. Không mở cổng router, dùng DDNS hay chuyển tiếp công khai. Forge vẫn cần Internet khi cài lần đầu.

## Tạo gói trên Windows

1. Giải nén ZIP của nhánh beta-1.1.2. Đặt hai tệp [gốc 1.1.1](https://github.com/emtun1110/isekai/releases/tag/isekai) là ISEKAI-1.1.1-Server-Clean.zip và ISEKAI-1.1.1-Client.mrpack cạnh TAO-GOI-NHOM.bat. Dùng Java 17 x64 trong PATH hoặc JAVA_HOME.
2. Chạy TAO-GOI-NHOM.bat. Giữ Isekai-1.1.2-beta.1.jar bên cạnh Pack.jar vì công cụ dùng bản này để tạo Beta 2. Chờ hai dòng OK. Mở thư mục TEAM-ISEKAI-1.1.2-beta.2-… mới tạo.
3. Giải nén ZIP server vào thư mục trống. Tất cả người chơi nhập cùng MRPACK Beta 2 vào hồ sơ mới. Chỉ chia sẻ gói client với bạn bè. Không gửi thư mục server, danh sách bạn hay bản sao lưu.
4. Trên mỗi máy, kết nối [Tailscale](https://tailscale.com/download/windows) bằng tài khoản riêng. Cho phép các máy bạn chọn truy cập máy host qua mạng riêng, giới hạn quyền tới TCP 25565. Chạy `tailscale ip -4` trên từng máy để lấy IPv4. Dùng địa chỉ thực tế của từng máy thay cho ví dụ.

## Cấu hình ở máy host

Ví dụ host có IPv4 Tailscale 100.88.10.11, máy bạn 100.88.10.12. Sửa dòng có sẵn trong Server/server.properties thành
```properties
server-ip=100.88.10.11
```
Trong Server/friends.properties thêm mỗi người một dòng. Không có dấu # trước tên. Ghi đúng chữ hoa thường, không có dấu cách.
```properties
TenCuaBan=100.88.10.11
TenNguoiChoi=100.88.10.12
```
Giữ nguyên các thiết lập khác. Trình chạy kiểm tra địa chỉ thuộc dải 100.64.0.0/10 và danh sách, không thể tự xác minh đó là giao diện Tailscale. Không dùng IP cùng dải của nhà mạng. Dùng CHAY-SERVER.bat, đọc EULA và chỉ đồng ý nếu chấp nhận. Đợi Done. **Cả chủ máy và bạn bè đều nhập 100.88.10.11:25565** với IP host thực tế. Không dùng localhost ở chế độ này.

- Nếu không vào được, kiểm tra cả hai máy đã kết nối mạng riêng, tên và IP đúng, firewall chỉ cho phép các máy bạn chọn vào TCP 25565 trên giao diện riêng. Dùng `Test-NetConnection 100.88.10.11 -Port 25565` từ máy bạn. Không tắt firewall. Tắt server bằng stop trước khi thay đổi danh sách, thu hồi quyền mạng khi một người rời nhóm.
- Máy chủ kiểm tra tên và IP khi Forge bắt đầu kết nối. Người khác có quyền trên cùng máy vẫn có thể dùng tên người chơi đó. Không cấp OP tùy tiện. Không công khai friends.properties. Bản sao lưu chứa thông tin riêng.
- Gõ `/vi` trong chat để xem riêng xu hội, xu Tân Cảng, cánh đào, vé thường và vé cao cấp. Lệnh không chuyển tiền. Chế độ nhóm dùng view-distance 6, simulation-distance 4, có thể làm máy tự động hoặc cây trồng ở xa ngừng hoạt động khi bạn rời đi.
- Khi chuyển từ server offline cũ, gõ stop, chờ thoát và sao lưu toàn bộ trước. Thử với bản sao world và config. Giữ nguyên tên, level-name, UUID offline. Không chép đè cấu hình mạng, script hay mods. Thử mua hàng, vào lại, kiểm tra túi và ví trước khi chuyển nhóm chính. Nếu trước đây dùng online-mode=true thì nhân vật có thể khác UUID, đừng chuyển trực tiếp.
- Chế độ chỉ một máy vẫn dùng TAO-GOI-LOCAL.bat. TAO-GOI.bat giữ chế độ xác thực online. Cả ba tạo Beta 2. Sổ tay đi kèm vẫn là bản 1.1.1.

## Kiểm thử

Linux, Java 17, Forge 47.4.28. Đã kiểm tra 45 mã SHA-256 server, 58 SHA-512 client và 43 mod chung. Hai nhân vật mô phỏng khôi phục từ tệp Beta 1 hiển thị đúng số dư khi chạy /vi và không đổi dữ liệu. Thử TCP trên loopback với cấu hình thử riêng, tên khớp IP nhận được bước bắt tay Forge, tên sai IP bị ngắt. Chưa thử Windows, kết nối Tailscale giữa hai máy, giao diện launcher hoặc chơi dài ngày. Lỗi lấy khóa Yggdrasil vẫn xuất hiện trong môi trường thử.
