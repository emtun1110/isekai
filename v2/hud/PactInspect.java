package vn.isekai;

final class PactInspect {
 static final int[] colors={0xff6ceade,0xff87b7ff,0xffe39cff,0xffffd16a};
 static int prizeType(String command){
  if(command.startsWith("khue quay ")){
   int t=PactOrbit.type(Integer.parseInt(command.split(" ")[2]));
   return t<2?t:t+1;
  }
  return switch(command){
   case "hoi vbspin0"->0;case "hoi vbspin1"->1;
   case "hoi vbopen0"->2;case "hoi vbopen1"->3;case "hoi vbopen2"->4;default->-1;
  };
 }
 static boolean spinType(int type){return type>=0&&(type<2||type>=5);}
 static String rarityName(int type,int line){
  return PactOrbit.grade[PactOrbit.rarity(type<2?type:type-1,line)];
 }
 static final String[] instructions={
  "Chọn một nhóm để mở","Học rồi gán vào ô kỹ năng","Mời bằng tên nhân vật","Theo dõi tiến độ nhiệm vụ",
  "Quản lý thành viên và quỹ","Tập hợp đội trước khi gọi boss","Chọn sân từ 1 đến 10","Rút đồ khi tay chính trống",
  "Xem chỉ số và độ bền","Đăng ký hoặc tìm đồng đội","Xem tiến trình đã ghi","Ấp rồi tiến hóa linh thú",
  "Xây xưởng để nhận Tinh sa","Kiểm tra giá và vật phẩm","Quản lý điểm sao","Mở chức năng Hội Vọng Tinh",
  "Xem trang bị và hiệu ứng","Theo dõi hoạt động thế giới","Thay đổi HUD trên máy này","Tập hợp đội ở Overworld",
  "Đánh thủ vệ để ghi nhận","Chừa ô trống để nhận thư","Giá có thể đổi trước khi xác nhận","Bấm giữa để bỏ ghim","Các thao tác vừa dùng",
  "Xưởng • mở sẵn","Xưởng • đỉnh Vân Mây 4","Xưởng • đỉnh Vân Mây 8","Xưởng • đỉnh Vân Mây 16","Vé, tỷ lệ và lịch sử thưởng","Chọn nhóm hàng • thanh toán bằng xu","Thực phẩm và hồi phục","Đi đường và chiến đấu","Vật liệu trang trí","Nguyên liệu chế tạo","Vé không giảm giá","Rèn và tiến hóa • dùng sao","Sưu tầm 6 chiến lợi phẩm • ghim mục tiêu","Bấm để nhận quà ngày • Xem chuỗi và mở rương"
 };
 static String hint(PactIndex.Entry e){
  if(e.tab()==0&&e.cmd().equals("@20"))return PactKeys.towerBinding()+" • Mở nhanh Tháp Vọng Tinh";
  if(e.cmd().equals(PactMenuHub.ENTRY))return "Bảng Hành trình Mây Đào: solo, tổ đội, Vạn Bảo, thế giới và chỉnh HUD";
  if(e.cmd().equals("@directory"))return "Mở danh mục đầy đủ của Sổ Dị Giới";
  if(e.cmd().equals(PactSecretCatalog.COMMAND))return "Xem 7 nghề, hiệu ứng và điều kiện mở khóa";
  if(e.cmd().equals("khue tinh33 33"))return "Đổi tại thương nhân trong tháp • cần 1 phiếu";
  if(e.cmd().equals("khue tinh33 20"))return "Xem tầng, đợt và mốc đã lưu trong phòng tháp";
  if(e.cmd().equals("khue tinh33 19"))return "Xem kết quả luyện boss theo nhóm tuần này";
  if(e.cmd().equals("khue tinh33 17"))return "Cả đội chọn lúc chuẩn bị • giữ mốc nếu thua";
  if(e.cmd().equals("khue tinh33 18"))return "Cả đội bật trước khi luyện • về tâm sau cảnh báo";
  if(e.cmd().equals("khue tinh33 22"))return "Thú tiến hóa • hồi 60s • Y sư hồi cả đội trong 8 ô khi đánh boss";
  if(e.cmd().startsWith("khue tinh33 9 "))return switch(e.cmd().charAt(e.cmd().length()-1)){
   case '1'->"T50 công +5% • T100 Sức mạnh 6s";
   case '2'->"T50 thủ +5% • T100 Kháng đòn 6s";
   default->"T50 hồi 1 HP/6s • T100 Tái tạo 6s";
  };
  if(e.cmd().equals("khue tinh33 3"))return "Trượt giữ cấp • thêm 5 sao • lần sau +10 điểm %";
  if(e.cmd().equals("khue tinh33 2"))return "Trượt giảm 1 cấp • lần sau +10 điểm %";
  if(e.cmd().equals("@odds36"))return "Chỉ xem tỷ lệ, không tốn vé hoặc xu";
  if(e.cmd().startsWith("@info"))return "Dữ liệu từ máy chủ";
  if(e.cmd().equals("@43"))return "Vào Vân Mây hoặc chọn lối về";
  if(e.cmd().equals("@44"))return "Xem, đặt hoặc về nhà đã lưu";
  if(e.tab()==0&&e.cmd().matches("@[0-9]{1,2}")){
   int id=Integer.parseInt(e.cmd().substring(1));
   return id<instructions.length?instructions[id]:"Chọn để mở";
  }
  if(e.cmd().endsWith("?"))return "Nhập tên nhân vật • 1–16 ký tự";
  if(e.cmd().endsWith("# #"))return "Nhập hai số, cách nhau bằng dấu cách";
  if(e.cmd().startsWith("khue quay "))return "Xác nhận số lượt và chi phí";
  if(prizeType(e.cmd())>=0)return "Xem tỷ lệ trước khi dùng 1 vé hoặc rương";
  return switch(e.cmd()){
   case "@39"->"Hạt giống và vật tư gieo trồng";
   case "@40"->"Linh kiện mạch và vận chuyển tự động";
   case "hoi farm"->"Xem nông sản quầy đang thu mua";
   case "khue doi tao"->"Lập đội và mời bạn";
   case "khue doi nhan"->"Vào đội đã mời bạn";
   case "khue doi huy"->"Từ chối lời mời đang chờ";
   case "khue doi roi"->"Rời đội hiện tại";
   case "khue huy"->"Bỏ nhiệm vụ đang theo dõi";
   case "khue moi"->"Làm mới danh sách nhiệm vụ";
   case "khue hoiquan"->"Đến khu nhận nhiệm vụ";
   case "khue hoso"->"Xem chỉ số nhân vật";
   case "vi"->"Xem xu, Tinh sa và vé";
   case "khue public"->"Đổi quyền xem trang bị";
   case "khue ngu"->"Nghỉ ngơi ngoài giao tranh";
   case "khue so"->"So sánh với giáp đang mặc";
   case "khue khoa"->"Khóa hoặc mở món đang cầm";
   case "@mode"->"Đổi kiểu hiển thị HUD";
   case "@size"->"Thu nhỏ hoặc phóng to HUD";
   case "@alpha"->"Chỉnh độ trong của nền";
   case "@move"->"Kéo bảng đến vị trí mới";
   case "@reset"->"Đặt lại bố cục HUD";
   default->e.cmd().endsWith("#")?"Nhập số theo khoảng đã ghi":e.cmd().endsWith("~")?"Nhập nội dung theo yêu cầu":
    e.tab()>0&&e.tab()<instructions.length?instructions[e.tab()]:"Xem thông tin và thao tác";
  };
 }
 static void odds(PactOverlay p,int type,int x,int y,int w,int h){
  int t=type>=5?type-1:type;
  int[] values=type>=5?PactOrbit.odds(t):type<2?Luck.weights[type]:Luck.crates[type-2];
  String[] names=type<2?Luck.wheel:Luck.loot;
  int c=PactWheel.gem[type>=5?4:type],col=(w-20)/2,step=Math.min(29,(h-92)/((values.length+1)/2));
  p.label(type>=5||type<2?"Tỷ lệ mỗi lượt • độc lập":"Tỷ lệ mở 1 rương • không dùng vé",x+10,y+46,w-20,c);
  String[] labels=new String[values.length];
  int valueW=27;
  for(int i=0;i<values.length;i++){
   labels[i]=type>=5?PactOrbit.percent(values[i]):values[i]+"%";
   valueW=Math.max(valueW,p.font.m_92895_(labels[i])+2);
  }
  for(int i=0;i<values.length;i++){
   int a=x+10+(i%2)*col,b=y+60+i/2*step;
   p.label(spinType(type)?rarityName(type,i):PactMayaData.crateLabel(names[i]).replace("Thẻ trang bị bậc ","Giáp ").replace("Thẻ triệu hồi","Triệu hồi"),a,b,Math.max(1,col-valueW-6),values[i]==0?0xff8194ac:0xffedf4ff);
   p.label(labels[i],a+col-4-p.font.m_92895_(labels[i]),b,valueW,c);
   if(step>=15){
    p.rect(a,b+10,col-8,2,0xff304460);
    if(values[i]>0)p.rect(a,b+10,Math.max(1,(col-8)*values[i]/(type>=5?6000:100)),2,c);
   }
  }
 }
}
