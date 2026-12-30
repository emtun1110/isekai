package vn.isekai;

import java.math.BigInteger;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.Isekai.Room;

/** Display-only snapshot of the same director, stage and reward plan used by the server. */
final class PactTowerView {
 private PactTowerView(){}
 static final int FIELD=30,MAX=512,MAX_SCHEDULE=4800,SCHEMA=3;
 static final BigInteger FIVE=BigInteger.valueOf(5);
 static final String PREVIEW="@towerPreview3",RISK="@towerRisk3";
 record View(String floor,String zone,String objective,String danger,String bossFloor,String boss,
             int phase,int waves,int risk,String progress,String reward,String riskReward,String state,String schedule) {
  boolean active(){return !state.equals("Ngoài phòng tháp");}
  boolean riskAvailable(){return risk==1;}
 }
 static BigInteger nextBoss(BigInteger depth){
  BigInteger r=depth.mod(FIVE);return r.signum()==0?depth:depth.add(FIVE.subtract(r));
 }
 static String bounded(String s){
  if(s==null)return "";
  var clean=s.replaceAll("§.","").replace('|','·').replace('\n',' ').replace('\r',' ').replace('\t',' ').strip();
  return clean.length()>MAX?clean.substring(0,MAX-1)+"…":clean;
 }
 static String wire(View f){
  return String.join("|",""+SCHEMA,bounded(f.floor),bounded(f.zone),bounded(f.objective),bounded(f.danger),bounded(f.bossFloor),bounded(f.boss),
   ""+f.phase,""+f.waves,""+f.risk,bounded(f.progress),bounded(f.reward),bounded(f.riskReward),bounded(f.state),f.schedule);
 }
 static View decode(String raw){
  if(raw==null||raw.length()>14*(MAX+2)+MAX_SCHEDULE)return null;
  var a=raw.split("\\|",-1);
  if(a.length!=15||!a[0].equals(""+SCHEMA))return null;
  for(int i=0;i<a.length;i++)if(a[i].length()>(i==14?MAX_SCHEDULE:MAX)||a[i].chars().anyMatch(c->c<32))return null;
  if(a[1].isBlank()||a[2].isBlank()||a[3].isBlank()||a[5].isBlank()||a[6].isBlank()||
     !a[7].matches("[0-9]{1,2}")||!a[8].matches("[0-9]{1,2}")||!a[9].matches("[0-3]"))return null;
  int phase=Integer.parseInt(a[7]),waves=Integer.parseInt(a[8]),risk=Integer.parseInt(a[9]);
  if(waves<1||phase>waves||a[13].isBlank())return null;
  String[] route=a[14].split("¦",-1);if(route.length!=waves)return null;
  for(int i=0;i<waves;i++)if(!route[i].startsWith("Đợt "+(i+1)+": "))return null;
  return new View(a[1],a[2],a[3],a[4],a[5],a[6],phase,waves,risk,a[10],a[11],a[12],a[13],a[14]);
 }
 static View profile(String[] data){return data!=null&&data.length>FIELD?decode(data[FIELD]):null;}
 static String summary(View v){return v==null?"Đang lấy dự báo tháp…":
    "T"+v.floor+" • "+v.zone+" • "+v.objective;}
 static String detail(View v){
  if(v==null)return "Đang chờ dữ liệu máy chủ…\nMở lại mục Tháp nếu chưa có phản hồi.";
  var lines=new ArrayList<>(List.of(
   "TẦNG "+v.floor+" • "+v.zone,
   "Trạng thái: "+v.state+(v.phase>0?" • Đợt "+v.phase+"/"+v.waves:" • "+v.waves+" đợt"),
   "Mục tiêu: "+v.objective,
   "Tiến độ: "+v.progress,
   "Nguy hiểm: "+v.danger,
   "Boss T"+v.bossFloor+": "+v.boss,
   "Thưởng cơ bản: "+v.reward,
   "Liều lĩnh: "+riskLabel(v.risk),
   v.riskReward.isBlank()?"Không bắt buộc chọn Liều lĩnh.":v.riskReward,
   "Phần thưởng thực tế theo đóng góp, chế độ và kết quả; biên nhận chỉ trao một lần."));
  if(!v.schedule.isBlank()){
   lines.add("LỘ TRÌNH CÁC ĐỢT");
   lines.addAll(Arrays.asList(v.schedule.split("¦",-1)));
  }
  return String.join("\n",lines);
 }
 static String riskLabel(int value){
  return switch(value){case 1->"Có thể chọn, không bắt buộc";case 2->"Đang áp dụng Liều lĩnh";case 3->"Chỉ chọn ngoài phòng và đủ điều kiện";default->"Mở khóa sau tầng 500";};
 }
 static String reward(Stage stage,boolean training,boolean first){
  return (training||!first?"Luyện / hỗ trợ • ":"")+
   (training||!first?Math.max(1,stage.coins(false)/4):stage.coins(false))+" xu gốc • "+(training||!first?stage.xp()/4:stage.xp())+" EXP cơ bản • "+
   (training||!first?2:stage.light())+" ánh sao gốc"+
   (stage.boss&&!training&&first?" • kiện trang bị (cơ hội thêm) • "+(1+Math.min(5,stage.n/100)+(stage.risk?2:0)+(stage.local%25==0?2:0))+" mảnh rèn"+
      (stage.local%25==0?" • rương mốc +"+(25+Math.min(500,stage.n)/2)+" xu":""):training?" • quà luyện theo điều kiện":"");
 }
 static boolean treasureScheduled(Stage stage,boolean training,int from){
  if(training)return false;
  for(int i=Math.max(1,from);i<=stage.waves;i++)
   if(TowerDirector.preview(stage.depth,i,stage.waves,stage.boss,false).objective().family()==TowerDirector.Family.TREASURE)return true;
  return false;
 }
 static String specialOffer(Stage stage,boolean training,boolean first,boolean earned,boolean possible){
  if(training||!first||!earned&&!possible)return "";
  String grade=switch(TowerSpecialReward.key(stage.n)){case "grade_iii"->"III";case "grade_ii"->"II";default->"I";};
  return " • Rương đặc biệt "+grade+" (1/tầng, "+(earned?"đã nhặt ấn":"nhặt ấn + đóng góp")+", thắng lần đầu)";
 }
 static boolean reserveBlocked(ServerPlayer p){
  return Pact.db(p).root.m_128469_(PactCheckpoint.owner(Isekai.id(p))).m_128441_(PactCheckpoint.RESERVE);
 }
 static String checkpointKey(Stage stage,boolean solo){
  return (stage.n>500?"sky2/":"")+stage.depth+"/"+stage.red+"/"+stage.risk+(solo?"/solo":"/team");
 }
 static int savedRound(net.minecraft.nbt.CompoundTag owner,Stage stage,boolean solo){
  var t=owner.m_128469_(checkpointKey(stage,solo));
  if(stage.n>500&&PactCheckpoint.expired(t.m_128451_("minute"),PactCheckpoint.minute()))return 0;
  int round=t.m_128451_("round");return round>0&&round<stage.waves?round:0;
 }
 static String checkpointSummary(ServerPlayer p,Stage stage,Room room){
  UUID id=Isekai.id(p);
  var owner=Pact.db(p).root.m_128469_(PactCheckpoint.owner(id));
  var rows=new ArrayList<String>();
  if(room!=null&&!room.training){
   String mode=room.solo?"Solo":"Tổ đội";
   rows.add(mode+" • lượt đang chạy, đợt "+Math.max(0,room.phase)+"/"+stage.waves);
   int round=savedRound(owner,stage,room.solo);
   if(round>0)rows.add("Mốc đã lưu: vào lại từ đợt "+(round+1)+" theo đúng chế độ");
   var seat=PactReturn.away.get(id);
   if(seat!=null&&seat.room()==room&&PactReturn.eligible(room,id)&&PactRoomSession.game().rooms.get(room.id)==room)
    rows.add("Ghế hiện tại còn "+seat.seconds()+"s; quay lại tự động theo luật cũ");
   else if(room.phase>0)rows.add("Mất kết nối giữa trận: ghế giữ tối đa 5 phút nếu lượt còn");
  }else if(room==null){
   for(boolean solo:new boolean[]{true,false}){
    for(int variant=0;variant<3;variant++){
     if(variant==2&&stage.n<=500)continue;
     var candidate=variant==0?stage:new Stage(stage.depth,true,variant==2);
     int round=savedRound(owner,candidate,solo);
     if(round>0)rows.add((solo?"Solo":"Tổ đội")+(variant==2?" Liều lĩnh":variant==1?" Cổng đỏ":" thường")+": từ đợt "+(round+1));
    }
   }
   if(rows.isEmpty()){
    boolean legacy=Pact.d(p).m_128441_("floor320")||Pact.d(p).m_128441_("boss330");
    rows.add(legacy?"Có mốc cũ cần máy chủ đối chiếu chế độ":"Chưa có mốc hoàn thành đợt cho tầng kế");
   }else rows.add("Không dùng mốc Solo cho Tổ đội hoặc ngược lại");
  }else rows.add("Luyện boss không lưu mốc tiến tầng");
  var queue=PactCheckpoint.queue(owner);
  if(queue==null)rows.add("Thư thắng tầng cần đối soát");
  else{
   int pending=queue.size()+(owner.m_128441_(PactCheckpoint.RESERVE)?1:0)+(!owner.m_128461_("ticket").isEmpty()?1:0);
   if(pending>0)rows.add("Thư thắng tầng chờ: "+pending+(owner.m_128441_(PactCheckpoint.RESERVE)?" • nhận thư trước khi vào tầng mới":""));
  }
  return String.join(" • ",rows);
 }
 static View server(ServerPlayer p){
  Room r=PactEncounter.room(p);
  var j=Isekai.book(p);
  Stage stage=r==null?new Stage(j.next(),false,false):r.plan;
  boolean training=r!=null&&r.training;
  int phase=r==null?0:r.phase;
  int wave=Math.max(1,Math.min(stage.waves,phase==0?1:phase));
  var e=TowerDirector.preview(stage.depth,wave,stage.waves,stage.boss,training);
  if(r!=null&&phase>0){var current=PactSky.current(r);if(current!=null)e=current;}
  var objective=e.objective();
  String objectiveName=objective.name()+" • "+objective.goal();
  BigInteger bossFloor=nextBoss(stage.depth);
  String forecast=PactTowerVariety.forecast(bossFloor);
  if(forecast==null||forecast.isBlank())forecast="Boss ở mốc 5 tầng";
  if(stage.bossWave(wave))objectiveName="Hạ boss • "+forecast;
  StringJoiner schedule=new StringJoiner("¦");
  for(int i=1;i<=stage.waves;i++){
   var wavePlan=TowerDirector.preview(stage.depth,i,stage.waves,stage.boss,training);
   String row=stage.bossWave(i)?"Boss • "+forecast:wavePlan.objective().name()+" • "+wavePlan.objective().goal();
   schedule.add("Đợt "+i+": "+bounded(row).replace('¦','·'));
  }
  String danger=Objects.toString(e.zone().hazard(),"");
  if(danger.isBlank())danger="Theo cảnh báo trong phòng";
  if(stage.risk)danger="Liều lĩnh • "+danger;
  else if(stage.red)danger="Cổng đỏ • "+danger;
  else if(r==null&&stage.n>=15)danger+=" • Có thể gặp cổng đỏ";
  String progress;
  if(r==null)progress="Chưa vào tháp • dự báo đợt đầu";
  else if(phase==0)progress="Chuẩn bị "+Math.max(0,30-r.seconds)+"s";
  else if(r.chief!=null){
   progress=PactEncounter.hud(r);
   if(progress.isBlank())progress="Boss đang xuất hiện";
  }else{
   var run=PactAscent.runs.get(r);
   progress=run!=null&&run.rest>0?"Nghỉ "+run.rest+"s":progress(r,false);
   if(progress==null||progress.isBlank())progress=Math.max(0,r.expected-r.dead)+" quái còn lại";
  }
  if(r==null)progress+=" • "+PactSideTrial.personal(p);
  else if(PactFrontier.map(r).side!=null&&PactSideTrial.geometry(p.m_284548_(),r,PactFrontier.map(r)))
   progress+=" • "+PactSideTrial.hint(PactFrontier.map(r).side);
  progress+=" • "+checkpointSummary(p,stage,r);
  boolean first=j.next().equals(stage.depth);
  boolean earned=r!=null&&PactVictory.treasure(r,Isekai.id(p));
  boolean possible=treasureScheduled(stage,training,phase==0?1:phase);
  String special=specialOffer(stage,training,first,earned,possible);
  boolean unlocked=j.depth().compareTo(Stage.END)>=0;
  boolean reserve=reserveBlocked(p);
  boolean eligible=r==null&&unlocked&&eligible(p);
  int risk=stage.risk?2:!unlocked?0:eligible?1:3;
  String riskReward="";
  if(risk==1){Stage hard=new Stage(j.next(),false,true);riskReward="Nếu chọn: "+hard.waves+" đợt • "+reward(hard,false,true)+specialOffer(hard,false,true,false,treasureScheduled(hard,false,1))+" • khó hơn, không thu phí vào.";}
  else if(risk==2)riskReward="Đang chọn phần thưởng Liều lĩnh.";
  else if(reserve)riskReward="Thư thắng tầng chưa xử lý • Nhận thư trước khi vào tầng mới.";
  return new View(Journey.fmt(stage.depth),e.zone().name(),objectiveName,danger,Journey.fmt(bossFloor),forecast,
   phase,stage.waves,risk,progress,reward(stage,training,first)+special,riskReward,
   r==null?"Ngoài phòng tháp":training?"Luyện boss":phase==0?"Chuẩn bị trong phòng":"Đang chiến đấu",schedule.toString());
 }
 static boolean eligible(ServerPlayer p){
  var server=p.m_20194_();
  return server!=null&&!reserveBlocked(p)&&p.m_6084_()&&Retreat.player(p)&&p.m_284548_()==server.m_129783_()&&
   Isekai.val(p,"inside")==0&&Isekai.val(p,"race")>0&&Isekai.val(p,"job")>0&&Isekai.val(p,"battle")==0&&
   !p.m_20159_()&&!p.m_20160_()&&!p.m_5803_()&&p.m_20096_()&&p.f_36096_==p.f_36095_&&
   p.m_284548_().m_46791_()!=net.minecraft.world.Difficulty.PEACEFUL&&Isekai.tower(server)!=null&&
   Retreat.safe(p.m_284548_(),p.m_146903_(),p.m_146904_(),p.m_146907_());
 }
 static String progress(Room r,boolean compact){
  String result=PactSky.progressText(r);
  if(result==null||result.isBlank())result="";
  if(compact){
   var current=PactSky.current(r);
   if(current!=null)result=result.replace(" • "+current.objective().goal()+" • "," • ");
  }
  if(r.expected>0)result+=(result.isEmpty()?"":" • ")+Math.max(0,r.expected-r.dead)+" quái";
  return result;
 }
 static String hud(Room r){
  String floor="T"+Journey.fmt(r.plan.depth);
  if(r.phase==0)return floor+" • Chuẩn bị "+Math.max(0,30-r.seconds)+"s";
  String prefix=floor+" • Đợt "+r.phase+"/"+r.plan.waves+" • ";
  var run=PactAscent.runs.get(r);
  if(run!=null&&run.rest>0)return prefix+"Nghỉ "+run.rest+"s";
  String objective=progress(r,true);
  return prefix+(objective==null||objective.isBlank()?Math.max(0,r.expected-r.dead)+" quái":objective);
 }
}
