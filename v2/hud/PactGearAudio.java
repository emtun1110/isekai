package vn.isekai;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** Original cosmetic sound registry; owned by Forge on both matched peers. */
@Mod.EventBusSubscriber(modid="isekai",bus=Mod.EventBusSubscriber.Bus.MOD)
public final class PactGearAudio {
 @SubscribeEvent public static void register(RegisterEvent event){
  event.register(ForgeRegistries.Keys.SOUND_EVENTS,h->{for(String name:PactGearFxPlan.SOUND_IDS){var id=new ResourceLocation("isekai",name);h.register(id,SoundEvent.m_262824_(id));}for(String name:new java.util.TreeSet<>(PactGearLaunchAudio.RELEASES.keySet())){var id=new ResourceLocation("isekai",name);h.register(id,SoundEvent.m_262824_(id));}});
 }
 private PactGearAudio(){}
}
