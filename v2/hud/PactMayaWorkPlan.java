package vn.isekai;
import java.util.*;

/** Optional island work order, no currency, items, XP or strength changes.
 * Physical sites use the existing Tân làng landmarks. Server must verify presence. */
record PactMayaWorkPlan(UUID owner,int task,int progress,List<UUID> helpers,List<UUID> contributors,int decoration){
 static final String[] NAMES={"Chăm vườn sau mưa","Sửa lối xưởng","Dấu đèn bến buồm","Chăm đàn vật nuôi","Vụ rau mới","Hạt giống bên thác","Câu cá bến buồm","Hội đèn bên bến"};
 private static final int[][] ROUTES={{4,5,8,6},{4,8,5,6},{4,6,2,8},{4,5,9,4},{4,5,8,4},{4,2,5,4},{4,6,8,4},{4,8,6,4}};
 private static final String[][] ACTIONS={
  {"Nhận việc ở chợ","Tưới luống vườn","Kiểm tra dụng cụ tại xưởng","Báo hoàn thành ở bến"},
  {"Nhận việc ở chợ","Kiểm tra gỗ ở xưởng","Kiểm tra lối vườn","Báo hoàn thành ở bến"},
  {"Hỏi thương nhân ở chợ","Đọc dải phao hướng gió ở bến","Soi họa tiết hốc đá ở thác","Mang mẫu về xưởng"},
  {"Nhận việc ở chợ","Chọn lúa mì làm thức ăn","Kiểm tra máng nước","Báo chăm đàn"},
  {"Nhận việc ở chợ","Chọn hạt gieo","Kiểm tra cà rốt","Giao mẫu rau"},
  {"Hỏi về giống mới","Tìm hạt bên thác","Kiểm tra luống","Ghi sổ giống"},
  {"Nhận việc ở chợ","Chuẩn bị cần câu","Trình mẫu cá tuyết","Báo mẻ cá"},
  {"Nhận việc hội đèn","Chọn đèn ở xưởng","Thắp sáng bến","Khép hội tại chợ"}
 };
 PactMayaWorkPlan{
  if(owner==null||task<0||task>=ROUTES.length||progress<0||progress>4||helpers==null||contributors==null||decoration<-1||decoration>2)throw new IllegalArgumentException("work order");
  helpers=List.copyOf(helpers);contributors=List.copyOf(contributors);
  if(helpers.size()>4||new HashSet<>(helpers).size()!=helpers.size()||helpers.contains(owner)||contributors.size()!=progress||progress<4&&decoration!=-1)throw new IllegalArgumentException("work state");
 }
 static PactMayaWorkPlan begin(UUID owner,int task){return new PactMayaWorkPlan(owner,task,0,List.of(),List.of(),-1);}
 boolean complete(){return progress==4;}
 boolean needsWind(){return task==2&&progress==1;}
 int wind(){return Math.floorMod(owner.hashCode(),4);}
 boolean correctWind(int answer){return needsWind()&&answer==wind();}
 static int suggested(boolean rain,int period){return rain?0:period==3?2:1;}

 int site(){return complete()?-1:ROUTES[task][progress];}
 String action(){return complete()?"Đã hoàn thành":ACTIONS[task][progress];}
 boolean mayHelp(UUID actor){return owner.equals(actor)||helpers.contains(actor);}
 PactMayaWorkPlan step(UUID actor,int physicalSite){
  if(complete()||actor==null||!mayHelp(actor)||physicalSite!=site())return this;
  var done=new ArrayList<>(contributors);done.add(actor);
  return new PactMayaWorkPlan(owner,task,progress+1,helpers,done,decoration);
 }
 PactMayaWorkPlan permission(UUID actor,UUID guest,boolean allow){
  if(!owner.equals(actor)||guest==null||owner.equals(guest)||complete())return this;
  var next=new ArrayList<>(helpers);
  if(allow){if(next.contains(guest)||next.size()>=4)return this;next.add(guest);}else if(!next.remove(guest))return this;
  return new PactMayaWorkPlan(owner,task,progress,next,contributors,decoration);
 }
 PactMayaWorkPlan decorate(UUID actor,int choice){
  return owner.equals(actor)&&complete()&&choice>=-1&&choice<=2?new PactMayaWorkPlan(owner,task,progress,helpers,contributors,choice):this;
 }
 static String ids(List<UUID> ids){return String.join(",",ids.stream().map(UUID::toString).toList());}
 static List<UUID> ids(String raw){if(raw.isEmpty())return List.of();return Arrays.stream(raw.split(",",-1)).map(UUID::fromString).toList();}
 String encode(){return owner+"|"+task+"|"+progress+"|"+ids(helpers)+"|"+ids(contributors)+"|"+decoration;}
 static PactMayaWorkPlan decode(String raw){
  if(raw==null||raw.length()>400)throw new IllegalArgumentException("work order");
  String[] f=raw.split("\\|",-1);
  if(f.length!=6)throw new IllegalArgumentException("work order");
  return new PactMayaWorkPlan(UUID.fromString(f[0]),Integer.parseInt(f[1]),Integer.parseInt(f[2]),ids(f[3]),ids(f[4]),Integer.parseInt(f[5]));
 }
}
