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
 private int serial;
 private boolean done;
 private static final java.util.Set<String> TRACKED=java.util.Set.of(
  "tp","dongy","doi","bang","luu","mac","gui","ruong","tui","kho","thu","rut",
  "huy","roi","loc","khoa","ren","tay","ngat","xem","so","ngu","mua","nv","cuuban","donhang");
 record Request(int id,String command){}
 static boolean tracked(String full){
  if(full==null||!full.startsWith("khue "))return false;
  String raw=full.substring(5);
  return PactTravel.command(raw)||!raw.isBlank()&&TRACKED.contains(raw.split(" ",2)[0]);
 }
 static Request request(String raw){
  if(raw==null||!raw.startsWith("menuresult ")||raw.length()>178)return null;
  String[] p=raw.split(" ",3);
  if(p.length!=3||!p[1].matches("[1-9][0-9]{0,9}")||p[2].length()>160||p[2].chars().anyMatch(c->c<32)||!tracked("khue "+p[2]))return null;
  try{return new Request(Integer.parseInt(p[1]),p[2]);}catch(NumberFormatException e){return null;}
 }
 String title(){return title;}
 void clear(){title="";messages.clear();until=Long.MIN_VALUE;serial=0;done=false;}
 boolean waiting(long now){return !title.isEmpty()&&!done&&now<until;}
 boolean begin(String label,long now){
  if(waiting(now)||label==null||label.isBlank())return false;
  clear();title=label;until=now+WINDOW;return true;
 }
 boolean beginTracked(String label,int id,long now){
  if(id<=0||!begin(label,now))return false;
  serial=id;return true;
 }
 boolean receipt(int id,String line,long now){
  if(serial<=0||id!=serial||done||title.isEmpty()||line==null||line.isBlank())return false;
  append(line);done=true;return true;
 }
 boolean chat(String line,long now){
  return line!=null&&line.startsWith(MOD_PREFIX)&&reply(line.substring(MOD_PREFIX.length()),now);
 }
 boolean reply(String line,long now){
  if(serial!=0||!waiting(now)||line==null||line.isBlank())return false;
  append(line);return true;
 }
 private void append(String line){
  String clean=line.replaceAll("§[0-9A-FK-ORa-fk-or]","");
  for(String row:clean.split("\\R")){
   String msg=row.strip();
   if(msg.length()>500)msg=msg.substring(0,499)+"…";
   if(!msg.isEmpty()&&messages.size()<40&&!messages.contains(msg))messages.add(msg);
  }
 }
 List<String> lines(long now){
  if(!messages.isEmpty())return List.copyOf(messages);
  return List.of(waiting(now)?"Đang chờ phản hồi từ máy chủ…":"Chưa thấy phản hồi trong bảng. Không bấm lại nếu chưa kiểm tra kết quả.");
 }
 static boolean desk(String cmd){
  return cmd.matches("hoi (?:vb[a-zA-Z0-9_]*|vqmm|scmap|farm|hd|qua|shop|trangbi|vongthuong)");
 }
 static boolean readOnly(String cmd){
  return switch(cmd){
   case "khue donhang","khue tinh33 0","khue tinh33 12","khue tinh33 13","khue tinh33 41","khue so","khue bang tuan","hoi scmap","hoi vongthuong","hoi trangbi"->true;
   default->false;
  };
 }
}
