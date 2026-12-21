package vn.isekai;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.Isekai.Room;

// The world owns the record, including while its owner is disconnected.
final class PactCheckpoint {
 static String key(Room r){return PactAscent.key(r)+(r.solo?"/solo":"/team");}
 static String owner(UUID id){return "ascent34/"+id;}
 static int minute(){return (int)(System.currentTimeMillis()/60000L);}
 static boolean expired(int stamp,int now){return stamp>0&&now-stamp>=72*60;}
 static CompoundTag read(ServerPlayer p,UUID id,Room r){
  var t=Pact.db(p).root.m_128469_(owner(id)).m_128469_(key(r));
  if(r.plan.n>500&&expired(t.m_128451_("minute"),minute()))return new CompoundTag();
  return t;
 }
 static CompoundTag write(ServerPlayer p,UUID id,Room r){
  return Realm.child(Realm.child(Pact.world(p),owner(id)),key(r));
 }
 static int value(ServerPlayer p,Room r,String field){
  if(r.training)return 0;
  var t=read(p,Isekai.id(p),r);
  if(t.m_128441_("round"))return t.m_128451_(field);
  boolean boss=field.equals("phase");
  return PactAscent.key(r).equals(Pact.d(p).m_128461_(boss?"boss330":"floor320"))?
    Pact.n(p,field+(boss?"330":"320")):0;
 }
 static void migrate(ServerPlayer p,Room r){
  if(r.training)return;
  String k=PactAscent.key(r);
  boolean wave=k.equals(Pact.d(p).m_128461_("floor320"));
  boolean boss=k.equals(Pact.d(p).m_128461_("boss330"));
  if(!wave&&!boss)return;
  int round=PactAscent.saved(p,r),phase=PactEncounter.saved(p,r),time=value(p,r,"elapsed");
  var t=write(p,Isekai.id(p),r);
  t.m_128405_("round",round);t.m_128405_("phase",phase);t.m_128405_("elapsed",time);
  if(wave)Pact.d(p).m_128473_("floor320");
  if(boss)Pact.d(p).m_128473_("boss330");
 }
 static void save(ServerPlayer ref,UUID id,Room r,int round,int phase){
  if(r.training)return;
  var old=read(ref,id,r);
  if(round<=old.m_128451_("round")&&phase<=Math.max(1,old.m_128451_("phase")))return;
  if(r.plan.n>500&&!old.m_128441_("round"))clear(ref,id,r);
  var t=write(ref,id,r);
  if(r.plan.n>500)t.m_128405_("minute",minute());
  t.m_128405_("round",Math.max(round,t.m_128451_("round")));
  t.m_128405_("phase",Math.max(phase,t.m_128451_("phase")));
  t.m_128405_("elapsed",Math.min(1000000,Math.max(0,PactAscent.elapsed(r)-31)));
 }
 static void clear(ServerPlayer ref,UUID id,Room r){
  Realm.child(Pact.world(ref),owner(id)).m_128473_(key(r));
 }
 static void markGuild(ServerPlayer ref,Iterable<UUID> party,String ticket,String guild){
  var root=Pact.world(ref);
  for(var uid:party){
   var t=root.m_128469_(owner(uid));
   if(ticket.equals(t.m_128461_("ticket"))&&guild.equals(t.m_128461_("guild113")))t.m_128473_("guild113");
  }
 }
 static void mail(ServerPlayer ref,UUID id,Room r,String ticket){
  var t=Realm.child(Pact.world(ref),owner(id));
  t.m_128405_("red",r.plan.red?1:0);
  t.m_128405_("risk",r.plan.risk?1:0);
  var map=PactFrontier.map(r);
  String guild=Pact.world(ref).m_128461_("g"+id);
  t.m_128359_("guild113",map.credited.contains(guild)?"":guild);
  t.m_128405_("season113",PactSaga.season());
  t.m_128359_("party113",String.join(",",r.party.stream().map(UUID::toString).toList()));
  t.m_128405_("special012",map.visited.contains(id)?map.kind:0);
  t.m_128359_("ticket",ticket);t.m_128359_("depth",r.plan.depth.toString());
 }
 static void claim(ServerPlayer p){
  var t=Pact.db(p).root.m_128469_(owner(Isekai.id(p)));
  String ticket=t.m_128461_("ticket");
  if(ticket.isEmpty())return;
  if(!ticket.equals(Pact.d(p).m_128461_("paid34"))){
   var st=new Stage(new java.math.BigInteger(t.m_128461_("depth")),t.m_128451_("red")==1,t.m_128451_("risk")==1);
   var book=Isekai.book(p);
   // A replay earns support rates and can never move a character past a missing floor.
   boolean next=book.next().equals(st.depth);
   int relic=Relics.load(p).top();
   int coins=(int)Math.floor(st.coins(Isekai.val(p,"race")==1)*(1.0+book.income()+Isekai.armor(p,3)*.02));
   if(relic>=2)coins+=coins/50;
   if(!next)coins=Math.max(1,coins/4);
   int xp=next?st.xp():st.xp()/4;
   Pact.d(p).m_128359_("paid34",ticket);
   if(next){book.advance(st.depth);Isekai.set(p,"gate",0);}
   book.add("coin",coins);
   book.add("starlight",next?st.light()+(relic>=5?2:0):2);
   boolean earned=PactFrontier.award(p,st,true,t.m_128451_("special012"));
   String guild=t.m_128461_("guild113");
   if(earned&&next&&st.boss&&!guild.isEmpty()&&guild.equals(Pact.team(p,true))&&t.m_128451_("season113")==PactSaga.season()){
    PactSaga.guild(p);
    markGuild(p,t.m_128461_("party113").isEmpty()?java.util.List.of():java.util.Arrays.stream(t.m_128461_("party113").split(",")).map(UUID::fromString).toList(),ticket,guild);
   }
   PactAwake.loot(p,st);
   Isekai.xp(p,xp);
   Isekai.say(p,"§a"+(next?"Vượt tầng ":"Hỗ trợ tầng ")+st.depth+" • +"+coins+" xu • +"+xp+" EXP");
   Isekai.say(p,"§bĐội đã thắng khi bạn mất mạng • Đã nhận chiến lợi phẩm boss.");
  }
  Pact.world(p);t.m_128473_("guild113");t.m_128473_("season113");t.m_128473_("party113");t.m_128473_("special012");t.m_128473_("ticket");t.m_128473_("depth");t.m_128473_("red");t.m_128473_("risk");
 }
}
