package vn.isekai;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class VanillaXp19 {
 @SubscribeEvent public static void draw(RenderGuiOverlayEvent.Pre event){
  if(!event.getOverlay().id().equals(VanillaGuiOverlay.EXPERIENCE_BAR.id()))return;
  var mc=Minecraft.m_91087_();var player=mc.f_91074_;
  if(player==null||mc.f_91072_==null||mc.f_91066_.f_92062_||!Royal.on()
    ||player.m_245714_()!=null||!mc.f_91072_.m_105288_())return;
  event.setCanceled(true);
  var g=event.getGuiGraphics();var pose=g.m_280168_();var font=mc.f_91062_;
  String level="XP "+player.f_36078_;
  int label=Math.max(42,font.m_92895_(level)+14);
  int start=label+4,width=360-start;
  int fill=Math.round(width*Math.min(1,Math.max(0,player.f_36080_)));
  pose.m_85836_();
  try{
   pose.m_85837_(g.m_280182_()/2-91,g.m_280206_()-29,0);
   pose.m_85841_(.5f,.5f,1);
   int gold=0xffffd48c,navy=0xff0a1629;
   g.m_280509_(0,2,label,14,gold);
   g.m_280509_(1,3,label-1,13,navy);
   g.m_280509_(label,3,364,13,navy);
   g.m_280509_(label,3,364,4,0xffaa906d);
   g.m_280509_(label,12,364,13,0xff75634c);
   g.m_280509_(362,3,364,13,gold);
   g.m_280509_(start,6,360,10,0xff2a4057);
   if(fill>0){
    g.m_280509_(start,6,start+fill,10,0xff50dbad);
    g.m_280509_(start,6,start+fill,7,0xffabffe1);
    g.m_280509_(start+fill-1,6,start+fill,10,0xffedffca);
   }
   for(int i=1;i<10;i++){int x=start+Math.round(width*i/10f);g.m_280509_(x,6,x+1,10,0x8209162a);}
   int x=(label-font.m_92895_(level))/2;
   g.m_280056_(font,"XP",x,4,0xff7af6ca,false);
   g.m_280056_(font,""+player.f_36078_,x+font.m_92895_("XP "),4,gold,false);
  }finally{pose.m_85849_();}
 }
}
