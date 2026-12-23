package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.Isekai.Room;
import static vn.isekai.Pact.*;

// Training only. Freeze the team size and rotation when the first wave starts.
final class PactChallenge {
 static final String[] names={"Sương muối","Hoàng hôn","Trọng lực"};
 static final String[] effects={"slowness","darkness","weakness"};
 static int weekAt(long seconds){return Math.floorDiv(PactSaga.dayAt(seconds)+3,7);}
 static int week(){return weekAt(java.time.Instant.now().getEpochSecond());}
 static void start(Room r,List<ServerPlayer> team,PactAscent.Run run){
  if(PactHeritage.active(r.plan)||!r.training||!r.plan.boss||team.isEmpty()||!team.stream().allMatch(p->n(p,"weekly34")==1))return;
  run.week=week();run.size=team.size();
  for(var p:team)Isekai.say(p,"§6Thử thách tuần • "+names[run.week%3]+" • Hãy về vòng giữa khi cảnh báo.");
 }
 static void pulse(Room r,List<ServerPlayer> team){
  var a=PactAscent.runs.get(r);
  if(a==null||a.week==0||r.phase==0||r.dead>=r.expected)return;
  int t=(r.seconds-30)%18;
  if(t<14&&t!=0)return;
  for(var p:team){
   double dx=p.m_20185_()-r.x-.5,dz=p.m_20189_()-.5;
   boolean safe=dx*dx+dz*dz<=25;
   if(t==0){
    if(!safe)Isekai.fx(p,effects[a.week%3],5,0);
   }else Isekai.bar(p,(safe?"§aAn toàn":"§cVề tâm • 5 ô")+" • "+names[a.week%3]+" "+(18-t)+"s");
  }
 }
 static String group(int size){return size==1?"Đơn":size==2?"Đôi":"3–5";}
 static void win(ServerPlayer p,Room r,PactAscent.Run a){
  if(a.week==0||!r.training||!a.contributed(Isekai.id(p)))return;
  var b=Realm.child(world(p),"weekly34");
  if(b.m_128451_("week")<a.week){
   world(p).m_128473_("weekly34");
   b=Realm.child(world(p),"weekly34");b.m_128405_("week",a.week);
  }
  // A completed previous-week challenge must not rewind the new shared
  // leaderboard, but its earned personal prize is checked independently.
  if(b.m_128451_("week")==a.week){
   String k=group(a.size);
   int depth=r.plan.n,seconds=Math.max(1,r.seconds-30);
   if(depth>b.m_128451_(k)||depth==b.m_128451_(k)&&seconds<b.m_128451_(k+"time")){
    b.m_128405_(k,depth);b.m_128405_(k+"time",seconds);
    b.m_128359_(k+"name",name(p));
   }
  }
  if(n(p,"weeklyPaid34")<a.week){
   set(p,"weeklyPaid34",a.week);
   inc(p,PactAwake.key(a.week%3+1,2),1);
   Isekai.say(p,"§6Thưởng tuần • Ngọc "+PactAwake.GEM[a.week%3+1]+" II");
  }
 }
 static int show(ServerPlayer p,boolean toggle){
  info(p,toggle,line->Isekai.say(p,line));
  return 1;
 }
 static void info(ServerPlayer p,boolean toggle,java.util.function.Consumer<String> reply){
  if(!toggle)for(String g:List.of("Đơn","Đôi","3–5")){
   var records=db(p).root.m_128469_("records34/"+g);
   var line=new StringJoiner(" • ");
   for(String k:List.of("Cứu","Hồi","Sạch"))if(records.m_128451_(k)>0)
    line.add(k+" "+records.m_128461_(k+"name")+" "+records.m_128451_(k));
   if(line.length()>0)reply.accept(g+" • "+line);
  }
  if(toggle)set(p,"weekly34",1-n(p,"weekly34"));
  reply.accept("§b"+names[week()%3]+" • "+(n(p,"weekly34")==1?"Bật":"Tắt")+" • Cả đội bật trước khi luyện boss • "+(n(p,"weeklyPaid34")==week()?"Đã nhận":"Ngọc II"));
  var b=db(p).root.m_128469_("weekly34");
  if(b.m_128451_("week")==week())for(String k:List.of("Đơn","Đôi","3–5"))
   if(b.m_128451_(k)>0)reply.accept(k+" • "+b.m_128461_(k+"name")+" • T"+b.m_128451_(k)+" • "+b.m_128451_(k+"time")+"s");
 }
}
