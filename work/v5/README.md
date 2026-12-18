# Isekai Beta 5
Source bổ sung cho JAR Beta 4. Chạy trên Linux với Python 3, Bash, Java 17 và Eclipse Compiler 3.38.0. Giữ thư mục v5 trong thư mục làm việc trống. Bên cạnh v5 đặt ecj.jar, j17 (thư mục JDK/JRE hoặc symlink), run/b4.jar (bản Beta 4 phát hành), run/Server/libraries (cài Forge server 1.20.1-47.4.28 để có). Thực hiện trong v5.

- python3 build.py tạo ../run/b5.jar. Kiểm tra mã băm đầu vào được thực hiện tự động. Không cần dịch ngược JAR.
- bash smoke tạo ../run/full5.jar chỉ để thử trên bản sao server riêng với world dùng một lần. Đọc Basic.java trước khi thử. Mã thử tạo phòng, giả lập mua đồ và gọi mob. Tuyệt đối không phân phối full5.jar.
- Đóng gói bằng python3 release.py rồi bash packs.sh. Đặt các tệp gốc ISEKAI-1.1.1-Server-Clean.zip và ISEKAI-1.1.1-Client.mrpack trong v5, tạo thư mục ../../output/Beta5 trước. Dùng ln -s ../ecj.jar ecj.jar và đặt repo/Pack.jar cùng repo/tools từ commit 59689835fde0d2059ac599227163c6a13aa0c575 của emtun1110/isekai trong v5. JAVA_HOME và PATH cần cho phép gọi java. Đầu ra trong ../../output/Beta5.

Dữ liệu nhân vật nằm trong PlayerPersisted/isekai/awake5. Trạng thái giao dịch, lời mời, phiên Raid và trùm hoạt động chỉ lưu trong RAM. Lệnh dùng Brigadier và tellraw, không thêm giao thức kết nối hay registry mới. Giữ mã nguồn v4 riêng để build lại JAR nền.
