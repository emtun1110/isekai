package vn.isekai;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;
final class ShadowDashForgeCheck {
 static void check(boolean b,String reason){if(!b)throw new AssertionError("Shadow dash "+reason);}
 static Mob mob(ServerPlayer p,double x,double z){
  var w=p.m_284548_();
  var m=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft:zombie")).m_20615_(w);
  m.m_7678_(x,306,z,180,0);check(w.m_7967_(m),"fixture mob");return m;
 }
 static void run(MinecraftServer server){
  var p=Upgrade222Evolution.probe(server);
  var w=server.m_129783_();double x=w.m_220360_().m_123341_()+.5,z=w.m_220360_().m_123343_()+.5;
  p.m_7678_(x,306,z,0,0);
  Upgrade222Evolution.select(p,26);
  p.m_150109_().m_6836_(0,new ItemStack(Economy.item("minecraft:iron_sword")));
  Pact.set(p,PactJobCombat.prefix(p,PactJobCombat.kit(p))+"r2",1);
  Pact.set(p,"mana",100);
  var first=mob(p,x,z+2);var extra=mob(p,x+1.3,z+2);var extra2=mob(p,x-1.4,z+2);
  var far=mob(p,x+3.5,z+2);
  var all=List.of(first,extra,extra2,far);
  try{
   float before=first.m_21223_(),b1=extra.m_21223_(),b2=extra2.m_21223_(),bf=far.m_21223_();
   PactJobCombat.cast(p,2,false,2);
   check(PactShadowDash.pending(p)&&Pact.n(p,"mana")==70,"debit once");
   for(int i=0;i<30&&PactShadowDash.pending(p);i++)PactJobCombat.tickShadow(p);
   check(!PactShadowDash.pending(p)&&p.m_20189_()>z&&p.m_20189_()<z+2,"stop at hostile");
   check(first.m_21223_()<before&&extra.m_21223_()<b1&&extra2.m_21223_()<b2&&far.m_21223_()==bf,"first + radius 2");
   check(PactJobCombat.shadowCooldownTicks(p,2)==400,"full hit recovery");
   Pact.d(p).m_128473_("career1.shadow.cd2");p.m_7678_(x,306,z,0,0);Pact.set(p,"mana",100);
   PactShadowVeil.start(p,15);
   float hiddenHP=first.m_21223_();
   PactJobCombat.cast(p,2,false,2);
   for(int i=0;i<30&&PactShadowDash.pending(p);i++)PactJobCombat.tickShadow(p);
   check(first.m_21223_()==hiddenHP&&PactShadowVeil.active(p),"veiled dash no harm");
   PactShadowVeil.cancel(p);
   Pact.d(p).m_128473_("career1.shadow.cd2");p.m_7678_(x,306,z,0,0);Pact.set(p,"mana",100);
   PactJobCombat.cast(p,2,false,2);PactJobCombat.tickShadow(p);
   double stop=p.m_20189_();
   p.m_150109_().m_6836_(0,ItemStack.f_41583_);
   PactJobCombat.tickShadow(p);
   check(!PactShadowDash.pending(p)&&p.m_20189_()==stop&&PactJobCombat.shadowCooldownTicks(p,2)==400,"weapon loss cancels");
  }finally{PactShadowDash.cancel(p);PactShadowVeil.cancel(p);for(var m:all)m.m_146870_();}
  System.out.println("SHADOW DASH FORGE PASS");
 }
}
