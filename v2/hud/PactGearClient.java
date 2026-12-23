package vn.isekai;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactGearClient{
 @SubscribeEvent public static void tooltip(ItemTooltipEvent e){
  var item=e.getItemStack();int grade=PactGearAffixes.grade(item);if(grade==0)return;
  var out=e.getToolTip();if(out.isEmpty())return;
  if(grade>=5)out.set(0,PactGearAffixes.coloredName(item.m_41786_().getString(),grade));
  int i=1;for(String s:PactGearAffixes.details(item))out.add(i++,Component.m_237113_(s));
 }
 @SubscribeEvent public static void colors(RenderTooltipEvent.Color e){
  int grade=PactGearAffixes.grade(e.getItemStack());if(grade<1)return;
  var c=PactGearCatalog.palette(grade);
  e.setBackgroundStart(c.background());e.setBackgroundEnd(c.bottom());e.setBorderStart(c.border());e.setBorderEnd(grade==12?PactGearCatalog.nameColor(grade,4)|0xff000000:c.border());
 }
 static long tick;
 @SubscribeEvent public static void ground(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END||++tick%10!=0)return;
  var mc=Minecraft.m_91087_();if(mc.f_91073_==null||mc.f_91074_==null)return;
  var level=(Level)(Object)mc.f_91073_;var player=(Entity)(Object)mc.f_91074_;
  var items=level.m_6443_(ItemEntity.class,player.m_20191_().m_82400_(16),d->PactGearAffixes.grade(d.m_32055_())>=5);
  items.sort(Comparator.comparingDouble(player::m_20280_));
  int count=0;
  for(var d:items){if(count++>=4)break;int g=PactGearAffixes.grade(d.m_32055_()),n=g>=10?14:8;
   for(int i=0;i<n;i++){
    if(!PactClientFxBudget.claim(level,level.m_46467_(),false))return;
    var at=PactGearCatalog.revealPoint(g,i,n,tick*.05);int c=at.color();
    var dust=new DustParticleOptions(new Vector3f((c>>16&255)/255f,(c>>8&255)/255f,(c&255)/255f),g>=10?1.2f:.75f);
    level.m_7106_(dust,d.m_20185_()+.40*at.x(),d.m_20186_()+.12+.45*at.y(),d.m_20189_()+.40*at.z(),0,.01,0);
   }
  }
 }
}
