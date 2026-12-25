package vn.isekai;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.sounds.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;

/** Native release methods + real vanilla PlayerList broadcast packet routing
 * in a dedicated disposable Forge world. No synthetic sound replacement. */
@Mod.EventBusSubscriber(modid="isekai")
public final class GearReleaseSoundForgeCheck {
 static void ck(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 static String id(ClientboundSoundPacket p){return p.m_263229_().m_203334_().m_11660_().toString();}
 static List<ClientboundSoundPacket> releases(GearFreeCastForgeCheck.Wire w){
  return w.sounds.stream().filter(s->s.m_133458_()==SoundSource.PLAYERS&&(id(s).startsWith("isekai:gear_release_")||id(s).equals("minecraft:entity.arrow.shoot")||id(s).equals("minecraft:item.crossbow.shoot"))).toList();
 }
 static void exact(GearFreeCastForgeCheck.Wire w,String expected,int count,String label){
  var s=releases(w);ck(s.size()==count&&s.stream().allMatch(p->id(p).equals(expected)),label+" got "+s.stream().map(GearReleaseSoundForgeCheck::id).toList());
  for(var p:s)ck(Float.isFinite(p.m_133462_())&&Float.isFinite(p.m_133463_())&&p.m_133462_()>0&&p.m_133463_()>0,label+" native pitch and volume");
 }
 static ItemStack arrow(){return new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft:arrow")),64);}
 static ItemStack ordinary(boolean crossbow){return new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(crossbow?"minecraft:crossbow":"minecraft:bow")));}
 static void equip(ServerPlayer p,ItemStack weapon,InteractionHand hand){
  p.m_150109_().m_6836_(0,hand==InteractionHand.MAIN_HAND?weapon:ItemStack.f_41583_);
  p.m_8061_(EquipmentSlot.OFFHAND,hand==InteractionHand.OFF_HAND?weapon:ItemStack.f_41583_);
  p.m_150109_().m_6836_(1,arrow());
 }
 static void fire(ServerPlayer p,ItemStack weapon,InteractionHand hand,boolean crossbow){
  var level=p.m_284548_();equip(p,weapon,hand);var type=weapon.m_41720_();
  type.m_7203_(level,p,hand);type.m_5551_(weapon,level,p,0);p.m_5810_();
  if(crossbow){ck(CrossbowItem.m_40932_(weapon),"crossbow native loaded");type.m_7203_(level,p,hand);}
 }
 static final class Shots{
  final ServerPlayer owner;final ArrayList<Projectile> seen=new ArrayList<>();
  Shots(ServerPlayer p){owner=p;}
  @SubscribeEvent public void add(EntityJoinLevelEvent e){if(e.getEntity() instanceof Projectile a&&a.m_19749_()==owner)seen.add(a);}
 }
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var s=e.getServer();var level=s.m_129783_();
  var a=new GearFreeCastForgeCheck.Wire();var b=new GearFreeCastForgeCheck.Wire();var c=new GearFreeCastForgeCheck.Wire();var d=new GearFreeCastForgeCheck.Wire();
  var p=GearFreeCastForgeCheck.player(s,a,"AudioNative");var near=GearFreeCastForgeCheck.player(s,b,"AudioNear");var muted=GearFreeCastForgeCheck.player(s,c,"AudioReduced");var far=GearFreeCastForgeCheck.player(s,d,"AudioFar");
  List<ServerPlayer> actors=List.of(p,near,muted,far);List<ServerPlayer> online=null;var capture=new Shots(p);var old=Star.srv;
  try{
   // The native PlayerList view is unmodifiable. Test temporarily registers
   // disposable fake connections in the actual list (no external sessions).
   var f=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11196_");f.setAccessible(true);
   @SuppressWarnings("unchecked") var players=(List<ServerPlayer>)f.get(s.m_6846_());online=players;players.addAll(actors);level.m_6907_().addAll(actors);
   Star.srv=s;MinecraftForge.EVENT_BUS.register(capture);
   double x=level.m_220360_().m_123341_()+.5,z=level.m_220360_().m_123343_()+.5,y=309;
   p.m_7678_(x,y,z,0,0);near.m_7678_(x+3,y,z,0,0);muted.m_7678_(x+4,y,z,0,0);far.m_7678_(x+100,y,z,0,0);
   Pact.set(muted,"fps",1);
   int cases=0;
   for(int fam:new int[]{7,35,36,37,42})for(int grade:new int[]{1,5,12})for(InteractionHand hand:InteractionHand.values()){
    var weapon=GearFreeCastForgeCheck.weapon(fam,grade);boolean cross=fam==42;
    var cue=PactGearLaunchAudio.classify(weapon,cross);ck(cue!=null,"exact actual marked bow classification "+fam+"/"+grade);
    for(var wire:List.of(a,b,c,d))wire.sounds.clear();int before=capture.seen.size();
    fire(p,weapon,hand,cross);ck(capture.seen.size()==before+1,"actual one native projectile");
    exact(a,"isekai:"+cue.id(),1,"own:"+fam+"/"+grade+"/"+hand);
    exact(b,"isekai:"+cue.id(),1,"eligible nearby");
    exact(c,cross?"minecraft:item.crossbow.shoot":"minecraft:entity.arrow.shoot",1,"reduced FX peer preserves vanilla");
    ck(releases(d).isEmpty(),"far receives no sound");
    cases++;
   }
   for(boolean cross:new boolean[]{false,true})for(var hand:InteractionHand.values()){
    var weapon=ordinary(cross);ck(PactGearLaunchAudio.classify(weapon,cross)==null,"ungraded native sound fallback");
    for(var wire:List.of(a,b,c,d))wire.sounds.clear();
    fire(p,weapon,hand,cross);String expected=cross?"minecraft:item.crossbow.shoot":"minecraft:entity.arrow.shoot";
    exact(a,expected,1,"ordinary vanilla own");exact(b,expected,1,"ordinary vanilla near");exact(c,expected,1,"ordinary vanilla reduced");ck(releases(d).isEmpty(),"ordinary far no sound");
   }
   var broken=GearFreeCastForgeCheck.weapon(7,12);broken.m_41721_(broken.m_41776_()-1);
   for(var wire:List.of(a,b,c,d))wire.sounds.clear();
   fire(p,broken,InteractionHand.MAIN_HAND,false);exact(a,"isekai:gear_release_bow",1,"last durability release still classified");
   // Scope is restored before unrelated native mob or manual vanilla sounds.
   for(var wire:List.of(a,b,c,d))wire.sounds.clear();
   level.m_6263_(null,x,y,z,SoundEvents.f_11687_,SoundSource.PLAYERS,1,1);
   exact(a,"minecraft:entity.arrow.shoot",1,"unrelated same-position vanilla release unaffected");
   exact(b,"minecraft:entity.arrow.shoot",1,"unrelated nearby unchanged");
   // A concealed actor's own cue stays custom; non-owner receives no new identity.
   for(var wire:List.of(a,b,c,d))wire.sounds.clear();
   p.m_6842_(true);fire(p,GearFreeCastForgeCheck.weapon(7,12),InteractionHand.MAIN_HAND,false);p.m_6842_(false);
   exact(a,"isekai:gear_release_bow",1,"concealed owner");exact(b,"minecraft:entity.arrow.shoot",1,"concealed peer no identity leak");
   for(String alias:PactGearLaunchAudio.RELEASES.keySet())ck(ForgeRegistries.SOUND_EVENTS.containsKey(new ResourceLocation("isekai",alias)),"registered alias "+alias);
   System.out.println("GEAR RELEASE SOUND FORGE PASS "+cases+" marked family/tier/hand releases, 4 vanilla, broken, hidden, same-position unrelated, exact single packets");
  }catch(Throwable t){System.out.println("GEAR RELEASE SOUND FORGE FAIL");t.printStackTrace();}
  finally{p.m_6842_(false);Pact.set(muted,"fps",0);MinecraftForge.EVENT_BUS.unregister(capture);for(var x:capture.seen)x.m_146870_();level.m_6907_().removeAll(actors);if(online!=null)online.removeAll(actors);Star.srv=old;}
 }
}
