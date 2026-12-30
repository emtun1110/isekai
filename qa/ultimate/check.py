"""Isolated unit regressions. No Forge, network or real worlds."""
from pathlib import Path
import subprocess as sp,tempfile
root=Path(__file__).resolve().parents[2]
src=root/'v2'
draw=(src/'astral14/src/SigilDraw.java').read_text()
plan=(src/'hud/PactCareerMeshPlan.java').read_text()
sync=(src/'hud/GallerySync.java').read_text()
motion=(src/'hud/GalleryMotion.java').read_text()
pacer=src/'hud/GalleryPacer.java'
# Test the same vertex selection without GL or a running client.
fixtures=draw[:draw.index('import net.minecraft')]+draw[draw.index('final class SigilDraw'):draw.index(' static void put(')]+"""
 static int vertices;
 static void put(VertexConsumer v,Matrix4f m,PactCareerMeshPlan.V p,double x,double y,double z,float u,float w,SigilFx.Tile q,float opacity){vertices++;}
}
record ResourceLocation(String a,String b){}
class Vec3{double f_82479_,f_82480_,f_82481_;}
class Matrix4f{}
class RenderType{static RenderType m_110473_(ResourceLocation r){return new RenderType();}}
class MultiBufferSource{static class BufferSource{VertexConsumer m_6299_(RenderType rt){return new VertexConsumer();}void m_109912_(RenderType rt){}}}
class VertexConsumer{}
class PactCareerMeshRenderer{record Frame(Vec3 origin,SigilFx.Batch quads){}}
class FrameBudget{static boolean cinema; static int spent;static int priority(int n){return 0;}static int quota(int n){return n;}}
class SigilFx{
 record Tile(int id,PactCareerMeshPlan.V a,PactCareerMeshPlan.V b,PactCareerMeshPlan.V c,PactCareerMeshPlan.V d,int rgb,float opacity){}
 static class Batch extends java.util.ArrayList<PactCareerMeshPlan.Quad>{java.util.List<Tile> decals=new java.util.ArrayList<>();}
}
class PactCareerMeshPlan{
"""+plan[plan.index(' record V('):plan.index(' private static V v(')]+'}\n'
fixtures+='class Selection { static final int COUNT=58;'+sync[sync.index(' static class Transfer{'):sync.index(' // A validated motion')]+'}\n'
if not pacer.exists():
 assert 't.age%4==0' in sync and 't.age%4!=0' in motion
 fixtures+="""
 class GalleryPacer {
  int tick;
  void advance(){tick++;}
  void leave(java.util.UUID id){}
  boolean due(java.util.UUID id,boolean motion){return tick%4==0;}
 }
 """
else:
 assert 'pacer.due(Isekai.id(p),false)' in sync and 'pacer.due(Isekai.id(p),true)' in motion
with tempfile.TemporaryDirectory() as tmp:
 p=Path(tmp);(p/'Geometry.java').write_text(fixtures)
 sp.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-d',tmp,str(p/'Geometry.java'),str(root/'qa/ultimate/Probe.java')]+([str(pacer)] if pacer.exists() else []),check=True)
 sp.run(['java','-ea','-cp',tmp,'vn.isekai.Probe'],check=True)
