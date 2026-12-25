package vn.isekai;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Scoped substitution at the exact native bow/crossbow release. The original
 * vanilla call still runs and retains Forge sound hooks, route, RNG, pitch,
 * volume, distance, dimension and recipient checks. The broadcast wrapper
 * changes only this one sound packet for eligible listeners, once each.
 */
public final class PactGearLaunchAudio {
 public record Cue(String id,boolean crossbow){}
 public static final Map<String,String> RELEASES=Map.of(
  "gear_release_bow","gear_bow","gear_release_frost","gear_frost","gear_release_storm","gear_storm",
  "gear_release_shade","gear_arcane","gear_release_crossbow","gear_crossbow");
 private record Context(ServerPlayer owner,Cue cue,SoundEvent vanilla,SoundEvent replacement,double x,double y,double z,Set<ServerPlayer> listeners){}
 private static final ThreadLocal<Context> CURRENT=new ThreadLocal<>();
 public static Cue classify(ItemStack weapon,boolean crossbow){
  // Only the actual ISEKAI tower gear identity, all valid grades I–XII.
  // Unmarked vanilla and unrelated mod-native bows retain original sounds.
  if(weapon==null||weapon.m_41619_()||PactGearIdentity.tower(weapon)<=0)return null;
  int f=PactGearAffixes.family(weapon),g=PactGearAffixes.grade(weapon);
  if(!PactGearVisualProfile.bow(f)||!PactGearCatalog.valid(f,g))return null;
  if(crossbow!= (f==42))return null;
  return cue(f,crossbow);
 }
 static Cue cue(int family,boolean crossbow){
  return new Cue(crossbow?"gear_release_crossbow":switch(family){case 35->"gear_release_frost";case 36->"gear_release_storm";case 37->"gear_release_shade";default->"gear_release_bow";},crossbow);
 }
 static SoundEvent original(boolean crossbow){return crossbow?SoundEvents.f_11847_:SoundEvents.f_11687_;}
 public static void play(Level level,Player excluded,double x,double y,double z,SoundEvent sound,SoundSource source,float volume,float pitch,LivingEntity shooter,Cue cue){
  Context previous=CURRENT.get();
  try{
   // Mask outer scope even for a nested unclassified native release.
   CURRENT.remove();
   if(cue!=null&&shooter instanceof ServerPlayer owner&&level==owner.m_9236_()&&source==SoundSource.PLAYERS&&sound==original(cue.crossbow())){
    var replacement=ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("isekai",cue.id()));
    if(replacement!=null){
     var audience=new HashSet<>(PactGearVisualFx.audience(owner));audience.add(owner);
     CURRENT.set(new Context(owner,cue,sound,replacement,x,y,z,Set.copyOf(audience)));
    }
   }
   // Identical native invocation; Forge events and random seed preserved.
   level.m_6263_(excluded,x,y,z,sound,source,volume,pitch);
  }finally{if(previous==null)CURRENT.remove();else CURRENT.set(previous);}
 }
 private static double quantized(double d){return ((int)(d*8.0))/8.0;}
 public static Packet<?> packet(ServerGamePacketListenerImpl to,Packet<?> packet){
  var c=CURRENT.get();
  if(c==null||!(packet instanceof ClientboundSoundPacket s)||to==null||!c.listeners.contains(to.f_9743_)||
    s.m_263229_().m_203334_()!=c.vanilla||s.m_133458_()!=SoundSource.PLAYERS||
    s.m_133459_()!=quantized(c.x)||s.m_133460_()!=quantized(c.y)||s.m_133461_()!=quantized(c.z))return packet;
  // A mod that altered the original native sound event is not overridden.
  return new ClientboundSoundPacket(BuiltInRegistries.f_256894_.m_263177_(c.replacement),s.m_133458_(),
   s.m_133459_(),s.m_133460_(),s.m_133461_(),s.m_133462_(),s.m_133463_(),s.m_237848_());
 }
 static String alias(SoundEvent sound){
  String id=sound.m_11660_().toString();if(!id.startsWith("isekai:"))return null;String name=id.substring(7);return RELEASES.containsKey(name)?name:null;
 }
 private PactGearLaunchAudio(){}
}
