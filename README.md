# ISEKAI

**[Tải bản phát hành](https://github.com/emtun1110/isekai/releases/latest) · [Báo lỗi](https://github.com/emtun1110/isekai/issues/new?template=bug_report.yml) · [Đóng góp](CONTRIBUTING.md) · [Phạm vi giấy phép MIT](LICENSING.md)**

ISEKAI là bộ mod nhập vai tiếng Việt cho Minecraft Java 1.20.1 trên Forge. Người chơi có thể chọn nghề, lập đội và cùng vượt Tháp Vọng Tinh. Chủ máy dùng ISEKAI Launcher để cập nhật cả máy chơi lẫn máy chủ, kiểm tra tệp và sao lưu thế giới trước khi nâng cấp.

> **For developers** — The [Java launcher](v2/Launcher.java), [backup tool](v2/launcher102/Backup.java) and [listed tests](LICENSING.md) are available under MIT. You can [run the local checks](CONTRIBUTING.md#quick-check) without installing Minecraft or downloading a modpack.

## Bắt đầu với bản 0.3.56

[ISEKAI 0.3.56](https://github.com/emtun1110/isekai/releases/tag/v0.3.56) dùng **Forge 47.4.28**, **Java 17** và **Launcher 1.0.2**. Tải các tệp trong mục **Assets** của cùng một bản phát hành. Các tệp `.bat` bên dưới dành cho Windows.

| Máy của bạn | Khi cài lần đầu | Khi cập nhật |
| --- | --- | --- |
| Chỉ chơi | Nhập `ISEKAI-0.3.56-Client.mrpack` vào Prism Launcher. | `CAP-NHAT-CLIENT.bat` |
| Chỉ chạy máy chủ | Giải nén `Isekai-0.3.56-Server.zip` vào thư mục mới và chạy `CHAY-SERVER.bat`. | `CAP-NHAT-SERVER.bat` |
| Vừa chơi vừa chạy máy chủ | Cài cả hai gói vào hai thư mục riêng. | `CAP-NHAT-BOTH.bat` |

Khi máy chủ báo `Done`, hãy kết nối bằng máy chơi cùng phiên bản. Trong game, nhấn **N** để mở Sổ Dị Giới. Nếu bạn đã đổi phím, xem lại mục **Điều khiển**.

### Giữ an toàn cho thế giới đang chơi

1. Thoát game. Trên máy chủ, nhập `stop` và đợi quá trình lưu hoàn tất.
2. Sao chép thư mục thế giới, `saves`, `config`, `options.txt` và các model cá nhân ra nơi khác. Gói công khai không kèm model cá nhân.
3. Mở tệp cập nhật đúng với vai trò của máy. Kiểm tra đường dẫn trước khi xác nhận. Tránh giải nén bản cài mới đè lên thư mục cũ.
4. Nếu máy chủ không tìm thấy thế giới, dừng lại và đối chiếu `level-name` trong `Server/server.properties` với tên thư mục chứa `level.dat`. Bản 0.3.56 đọc được tên thế giới có dấu tiếng Việt.

[Xem thay đổi và giới hạn kiểm thử của 0.3.56](v2/launcher102/RELEASE.md) · [Tra cứu các phiên bản cũ](RELEASE-HISTORY.md)

![Màn hình Tổng quan của ISEKAI Launcher với hai thư mục client và server, nút kiểm tra phiên bản và mục sao lưu](docs/launcher-1.0.2.png)

*Launcher 1.0.2 ở chế độ xem trước. Hai thư mục và phiên bản 0.3.50 trong ảnh là dữ liệu mẫu.*

## Mã nguồn và kiểm thử

| Bạn muốn tìm hiểu | Bắt đầu từ |
| --- | --- |
| Giao diện và lựa chọn máy cần cập nhật | [Launcher.java](v2/Launcher.java) và [Sky.java](v2/Sky.java) |
| Tải tiếp khi mất mạng, kiểm tra SHA-256 và cập nhật đồng bộ | [Update.java](v2/Update.java) và [Pair.java](v2/Pair.java) |
| Kiểm tra bản cài, tạo bản sao và phục hồi | [LauncherHealth.java](v2/LauncherHealth.java), [Care.java](v2/Care.java) và [Backup.java](v2/launcher102/Backup.java) |
| Chạy thử bằng dữ liệu tạm | [Hướng dẫn đóng góp](CONTRIBUTING.md#quick-check) và [các bài kiểm thử](v2/launcher102/) |
| Xem cách kiểm tra gói trên Windows và Forge | [Quy trình phát hành 0.3.56](.github/workflows/launcher102-056.yml) |

**Người bảo trì chính** · [@emtun1110](https://github.com/emtun1110)

Nếu gặp lỗi, hãy [tìm báo cáo tương tự](https://github.com/emtun1110/isekai/issues) hoặc [tạo báo cáo mới](https://github.com/emtun1110/isekai/issues/new?template=bug_report.yml). Ghi phiên bản và các bước tái hiện. Che thông tin riêng tư trước khi đăng ảnh hay nhật ký.

## Giấy phép

[MIT](LICENSE) chỉ áp dụng cho **các tệp mã launcher, sao lưu và kiểm thử [được liệt kê tại đây](LICENSING.md)**. Các gói trò chơi, tài nguyên, bản dịch ngược và mod của bên thứ ba nằm ngoài phạm vi cấp phép này.
