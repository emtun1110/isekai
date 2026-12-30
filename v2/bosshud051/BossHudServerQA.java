package vn.isekai;
import java.nio.file.*;
import java.math.BigInteger;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class BossHudServerQA {
 static Isekai.Room room;static Zombie boss;static Titan.Life life;static String last="";
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 // Send a compatibility frame through its real native channel; old clients see int HP,
 // while this client must override that legacy text/bar using the authoritative ~H packet.
 static void compatibility(net.minecraft.server.level.ServerPlayer p){
  var f=HudLink.sent.get(p.m_20148_());if(f==null)return;
  HudLink.send(p,new HudLink.Frame(f.rank(),f.job(),f.cd(),f.total(),f.goal(),f.done(),f.quest(),f.cleared(),"2500",room.phase,room.plan.waves,0,100,"Titan QA",(int)boss.m_21223_(),(int)boss.m_21233_(),"",f.island(),f.trust(),f.progress(),f.spirits(),f.group(),f.voyage(),f.board()),true);
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("isekai.bosshud051.server"))return;
  var p=e.getServer().m_6846_().m_11255_("ShieldQA");if(p==null||!Files.isRegularFile(Path.of("bosshud-stage.txt")))return;
  try{
   String stage=Files.readString(Path.of("bosshud-stage.txt")).strip();
   if(stage.equals(last)){if(room!=null&&life!=null&&(stage.equals("seed")||stage.equals("update"))&&p.f_19797_%5==0)compatibility(p);return;}
   if(stage.equals("seed")){
    var w=p.m_284548_();var pos=w.m_220360_();int x=pos.m_123341_(),z=pos.m_123343_();
    var srv=e.getServer();
    srv.m_129892_().m_230957_(srv.m_129893_().m_81324_(),"fill "+(x-8)+" 128 "+(z-8)+" "+(x+8)+" 128 "+(z+8)+" minecraft:smooth_stone");
    srv.m_129892_().m_230957_(srv.m_129893_().m_81324_(),"gamerule doMobSpawning false");
    p.m_8999_(w,x+.5,129,z+.5,0,0);Pact.set(p,"hud",1);
    boss=new Zombie(w);boss.m_7678_(x+.5,129,z+3.5,180,0);boss.m_21557_(true);boss.m_21530_();
    boss.getPersistentData().m_128379_("rpgleveling_no_scale",true);
    need(w.m_7967_(boss),"spawn real entity");
    boss.m_21051_(Attributes.f_22276_).m_22100_(990D);boss.m_21153_(495F);
    boss.m_21051_(Attributes.f_22284_).m_22100_(19D);
    room=new Isekai.Room(7991,new Stage(BigInteger.valueOf(2500),false,false),false);
    room.phase=room.plan.waves;room.party.add(Isekai.id(p));room.chief=boss;
    life=new Titan.Life(room.plan,5);life.hp=life.max*3/4;life.phase=2;
    Titan.alive.put(boss,life);PactAscent.runs.put(room,new PactAscent.Run());
    need(life.max>1_000_000&&boss.m_21233_()==990&&boss.m_21230_()==19,"real Titan pool and proxy intentionally differ");
   }else if(stage.equals("update")){
    life.hp=life.max/3;life.phase=3;boss.m_21051_(Attributes.f_22284_).m_22100_(27D);
   }else if(stage.equals("clear")){
    PactAscent.runs.remove(room);Titan.alive.remove(boss);PactWire.send(p);
    need(PactBossHudServer.snapshot(p)==null,"cleared boss");last=stage;System.out.println("BOSS HUD SERVER clear PASS");return;
   }else return;
   var data=PactBossHudServer.snapshot(p);
   need(data!=null&&data.hp()==life.hp&&data.max()==life.max&&data.armor()==boss.m_21230_(),"authoritative live server HP/armor");
   need(PactBossHudServer.percent(boss)==data.percent(),"real ratio on compatibility frame");
   PactWire.send(p);compatibility(p);
   Files.writeString(Path.of("bosshud-"+stage+".txt"),data.encode());last=stage;
   System.out.println("BOSS HUD SERVER "+stage+" "+data.encode()+" PASS");
  }catch(Throwable t){t.printStackTrace();try{Files.writeString(Path.of("TOWER0330-SERVER-FAILED.txt"),t.toString());}catch(Exception ignored){}last="failed";}
 }
}
