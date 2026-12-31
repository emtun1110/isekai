package vn.isekai;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.world.entity.LivingEntity;
final class PactBossHudClient {
 private static PactBossHudData latest;
 private static Object connection;
 private static long received;
 static void accept(String body){
  if(body.equals("0")){latest=null;return;}
  var d=PactBossHudData.decode(body);if(d!=null){latest=d;connection=Minecraft.m_91087_().m_91403_();received=System.nanoTime();}
 }
 private static PactBossHudData scoped(){
  var mc=Minecraft.m_91087_();
  if(connection==null||mc.m_91403_()!=connection){latest=null;return null;}
  return latest!=null&&mc.f_91073_!=null&&latest.dimension().equals(mc.f_91073_.m_46472_().m_135782_().toString())?latest:null;
 }
 static PactBossHudData current(){var d=scoped();return d!=null&&System.nanoTime()-received<=7000000000L?d:null;}
 static boolean knownTarget(LivingEntity e){var d=scoped();return d!=null&&d.matches(e.m_19879_(),e.m_20148_(),e.m_9236_().m_46472_().m_135782_().toString());}
 static PactBossHudData target(LivingEntity e){return knownTarget(e)?current():null;}
 static void stats(GuiGraphics g,Font font,PactBossHudData data,int x,int y,int width,int hpColor,int armorColor){
  String hp=data.hpText(),armor=data.armorText();int hw=font.m_92895_(hp),aw=font.m_92895_(armor);
  float scale=Math.min(1f,width/(float)(hw+8+aw));
  var pose=g.m_280168_();pose.m_85836_();
  try{pose.m_85837_(x,y,0);pose.m_85841_(scale,scale,1f);
   g.m_280056_(font,hp,0,0,hpColor,true);g.m_280056_(font,armor,hw+8,0,armorColor,true);
  }finally{pose.m_85849_();}
 }
}
