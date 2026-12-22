package vn.isekai;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;
final class ShadowMarkForgeCheck {
 static void check(boolean b,String reason){if(!b)throw new AssertionError("Shadow mark "+reason);}
 static void run(MinecraftServer server){
  var p=Upgrade222Evolution.probe(server);var w=server.m_129783_();
  double x=w.m_220360_().m_123341_()+.5,z=w.m_220360_().m_123343_()+.5;
  p.m_7678_(x,307,z,0,0);Upgrade222Evolution.select(p,26);
  p.m_150109_().m_6836_(0,new ItemStack(Economy.item("minecraft:iron_sword")));
  Pact.set(p,PactJobCombat.prefix(p,PactJobCombat.kit(p))+"r3",1);
  Pact.set(p,"mana",100);
  var mob=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft:zombie")).m_20615_(w);
  mob.m_7678_(x,307,z+3,180,0);mob.m_21051_(Attributes.f_22276_).m_22100_(200);
  mob.m_21153_(200);check(w.m_7967_(mob),"spawn");
  var blocks=new HashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>();
  int start=Star.tick;
  try{
   for(int dx=-2;dx<=2;dx++)for(int dz=-1;dz<=7;dz++){
    var b=BlockPos.m_274561_(x+dx,306,z+dz);blocks.put(b,w.m_8055_(b));w.m_7731_(b,Island.block("stone"),3);
   }
   PactJobCombat.cast(p,3,false,4);
   check(PactShadowMark.pending(p)&&Pact.n(p,"mana")==50&&PactJobCombat.shadowCooldownTicks(p,3)==0,"mark costs once");
   Star.tick=start+19;PactJobCombat.cast(p,3,false,4);check(p.m_20189_()==z,"wait 1 s");
   Star.tick=start+20;PactJobCombat.cast(p,3,false,4);check(p.m_20189_()>z+3,"blink behind");
   Star.tick=start+30;PactJobCombat.cast(p,3,false,4);
   float before=mob.m_21223_();
   for(int i=0;i<=60;i++){
    Star.tick=start+30+i;
    if(mob.f_19802_>0)mob.f_19802_--;
    PactJobCombat.tickShadow(p);
   }
   check(mob.m_21223_()<before&&Pact.n(p,"mana")==50&&!PactShadowMark.pending(p),"combo completion");
   check(PactJobCombat.shadowCooldownTicks(p,3)==700,"complete cooldown -30%");
  }finally{
   PactShadowMark.cancel(p);mob.m_146870_();blocks.forEach((b,state)->w.m_7731_(b,state,3));Star.tick=start;
  }
  System.out.println("SHADOW MARK FORGE PASS");
 }
}
