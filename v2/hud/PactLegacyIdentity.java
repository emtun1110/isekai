package vn.isekai;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.Objective;

// Legacy scoreboard ownership predates UUID-keyed Journey/Pact data.
final class PactLegacyIdentity {
 private static final String AUTH="legacyNameAuth0320", CONFLICT="legacyNameConflict0320", REVIEW="legacyNameReview0320";
 // Exact persistent personal objectives from the published datapack, including
 // currencies, progression, paid escrow/mail and all 184 actual queue rows.
 // Deliberately exclude computed wear/power, cooldowns, maze state, random/
 // scratch scores, globals, vanilla stat criteria, trigger and unknown objectives.
 private static final String PERSISTENT="""
   coin tier plus rune roll floor spec pet land jobs side castle glory best season story tower
   class path rank ga gb gc gd child1 child2 gen shard clears held mail pending
   qcrystal qgem qbrick qstone qlight qapple qpearl qtrade qblade0_0 qblade0_1 qblade0_2 qblade0_3 qblade1_0
   qblade1_1 qblade1_2 qblade1_3 qblade2_0 qblade2_1 qblade2_2 qblade2_3 qblade3_0 qblade3_1 qblade3_2 qblade3_3
   qblade4_0 qblade4_1 qblade4_2 qblade4_3 qblade5_0 qblade5_1 qblade5_2 qblade5_3 qblade6_0 qblade6_1 qblade6_2
   qblade6_3 qblade7_0 qblade7_1 qblade7_2 qblade7_3 qarmor00 qarmor01 qarmor02 qarmor03 qarmor10 qarmor11
   qarmor12 qarmor13 qforge0 qforge1 qforge2 qforge3 qforge4 qforge5 qforge6 qforge7 qforge8 qforge9 qforge10
   qforge11 qforge12 qforge13 qforge14 qforge15 qforge16 qforge17 qforge18 qforge19 qforge20 qforge21 qforge22
   qforge23 qforge24 qforge25 qforge26 qforge27 qforge28 qforge29 qforge30 qforge31 qforge32 qforge33 qforge34
   qforge35 qforge36 qforge37 qforge38 qforge39 qforge40 qforge41 qforge42 qforge43 qforge44 qforge45 qforge46
   qforge47 qshop0 qshop1 qshop2 qshop3 qshop4 qshop5 qshop6 qshop7 qshop8 qshop9 qshop10 qshop11 qshop12 qshop13
   qshop14 qshop15 qshop16 qshop17 qshop18 qshop19 qshop22 qshop23 qshop24 qshop25 qshop26 qshop27 qshop28
   qshop29 qshop30 qshop31 qshop32 qshop33 qshop34 qshop35 qshop36 qshop37 qshop38 qshop39 qshop40 qshop41
   qshop42 qshop43 qshop44 qshop45 qshop46 qshop47 qshop48 qshop49 qshop50 qshop51 qshop52 qshop53 qshop54
   qshop55 qshop56 qshop57 qshop58 qshop59 qshop60 qshop61 qshop62 qshop63 qshop64 qshop65 qshop66 qshop67
   qshop68 qshop69 qshop70 qshop71 qshop72 qshop73 qshop74 qshop75 qshop76 qshop77 qshop78 qshop79 qshop80
   qshop81 qshop82 qshop83 qshop84 qshop85 qshop86 qshop87 qshop88 qshop89
   """;
 static final List<String> KEYS=PERSISTENT.lines().flatMap(line->Arrays.stream(line.trim().split(" "))).filter(key->!key.isEmpty()).toList();
 private static String lower(String name){return name.toLowerCase(Locale.ROOT);}
 private static boolean username(String name){return name.matches("[A-Za-z0-9_]{1,16}");}
 private static boolean otherOwner(CompoundTag w,String name,String uid){
  String mapped=w.m_128461_("id"+lower(name));
  if(!mapped.isEmpty()&&!mapped.equals(uid))return true;
  // A reused old username can leave a competing UUID -> name record even
  // if a newer reverse mapping obscures the conflict.
  for(String k:w.m_128431_()){
   if(k.startsWith("user")&&!k.equals("user"+uid)&&w.m_128461_(k).equalsIgnoreCase(name)){
    try{UUID.fromString(k.substring(4));return true;}catch(IllegalArgumentException ignored){}
   }
  }
  return w.m_128469_(CONFLICT).m_128441_(lower(name));
 }
 private static void diagnose(ServerPlayer p,CompoundTag w,String old,String now,String reason){
  var cases=Realm.child(w,REVIEW);
  var entry=Realm.child(Realm.child(cases,Pact.uuid(p)),old+"->"+now);
  if(!entry.m_128461_("old").equals(old)||!entry.m_128461_("new").equals(now)||!entry.m_128461_("reason").equals(reason)){
   entry.m_128359_("old",old);entry.m_128359_("new",now);entry.m_128359_("reason",reason);
   com.mojang.logging.LogUtils.getLogger().warn("ISEKAI legacy name data retained for admin review owner={} prior={} current={} reason={}",Pact.uuid(p),old,now,reason);
  }
  Isekai.say(p,"§eDữ liệu tên cũ cần quản trị viên kiểm tra • Không tự gộp tinh sa/thư.");
 }
 private static void priorAliases(ServerPlayer p,CompoundTag w,String uid,String now){
  var board=p.m_20194_().m_129896_();
  var aliases=new HashSet<String>();
  for(String key:w.m_128431_())if(key.startsWith("id")&&!key.equals("id"+lower(now))&&uid.equals(w.m_128461_(key)))
   aliases.add(key.substring(2));
  if(aliases.isEmpty())return;
  for(String holder:board.m_83482_()){
   if(!username(holder)||!aliases.contains(lower(holder)))continue;
   boolean nonzero=false;
   for(String key:KEYS){
    var obj=board.m_83477_("i2"+key);
    if(obj!=null&&obj.m_83321_().m_83620_().equals("dummy")&&board.m_83461_(holder,obj)&&board.m_83471_(holder,obj).m_83400_()!=0){nonzero=true;break;}
   }
   if(nonzero){diagnose(p,w,holder,now,"historical alias lacks prior exact reciprocal name");return;}
  }
 }
 record Move(Objective objective,int value){}
 private static String move(ServerPlayer p,String old,String now){
  var board=p.m_20194_().m_129896_();
  var moves=new ArrayList<Move>();
  boolean collision=false;
  for(String key:KEYS){
   var objective=board.m_83477_("i2"+key);
   if(objective==null||!objective.m_83321_().m_83620_().equals("dummy"))continue;
   boolean source=board.m_83461_(old,objective),dest=board.m_83461_(now,objective);
   if(!source){if(dest)collision=true;continue;}
   int value=board.m_83471_(old,objective).m_83400_();
   if(dest&&board.m_83471_(now,objective).m_83400_()!=value)collision=true;
   moves.add(new Move(objective,value));
  }
  if(moves.isEmpty())return "";
  // Do not merge unrelated rows, even if only a single paid queue conflicts.
  // Exact destination copies are safe/idempotent, never added to the source.
  if(collision)return "destination legacy score collision";
  for(var m:moves)board.m_83471_(now,m.objective()).m_83402_(m.value());
  for(var m:moves)board.m_83479_(old,m.objective());
  return "";
 }
 static void login(ServerPlayer p,CompoundTag w){
  String uid=Pact.uuid(p),now=Pact.name(p),old=w.m_128461_("user"+uid);
  boolean authenticated=p.m_20194_().m_129797_()&&Isekai.id(p).version()==4;
  var proof=Realm.child(w,AUTH);
  boolean currentConflict=otherOwner(w,now,uid);
  if(currentConflict){
   Realm.child(w,CONFLICT).m_128359_(lower(now),uid);
   diagnose(p,w,old,now,"name associated with another UUID");
  }else if(!old.isEmpty()&&!old.equals(now)){
   String reason="";
   // 0.3.19 stored an exact reciprocal UUID/name record but no auth flag.
   // Vanilla offline UUIDs are v3; an authenticated v4 UUID and both
   // reciprocal historical rows are required for that older schema.
   if(w.m_128469_(REVIEW).m_128441_(uid))
    reason="unresolved earlier identity case";
   else if(!authenticated||!username(old)||!username(now)||proof.m_128441_(uid)&&!proof.m_128461_(uid).equals(old))
    reason="authenticated historical identity not proven";
   else if(!uid.equals(w.m_128461_("id"+lower(old)))||otherOwner(w,old,uid))
    reason="historical name mapping ambiguous";
   else reason=move(p,old,now);
   if(!reason.isEmpty())diagnose(p,w,old,now,reason);
   else{
    if(!lower(old).equals(lower(now)))w.m_128473_("id"+lower(old));
    com.mojang.logging.LogUtils.getLogger().info("ISEKAI legacy identity moved owner={} prior={} current={}",uid,old,now);
   }
  }else if(old.equals(now)&&!w.m_128469_(REVIEW).m_128441_(uid))priorAliases(p,w,uid,now);
  // Keep modern social identity current. Never replace another UUID's
  // historical name claim; unresolved old data/mapping remains for admin.
  w.m_128359_("user"+uid,now);
  if(!currentConflict)w.m_128359_("id"+lower(now),uid);
  // An unresolved ambiguous destination must not become a trusted source
  // merely because the same UUID later logs in again or renames a second time.
  proof.m_128359_(uid,authenticated&&!currentConflict&&!w.m_128469_(REVIEW).m_128441_(uid)?now:"");
 }
}
