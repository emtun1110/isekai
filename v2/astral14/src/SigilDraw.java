package vn.isekai;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import com.mojang.blaze3d.vertex.VertexConsumer;
final class SigilDraw{
 static final ResourceLocation atlas=new ResourceLocation("isekai","textures/fx/sigil.png");
 static final ResourceLocation flame=new ResourceLocation("isekai","textures/fx/phoenix.png");
 static int oldslot(int id){return id<24?id-1:id<40?id-2:id-18;}
 static int oldsize(int id){return ((id>=2&&id<=4)||id>=70)?128:id==0||id==24?512:id>=40&&id<56?128:256;}
 static int oldcol(int id){if(id>=70)return 1280+(id-70)/3*256+128*(1+(id-70)%3)%256;if(id==0||id==24)return id==0?0:512;if(id>=40&&id<56)return 1024+128*((id-40)%8);int n=oldslot(id);return n<4?1024+n*256:((n-4)%8)*256;}
 static int oldrow(int id){if(id>=70)return 256+(1+(id-70)%3)/2*128;if(id==0||id==24)return 0;if(id>=40&&id<56)return 128*((id-40)/8);int n=oldslot(id);return n<4?256:512+((n-4)/8)*256;}

 static int mini(int i){return switch(i){case 1->0;case 6->4;case 7->8;case 8->12;case 9->16;case 10->20;case 12->24;case 14->28;default->-1;};}
 static int block(int n){return switch(n){case 0->1;case 1->6;case 2->7;case 3->8;case 4->9;case 5->10;case 6->12;default->14;};}
 static int key(int id){
  if(id==79)return 15<<16|255;
  if(id==85)return 21<<16|255;
  int m=mini(id);
  if(id==15||id==21||id>=80){
    int j=id==15?0:id==21?1:id<85?id-78:id-79;
    m=(j/3)*4+1+j%3;
  }
  return m<0?id<<16|255:block(m/4)<<16|m%4;
 }
 static int size(int i){int k=key(i);return (k&255)==255?oldsize(k>>16):128;}
 static int col(int i){int k=key(i);return oldcol(k>>16)+((k&255)==255?0:128*(k%2));}
 static int row(int i){int k=key(i);return oldrow(k>>16)+((k&255)==255?0:128*((k&255)/2));}

 static final float[] U=new float[103],V=new float[103],span=new float[103];
 static {for(int id=0;id<U.length;id++){U[id]=(col(id)+1)/2048f;V[id]=(row(id)+1)/2048f;span[id]=(size(id)-2)/2048f;}}
 static float opacity(SigilFx.Tile q,double x,double y,double z){
    int id=q.id();
    float opacity=q.opacity();
    if(id>=16){
     double dx=x+(q.a().x()+q.c().x())*.5,dy=y+(q.a().y()+q.c().y())*.5,dz=z+(q.a().z()+q.c().z())*.5;
     double distance=dx*dx+dy*dy+dz*dz;
     if(distance<3.24)opacity*=.07f+.93f*(float)(distance/3.24);
     if(id>=79&&distance<6.25)opacity*=.38f+.62f*(float)(distance/6.25);
    }
    return opacity;
 }
 static void draw(List<PactCareerMeshRenderer.Frame> frames,Vec3 eye,MultiBufferSource.BufferSource src,Matrix4f m){
  boolean hasFire=false;
  for(int pass=0;pass<2;pass++){
  if(pass==1&&!hasFire)break;
  RenderType rt=RenderType.m_110473_(pass==0?atlas:flame);
  VertexConsumer buf=null;
  int limit=FrameBudget.quota(pass==0?120:36);if(limit<=0)return;
  int left=frames.size();
   if(pass==1){left=0;for(var f:frames)if(f.quads() instanceof SigilFx.Batch b&&!b.decals.isEmpty()&&b.decals.get(0).id()>=103)left++;}
   for(var frame:frames){
   int quota=pass==0?limit/Math.max(1,left--):0;
   if(!(frame.quads() instanceof SigilFx.Batch batch))continue;
   if(batch.decals.isEmpty())continue;
   boolean fire=batch.decals.get(0).id()>=103;
   hasFire|=fire;
   if(fire!=(pass==1))continue;
   if(pass==1)quota=limit/Math.max(1,left--);
   var p=frame.origin();
   double x=p.f_82479_-eye.f_82479_,y=p.f_82480_-eye.f_82480_,z=p.f_82481_-eye.f_82481_;
   double dist=x*x+y*y+z*z;if(dist>(FrameBudget.cinema?1600:900))quota=Math.min(quota,6);else if(dist>(FrameBudget.cinema?784:324))quota=Math.min(quota,14);
   if(quota<=0)continue;
   boolean fast=batch.decals.size()<=quota;
   // Draw the coil as a continuous unit under crowd pressure. Preserve the head at very low quotas.
   int body=0;boolean portrait=false;
   if(!fast){for(var tile:batch.decals)if(tile.id()==80&&opacity(tile,x,y,z)>=.018f)body++;}
   if(body>0)portrait=quota<body+1;
   for(int priority=0;priority<(fast?1:3)&&quota>0;priority++){
   int count=fast?batch.decals.size():0;
   if(!fast)for(var q:batch.decals)if(tier(q.id(),body>0,portrait)==priority&&opacity(q,x,y,z)>=.018f)count++;
   int take=Math.min(count,quota),cursor=0,position=0;
   if(take==0)continue;
   for(var q:batch.decals){
    if(!fast&&tier(q.id(),body>0,portrait)!=priority)continue;
    float opacity=opacity(q,x,y,z);
    if(!(opacity>=.018f))continue;
    if(!fast&&position++!=cursor*count/take)continue;
    cursor++;
    if(limit<=0||quota<=0)break;
    int id=q.id();
    float u,v,size;
    if(fire){
     int cell=id-103;
     if(cell<0||cell>=64)continue;
     u=((cell&7)*128+1)/1024f;v=((cell>>3)*128+1)/1024f;size=126f/1024f;
    }else{u=U[id];v=V[id];size=span[id];}
    quota--;FrameBudget.spent++;limit--;
    if(buf==null)buf=src.m_6299_(rt);
    put(buf,m,q.a(),x,y,z,u,v,q,opacity);
    put(buf,m,q.b(),x,y,z,u+size,v,q,opacity);
    put(buf,m,q.c(),x,y,z,u+size,v+size,q,opacity);
    put(buf,m,q.d(),x,y,z,u,v+size,q,opacity);
   }
  }
  }
  if(buf!=null)src.m_109912_(rt);
  }
 }
 static int tier(int id,boolean dragon,boolean portrait){
  if(!dragon)return FrameBudget.priority(id);
  if(id==79)return 0;
  if(id==80||id==81&&portrait)return portrait?3:0;
  return Math.max(1,FrameBudget.priority(id));
 }
 static void put(VertexConsumer b,Matrix4f m,PactCareerMeshPlan.V p,double x,double y,double z,float u,float v,SigilFx.Tile q,float opacity){
 int c=q.rgb();
 b.m_252986_(m,(float)(p.x()+x),(float)(p.y()+y),(float)(p.z()+z)).m_6122_(c>>16&255,c>>8&255,c&255,(int)(opacity*255)).m_7421_(u,v).m_86008_(655360).m_85969_(15728880).m_5601_(0,1,0).m_5752_();
 }
}
