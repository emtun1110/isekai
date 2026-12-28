package vn.isekai;
import java.nio.file.*;
import java.math.BigInteger;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.server.level.ServerPlayer;

/** Test-world fixture only. Actual client command opens normal server risk flow. */
@Mod.EventBusSubscriber(modid="isekai")
public final class Tower0330MenuServerQA {
 static final Path STEP=Path.of("tower0330-menu-server.txt");
 static boolean seeded,ready,baseline,checked,entered,worldChecked;
 static int riskCommands,queueCommands,cancelCommands,soloCommands,exitCommands;static boolean soloChecked;
 static BigInteger coins,observed;
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 @SubscribeEvent public static void command(net.minecraftforge.event.CommandEvent e){
  if(!Boolean.getBoolean("isekai.tower0330.server")||!Files.isRegularFile(STEP))return;
  var input=e.getParseResults().getReader().getString().strip();
  if(input.equals("hoi nhanh")||input.equals("/hoi nhanh"))soloCommands++;
  if(input.equals("hoi ve")||input.equals("/hoi ve"))exitCommands++;
  if(input.equals("hoi hai")||input.equals("/hoi hai"))queueCommands++;
  if(input.equals("hoi huy")||input.equals("/hoi huy"))cancelCommands++;
  if(input.equals("hoi thu")||input.equals("/hoi thu")){
   riskCommands++;System.out.println("TOWER0330 RAW RISK COMMAND "+riskCommands);
  }
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("isekai.tower0330.server")||!Files.isRegularFile(STEP))return;
  var srv=e.getServer();ServerPlayer p=srv.m_6846_().m_11255_("ShieldQA");if(p==null)return;
  try{
   String stage=Files.readString(STEP).strip();
   if(!seeded){
    var w=srv.m_129783_();var pos=w.m_220360_();int x=pos.m_123341_(),z=pos.m_123343_();
    srv.m_129892_().m_230957_(srv.m_129893_().m_81324_(),"fill "+(x-8)+" 128 "+(z-8)+" "+(x+8)+" 128 "+(z+8)+" minecraft:smooth_stone");
    srv.m_129892_().m_230957_(srv.m_129893_().m_81324_(),"difficulty normal");
    srv.m_129892_().m_230957_(srv.m_129893_().m_81324_(),"gamerule doMobSpawning false");
    p.m_143403_(net.minecraft.world.level.GameType.SURVIVAL);p.m_8999_(w,x+.5,129,z+.5,0,0);
    Isekai.set(p,"race",1);Isekai.set(p,"job",1);Isekai.set(p,"floor",504);Isekai.set(p,"battle",0);Isekai.set(p,"inside",0);
    Isekai.book(p).save("floor",BigInteger.valueOf(504));Pact.set(p,"hud",1);
    coins=observed=Isekai.book(p).coin();seeded=true;System.out.println("TOWER0330 SEED floor="+Isekai.book(p).depth()+" coins="+coins);
   }
   BigInteger now=Isekai.book(p).coin(),depth=Isekai.book(p).depth();
   var room=PactEncounter.room(p);
   if(!now.equals(observed)){System.out.println("TOWER0330 BALANCE "+observed+" -> "+now+" stage="+stage+" riskCommands="+riskCommands+" floor="+depth);observed=now;}
   if(!stage.equals("enter")&&!stage.equals("solo"))need(room==null&&riskCommands==0&&depth.equals(BigInteger.valueOf(504)),"unexpected tower mutation before confirmation: room="+room+" depth="+depth+" coin="+now+" risk="+riskCommands);
   if(!ready&&PactTowerView.eligible(p)){
    var v=PactTowerView.server(p);
    need(v.floor().equals("505")&&v.bossFloor().equals("505")&&v.riskAvailable(),"fixture authoritative risk and boss preview");
    need(v.schedule().contains("Boss")&&v.reward().contains("mảnh rèn"),"fixture real reward and boss");
    ready=true;System.out.println("TOWER0330 SERVER READY");
   }
   if(stage.equals("baseline")&&!baseline&&ready){
    need(PactTowerView.eligible(p)&&room==null&&riskCommands==0&&depth.equals(BigInteger.valueOf(504)),"post-login baseline not eligible");
    coins=now;baseline=true;System.out.println("TOWER0330 CLIENT-READY BASELINE floor="+depth+" coins="+coins);
   }
   if(stage.equals("cancel")&&!checked){
    need(baseline&&room==null&&riskCommands==0&&now.equals(coins)&&depth.equals(BigInteger.valueOf(504)),"preview or cancel mutated player: room="+room+" depth="+depth+" coin="+now+" baseline="+coins+" risk="+riskCommands);
    need(queueCommands==1&&cancelCommands==1,"exactly one actual queue and one cancel command");
    checked=true;System.out.println("TOWER0330 SERVER CANCEL PASS");
   }
   if(stage.equals("enter")&&checked&&!entered){
    var r=PactEncounter.room(p);
    if(r!=null){
     need(riskCommands==1&&r.plan.risk&&r.plan.depth.equals(BigInteger.valueOf(505))&&now.equals(coins)&&depth.equals(BigInteger.valueOf(504)),"risk entry exact stage/no costs/no advancement: risk="+riskCommands+" room="+r.plan.depth+" floor="+depth+" coin="+now+" baseline="+coins);
     entered=true;System.out.println("TOWER0330 SERVER RISK PASS");
    }
   }
   if(stage.equals("solo")&&!soloChecked&&soloCommands>0&&room!=null&&!room.plan.risk){
    need(entered&&worldChecked&&exitCommands==1&&soloCommands==1&&room.plan.depth.equals(BigInteger.valueOf(505))&&depth.equals(BigInteger.valueOf(504)),"normal solo re-enters uncompleted floor through actual menu");
    soloChecked=true;System.out.println("TOWER0330 SERVER NORMAL SOLO PASS");
   }
   if(stage.equals("enter")&&entered&&!worldChecked){
    var r=PactEncounter.room(p);
    if(r!=null&&r.phase>0){
     var encounter=PactSky.current(r);
     need(p.m_284548_()==Isekai.tower(srv)&&encounter!=null&&!encounter.zone().name().isBlank()&&!encounter.objective().name().isBlank(),"actual native tower region and objective");
     need(PactTowerView.hud(r).contains(encounter.objective().name()),"live objective text is real");
     worldChecked=true;System.out.println("TOWER0330 REAL ENVIRONMENT "+encounter.zone().name()+" OBJECTIVE "+encounter.objective().name());
    }
   }
  }catch(Throwable ex){ex.printStackTrace();try{Files.writeString(Path.of("TOWER0330-SERVER-FAILED.txt"),ex.toString());Files.deleteIfExists(STEP);}catch(Exception ignored){}}
 }
}
