package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import static vn.isekai.Star.*;
import static vn.isekai.Pact.*;

final class PactSearch {
 static final String[] interests=list("Tự do|Raid|Hợp đồng|Minigame|Săn quái");
 record Ad(String team,int interest,int until){}
 record Request(UUID owner,String team,int until){}
 static final Map<UUID,Ad> ads=new LinkedHashMap<>();
 static final Map<UUID,Request> requests=new LinkedHashMap<>();
 static boolean eligible(ServerPlayer p,Ad a){
  return p!=null&&a!=null&&a.until>now()&&a.team.equals(team(p,false))&&leader(p,false)&&members(group(p,false)).length<6;
 }
 static void clear(UUID u){
  ads.remove(u);requests.remove(u);requests.values().removeIf(r->r.owner.equals(u));
 }
 static void prune(){
  ads.entrySet().removeIf(e->!eligible(find(e.getKey()),e.getValue()));
  requests.entrySet().removeIf(e->{
   var q=find(e.getKey());var r=e.getValue();var a=ads.get(r.owner);
   return q==null||!team(q,false).isEmpty()||a==null||!a.team.equals(r.team)||r.until<=now();
  });
 }
 static void post(ServerPlayer p,int i){
  if(i==0){clear(id(p));say(p,"Đã rút tin và yêu cầu.");return;}
  if(i<1||i>5||!idle(p)||!leader(p,false)||members(group(p,false)).length>=6){
   say(p,"Cần là đội trưởng, rảnh và còn chỗ. Lập đội bằng /khue doi tao.");return;
  }
  ads.put(id(p),new Ad(team(p,false),i-1,now()+600));say(p,"Đã đăng tuyển 10 phút • "+interests[i-1]);
 }
 static void apply(ServerPlayer p,ServerPlayer owner){
  if(owner==null||!team(p,false).isEmpty()||!idle(p)){say(p,"Cần rảnh và chưa có đội.");return;}
  var a=ads.get(id(owner));if(!eligible(owner,a)){say(p,"Tin đã hết hạn hoặc đội đầy.");return;}
  var old=requests.get(id(p));
  if(old!=null&&old.until>now()+50){say(p,"Chờ 10 giây giữa hai lần xin.");return;}
  requests.put(id(p),new Request(id(owner),a.team,now()+60));
  say(owner,name(p)+" • "+role(p)+" Lv"+lv(p)+" xin tham gia. /khue duyet "+name(p));
  say(p,"Chờ đội trưởng mời, rồi nhấn P → Nhận lời.");
 }
 static void approve(ServerPlayer p,ServerPlayer q){
  var r=q==null?null:requests.get(id(q));
  if(r==null||r.until<=now()||!r.owner.equals(id(p))||!r.team.equals(team(p,false))||
     !eligible(p,ads.get(id(p)))||!team(q,false).isEmpty()||!idle(p)){
   say(p,"Yêu cầu không còn hợp lệ hoặc bạn đang bận.");return;
  }
  social(p,"moi",q,false,"");requests.remove(id(q));
 }
 static void menu(ServerPlayer p,Map<Integer,Link> l,int filter){
  prune();
  l.put(9,new Link("Lập đội","doi tao","emerald"));
  for(int i=1;i<=5;i++)l.put(9+i,new Link("Đăng tuyển • "+interests[i-1],"tuyen "+i,"paper"));
  l.put(15,new Link("Rút tin / đơn","tuyen 0","barrier"));
  l.put(16,new Link("Nhận lời mời","doi nhan","lime_dye"));
  l.put(17,new Link("Tất cả","menu 9","compass"));
  int index=18;
  for(var e:ads.entrySet()){
   if(index>=36)break;
   var a=e.getValue();if(filter>=0&&a.interest!=filter)continue;
   var q=find(e.getKey());
   l.put(index++,new Link(interests[a.interest]+" • "+name(q)+" "+role(q)+" Lv"+lv(q)+" • "+members(group(q,false)).length+"/6","xin "+name(q),"player_head"));
  }
  index=36;
  for(var e:requests.entrySet())if(e.getValue().owner.equals(id(p))&&index<45){
   var q=find(e.getKey());
   l.put(index++,new Link("Mời "+name(q)+" • "+role(q)+" Lv"+lv(q),"duyet "+name(q),"golden_helmet"));
  }
  for(int i=0;i<5;i++)l.put(46+i,new Link("Lọc • "+interests[i],"menu "+(13+i),"book"));
  l.put(53,new Link("Làm mới","menu 9","clock"));
 }
}
