package vn.isekai;

import java.util.ArrayList;
import java.util.List;

/** A legacy action's UI lifetime is separate from its server command. */
final class PactMenuFlow {
 static final long WINDOW=3_000_000_000L;
 private static final String MOD_PREFIX="§b✦ §r";
 private final ArrayList<String> messages=new ArrayList<>();
 private String title="";
 private long until=Long.MIN_VALUE;
 String title(){return title;}
 void clear(){title="";messages.clear();until=Long.MIN_VALUE;}
 boolean waiting(long now){return !title.isEmpty()&&now<until;}
 boolean begin(String label,long now){
  if(waiting(now)||label==null||label.isBlank())return false;
  clear();title=label;until=now+WINDOW;return true;
 }
 boolean chat(String line,long now){
  return line!=null&&line.startsWith(MOD_PREFIX)&&reply(line.substring(MOD_PREFIX.length()),now);
 }
 boolean reply(String line,long now){
  if(!waiting(now)||line==null||line.isBlank())return false;
  String clean=line.replaceAll("§[0-9A-FK-ORa-fk-or]","");
  for(String row:clean.split("\\R")){
   String msg=row.strip();
   if(msg.length()>500)msg=msg.substring(0,499)+"…";
   if(!msg.isEmpty()&&messages.size()<40&&!messages.contains(msg))messages.add(msg);
  }
  return true;
 }
 List<String> lines(long now){
  if(!messages.isEmpty())return List.copyOf(messages);
  return List.of(waiting(now)?"Đang chờ phản hồi từ máy chủ…":"Chưa thấy phản hồi trong bảng. Kiểm tra trạng thái trước khi thử lại.");
 }
 static boolean desk(String cmd){
  return cmd.matches("hoi (?:vb[a-zA-Z0-9_]*|vqmm|scmap|farm|hd|qua|shop|trangbi|vongthuong)");
 }
 static boolean readOnly(String cmd){
  return switch(cmd){
   case "khue tinh33 0","khue tinh33 12","khue tinh33 13","khue tinh33 41","khue so","khue bang tuan","hoi scmap","hoi vongthuong","hoi trangbi"->true;
   default->false;
  };
 }
}
