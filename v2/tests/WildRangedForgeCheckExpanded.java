package vn.isekai;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.*;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.*;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.entity.spells.*;
import io.redspace.ironsspellbooks.entity.spells.magic_missile.MagicMissileProjectile;
import io.redspace.ironsspellbooks.entity.spells.icicle.IcicleProjectile;
import com.github.L_Ender.cataclysm.entity.projectile.*;
import com.rpgleveling.player.PlayerLevelProvider;

/** Native source regression against the pinned Forge and mod classes. */
final class WildRangedForgeCheckExpanded{
 static final int[] LEVELS={1,20,100,500};
 static void req(boolean b,String s){if(!b)throw new AssertionError(s);}
 static Mob mob(ServerLevel l,String k){return (Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(k)).m_20615_(l);}
 static void join(ServerLevel l,Entity e){MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(e,l));}
 static void scaled(ServerLevel l,Mob m,int lv)throws Exception{
  WildRangedForgeCheck.unmanaged(l,m,lv);
  var pos=l.m_220360_();m.m_7678_(pos.m_123341_()+.5,309,pos.m_123343_()+.5,0,0);
  req(l.m_7967_(m),"actual native caster join");
 }
 static float hit(ServerLevel l,Entity shot,String name)throws Exception{
  LivingEntity v=WildRangedForgeCheck.target(l);float hp=v.m_21223_();
  if(shot instanceof ExtendedEvokerFang){
   var fn=shot.getClass().getDeclaredMethod("m_36944_",LivingEntity.class);fn.setAccessible(true);fn.invoke(shot,v);
  }else{
   var fn=shot.getClass().getDeclaredMethod("m_5790_",EntityHitResult.class);fn.setAccessible(true);fn.invoke(shot,new EntityHitResult(v));
  }
  return hp-v.m_21223_();
 }
 static Entity fang(ServerLevel l,Mob owner,AbstractSpell spell)throws Exception{
  var fn=spell.getClass().getDeclaredMethod("getDamage",int.class,LivingEntity.class);fn.setAccessible(true);
  var shot=new ExtendedEvokerFang(l,owner.m_20185_(),owner.m_20186_(),owner.m_20189_(),0,0,owner,(float)fn.invoke(spell,3,owner));
  join(l,shot);return shot;
 }
 static final class WildExpandedShotCapture{final Mob owner;final List<Entity> shots=new ArrayList<>();WildExpandedShotCapture(Mob m){owner=m;}
  @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true) public void join(EntityJoinLevelEvent e){if(!e.isCanceled()&&e.getEntity() instanceof TraceableEntity t&&t.m_19749_()==owner)shots.add(e.getEntity());}
 }
 static float cast(ServerLevel l,Mob owner,AbstractSpell spell,boolean rocket)throws Exception{
  var cap=new WildExpandedShotCapture(owner);MinecraftForge.EVENT_BUS.register(cap);LivingEntity victim=null;
  try{
   spell.onCast(l,3,owner,CastSource.MOB,MagicData.getPlayerMagicData(owner));
   req(!cap.shots.isEmpty(),"actual native spell cast");
   Entity shot=cap.shots.get(0);
   if(!rocket)return hit(l,shot,"spell");
   victim=WildRangedForgeCheck.target(l);victim.m_7678_(shot.m_20185_()+.25,shot.m_20186_(),shot.m_20189_(),0,0);req(l.m_7967_(victim),"actual native rocket target");
   float hp=victim.m_21223_();var fn=shot.getClass().getDeclaredMethod("m_37087_");fn.setAccessible(true);fn.invoke(shot);return hp-victim.m_21223_();
  }finally{MinecraftForge.EVENT_BUS.unregister(cap);for(var shot:cap.shots)shot.m_146870_();if(victim!=null)victim.m_146870_();}
 }
 static Entity coral(ServerLevel l,Mob m,String kind){
  return kind.equals("deepling")?new ThrownCoral_Spear_Entity(l,m,new net.minecraft.world.item.ItemStack(Economy.item("cataclysm:coral_spear"))):
       new ThrownCoral_Bardiche_Entity(l,m,new net.minecraft.world.item.ItemStack(Economy.item("cataclysm:coral_bardiche")));
 }
 static void exact(float actual,float base,int lv,double bonus,String kind){
  double expected=PactWildBalance.rangedHit(base,PactWildBalance.rangedFromBonus(bonus,0),0);
  req(Math.abs(actual-expected)<.04,kind+" Lv"+lv+" expected="+expected+" actual="+actual);
 }
 static double bonus(Mob m){var a=m.m_21051_(Attributes.f_22281_);var modifier=a==null?null:a.m_22111_(PactWild.RPG_STAT_IDS[1]);return modifier==null?0:modifier.m_22218_();}
 static void attacks(MinecraftServer s)throws Exception{
  var l=s.m_129783_();
  List<String> failures=new ArrayList<>();
  for(String kind:List.of("necromancer","archevoker","deepling","deepling_brute","the_watcher"))for(int lv:LEVELS){
   var m=mob(l,(kind.equals("necromancer")||kind.equals("archevoker")?"irons_spellbooks:":"cataclysm:")+kind);
   scaled(l,m,lv);
   try{
    double b=bonus(m);List<Float> actual=new ArrayList<>();float[] expected;
    if(kind.equals("necromancer")||kind.equals("archevoker")){
     actual.add(hit(l,fang(l,m,SpellRegistry.FANG_STRIKE_SPELL.get()),"fang"));
     actual.add(hit(l,fang(l,m,SpellRegistry.FANG_WARD_SPELL.get()),"ward"));
     if(kind.equals("necromancer")){
      actual.add(cast(l,m,SpellRegistry.MAGIC_MISSILE_SPELL.get(),false));
      actual.add(cast(l,m,SpellRegistry.ICICLE_SPELL.get(),false));expected=new float[]{6,7.5f,5.25f,5.25f};
     }else{
      actual.add(cast(l,m,SpellRegistry.FIRECRACKER_SPELL.get(),true));expected=new float[]{8,10,6};
     }
    }else{
     Entity shot=kind.equals("the_watcher")?new Laser_Beam_Entity(m,new Vec3(1,0,0),l,7f):coral(l,m,kind);
     join(l,shot);actual.add(hit(l,shot,kind));shot.m_146870_();
     expected=new float[]{kind.equals("the_watcher")?7:kind.equals("deepling")?6.5f:10};
    }
    System.out.println("WILD EXPANDED REAL "+kind+" Lv"+lv+" bonus="+b+" damage="+actual);
    for(int i=0;i<expected.length;i++)try{exact(actual.get(i),expected[i],lv,b,kind+" contact "+i);}catch(AssertionError fail){failures.add(fail.getMessage());}
   }finally{m.m_146870_();}
  }
  req(failures.isEmpty(),"native expanded contact matrix: "+failures);
 }
 static void controls(MinecraftServer s)throws Exception{
  var l=s.m_129783_();var nec=mob(l,"irons_spellbooks:necromancer");scaled(l,nec,100);
  var spell=SpellRegistry.MAGIC_MISSILE_SPELL.get();
  var shot=new MagicMissileProjectile(l,nec);shot.setDamage(5.25f);join(l,shot);
  try{
   var mark=shot.getPersistentData().m_128469_(PactWildRanged.MARK).m_6426_();
   req(mark.m_128459_("factor")>1,"expanded actual snapshot");
   join(l,shot);req(mark.equals(shot.getPersistentData().m_128469_(PactWildRanged.MARK)),"repeated launch immutable");
   var data=shot.m_20240_(new CompoundTag());
   var loaded=new MagicMissileProjectile(l,nec);loaded.m_20258_(data);
   MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(loaded,l,true));
   req(mark.equals(loaded.getPersistentData().m_128469_(PactWildRanged.MARK)),"native saved projectile snapshot retained");
   exact(hit(l,loaded,"reload actual missile"),5.25f,100,bonus(nec),"reload actual missile");
   var noScale=new MagicMissileProjectile(l,nec);
   nec.getPersistentData().m_128379_("rpgleveling_no_scale",true);join(l,noScale);
   req(!noScale.getPersistentData().m_128441_(PactWildRanged.MARK),"no-scale owner never marked");
   nec.getPersistentData().m_128473_("rpgleveling_no_scale");
   var wrong=new IcicleProjectile(l,nec);join(l,wrong);
   req(WildRangedForgeCheck.isolated(spell.getDamageSource(wrong,nec),WildRangedForgeCheck.target(l))==6,"wrong direct spell source must not scale");
   var player=player(s,"WildSpellPlayer");
   var playerShot=new MagicMissileProjectile(l,player);join(l,playerShot);
   req(!playerShot.getPersistentData().m_128441_(PactWildRanged.MARK),"player spell not marked");
   shot.m_5602_(player);
   req(WildRangedForgeCheck.isolated(spell.getDamageSource(shot,player),WildRangedForgeCheck.target(l))==6,"re-owned projectile unchanged");
   var wrongOwner=mob(l,"irons_spellbooks:archevoker");scaled(l,wrongOwner,100);
   var wrongShot=new MagicMissileProjectile(l,wrongOwner);join(l,wrongShot);
   req(!wrongShot.getPersistentData().m_128441_(PactWildRanged.MARK),"wrong hostile owner unchanged");
   wrongOwner.m_146870_();
   var protectedTarget=WildRangedForgeCheck.target(l);protectedTarget.m_19880_().add("ik_pet");
   shot.m_5602_(nec);req(WildRangedForgeCheck.isolated(spell.getDamageSource(shot,nec),protectedTarget)==6,"protected target unchanged");
   var tower=Isekai.tower(s);var tm=mob(tower,"irons_spellbooks:necromancer");WildRangedForgeCheck.unmanaged(tower,tm,100);
   var towerShot=new MagicMissileProjectile(tower,tm);join(tower,towerShot);
   req(!towerShot.getPersistentData().m_128441_(PactWildRanged.MARK),"tower source unchanged");
   System.out.println("WILD EXPANDED OWNERSHIP RELOAD GUARDS PASS");
  }finally{shot.m_146870_();nec.m_146870_();}
 }
 static ServerPlayer player(MinecraftServer s,String name){
  var p=new ServerPlayer(s,s.m_129783_(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),name)){
   public void m_213846_(Component c){} public void m_5661_(Component c,boolean overlay){} public void m_9213_(Entity e){}
  };
  var wire=new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   public void m_129512_(net.minecraft.network.protocol.Packet<?> p){} public void m_243124_(net.minecraft.network.protocol.Packet<?> p,net.minecraft.network.PacketSendListener cb){}
  };
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(s,wire,p);p.m_143403_(net.minecraft.world.level.GameType.SURVIVAL);return p;
 }
 static void slimes(MinecraftServer s)throws Exception{
  var l=s.m_129783_();var pos=l.m_220360_();int x=pos.m_123341_()+6,z=pos.m_123343_()+6;
  var high=player(s,"WildSlimeHigh");var low=player(s,"WildSlimeLow");
  high.m_7678_(x+.5,309,z+.5,0,0);low.m_7678_(x+.5,309,z+.5,0,0);
  high.getCapability(PlayerLevelProvider.PLAYER_LEVEL).orElseThrow(()->new AssertionError("high cap")).setLevel(100);
  low.getCapability(PlayerLevelProvider.PLAYER_LEVEL).orElseThrow(()->new AssertionError("low cap")).setLevel(1);
  List<String> failures=new ArrayList<>();
  for(int trial=0;trial<6;trial++){
   String custom=trial==1?"Audit custom name":trial==2?"[Lv.100] Slime":null;
   boolean rare=trial==3, sameViewer=trial==4, exactLiteral=trial==5;
   l.m_6907_().add(high);
   Slime parent=(Slime)mob(l,"minecraft:slime");parent.m_7839_(4,true);
   if(custom!=null)parent.m_6593_(Component.m_237113_(custom));
   parent.m_7678_(x+.5,309,z+.5,0,0);
   var chance=com.rpgleveling.config.MobConfig.LEGENDARY_CHANCE;double savedChance=chance.get();
   try{if(rare)chance.set(1d);req(l.m_7967_(parent),"native parent spawn");}finally{if(rare)chance.set(savedChance);}
   if(rare)req(parent.getPersistentData().m_128451_("rpgleveling_rarity")==2&&!parent.getPersistentData().m_128461_("rpgleveling_affixes").isEmpty(),"native legendary affix fixture");
   if(exactLiteral){custom=parent.m_7770_().getString();parent.m_6593_(Component.m_237113_(custom));}
   int old=parent.getPersistentData().m_128451_("rpgleveling_level");req(old>=90,"high native parent level");
   if(!sameViewer){l.m_6907_().remove(high);l.m_6907_().add(low);}
   var killer=sameViewer?high:low;
   try{
    req(parent.m_6469_(killer.m_269291_().m_269075_(killer),parent.m_21233_()*12)&&!parent.m_6084_(),"actual parent death");
    var area=parent.m_20191_().m_82400_(5);parent.m_142687_(Entity.RemovalReason.KILLED);
    var children=l.m_6443_(Slime.class,area,c->c!=parent&&c.m_6084_()&&c.m_33632_()==2);
    req(children.size()>=2&&children.size()<=4,"native child count");
    for(var c:children){
     int now=c.getPersistentData().m_128451_("rpgleveling_level");var name=c.m_7770_();
     String label=name==null?"":name.getString();req(now>0&&(sameViewer?now>=90:now<old),"child true level stays natural");
     req(!c.getPersistentData().m_128441_(PactWild.STAR),"unmanaged child never inherits ISEKAI stars");
     int rarity=c.getPersistentData().m_128451_("rpgleveling_rarity");
     String head="[Lv."+now+"] "+(rarity>0?"★".repeat(rarity)+" ":"");
     boolean ok=custom==null?label.startsWith(head)&&(rarity!=0||!label.substring(head.length()).startsWith("★")):custom.equals(label);
     if(!ok)failures.add("old="+old+" child="+now+" label="+label+" custom="+custom);
     System.out.println("WILD SLIME REAL "+old+"->"+now+" HP="+c.m_21233_()+" childRarity="+rarity+" parentRare="+rare+" sameViewer="+sameViewer+" label="+label+" custom="+custom);
     c.m_146870_();
    }
   }finally{l.m_6907_().remove(high);l.m_6907_().remove(low);}
  }
  req(failures.isEmpty(),"native child label "+failures);
 }
 static void verify(MinecraftServer s)throws Exception{
  List<String> failures=new ArrayList<>();
  try{attacks(s);}catch(AssertionError t){failures.add(t.getMessage());}
  try{slimes(s);}catch(AssertionError t){failures.add(t.getMessage());}
  try{controls(s);}catch(AssertionError t){failures.add(t.getMessage());}
  req(failures.isEmpty(),String.join("; ",failures));
  System.out.println("WILD EXPANDED FORGE PASS");
 }
}
