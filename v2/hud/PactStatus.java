package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.network.PacketDistributor;
import static vn.isekai.Pact.*;

final class PactStatus {
 static final Map<UUID,String> last=new HashMap<>();
 record View(int tab,int expires){}
 static final Map<UUID,View> views=new HashMap<>();
 static void watch(ServerPlayer p,int tab){views.put(p.m_20148_(),new View(tab,Star.sec+9));}
 static boolean watching(ServerPlayer p){
  View v=views.get(p.m_20148_());return v!=null&&Star.sec<=v.expires();
 }
 static final Map<Boolean,List<Mob>> scans=new HashMap<>();
 static int scanTick=-1;
 static int score(ServerPlayer p,String who,String key){
  var board=p.m_20194_().m_129896_();
  var obj=board.m_83477_("i2"+key);
  return obj==null||!board.m_83461_(who,obj)?0:board.m_83471_(who,obj).m_83400_();
 }
 static int personal(ServerPlayer p,String key){return score(p,name(p),key);}
 static String combat(ServerPlayer p){
  boolean maze=p.m_19880_().contains("i2den");
  if(!maze&&!p.m_19880_().contains("i2party"))return "";
  int time=score(p,maze?"#den":"#world",maze?"remain":"limit");
  if(time<=0)return "";
  int room=score(p,"#den","room");
  if(scanTick!=Star.sec){scans.clear();scanTick=Star.sec;}
  if(maze&&score(p,"#den","pause")>0)return "Trại • "+score(p,"#den","pause")+"s • Chọn phúc lợi\n-1";
  if(!p.m_284548_().m_46472_().m_135782_().toString().equals(maze?"i2:maze":"i2:van_may"))return "";
  var foes=scans.computeIfAbsent(maze,k->p.m_284548_().m_6443_(Mob.class,p.m_20191_().m_82400_(maze?50:100),
     m->m.m_6084_()&&m.m_19880_().contains(maze?"i2foe":"i2boss")));
  String title=maze?"Hầm "+room+"/5 • "+foes.size()+" quái":"Tháp • Tầng cá nhân "+personal(p,"floor");
  int pct=-1;
  if(!foes.isEmpty()){
   var boss=Collections.max(foes,Comparator.comparingDouble(Mob::m_21233_));
   pct=Math.round(100*boss.m_21223_()/Math.max(1,boss.m_21233_()));
   title+=" • "+pct+"%";
   if(boss.m_19880_().contains("stellar"))title=boss.m_7755_().getString()+" • "+title;
  }
  if(!maze){
   int stage=score(p,"#world","stage");
   if(stage>=4&&time<=65&&time>=60)title="Sắp tăng tốc • "+title;
   if(stage==5&&time<=35&&time>=30)title="Sắp hồi máu • "+title;
  }
  return (time<=15?"⚠ ":"")+time+"s • "+title+"\n"+pct;
 }
 static String summary(ServerPlayer p){
  String who=role(p)+" Lv"+lv(p)+" • HP "+Math.round(p.m_21223_())+"/"+Math.round(p.m_21233_())+
     " • MP "+n(p,"mana")+" • XP "+p.f_36078_+" • SP "+spare(p);
  String money=personal(p,"coin")+" Tinh sa • "+Star.get(p,"star")+" ★ • "+Isekai.book(p).coin()+" xu • Thư "+(personal(p,"pending")+personal(p,"mail"));
  String market="Giá "+score(p,"#world","bid")+" • "+score(p,"#world","auction")+"s • Mảnh "+personal(p,"shard")+" • Tầng "+personal(p,"floor");
  var effects=new StringJoiner(" • ");
  for(var effect:p.m_21220_())if(effects.length()<120)effects.add(effect.m_19544_().m_19482_().getString()+" "+(effect.m_19557_()+1));
  String battle=combat(p);
  int tab=watching(p)?views.get(p.m_20148_()).tab():-1;
  int bid=score(p,"#world","bid");
  String quote=score(p,"#world","auction")>0?score(p,"#world","lot")+" "+(bid+5):"";
  StringJoiner gear=new StringJoiner("|");
  if(tab==8||tab==16)for(var item:p.m_6168_())if(!item.m_41619_()){
   String text=item.m_41786_().getString().replaceAll("[\\r\\n|]"," ");
   gear.add(text.substring(0,Math.min(100,text.length())));
  }
  return "!"+who+"\n"+money+"\n"+market+"\n"+effects+"\n"+(battle.isEmpty()?"\n-1":battle)+
    "\n"+quote+"\n"+PactNova.status(p)+"\n"+(tab==21?PactMarket.mailbox(p):"")+"\n"+
    (tab==22?PactMarket.history(p):"")+"\n"+gear+"\n"+personal(p,"coin")+"\n"+personal(p,"level")+"\n"+p.m_19879_();
 }
 static void send(ServerPlayer p,boolean force){
  if(PactWire.channel==null||p.f_8906_==null)return;
  String value=summary(p);
  if(!force&&value.equals(last.get(p.m_20148_())))return;
  last.put(p.m_20148_(),value);
  PactWire.channel.send(PacketDistributor.PLAYER.with(()->p),new PactWire.Book(value));
 }
}
