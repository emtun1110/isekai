package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Controlled fixture, identical on baseline and candidate; no test-only tuning of production. */
@Mod.EventBusSubscriber(modid="isekai")
public final class MatchedPerfServer {
 static ServerPlayer p;static Isekai.Room room;static int age,paid;static boolean placed;
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;
  String scene=System.getProperty("isekai.matchedScene","");if(scene.isBlank())return;
  var s=e.getServer();var online=s.m_6846_().m_11314_();
  if(!placed){
   if(online.size()!=1)return;
   if(++age<100)return;
   p=online.get(0);p.m_143403_(net.minecraft.world.level.GameType.SURVIVAL);
   if(scene.equals("island")){
    net.minecraft.server.level.ServerLevel l=null;
    for(var q:s.m_129785_())if(Isekai.dim(q).equals("isekai:maydao"))l=q;
    if(l==null)throw new AssertionError("same island missing");
    if(!Retreat.safe(l,0,286,8))throw new AssertionError("island camera position");
    p.m_8999_(l,.5,286,8.5,180,0);
   }else if(!scene.equals("menu")){
    var l=Isekai.tower(s);var game=(Isekai)net.minecraftforge.fml.ModList.get().getModContainerById("isekai").orElseThrow().getMod();
    room=new Isekai.Room(7,new Stage(java.math.BigInteger.valueOf(scene.equals("boss")?500:125),false,false),false);
    game.rooms.put(room.id,room);PactAscent.runs.put(room,new PactAscent.Run());
    Isekai.at(l,room,"forceload add ~-14 ~-14 ~14 ~14");
    if(!new ArenaCache().prepare(l,room))throw new AssertionError("arena");
    room.party.add(Isekai.id(p));Isekai.set(p,"inside",1);
    p.m_8999_(l,room.x-2.5,80,6.5,180,0);p.m_143403_(net.minecraft.world.level.GameType.ADVENTURE);room.spire.enter(room,p);
    Isekai.fx(p,"resistance",1200,4);
    Isekai.set(p,"job",0);Pact.set(p,"base",1);Pact.set(p,"job",0);
    var kit=PactJobCombat.kit(p);if(kit==null)throw new AssertionError("fixture kit");
    for(int j=0;j<4;j++)Pact.set(p,PactJobCombat.prefix(p,kit)+"r"+j,1);
    p.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_).m_22100_(1024);p.m_21153_(p.m_21233_());
    PactAscent.runs.get(room).count=1;
    // Cold tower entry and empty preparation scene. Boss uses a separate
    // controlled repeated-cast scenario with the same room, seed and camera.
    room.seconds=-1200;
    if(scene.equals("boss")){room.seconds=30;PactTerrain.start(l,room,List.of(p));room.phase=room.plan.waves-1;if(!Isekai.wave(l,room))throw new AssertionError("boss wave");}
   }
   placed=true;age=0;System.out.println("MATCHED SERVER PLACED "+scene+" controlled start");return;
  }
  if(online.size()!=1||online.get(0)!=p||!p.m_6084_())throw new AssertionError("benchmark player lost");
  age++;
  if(scene.equals("boss")){
   var life=Titan.alive.get(room.chief);if(life==null||!room.chief.m_6084_())throw new AssertionError("matched boss lost");
   // Identical synthetic aim and mana workload on both builds.
   if(age%40==0){double dx=room.chief.m_20185_()-p.m_20185_(),dz=room.chief.m_20189_()-p.m_20189_();p.m_146922_((float)Math.toDegrees(Math.atan2(-dx,dz)));Pact.set(p,"mana",200);int slot=(age/40)%4;PactJobCombat.cast(p,slot,false,slot+1);if(Pact.n(p,"mana")<200)paid++;}
   if(age>1200&&age%100==0&&life.phase<life.phases)life.take(life.max/20);
   if(age%1200==0)System.out.println("MATCHED BOSS ticks="+age+" paid="+paid+" phase="+life.phase);
  }
 }
}
