package vn.isekai;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import static vn.isekai.PactJobSkills.Effect.*;

final class CareerCombatForgeCheck {
 static void ok(boolean yes,String what){if(!yes)throw new AssertionError("CAREER "+what);}
 static ServerPlayer probe(MinecraftServer srv){
  var p=new ServerPlayer(srv,srv.m_129783_(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"CareerAll")){
   @Override public void m_5661_(net.minecraft.network.chat.Component m,boolean overlay){}
   @Override public void m_213846_(net.minecraft.network.chat.Component m){}
   @Override public void m_8999_(net.minecraft.server.level.ServerLevel w,double x,double y,double z,float yaw,float pitch){m_7678_(x,y,z,yaw,pitch);}
   // The fixture has no socket; only intercept network callbacks as in the existing tree fixture.
   @Override protected void m_142540_(net.minecraft.world.effect.MobEffectInstance e,net.minecraft.world.entity.Entity source){}
   @Override protected void m_141973_(net.minecraft.world.effect.MobEffectInstance e,boolean reapply,net.minecraft.world.entity.Entity source){}
   @Override protected void m_7285_(net.minecraft.world.effect.MobEffectInstance e){}
  };
  // The actual RPG XP-on-death path sends a popup; use the established
  // in-process Forge fixture connection rather than a null socket.
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(srv,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
  },p);
  return p;
 }
 static Mob enemy(ServerPlayer p,double x,double z,boolean ally){
  var w=p.m_284548_();
  var mob=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft:zombie")).m_20615_(w);
  mob.m_7678_(x,309,z,180,0);
  if(ally)mob.m_19880_().add("ally6");
  ok(w.m_7967_(mob),"fixture spawn");
  // RPG entities can change their attributes at spawn; fix and measure the post-spawn baseline.
  mob.m_21051_(Attributes.f_22276_).m_22100_(1000);mob.m_21153_(1000);return mob;
 }
 static void freeCast(MinecraftServer srv){
  var w=srv.m_129783_();double x=w.m_220360_().m_123341_()+.5,z=w.m_220360_().m_123343_()+.5;
  int now=Star.tick,free=0,required=0;
  try{
   for(int kit=0;kit<32;kit++)if(kit!=26)for(int slot=0;slot<5;slot++)for(int rank:new int[]{1,10}){
    var p=probe(srv);p.m_7678_(x,309,z,0,0);Upgrade222Evolution.select(p,kit);
    p.getCapability(com.rpgleveling.player.PlayerLevelProvider.PLAYER_LEVEL).orElseThrow(IllegalStateException::new).setLevel(500);
    Isekai.book(p).save("asc",java.math.BigInteger.ONE);Isekai.book(p).save("ascN",java.math.BigInteger.valueOf(2500));
    var k=PactJobCombat.kit(p);var s=k.skills().get(slot);var st=s.stats(rank);
    p.m_21153_(10);Pact.set(p,"mana",200);Pact.set(p,PactJobCombat.prefix(p,k)+"r"+slot,rank);
    // In-range protected entities + a genuinely out-of-range hostile cannot become a target.
    var ally=enemy(p,x,z+1.2,true);var foreign=enemy(p,x+.6,z+2,false);foreign.m_19880_().add("ik_room_999");
    var distant=enemy(p,x,z+30,false);float ah=ally.m_21223_(),fh=foreign.m_21223_(),dh=distant.m_21223_();
    try{
     ok(PactJobCombat.targets(p,s).isEmpty(),"no eligible targets "+kit+"/"+slot);
     boolean lock=PactCareerCatalog.requiresTarget(kit,slot);
     if(slot==4){
      PactJobCombat.cast(p,15,true,5);ok(Pact.n(p,"mana")==200,"unarmed release unchanged");
      PactJobCombat.cast(p,15,false,5);ok(Pact.n(p,"mana")==200,"charge does not debit");
      Star.tick+=20;
      if(kit>=6&&kit<24){PactFlow.charging.remove(Star.id(p));PactJobCombat.cast(p,15,true,5);}
      else PactJobCombat.pulse();
     }else PactJobCombat.cast(p,slot,false,slot+1);
     if(lock){ok(Pact.n(p,"mana")==200&&PactJobCombat.cooldown(p,slot)==0,"target required no debit/cd "+kit+"/"+slot);required++;}
     else{ok(Pact.n(p,"mana")==200-st.mana()&&PactJobCombat.cooldown(p,slot)>0,"free normal payment and cd "+kit+"/"+slot+" rank"+rank);free++;}
     int paid=Pact.n(p,"mana");PactJobCombat.cast(p,slot==4?15:slot,false,slot+1);ok(Pact.n(p,"mana")==paid,"repeat no extra payment");
     ok(ally.m_21223_()==ah&&foreign.m_21223_()==fh&&distant.m_21223_()==dh,"no damage to protected or distant targets");
    }finally{PactCareerRuntime.clear(p);PactJobCombat.cancelCareerCharge(p);PactFlow.charging.remove(Star.id(p));ally.m_146870_();foreign.m_146870_();distant.m_146870_();Star.tick=now;}
   }
   ok(free==302&&required==8,"all 310 no target profession rank cases");
   // Both true target requirements in Ảnh Bộ reject without cost at a genuine empty point.
   var p=probe(srv);p.m_7678_(x,309,z,0,0);Upgrade222Evolution.select(p,26);
   p.m_150109_().m_6836_(0,new net.minecraft.world.item.ItemStack(Economy.item("minecraft:iron_sword")));
   var k=PactJobCombat.kit(p);Pact.set(p,"mana",200);
   for(int slot:new int[]{1,3}){Pact.set(p,PactJobCombat.prefix(p,k)+"r"+slot,1);PactJobCombat.cast(p,slot,false,slot+1);ok(Pact.n(p,"mana")==200&&PactJobCombat.shadowCooldownTicks(p,slot)==0&&!PactShadowMark.pending(p),"Ảnh Bộ target required "+slot);}
   var victim=enemy(p,x,z+3,false);
   try{
    float hp=victim.m_21223_();PactJobCombat.cast(p,1,false,2);
    ok(Pact.n(p,"mana")==200-PactShadowCatalog.stats(1,1).mana()&&PactJobCombat.shadowCooldownTicks(p,1)>0&&victim.m_21223_()<hp,"Ảnh Bộ valid stab pays/hits");
    int mana=Pact.n(p,"mana");PactJobCombat.cast(p,3,false,4);
    ok(PactShadowMark.pending(p)&&Pact.n(p,"mana")==mana-PactShadowCatalog.stats(3,1).mana(),"Ảnh Bộ valid mark pays once");
   }finally{PactShadowMark.cancel(p);victim.m_146870_();}
   p.m_7678_(x,309,z,0,0);Pact.set(p,"mana",200);Pact.set(p,PactJobCombat.prefix(p,k)+"r2",1);
   PactJobCombat.cast(p,2,false,3);ok(PactShadowDash.pending(p)&&Pact.n(p,"mana")==200-PactShadowCatalog.stats(2,1).mana(),"Ảnh Bộ empty dash pays");
   for(int t=0;t<30&&PactShadowDash.pending(p);t++)PactJobCombat.tickShadow(p);
   ok(!PactShadowDash.pending(p)&&p.m_20189_()>z&&PactJobCombat.shadowCooldownTicks(p,2)==280,"Ảnh Bộ empty dash travels, existing 30% miss recovery");
   System.out.println("CAREER FREE CAST FORGE PASS 310 CASES 302 FREE 8 TARGET REQUIRED + SHADOW STAB MARK DASH");
  }finally{Star.tick=now;}
 }
 static void run(MinecraftServer srv){
  var w=srv.m_129783_();double x=w.m_220360_().m_123341_()+.5,z=w.m_220360_().m_123343_()+.5;
  int start=Star.tick,casts=0,ults=0;
  try{
   for(int kit=0;kit<32;kit++)if(kit!=26){
    var p=probe(srv);p.m_7678_(x,309,z,0,0);Upgrade222Evolution.select(p,kit);
    p.getCapability(com.rpgleveling.player.PlayerLevelProvider.PLAYER_LEVEL).orElseThrow(IllegalStateException::new).setLevel(500);
    Isekai.book(p).save("asc",java.math.BigInteger.ONE);
    Isekai.book(p).save("ascN",java.math.BigInteger.valueOf(2500));
    var k=PactJobCombat.kit(p);ok(k.id()==kit&&PactJobCombat.manaCap(p)==200,"kit and max mana");
    for(int slot=0;slot<5;slot++)for(int rank:new int[]{1,10}){
     p.m_7678_(x,309,z,0,0);p.m_21153_(10);PactCareerRuntime.clear(p);Pact.set(p,"mana",200);
     Pact.set(p,"career1.cd"+slot,0);
     Pact.set(p,PactJobCombat.prefix(p,k)+"r"+slot,rank);
     var a=enemy(p,x,z+2.3,false);var b=enemy(p,x+.95,z+3.2,false);var ally=enemy(p,x,z+1.1,true);var foreign=enemy(p,x+.5,z+1.45,false);foreign.m_19880_().add("ik_room_999");
     float allyBefore=ally.m_21223_(),foreignBefore=foreign.m_21223_(),aBefore=a.m_21223_(),bBefore=b.m_21223_();
     try{
      var skill=k.skills().get(slot);var stat=skill.stats(rank);
      var selection=PactJobCombat.targets(p,skill);
      ok(!selection.contains(ally)&&!selection.contains(foreign),"ally/other room excluded before cast kit="+kit+" slot="+slot);
      // Stock movement/charge release path. Isolated synthetic player, not a gameplay save.
      boolean wasHidden=p.m_21124_(net.minecraft.world.effect.MobEffects.f_19609_)!=null;
      if(slot==4){
       PactJobCombat.cast(p,15,true,5);ok(Pact.n(p,"mana")==200,"unarmed ultimate cannot release");
       PactJobCombat.cast(p,15,false,5);ok(Pact.n(p,"mana")==200,"charge does not pay early");
       Star.tick+=20;
       if(kit>=6&&kit<24){PactFlow.charging.remove(Star.id(p));PactJobCombat.cast(p,15,true,5);}
       else PactJobCombat.pulse();
      }else PactJobCombat.cast(p,slot,false,slot+1);
      if(wasHidden&&skill.effect()==AMBUSH)ok(p.m_21124_(net.minecraft.world.effect.MobEffects.f_19609_)==null,"ambush removes invisibility");
      ok(Pact.n(p,"mana")==200-stat.mana(),"actual payment kit="+kit+" slot="+slot+" tier="+rank);
      ok(PactJobCombat.cooldown(p,slot)>0,"actual cooldown kit="+kit+" slot="+slot);
      ok(ally.m_21223_()==allyBefore&&foreign.m_21223_()==foreignBefore,"friendly and other-room health unchanged kit="+kit+" slot="+slot+" ally "+allyBefore+"→"+ally.m_21223_()+" foreign "+foreignBefore+"→"+foreign.m_21223_());
      if(skill.targets()>0&&skill.effect()!=DASH){
       ok(a.m_21223_()<aBefore||b.m_21223_()<bBefore,"hostile hit "+kit+" / "+skill.name());
      }
      if(slot==4&&skill.targets()>0&&stat.power()>0){
       int original=Star.tick;float initial=a.m_21223_()+b.m_21223_();
       for(int time=1;time<=80;time++){
        Star.tick=original+time;
        if(a.f_19802_>0)a.f_19802_--;if(b.f_19802_>0)b.f_19802_--;
        PactCareerRuntime.tick(p);
       }
       ok(!PactCareerRuntime.bursting(p),"burst completes");
       ok(!a.m_6084_()||!b.m_6084_()||a.m_21223_()+b.m_21223_()<initial,"later pulses land");
       ok(ally.m_21223_()==allyBefore&&foreign.m_21223_()==foreignBefore,"no friendly or other-room burst damage");
       ults++;
      }
      casts++;
     }finally{PactCareerRuntime.clear(p);a.m_146870_();b.m_146870_();ally.m_146870_();foreign.m_146870_();}
    }
   }
   ok(casts==310,"all 155 openings and 155 maximum rank casts");
   System.out.println("CAREER 31 KITS 310 REAL CASTS PASS damage-ults="+ults);
   freeCast(srv);
  }finally{Star.tick=start;}
 }
}
