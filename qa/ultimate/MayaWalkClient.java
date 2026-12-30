package vn.isekai;

import java.nio.file.*;
import java.util.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraft.client.Minecraft;

/** Automated input on a genuine graphical client, no direct position writes. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class MayaWalkClient {
 static List<double[]> route;static int index;
 @SubscribeEvent public static void move(MovementInputUpdateEvent e)throws Exception{
  String input=System.getProperty("isekai.ultimateWalkPlan","");
  if(input.isBlank())return;
  var mc=Minecraft.m_91087_();var p=mc.f_91074_;
  if(p==null||mc.f_91073_==null||mc.f_91080_!=null||p!=e.getEntity()||
     !mc.f_91073_.m_46472_().m_135782_().toString().equals("isekai:maydao"))return;
  if(route==null){
   var file=Path.of(input);if(!Files.isRegularFile(file))return;
   route=new ArrayList<>();
   for(String line:Files.readAllLines(file)){
    var a=line.split(" ");route.add(new double[]{Integer.parseInt(a[0])+.5,Integer.parseInt(a[1])+.5});
   }
   if(route.isEmpty()){route=null;return;}
  }
  var i=e.getInput();
  i.f_108568_=false;i.f_108569_=false;i.f_108570_=false;i.f_108571_=false;
  i.f_108567_=0;i.f_108566_=0;i.f_108572_=false;i.f_108573_=false;
  while(index<route.size()){
   var t=route.get(index);double dx=t[0]-p.m_20185_(),dz=t[1]-p.m_20189_(),d=Math.hypot(dx,dz);
   if(d<.17){index++;continue;}
   p.m_146922_((float)Math.toDegrees(Math.atan2(-dx,dz)));p.m_146926_(0);
   i.f_108568_=true;i.f_108567_=(float)Math.min(1,Math.max(.18,d*4));return;
  }
 }
}
