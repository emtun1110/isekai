# ISEKAI 1.1.2 beta 1 • Vạn Bảo

Bản thử cho Minecraft 1.20.1, Forge 47.4.28 và Java 17. Bản vá ẩn các nút mua không đủ ô trống khi mở chi tiết món. Máy chủ vẫn kiểm tra giá, túi và số dư khi xác nhận. Chưa ghép vào chồng dở. Chưa chạy trên Forge thực tế.

## Cài trên bản sao

1. Dừng máy chủ bằng lệnh `stop`. Sao lưu thư mục máy chủ và nhân bản hồ sơ client 1.1.1 để thử riêng.
2. Tải [Isekai-1.1.2-beta.1.jar](./Isekai-1.1.2-beta.1.jar) bằng nút Download raw file. SHA-256 dự kiến là `415d92d72e0d5a05f42c553568ba6942091e6056ae5db3b70adc2aa97ff9e7c9`.
3. Trên cả máy chủ thử và client thử, chuyển Isekai-1.1.1.jar ra ngoài thư mục mods. Chép JAR mới vào mods. Giữ nguyên các mod khác. File SHA256.txt cũ chỉ dùng cho bộ gốc.
4. Mở máy chủ thử, vào bằng nhân vật thử ở chế độ sinh tồn ngoài tháp. Khi quay lại bản cũ, dùng bản sao lưu trước thử nghiệm.

## Kiểm tra trong game

- Vạn Bảo → Đuốc. Với 36 ô trống chỉ có 1, 5, 10 lô. Với 4 ô trống chỉ có 1 lô. Mở lại chi tiết sau mỗi lần đổi túi.
- Khi túi đầy, kiểm tra thông báo, nút quay về và nút bán của món có thu mua. Không còn nút mua thì màn hình có thể chuyển về danh sách chung.
- Xác nhận 1 lô đuốc khi đủ chỗ. Kiểm tra nhận 64 đuốc và số xu giảm đúng báo giá. Nhờ người khác ném đồ lấp ô cuối sau khi mở phiếu rồi xác nhận. Giao dịch phải bị từ chối mà không mất xu.
- Thử bộ cổng. Đảm bảo có chỗ cho cả 2 khối cổng và 9 gạch đá kèm mỗi lô. Kiểm tra bán hàng, hủy giao dịch và đăng nhập lại.

## Dựng lại

Từ thư mục patch, chạy `python build.py đường-dẫn-tới-Isekai-1.1.1.jar` bằng Python 3 và Java 17 trở lên. Script kiểm tra SHA-256 của JAR gốc, tải ECJ và ASM từ Maven Central và xác minh mã băm trước khi chạy. Kết quả nằm trong thư mục patch.

Đây là bản vá từng phần trên JAR 1.1.1. Patch.java đổi một lời gọi trong Shop14.detail. Capacity.java dùng lại Shop14.store. Hai tệp ServerPlayer.java và ItemStack.java chỉ khai báo kiểu lúc biên dịch. Test.java mô phỏng giới hạn chồng và túi, không đóng gói vào mod. 74 ca kiểm tra gồm 37 mức ô trống cho mỗi loại hàng trong hai loại. Dự án ForgeGradle đầy đủ vẫn đang cần phục hồi.
