package vn.isekai;
import java.math.BigInteger;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.io.*;

// Independent Forge-only check. Included only in the isolated migration probe.
@Mod.EventBusSubscriber(modid="isekai")
public class PhaseOneDiskCheck {
 @SubscribeEvent public static void verify(ServerStartedEvent event)throws Exception{
  int cases=0;
  var server=event.getServer();
  var test=new net.minecraft.server.level.ServerPlayer(server,server.m_129783_(),
     new com.mojang.authlib.GameProfile(new java.util.UUID(87,700),"DiskChapter"));
  var root=Realm.child(Pact.world(test),"qaChapterCheck");
  String mode=System.getenv("ISEKAI_TEST_RESTART");
  boolean write="write".equals(mode),read="read".equals(mode)&&root.m_128441_("complete");
  for(int floor:new int[]{500,1000,1500,2000,2500}){
   for(int size=1;size<=5;size++){
    var room=new Isekai.Room(87,new Stage(BigInteger.valueOf(floor),false,false),false);
    var run=new PactAscent.Run();
    PactAscent.runs.put(room,run);
    try {
     for(int i=0;i<size;i++)room.party.add(new java.util.UUID(87,i+1));
     var life=new Titan.Life(room.plan,size);
     for(int phase=1;phase<=life.phases;phase++){
      if(PactEncounter.checkpoint(phase,life.phases)!=phase)continue;
      life.phase=phase;life.hp=life.ceiling()-123;
      var t=new CompoundTag();
      // Simulate a pre-0.3.7 record with 64-bit partial HP and phase.
      t.m_128356_("bossHP",life.hp);t.m_128356_("bossMax",life.max);
      t.m_128405_("bossPhase",phase);t.m_128405_("phase",phase);
      t.m_128405_("round",room.plan.waves-1);
      PactCheckpoint.snapshot(t,room,life,phase);
      ByteArrayOutputStream buffer=new ByteArrayOutputStream();
      NbtIo.m_128947_(t,buffer);
      var saved=NbtIo.m_128939_(new ByteArrayInputStream(buffer.toByteArray()));
      if(PactCheckpoint.resumeHp(saved,life)!=life.max || saved.m_128441_("bossHP") ||
         saved.m_128441_("bossMax")||saved.m_128451_("phase")!=1||
         saved.m_128451_("round")!=room.plan.waves-1)
        throw new AssertionError("NBT "+floor+" / "+phase+" / "+size);
      if(PactCheckpoint.resumeHp(new CompoundTag(),life)!=life.max)throw new AssertionError("legacy");
      String key=floor+"_"+size+"_"+phase;
      if(write)root.m_128365_(key,t);
      if(read){
       var disk=root.m_128469_(key);
       if(PactCheckpoint.resumeHp(disk,life)!=life.max||disk.m_128441_("bossHP")||
          disk.m_128451_("round")!=room.plan.waves-1||disk.m_128451_("phase")!=1)
          throw new AssertionError("disk "+key);
      }
      cases++;
     }
    } finally { PactAscent.runs.remove(room); }
   }
  }
  if(cases!=140)throw new AssertionError(cases);
  if(write)root.m_128405_("complete",cases);
  if(read)System.out.println("FULL CHAPTER RESTART PASS "+cases);
  System.out.println("PHASE2 FIVE CHAPTERS NBT PASS cases="+cases);
 }
}
