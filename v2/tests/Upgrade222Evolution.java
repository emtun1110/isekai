package vn.isekai;

import java.math.BigInteger;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import static vn.isekai.PactEvolution.*;

final class Upgrade222Evolution {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError("Evolution "+why);}
 static ServerPlayer probe(MinecraftServer server){
  var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"Evolution")){
   @Override public void m_5661_(Component msg,boolean overlay){}
   @Override public void m_213846_(Component msg){}
   @Override public void m_8999_(ServerLevel world,double x,double y,double z,float yaw,float pitch){
    m_7678_(x,y,z,yaw,pitch);
   }
  };
  // A lethal dash can trigger RPG Leveling's XP popup even on a restart.
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(server,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
  },p);
  return p;
 }
 static void select(ServerPlayer p,int k){
  Isekai.set(p,"job",k>=24?k-23:0);
  Pact.set(p,"base",k<6?k+1:k<24?(k-6)/3+1:1);
  Pact.set(p,"job",k<6||k>=24?0:k-5);
  check(PactJobCombat.kit(p).id()==k,"kit "+k);
  tick(p);
 }
 static void run(MinecraftServer server){
  var p=probe(server);
  var w=server.m_129783_();var spawn=w.m_220360_();
  double x=spawn.m_123341_()+.5,z=spawn.m_123343_()+.5;
  p.m_7678_(x,300,z,0,0);
  Pact.set(p,"skyEpoch",2);
  Isekai.book(p).save("best",BigInteger.valueOf(1000));
  select(p,0);check(floor(p)==1000,"import");
  var target=(net.minecraft.world.entity.Mob)net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES
    .getValue(new net.minecraft.resources.ResourceLocation("minecraft:zombie")).m_20615_(w);
  target.m_7678_(x+2,300,z,0,0);
  check(w.m_7967_(target),"spawn slow target");
  var slow=net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getValue(new net.minecraft.resources.ResourceLocation("minecraft:slowness"));
  for(int k=0;k<32;k++){
   select(p,k);
   if(k>0)check(floor(p)==0&&path(p,k)==0,"job isolation");
   for(int i=0;i<5;i++)for(int before=1;before>=0;before--){
    int f=GATE[i]-before;
    Pact.set(p,record(k),f);
    clear(p);
    var card=PactSkillInfo.decode(PactJobCombat.detail(p,i));
    check(card!=null&&card.lines().stream().anyMatch(line->line.contains(f%50==0?"Đã mở":"Thiếu 1 tầng")),"card "+k+"/"+i+"/"+f);
    p.m_21153_(6);PactAscent.history.remove(p);
    var s=state(p,k);
    if(i==1)s.combo=clock(p)+120;
    target.m_21195_(slow);
    paid(p,i);
    boolean applied=switch(i){
     case 0 -> s.combo>clock(p);
     case 1 -> s.combo==0&&p.m_21223_()>6;
     case 2 -> target.m_21124_(slow)!=null;
     case 3 -> s.shield>clock(p);
     default -> s.shield>clock(p)&&s.boost>clock(p);
    };
    check(applied==(before==0),"gate "+k+"/"+i+"/"+f);
   }
   Pact.set(p,record(k),649);
   check(choose(p,k,1)==0,"early path");
   Pact.set(p,record(k),650);
   check(choose(p,k,1)==1&&choose(p,k+1,2)==0,"path quote "+k);
   float first=scale(p,false,100);
   check(choose(p,k,1)==1&&scale(p,false,100)==first,"stacking");
   Pact.set(p,record(k),750);
   check(Math.abs(scale(p,false,100)-first-3)<.01,"path upgrade");
   check(choose(p,k,2)==1,"support");
   p.m_21153_(5);PactAscent.history.remove(p);
   paid(p,1);paid(p,1);check(p.m_21223_()==8,"heal budget");
  }
  target.m_146870_();
  System.out.println("EVOLUTION 32 KITS 160 SKILLS 320 BOUNDARIES PASS");
  select(p,26);
  credit(p,new Stage(BigInteger.valueOf(1000),false,false));
  check(floor(p)==1000&&path(p,26)==2,"story credit");
  p.m_21153_(4);
  check(scale(p,true,100)==65&&scale(p,true,100)==100,"divine cooldown");
  paid(p,0);select(p,30);check(!sessions.containsKey(p),"stale effect");
  var back=probe(server);
  back.getPersistentData().m_128365_("PlayerPersisted",p.getPersistentData().m_128469_("PlayerPersisted").m_6426_());
  select(back,26);
  check(path(back,26)==2&&floor(back)==1000&&!sessions.containsKey(back),"restore");
  back.m_21153_(4);check(scale(back,true,100)==100,"relog reset cooldown");
  select(p,26);p.m_21153_(20);
  p.m_150109_().m_6836_(0,new ItemStack(Economy.item("minecraft:iron_sword")));
  Pact.set(p,"career1.shadow.high",100);
  Pact.set(p,PactJobCombat.prefix(p,PactJobCombat.kit(p))+"r2",1);
  var wall=BlockPos.m_274561_(x,300,z+2);
  var old=w.m_8055_(wall);
  try{
   w.m_7731_(wall,Island.block("stone"),3);
   Pact.set(p,"mana",29);PactJobCombat.cast(p,2,false,2);
   check(p.m_20189_()==z&&Pact.n(p,"mana")==29&&!repeat(p),"mana");
   Pact.set(p,"mana",100);PactJobCombat.cast(p,2,false,2);
   check(PactShadowDash.pending(p)&&Pact.n(p,"mana")==70&&p.m_20189_()==z,"async start and one payment");
   check(scale(p,true,100)==0,"evade");
   PactJobCombat.cast(p,2,false,2);check(Pact.n(p,"mana")==70,"spam");
   for(int i=0;i<30&&PactShadowDash.pending(p);i++)PactShadowDash.tick(p);
   check(p.m_20189_()>z&&p.m_20189_()<z+1.5&&Pact.n(p,"mana")==70,"wall");
   check(PactJobCombat.shadowCooldownTicks(p,2)==400&&!repeat(p),"wall full cooldown");
   w.m_7731_(wall,old,3);
   Pact.d(p).m_128473_("career1.shadow.cd2");
   double from=p.m_20189_();
   PactJobCombat.cast(p,2,false,2);
   for(int i=0;i<29;i++){PactShadowDash.tick(p);check(PactShadowDash.pending(p),"ongoing tick "+i);}
   PactShadowDash.tick(p);
   check(Math.abs(p.m_20189_()-from-4)<.01&&Pact.n(p,"mana")==40,"first full range");
   check(PactJobCombat.shadowCooldownTicks(p,2)==280,"miss 30 percent refund");
   state(p,26).echoFrom=clock(p);
   Pact.set(p,"hud",1);
   check(PactWire.snapshot(p).contains("Lướt lại • 30 MP\n0"),"recast HUD");
   Pact.set(p,"mana",0);
   PactJobCombat.cast(p,2,false,2);
   check(repeat(p)&&Pact.n(p,"mana")==0,"empty echo");
   Pact.set(p,"mana",70);
   from=p.m_20189_();
   PactJobCombat.cast(p,2,false,2);
   for(int i=0;i<30;i++)PactShadowDash.tick(p);
   check(Math.abs(p.m_20189_()-from-4)<.01&&Pact.n(p,"mana")==40,"second range");
   PactJobCombat.cast(p,2,false,2);
   check(Pact.n(p,"mana")==40&&PactJobCombat.shadowCooldownTicks(p,2)==280,"third dash");
   ShadowDashForgeCheck.run(server);
  }finally{w.m_7731_(wall,old,3);}
  System.out.println("EVOLUTION PATH RELOG HEAL DASH WALL MANA COOLDOWN PASS");
 }
}
