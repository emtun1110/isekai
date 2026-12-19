package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import static vn.isekai.Star.*;
import static vn.isekai.Pact.*;

final class PactHall {
 static final int[] price={0,20,60,120};
 static final String[] stations=list("Bảng hội|Suối sao|Vườn linh thú|Đài viễn chinh");
 static final String[] block=list("cartography_table|lapis_block|moss_block|amethyst_block");
 static final String[] benefit=list("Tiến độ mở rộng|Hồi đầy mana|+3 gắn bó|+3 Sao");
 static final int[] dx={0,-4,4,0},dz={-4,0,0,4};
 static int tier(CompoundTag guild){
  int total=guild.m_128451_("renown64");
  return total>=120?3:total>=60?2:total>=20?1:0;
 }
 static void contribute(ServerPlayer p,int kind){
  if(team(p,true).isEmpty())return;
  var a=group(p,true);
  if(a.m_128451_("site")<16)return;
  int day=PactJourney.day(now());
  if(n(p,"hallDay64")!=day){set(p,"hallDay64",day);set(p,"hallToday64",0);}
  int points=Math.min(20-n(p,"hallToday64"),kind==3?6:kind==4?4:1);
  if(points<=0)return;
  inc(p,"hallToday64",points);PactJourney.count(p,8,points);
  int before=tier(a);world(p);
  a.m_128405_("renown64",Math.min(1000000000,a.m_128451_("renown64")+points));
  int after=tier(a);
  if(after>before)for(var q:all())if(team(p,true).equals(team(q,true)))
   say(q,"§6Đã mở "+stations[after]+" • vào lại /khue nhahoi để dựng");
 }
 static void build(PactPark park,CompoundTag guild){
  for(int k=0;k<=tier(guild);k++){
   int x=dx[k],z=dz[k];
   park.tile(x,1,z,block[k]);
   for(int side:new int[]{-1,1}){
    int a=x+(x==0?side:0),b=z+(z==0?side:0);
    park.tile(a,1,b,"polished_deepslate");
    park.tile(a,2,b,k==2?"flowering_azalea":"sea_lantern");
    if(k==3){park.tile(a,3,b,"quartz_pillar");park.tile(a,4,b,"amethyst_block");}
   }
   if(k==3)park.tile(x,4,z,"sea_lantern");
  }
 }
 static boolean homeIsland(ServerPlayer p,int slot){
  return slot>=16&&Retreat.here(p)&&!team(p,true).isEmpty()&&group(p,true).m_128451_("site")==slot;
 }
 static int station(int slot,int x,int y,int z){
  if(y==PactPark.Y+1)for(int i=0;i<4;i++)
   if(x==PactPark.cx(slot)+dx[i]&&z==16+dz[i])return i;
  return -1;
 }
 static void use(ServerPlayer p,int slot,int i){
  if(!free(p))return;
  if(!homeIsland(p,slot)){say(p,"Đây là đảo của bang khác.");return;}
  if(i<0){panel(p,4);return;}
  if(i==0){panel(p,12);return;}
  if(i>tier(group(p,true))||!idle(p))return;
  String k="station64_"+i;int day=PactJourney.day(now());
  if(n(p,k)==day){say(p,"Hôm nay đã nhận.");return;}
  if(i==1&&(n(p,"base")==0||n(p,"mana")>=100)){say(p,"Chỉ dùng khi thiếu mana và đã chọn nghề.");return;}
  set(p,k,day);
  if(i==1)set(p,"mana",100);
  if(i==2)add(p,"bond",3);
  if(i==3)prize(p,3,stations[i]);else say(p,stations[i]+" • "+benefit[i]);
 }
 static void menu(ServerPlayer p,Map<Integer,Link> l){
  if(team(p,true).isEmpty()){say(p,"Hãy gia nhập bang.");return;}
  var a=group(p,true);
  l.put(10,new Link("Danh vọng "+a.m_128451_("renown64")+" • hôm nay "+(n(p,"hallDay64")==PactJourney.day(now())?n(p,"hallToday64"):0)+"/20","menu 12","gold_ingot"));
  l.put(16,new Link("Đến nhà hội","nhahoi","ender_pearl"));
  for(int i=0;i<4;i++){
   String state=tier(a)<i?"Cần "+price[i]+" điểm":i==0?"Mở":n(p,"station64_"+i)==PactJourney.day(now())?"Đã nhận":"Đã mở";
   l.put(28+2*i,new Link(stations[i]+" • "+benefit[i]+" • "+state,"menu 12",block[i]));
  }
  l.put(49,new Link("Nhấn phải khối giữa mỗi trạm • ngày mới 00h VN","menu 12","clock"));
 }
 static final String[] skills64=list("Nghỉ ngơi|Hộ chủ|Tiếp sức|Dẫn đường");
 static boolean following(ServerPlayer p){
  var w=Menagerie.followers.get(id(p));return w!=null&&w.m_6084_()&&near(p,w,12);
 }
 static void petMenu(ServerPlayer p,Map<Integer,Link> l){
  int stage=Math.max(0,Math.min(4,get(p,"step")));
  l.put(13,new Link(pets[stage]+" • "+get(p,"bond")+" gắn bó • "+(following(p)?"Đang theo":"Chưa gọi"),"menu 11","bone"));
  for(int i=0;i<4;i++)l.put(19+2*i,new Link((n(p,"mode64")==i?"✓ ":"")+skills64[i],"linh "+i,list("barrier|shield|glowstone_dust|compass")[i]));
  l.put(37,new Link("Đổi, hiện hoặc ẩn tinh linh","tinhlinh","lead"));
  l.put(39,new Link("Tiến hóa • /sao pet","tienhoa","nether_star"));
  l.put(41,new Link("Dùng kỹ năng • "+Math.max(0,n(p,"petReady64")-now())+"s","goi","blaze_powder"));
  l.put(49,new Link("Tự động • "+(n(p,"auto64")==1?"Bật":"Tắt"),"tudong","clock"));
 }
 static boolean trigger(ServerPlayer p,boolean manual){
  int k=n(p,"mode64"),stage=Math.max(0,Math.min(4,get(p,"step")));
  if(!free(p)||k<1||k>3||games.containsKey(id(p))||!(open(p)||runs.containsKey(id(p)))||!following(p)){
   if(manual)say(p,"Bật tinh linh, chọn chế độ và đứng tại thế giới chính hoặc Raid.");
   return false;
  }
  int time=now();
  if(n(p,"petReady64")>time){if(manual)say(p,"Linh thú hồi "+(n(p,"petReady64")-time)+"s");return false;}
  if(k==1&&p.m_21223_()>=p.m_21233_()*(manual?1:.6f)||k==2&&(n(p,"base")==0||n(p,"mana")>=(manual?100:45))){
   if(manual)say(p,"Chưa cần hồi phục hoặc chưa chọn nghề.");return false;
  }
  if(k==3){
   var mobs=targets(p,12);
   if(mobs.isEmpty()){if(manual)say(p,"Không có quái gần.");return false;}
   for(var m:mobs.stream().limit(2+stage).toList())debuff(m,"glowing",6+stage,0);
   fx(p,"speed",6+stage);
  }
  if(k==1)PactFlow.heal(p,p,3+stage);
  if(k==2)PactFlow.restore(p,10+4*stage);
  set(p,"petReady64",time+35-stage*2);PactJourney.count(p,10,1);
  Isekai.bar(p,"✦ "+skills64[k]+" • "+pets[stage]);return true;
 }
}
