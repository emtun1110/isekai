package vn.isekai;
import java.text.Normalizer;
import java.util.*;

final class PactIndex {
 static final String[] tabs=("Tinh bàn|Kỹ năng|Tổ đội|Nhiệm vụ|Bang hội|Boss raid|Đấu trường|Kho • thư|Nhân vật|Tìm đội|Nhật ký|Linh thú|Đảo bang|Giao dịch|Tinh tú|Hội cũ|Trang bị|Thế giới|Tùy chỉnh|Hầm Sao|Tháp Vân Mây|Hộp thư|Đấu giá|Yêu thích|Gần đây|I • Ban Mai|II • Lam Triều|III • Nhật Thực|IV • Thiên Đỉnh|VQMM • Rương").split("[|]");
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
  add(29,"hoi vqmm;Vòng quay|hoi vbchance;Tỷ lệ thưởng|hoi vbfree;Vé mỗi ngày|hoi vbticket;Đổi vé|hoi vbspin0;Thường • mốc 20|hoi vbspin1;Cao cấp • mốc 8|hoi vbopen0;Rương Gỗ|hoi vbopen1;Rương Bạc|hoi vbopen2;Rương Sao|hoi vbh0;Lịch sử");
  for(int i:new int[]{25,26,27,28,29,19,20,21,22,23,24,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18})add(0,"@"+i+";"+tabs[i]);
  add(1,"nova 1;Lướt • 35 thể lực|nova 2;Đỡ • 25 thể lực|nova 3;Bùng nộ • 100|nova 4;Cứu trợ • 20 MP");
  add(21,"@7;Thư vật phẩm • gửi và rút|@13;Giao dịch|vi;Ví tiền");
  add(1,"nghe #;Chọn nghề 1–6|chuyen #;Chuyên môn 1–3|hoc #;Học chiêu 1–15|gan #;Gắn chiêu 1–15|bo #;Bộ kỹ năng 1–3|tay;Tẩy điểm • thạch anh tím|dung #;Dùng chiêu 1–16|phim #;Ô nhanh 1–5|ngat;Ngắt tụ lực");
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
  add(8,"hoso;Hồ sơ|vi;Ví tiền|thuc;Thức tỉnh|an #;Nghề ẩn 1–7|public;Công khai trang bị|ngu;Nghỉ ngơi");
  add(9,"timdoi;Bảng tìm đội|tuyen #;Đăng tin 1–5 • 0 rút|xin ?;Xin vào đội|duyet ?;Duyệt đơn");
  add(10,"ngay;Nhiệm vụ ngày|thanhtuu;Thành tựu|hieu #;Đeo danh hiệu|sukien;Sự kiện thế giới");
  add(11,"linh #;Chế độ 0–3|goi;Dùng kỹ năng thú|tudong;Tự động|tinhlinh;Tinh linh|tienhoa;Tiến hóa|sao pet;Xem thú|sao pet 1;Nâng thú");
  add(12,"dao;Xem đảo|nhahoi;Vào nhà hội|bang nha;Đặt nhà hội|bang ve;Về nhà hội|vesanh;Về sảnh");
  add(13,"sao doi ?;Giao dịch với|sao ok #;Xác nhận theo mã|sao huy;Hủy giao dịch|sao do 1;Vũ khí|sao do 2;Bùa|sao mua #;Mua món 1–20|vi;Ví tiền");
  add(14,"sao;Hội sao|sao kho;Kho báu|sao an;Bí mật|sao ten #;Danh hiệu trang 1–3|sao chon #;Đeo 1–30 • 0 tháo|sao bat;Bật tắt cứu hộ|sao cuu;Cứu người");
  add(15,"hoi;Hội Vọng Tinh|hoi hd;Hướng dẫn|hoi hanhtrinh;Hành trình|hoi skill;Kỹ năng cũ|hoi md;Nhật trình đảo|hoi ve;Rút lui|hoi ~;Mã hành động Hội");
  for(String row:PactLegacy.buttons)add(15,row);
  add(16,"luu #;Lưu bộ 1–3|mac #;Mặc bộ 1–3|ren;Rèn giáp bằng sao|so;So sánh giáp|xem ?;Xem trang bị|khoa;Khóa hoặc mở vật phẩm|loc;Lọc đồ");
  add(17,"sukien;Sự kiện hiện tại|sao hoi;Tham gia hội|sao tat;Rời hội|sao boss;Trùm thế giới|sao goi #;Gọi trùm 1–5|sao raid;Phó bản sao|sao mo #;Mở phó bản 1–3|sao vao;Vào phó bản|sao roi;Rời phó bản");
  add(18,"@mode;Phong cách|@size;Chiều rộng|@alpha;Nền HUD|@move;Kéo vị trí HUD|@reset;Khôi phục bố cục|hud;Bật tắt HUD|numbers;Số sát thương|fps;Giảm hiệu ứng server|menu #;Menu cổ điển 1–17");
  for(int i=0;i<4;i++)add(18,"@hide"+i+";Ẩn / hiện "+PactLayout.names[i]);
 }
 static int limit(String op){
  return switch(op){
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
