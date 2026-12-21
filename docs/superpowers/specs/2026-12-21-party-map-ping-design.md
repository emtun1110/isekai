# Dấu ping tổ đội
Nút Đánh dấu / H đổi sang khối đang ngắm trong tối đa 100 block nhưng thay tin nhắn tọa độ bằng ghim vàng có tên người đánh dấu. Ghim tạm nằm ngay trên mặt trên của khối và hiển thị trên Xaero's Minimap và World Map; mỗi người chỉ thấy ghim mới nhất, của mình hoặc đồng đội cùng thế giới. Hết 10 giây, đổi thế giới hoặc ngắt kết nối thì gỡ. Không lưu ghim, không sửa thiết lập Xaero và không đổi phím. Client không có Xaero vẫn chơi bình thường. Làm bản thử riêng, không gộp với phát hành 0.1.11.
Dùng một waypoint tạm trong cơ chế sẵn có của Xaero thay vì vẽ hai lớp bản đồ mới: một dấu chung có tọa độ và tự đi theo các tùy chọn bản đồ của người dùng.

Mỗi người ping nhanh 3 lần, chờ 1 giây để dùng lượt tiếp; tối đa 5 lần trong 30 giây tính từ ping đầu tiên. Lần bấm thứ sáu báo số giây còn lại trên hotbar, tối đa mỗi 3 giây. Qua 30 giây, lần bấm mới mở cửa sổ mới. Phím H gửi tín hiệu riêng, không gửi chat.

Server tự xác định khối đầu tiên theo hướng nhìn; không xuyên qua khối chắn hoặc đặt dưới chân nếu ngắm vào trời. Không trừ lượt nếu không có khối hợp lệ. Dùng chế độ hiện waypoint trong thế giới của Xaero, không sửa thiết lập của người chơi.
Viền vàng mảnh trên cạnh trên của khối, có che khuất theo cảnh, dùng đúng thời gian tồn tại của ping; không tô cả HUD hay sửa block. Viền ẩn khi người xem ở ngoài 100 block.
