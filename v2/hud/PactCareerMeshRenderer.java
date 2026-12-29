package vn.isekai;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** One bounded client pass shared by all job and shadow mesh scenes. Existing
 * translucent debug-quad render state is depth-tested; no global shader or state
 * modification, no wall-through overlays, no extra network packets.
 */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactCareerMeshRenderer {
 record Frame(Vec3 origin,List<PactCareerMeshPlan.Quad> quads){}
 static boolean castEnabled(){return CelestialFxSettings.enable(CelestialFxPreferences.Layer.CAST);}
 static boolean impactEnabled(){return CelestialFxSettings.enable(CelestialFxPreferences.Layer.IMPACT);}
 static int density(){return PactGearClient.density();}
 static int motion(){return CelestialFxSettings.get().motion();}
 // For QA-only observation through actual render event. No extra game packet.
 static int lastFaces;
 private static void vertex(VertexConsumer sink,Matrix4f mat,PactCareerMeshPlan.Vertex q,double x,double y,double z){
  int c=q.color();var p=q.p();
  sink.m_252986_(mat,(float)(x+p.x()),(float)(y+p.y()),(float)(z+p.z())).m_6122_(c>>16&255,c>>8&255,c&255,Math.max(0,Math.min(255,(int)(q.alpha()*255)))).m_5752_();
 }
 @SubscribeEvent public static void render(RenderLevelStageEvent e){
  if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
  lastFaces=0;
  var mc=Minecraft.m_91087_();if(mc.f_91073_==null||mc.f_91074_==null||density()>=2||!castEnabled()&&!impactEnabled())return;
  var cam=e.getCamera().m_90583_();int mode=density(),motion=motion();
  boolean cast=castEnabled(),impact=impactEnabled();
  var shadow=PactShadowFxClient.meshFrames(cam,e.getPartialTick(),mode,motion,cast,impact,2);
  var career=PactCareerVisualClient.meshFrames(cam,e.getPartialTick(),mode,motion,cast,impact,4);
  List<Frame> frames;
  if(shadow.isEmpty())frames=career;
  else if(career.isEmpty())frames=shadow;
  else{frames=new ArrayList<>(6);frames.addAll(shadow);frames.addAll(career);}
  if(frames.isEmpty())return;
  // Reserve room for every selected scene so a large older cast never prevents
  // the newer one from rendering. Sample uniformly when crowds share the cap.
  int cap=mode==0?PactCareerMeshPlan.FRAME_FACES:192,remaining=cap;
  var type=RenderType.m_269166_();var buf=mc.m_91269_().m_110104_();var sink=buf.m_6299_(type);
  var mat=e.getPoseStack().m_85850_().m_252922_();
  for(int i=0;i<frames.size()&&remaining>0;i++){
   var f=frames.get(i);var quads=f.quads();if(quads.isEmpty())continue;
   int quota=Math.min(quads.size(),Math.max(1,remaining/(frames.size()-i)));
   double x=f.origin().f_82479_-cam.f_82479_,y=f.origin().f_82480_-cam.f_82480_,z=f.origin().f_82481_-cam.f_82481_;
   for(int k=0;k<quota;k++){
    var q=quads.get((int)((long)k*quads.size()/quota));vertex(sink,mat,q.a(),x,y,z);vertex(sink,mat,q.b(),x,y,z);vertex(sink,mat,q.c(),x,y,z);vertex(sink,mat,q.d(),x,y,z);
   }
   lastFaces+=quota;remaining-=quota;
  }
  buf.m_109912_(type);
 }
 private PactCareerMeshRenderer(){}
}
