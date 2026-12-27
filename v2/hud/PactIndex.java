package vn.isekai;
import java.text.Normalizer;
import java.util.*;

final class PactIndex {
 static final String[] tabs=("Sổ dị giới|Kỹ năng|Tổ đội|Nhiệm vụ|Bang hội|Boss raid|Đấu trường|Kho • thư|Nhân vật|Tìm đội|Nhật ký|Linh thú|Đảo bang|Giao dịch|Tinh tú|Hội cũ|Trang bị|Thế giới|Tùy chỉnh|Hầm Sao|Tháp Vọng Tinh|Hộp thư|Đấu giá|Yêu thích|Gần đây|I • Ban Mai|II • Lam Triều|III • Nhật Thực|IV • Thiên Đỉnh|VQMM • Rương|Cửa hàng|Nhu yếu phẩm|Thám hiểm|Xây dựng|Nguyên liệu|Vé quay|Thức tỉnh|Sổ tinh ấn|Điểm danh|Trồng trọt|Máy đá đỏ|Mây Đào|Dụng cụ & trang bị|Vân Mây|Nhà của tôi").split("[|]");
 record Entry(int tab,String cmd,String label,String key){}
 static final List<Entry> all=new ArrayList<>();
 static String fold(String s){
  return Normalizer.normalize(s.toLowerCase(Locale.ROOT),Normalizer.Form.NFD).replaceAll("\\p{M}","").replace('đ','d');
 }
 static Entry entry(int tab,String cmd,String label){return new Entry(tab,cmd,label,fold(label+" "+cmd+" "+recipes.getOrDefault(cmd,new Recipe("","","","")).stats()+" "+(recipes.containsKey(cmd)?recipes.get(cmd).base():"")));}
 static void add(int tab,String rows){
  for(String row:rows.split("[|]")){
   String[] a=row.split(";",2);
   String cmd=a[0];
   if(!cmd.startsWith("@")&&!cmd.matches("(?:hoi|vi|sao)(?: .*|$)"))cmd="khue "+cmd;
   all.add(entry(tab,cmd,a[1]));
  }
 }
 record Recipe(String name,String stats,String price,String base){}
 static final Map<String,Recipe> recipes=new LinkedHashMap<>();
 static void forge(String name,String stats,String price,String base){
  recipes.put("trigger i2 set "+(201+recipes.size()),new Recipe(name,stats,price,base));
 }
 static {
  // RECIPES
  add(30,"@appraisal;Thu mua & Giám định");
  add(30,PactCosmeticCatalog.ENTRY+";Thiên Các Ngoại Trang");
  for(int i=31;i<=35;i++)add(30,"@"+i+";"+tabs[i]);
  for(int i:new int[]{39,40,42})add(30,"@"+i+";"+tabs[i]);
  for(int i=0;i<PactStore.goods.length;i++){
   var item=PactStore.goods[i];
   add(item.tab(),"mua "+i+" #;"+item.label()+" • "+item.price()+" xu");
  }
  add(30,"hoi vb;Vạn Bảo • chợ cũ|hoi farm;Bán nông sản|@22;Đấu giá|@13;Giao dịch sao|@21;Nhận hàng|@29;Vòng quay");
  add(38,"@21;Quà điểm danh trong thư|@giftcode3;Giftcode • Quà tặng");
  add(0,"@giftcode3;Giftcode • Quà tặng|"+PactLegacyCrates.ENTRY+";"+PactLegacyCrates.TITLE);
  add(21,"@giftcode3;Giftcode • Quà tặng");
  add(29,"hoi vbbag;Kho quà|hoi vbchance;Tỷ lệ thưởng|@38;Điểm danh|hoi vbticket;Đổi vé|"+PactLegacyCrates.ENTRY+";"+PactLegacyCrates.TITLE+"|hoi vbh0;Lịch sử");
  for(int i:new int[]{38,36,37,8,3,1,2,19,20,30,29,11,21,4,16,17,18,25,26,27,28,5,6,7,9,10,12,13,14,15,22,23,24})add(0,"@"+i+";"+tabs[i]);
  add(0,PactMenuHub.ENTRY+";Mây Đào");
  add(0,"@43;Vân Mây|@44;Nhà của tôi");
  add(17,"@43;Vân Mây");
  add(8,"@44;Nhà của tôi");
  add(43,"travel enter;Vào Vân Mây|travel exit;Về Thế giới chính|travel home;Về nhà đã lưu");
  add(44,"travel info;Xem nhà đã lưu|travel home;Về nhà|travel set;Đặt hoặc đổi nhà");
  add(11,"tinh33 21 1;Nhánh thú • Sức mạnh|tinh33 21 2;Nhánh thú • Kháng đòn|tinh33 21 3;Nhánh thú • Hồi phục|tinh33 22;Chiêu linh thú • 60s");
  for(int i=1;i<=3;i++)add(16,"tinh33 23 "+i+";Lưu hai tay "+i+"|tinh33 24 "+i+";Đổi hai tay "+i);
  add(20,"tinh33 30;Top 10 Solo|tinh33 31;Top 10 Tổ đội|tinh33 32;Tinh Vân • Vô tận sau T2500|tinh33 33;Thương nhân • Đổi 1 phiếu lấy ngọc II");
  add(13,"tinh33 40;Đăng / gỡ Hồng II • 4 mảnh|tinh33 41;Xem tin Hồng II|tinh33 42 #;Mua Hồng II • 4 mảnh • nhập mã");
  add(4,"tinh33 43;Gọi Umbra bang hội • cần đồng môn");
  add(3,"tinh33 32;Hành trình mùa • Săn quái ngày");
  add(17,"tinh33 37;Săn boss • 10 phút đầu giờ|tinh33 44;Hẹn / hủy săn đầu giờ tới • đứng xa nhà|tinh33 36;Bật / tắt hào quang mùa");
  add(11,"tinh33 38;Liên kết thú • 4 mảnh");
  add(16,"tinh33 34;Tái luyện ngẫu nhiên • 3 mảnh|tinh33 35;Đóng ấn bộ cầm tay • 5 mảnh|tinh33 39;Chế tác ba ngọc I • 6 mảnh");
  add(20,"tinh33 46;Nhật ký săn boss|tinh33 47;Nhận kiếm boss|tinh33 48;Xưởng thần khí|tinh33 49;Rèn kiếm đang cầm|tinh33 50;Hào quang Sáng Thế|tinh33 51;Cánh Thời Không|tinh33 52;Cánh Đa Vũ Trụ|tinh33 53;Ẩn trang sức");
  add(20,"tinh33 45;Vô Tận di sản • Luyện solo|tinh33 20;Xem mốc tháp|tinh33 17;Bỏ phiếu chơi từ đầu|tinh33 18;Bật/tắt thử thách luyện boss|tinh33 19;Kỷ lục tuần");
  add(1,"nova 1;Lướt • 35 thể lực|nova 2;Đỡ • 25 thể lực|nova 3;Bùng nộ • 100|nova 4;Cứu trợ • 20 MP");
  add(21,"@7;Thư vật phẩm • gửi và rút|@13;Giao dịch|vi;Ví tiền");
  add(1,"nghe #;Chọn nghề 1–6|chuyen #;Chuyên môn 1–3|bo #;Bộ kỹ năng 1–3|tay;Tẩy điểm • thạch anh tím|dung #;Dùng chiêu 1–5|phim #;Ô nhanh 1–5|ngat;Ngắt tụ lực");
  add(2,"doi tao;Lập đội|doi moi ?;Mời vào đội|doi nhan;Nhận lời|doi huy;Từ chối|doi trao ?;Trao đội trưởng|doi roi;Rời đội|chat ~;Nhắn cho đội|ping;Đánh dấu|tp ?;Xin dịch chuyển|dongy;Đồng ý dịch chuyển|cuuban;Cứu bạn|roll;Xúc xắc|chia xacnhan;Tặng đồ ngẫu nhiên");
  add(3,"nv #;Nhận nhiệm vụ 1–30|huy;Hủy nhiệm vụ|moi;Đổi danh sách|hoiquan;Tới hội quán");
  add(4,"bang tao ?;Đặt tên bang|bang moi ?;Mời vào bang|bang nhan;Nhận lời|bang huy;Từ chối|bang roi;Rời bang|bang trao ?;Trao bang chủ|bang quyen ?;Đổi quyền rút kho|bang gop #;Góp 1–500 sao|bang bieu #;Biểu tượng 1–4|bang xay #;Xây nhà 1–8|bang su #;Dùng nhà 1–8|bang tuan;Việc tuần|bang bangdiem;Đóng góp");
  add(5,"raid # #;Raid 1–11 • độ khó 1–4|cuu;Cứu trong raid|thuong #;Mua phòng thủ 1–5|roi;Rời trận");
  add(6,"choi #;Chơi 1–10|san #;Tới sân 1–10|can ?;Sói cắn|vote ?;Bỏ phiếu|roi;Rời trận|vesanh;Về sảnh");
  add(7,"gui ?;Gửi vật phẩm cho");
  for(String k:new String[]{"ruong","tui","thu","kho"}){
   String n=switch(k){case "ruong"->"rương";case "tui"->"túi";case "thu"->"thư";default->"kho bang";};
   add(7,k+";Xem "+n+"|"+k+" 0;Gửi vào "+n+"|"+"rut "+k+" #;Rút ô từ "+n+" 1–"+limit("rut "+k));
  }
  add(8,"hoso;Hồ sơ|vi;Ví tiền|thuc;Thức tỉnh|an #;Nghề ẩn|public;Công khai trang bị|ngu;Nghỉ ngơi");
  add(9,"timdoi;Bảng tìm đội|tuyen #;Đăng tin 1–5 • 0 rút|xin ?;Xin vào đội|duyet ?;Duyệt đơn");
  add(10,"ngay;Nhiệm vụ ngày|thanhtuu;Thành tựu|hieu #;Đeo danh hiệu|sukien;Sự kiện thế giới");
  add(36,"tinh33 0;Xem thông số|tinh33 1;Giám định miễn phí|tinh33 2;Rèn • trượt −1|tinh33 3;Rèn bảo hiểm +5★|tinh33 4;Mở ô khảm 5★|tinh33 6;Tháo và giữ ngọc|tinh33 8;Tiến hóa thú|tinh33 9 1;Tiên phong • Công +5%|tinh33 9 2;Hộ vệ • Thủ +5%|tinh33 9 3;Y sư • Hút máu|tinh33 10;Tung chiêu T100|tinh33 12;Nhật ký 0.0.5");
  for(int i=1;i<=3;i++){String c=new String[]{"","Hồng • Công","Lam • Thủ","Lục • Hút máu"}[i];add(36,"tinh33 5 "+i+";Khảm "+c+"|tinh33 7 "+i+";Ghép 3 "+c);}
  for(int i=1;i<=6;i++)add(37,"tinh33 11 "+i+";Ghim boss T"+(i*5)+" + 30n");
  add(37,"album372 0;Sổ trang bị I–XII|album372 1;Ghi nhận tay chính");
  add(37,"tinh33 13;Tìm ấn boss còn thiếu|tinh33 11 0;Bỏ ghim|tinh33 0;Xem bộ sưu tập|tinh33 12;Nhật ký 0.0.5");
  add(11,"anthu;Ẩn / hiện thú đi theo|linh #;Chế độ 0–3|goi;Dùng kỹ năng thú|tudong;Tự động|tinhlinh;Tinh linh|tienhoa;Tiến hóa|sao pet;Xem thú|sao pet 1;Nâng thú");
  add(12,"vuondao 3;Mây Đào bốn mùa|dao;Xem đảo|vuondao;Vườn Mây Đào|nhahoi;Vào nhà hội|bang nha;Đặt nhà hội|bang ve;Về nhà hội|vesanh;Về sảnh");
  add(13,"sao doi ?;Giao dịch với|sao ok #;Xác nhận theo mã|sao huy;Hủy giao dịch|sao do 1;Vũ khí|sao do 2;Bùa|sao mua #;Mua món 1–20|vi;Ví tiền");
  add(14,"sao;Hội sao|sao kho;Kho báu|sao an;Bí mật|sao ten #;Danh hiệu trang 1–3|sao chon #;Đeo 1–30 • 0 tháo|sao bat;Bật tắt cứu hộ|sao cuu;Cứu người");
  add(15,"hoi;Hội Vọng Tinh|hoi hd;Hướng dẫn|hoi hanhtrinh;Hành trình|hoi skill;Chiêu nghề đã gán ô 1|hoi md;Nhật trình đảo|hoi ve;Rút lui|hoi ~;Mã hành động Hội");
  for(String row:PactLegacy.buttons)if(!row.startsWith("hoi vb")&&!row.startsWith("hoi vqmm;")&&!row.startsWith("hoi tenfollow;"))add(15,row);
  for(String row:PactLegacy.buttons)if(row.startsWith("hoi vbx")||row.startsWith("hoi vbuse")||row.startsWith("hoi vbbag;")||row.startsWith("hoi vbcards;"))add(30,row);
  add(16,"mac 1;Bộ 1 • Tiên phong|mac 2;Bộ 2 • Hộ vệ|mac 3;Bộ 3 • Y sư|tinh33 16;Hút đồ quái 8 ô|tinh33 14;Phân loại túi|tinh33 15;Tự xếp khi nhặt");
  add(16,"luu #;Lưu bộ 1–3|mac #;Mặc bộ 1–3|ren;Rèn giáp bằng sao|so;So sánh giáp|xem ?;Xem trang bị|khoa;Khóa hoặc mở vật phẩm|loc;Lọc đồ");
  add(17,"sukien;Sự kiện hiện tại|sao hoi;Tham gia hội|sao tat;Rời hội|sao boss;Trùm thế giới|sao goi #;Gọi trùm 1–5|sao raid;Phó bản sao|sao mo #;Mở phó bản 1–3|sao vao;Vào phó bản|sao roi;Rời phó bản");
  add(18,"@mode;Phong cách|@size;Chiều rộng|@alpha;Nền HUD|@move;Kéo vị trí HUD|@reset;Khôi phục bố cục|hud;Bật tắt HUD|numbers;Số sát thương|fps;Giảm hiệu ứng server|menu #;Mở nhóm theo mã 1–17");
  for(int i=0;i<4;i++)add(18,"@hide"+i+";Ẩn / hiện "+PactLayout.names[i]);
 }
 static int limit(String op){
  if(op.matches("mua [0-9]{1,2}"))return 64;
  return switch(op){
   case "tinh33 42"->99999;
   case "nghe"->6;
   case "chuyen","bo","luu","mac","linh","sao mo","sao ten"->3;
   case "hoc","gan"->15;
   case "dung"->16;
   case "phim","thuong","tuyen","sao goi"->5;
   case "nv","sao chon"->30;
   case "bang gop"->500;
   case "bang bieu"->4;
   case "bang xay","bang su"->8;
   case "choi","san"->10;
   case "rut thu"->9;
   case "rut kho"->54;
   case "rut ruong","rut tui"->27;
   case "an"->7;
   case "hieu"->12;
   case "sao mua"->20;
   case "menu"->17;
   case "sao ok"->999999999;
   default->-1;
  };
 }
 static boolean valid(String op,int n){
  int low=switch(op){case "tuyen","linh","hieu","sao chon"->0;default->1;};
  return n>=low&&n<=limit(op);
 }
 static boolean raid(int id,int level){return id>=1&&id<=11&&level>=1&&level<=4;}
 static String resolve(String cmd,String value){
  String s=value.trim();
  if(cmd.endsWith("?"))return s.matches("[A-Za-z0-9_]{1,16}")?cmd.replace("?",s):null;
  if(cmd.endsWith("#")){
   boolean pair=cmd.endsWith("# #");
   if(!s.matches(pair?"[0-9]{1,2} [0-9]":"[0-9]{1,9}"))return null;
   if(pair){
    String[] parts=s.split(" ");
    if(!raid(Integer.parseInt(parts[0]),Integer.parseInt(parts[1])))return null;
   }else if(!valid(cmd.substring(cmd.startsWith("khue ")?5:0,cmd.indexOf('#')-1),Integer.parseInt(s)))return null;
   return cmd.substring(0,cmd.indexOf('#'))+s;
  }
  if(cmd.endsWith("~"))return s.isEmpty()||cmd.startsWith("hoi ")&&!s.matches("[a-zA-Z0-9_.+-]+")?null:cmd.substring(0,cmd.length()-1)+s;
  return cmd;
 }
}
