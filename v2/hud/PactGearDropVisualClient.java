package vn.isekai;
import net.minecraft.world.entity.item.ItemEntity;
/** Client-only adaptation for designated rare equipment; no Forge config
 * value is modified and unrelated mod/vanilla items follow their native path. */
public final class PactGearDropVisualClient {
 private static int grade(ItemEntity entity){
  if(entity==null)return 0;var item=entity.m_32055_();
  if(PactGearModelClient.customized(item))return 0;
  int t=PactGearIdentity.tower(item);
  if(t>=5&&t<=12)return t;
  int armor=item.m_41720_() instanceof net.minecraft.world.item.ArmorItem?Relics.tier(item):0;return armor>=5&&armor<=10?armor:0;
 }
 public static boolean managed(ItemEntity entity){return grade(entity)>0;}
 public static double clamp(ItemEntity entity,int property,double value){
  int g=grade(entity);if(g>0&&!CelestialFxSettings.enable(CelestialFxPreferences.Layer.DROP)&&(property==PactGearDropVisualProfile.ALPHA||property==PactGearDropVisualProfile.GLOW))return 0;
  return g>0?PactGearDropVisualProfile.clamp(property,value,g,PactGearClient.density()):value;
 }
}
