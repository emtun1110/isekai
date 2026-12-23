package vn.isekai;
import java.util.*;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** Registers standalone native resources; never changes globally installed item models. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class PactGearModelClient{
 static volatile Map<ResourceLocation,BakedModel> models=Map.of();
 private static ResourceLocation loc(String path){return new ResourceLocation("isekai",path);}
 @SubscribeEvent public static void additional(ModelEvent.RegisterAdditional e){
  for(String name:PactGearVisualProfile.models())e.register(loc(name));
 }
 @SubscribeEvent public static void baked(ModelEvent.BakingCompleted e){
  var found=new HashMap<ResourceLocation,BakedModel>();
  var missing=e.getModelManager().m_119409_();
  for(String name:PactGearVisualProfile.models()){var key=loc(name);var model=e.getModels().get(key);if(model!=null&&model!=missing)found.put(key,model);}
  models=Map.copyOf(found);
 }
 public static BakedModel model(ItemStack item,LivingEntity entity){
  if(item.m_41783_()!=null&&item.m_41783_().m_128441_("CustomModelData"))return null; // preserve an existing resource-pack override
  int f=PactGearAffixes.family(item),g=PactGearAffixes.grade(item);
  if(!PactGearVisualProfile.visual(f,g))return null;
  int d=0;
  if(item.m_41720_() instanceof net.minecraft.world.item.CrossbowItem&&net.minecraft.world.item.CrossbowItem.m_40932_(item))d=3;
  if(PactGearVisualProfile.bow(f)&&entity!=null&&entity.m_6117_()&&entity.m_21211_()==item){
   d=PactGearVisualProfile.draw(entity.m_21252_());
  }
  String path=PactGearVisualProfile.model(f,g,d);
  return path==null?null:models.get(loc(path));
 }
 public static ResourceLocation arrow(Arrow entity){
  var m=PactGearArrowState.get(entity.m_20148_());if(m==null)return null;
  String path=PactGearVisualProfile.arrow(m.family(),m.grade());
  return path==null?null:loc(path);
 }
 public static ResourceLocation armor(LivingEntity entity,EquipmentSlot slot){
  if(entity.m_20145_()||PactShadowVeilClient.hidden(entity))return null;
  var item=entity.m_6844_(slot);
  // Only native humanoid armor uses this overlay UV; custom mod geometry stays intact.
  if(!PactGearAffixes.id(item).startsWith("minecraft:"))return null;
  String path=PactGearVisualProfile.armorTexture(PactGearAffixes.family(item),PactGearAffixes.grade(item));
  return path==null?null:loc(path);
 }
}
