package vn.isekai;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.*;
import static vn.isekai.Royal.*;
class Trail32{
 static BlockPos pin;static java.lang.ref.WeakReference<Object> world=new java.lang.ref.WeakReference<>(null);
 static boolean active(){return pin!=null&&world.get()==mc().f_91073_;}
 static void toggle(){if(active()){pin=null;return;}var p=mc().f_91074_;var hit=p.m_19907_(144,1,false);
 pin=hit instanceof BlockHitResult h&&hit.m_6662_()!=HitResult.Type.MISS?h.m_82425_():p.m_20183_();world=new java.lang.ref.WeakReference<>(mc().f_91073_);}
 static String direction(){var p=mc().f_91074_;double dx=pin.m_123341_()+.5-p.m_20185_(),dz=pin.m_123343_()+.5-p.m_20189_();
 double a=Math.atan2(dz,dx)-Math.toRadians(p.m_146908_()+90);
 int index=Math.floorMod((int)Math.round(a*4/Math.PI),8);
 int dist=(int)Math.round(Math.hypot(dx,dz));
 return (dist<3?"Đã đến":new String[]{"Trước","Trước P","Phải","Sau P","Sau","Sau T","Trái","Trước T"}[index]+" "+dist+"m")+" • Y "+pin.m_123342_();}
}
