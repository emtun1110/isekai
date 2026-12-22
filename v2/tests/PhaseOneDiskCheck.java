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
      PactCheckpoint.snapshot(t,room,life,phase);
      ByteArrayOutputStream buffer=new ByteArrayOutputStream();
      NbtIo.m_128947_(t,buffer);
      var saved=NbtIo.m_128939_(new ByteArrayInputStream(buffer.toByteArray()));
      if(PactCheckpoint.resumeHp(saved,life)!=life.hp || !saved.m_128461_("bossParty").equals(PactCheckpoint.roster(room))
          || saved.m_128451_("bossTeam")!=size || !saved.m_128461_("bossRun").equals(run.ticket))
        throw new AssertionError("NBT "+floor+" / "+phase+" / "+size);
      if(PactCheckpoint.resumeHp(new CompoundTag(),life)!=life.ceiling())throw new AssertionError("legacy");
      cases++;
     }
    } finally { PactAscent.runs.remove(room); }
   }
  }
  if(cases!=140)throw new AssertionError(cases);
  System.out.println("PHASE2 FIVE CHAPTERS NBT PASS cases="+cases);
 }
}
