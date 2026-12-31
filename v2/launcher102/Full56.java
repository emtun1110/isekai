package vn.isekai;
import java.util.*;
import java.time.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
@Mod.EventBusSubscriber(modid="isekai")
public class Full56{
 static void test(String n,Runnable r){try{r.run();System.out.println("AUDIT56 PASS "+n);}catch(Throwable t){System.out.println("AUDIT56 FAIL "+n);t.printStackTrace();}}
 public static void main(String[] args){quests();}
 static void quests(){
  Set<Integer> seen=new TreeSet<>();int total=0;
  for(int floor:new int[]{0,25})for(int i=0;i<365;i++){
   var d=LocalDate.of(2027,1,1).plusDays(i);var tag=new net.minecraft.nbt.CompoundTag();tag.m_128405_("floor",floor);var a=new Agenda(tag,d);
   for(int p=0;p<3;p++){
    var q=a.page[p];var ids=new HashSet<Integer>();
    if(q.count!=8*(p+1))throw new AssertionError(q.count);
    for(int j=0;j<q.count;j++){
     int type=q.at(j),n=Agenda.need(p,type);
     if(n<=0||!ids.add(type))throw new AssertionError(d+" "+type);
     seen.add(type);total++;
     for(int x=0;x<n;x++)q.hit(type,1,"qa:biome"+x);
     if(q.progress(type)!=n)throw new AssertionError(type+" "+q.progress(type)+"/"+n);
    }
    if(q.done()!=q.count||new Agenda(tag,d).page[p].done()!=q.count)throw new AssertionError("reload "+d);
   }
  }
  if(seen.size()!=72)throw new AssertionError(seen);
  for(int n=0;n<3;n++)for(int l=0;l<4;l++){
   var tag=new net.minecraft.nbt.CompoundTag();tag.m_128405_("letter"+n,l);
   var a=new Agenda(tag,LocalDate.of(2027,1,1));
   for(int phase=0;phase<3;phase++){
    var t=Letters.task(tag,n);if(t.step()!=phase||t.id()!=n*4+l)throw new AssertionError(t);
    Letters.hit(a,t.type(),t.goal(),(msg,value)->{});
   }
   if(Letters.task(tag,n).id()!=n*4+(l+1)%4)throw new AssertionError("letter");
  }
  System.out.println("LETTERS PASS 12 x 3");
  var j=new Journey(new net.minecraft.nbt.CompoundTag());
  for(int n=0;n<8;n++){
   if(!j.select(n))throw new AssertionError();
   for(int k=0;k<Journey.NEED[n];k++){
    int paid=n<4?j.record(new Stage(java.math.BigInteger.valueOf(25),true,true),45):j.activity(n);
    if((paid>0)!=(k==Journey.NEED[n]-1))throw new AssertionError("contract "+n+" step "+k);
   }
  }
  System.out.println("CONTRACTS PASS 8");
  System.out.println("AUDIT56 quest slots="+total+" types="+seen.size());
 }
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var prev=Star.srv;var s=e.getServer();Star.srv=s;
  try{test("bossHP",PactBossPartyHpForgeCheck::verify);test("quests",Full56::quests);test("shadowDash",()->ShadowDashForgeCheck.run(s));test("shadowMark",()->ShadowMarkForgeCheck.run(s));test("combat",()->CareerCombatForgeCheck.run(s));}
  finally{Star.srv=prev;}
 }
}
