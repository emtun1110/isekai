package vn.isekai;

import java.util.List;

/** Exact allowlist for the tower menu, never a generic command bridge. */
final class PactTowerMenu {
 private PactTowerMenu(){}
 static int request(String command){
  return switch(command){
   case "khue tinh33 48"->948;
   case "khue tinh33 49"->949;
   case "khue tinh33 50"->950;
   case "khue tinh33 51"->951;
   case "khue tinh33 52"->952;
   case "khue tinh33 53"->953;
   case "khue tinh33 46"->946; case "khue tinh33 47"->947;
   case "khue tinh33 45"->945; case "khue tinh33 17"->917; case "khue tinh33 18"->918;
   case "khue tinh33 19"->919; case "khue tinh33 20"->920;
   case "khue tinh33 30"->930; case "khue tinh33 31"->931;
   case "khue tinh33 32"->932; case "khue tinh33 33"->933;
   default->0;
  };
 }
 static boolean valid(int id){return (id>=948&&id<=953)||id==945||id==947||id==946||(id>=917&&id<=920)||(id>=930&&id<=933);}
 static boolean confirm(int id){return id==949||id==945||id==947||id==917||id==918||id==933;}
 static String warning(int id){
  return switch(id){
   case 949->"Rèn kiếm boss đang cầm • Dùng 5 nguyên liệu chương tương ứng để nâng khảm hoặc hợp nhất." ;
   case 947->"Nhận một kiếm đã mở khóa theo thứ tự tầng. Cần một ô trống.";
   case 945->"Luyện solo ở tầng kỷ lục cũ • không tăng tầng hay nhận mảnh kỷ lục.";
   case 917->"Đổi phiếu chơi lại • chỉ bắt đầu lại khi cả đội đồng ý.";
   case 918->"Thay đổi lựa chọn luyện boss • cả đội phải bật để áp dụng.";
   case 933->"Dùng 1 phiếu thương nhân để nhận 1 ngọc II.";
   default->"";
  };
 }
 static List<String> lines(String result){
  return result.isBlank()?List.of("Chưa có dữ liệu để hiển thị."):List.of(result.split("\\R"));
 }
 static List<String> wrap(String source,int width,java.util.function.ToIntFunction<String> measure){
  var out=new java.util.ArrayList<String>();
  for(String row:lines(source)){
   String line="";
   for(String word:row.split(" +")){
    String next=line.isEmpty()?word:line+" "+word;
    if(!line.isEmpty()&&measure.applyAsInt(next)>width){out.add(line);line="";}
    while(measure.applyAsInt(word)>width&&word.codePointCount(0,word.length())>1){
     int split=word.offsetByCodePoints(0,1);
     while(split<word.length()){
      int more=word.offsetByCodePoints(split,1);
      if(measure.applyAsInt(word.substring(0,more))>width)break;
      split=more;
     }
     out.add(word.substring(0,split));word=word.substring(split);
    }
    line=line.isEmpty()?word:line+" "+word;
   }
   out.add(line);
  }
  return out;
 }
 static final String[] GROUPS={"Tất cả","Vào tháp","Tiến độ","Luyện & quà"};
 static int group(String cmd){
  return switch(cmd){
   case PactTowerView.RISK,"trigger i2 set 20","trigger i2 set 21","trigger i2 set 22","trigger i2 set 23","khue tinh33 17","khue tinh33 45","@41"->1;
   case PactTowerView.PREVIEW,"khue tinh33 48","khue tinh33 19","khue tinh33 20","khue tinh33 30","khue tinh33 31","khue tinh33 32","khue tinh33 46"->2;
   case "khue tinh33 49","khue tinh33 50","khue tinh33 51","khue tinh33 52","khue tinh33 53","khue tinh33 18","khue tinh33 33","khue tinh33 47"->3;
   default->0;
  };
 }
 static int priority(String cmd){
  if(cmd.equals(PactTowerView.PREVIEW))return -2;
  if(cmd.equals(PactMenuHub.ENTRY))return -1;
  int group=group(cmd);return group==0?4:group;
 }
 static boolean inGroup(String cmd,int pick){return pick==0||pick==group(cmd);}
 static int groupHit(int offset,int width){
  if(offset<0||offset>=width||width<4)return -1;
  for(int i=0;i<4;i++)if(offset<width*(i+1)/4)return i;
  return -1;
 }
 static int gridTop(boolean tower){return tower?79:45;}
 static String soloBlock(String floor,int job,int waiting,boolean replay){
  if(!floor.isBlank())return "Đang ở trong tháp";
  if(job<=0)return "Chọn nghề trước khi vào tháp";
  if(replay)return "Đang có lượt đi tiếp của tổ đội";
  if(waiting>0)return "Đang chờ đội • rời hàng chờ trước";
  return "";
 }
 static int offset(int size,int visible,int desired){return Math.max(0,Math.min(desired,size-visible));}
}
