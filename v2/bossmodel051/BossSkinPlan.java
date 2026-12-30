package vn.isekai;
import java.util.*;
/** Original articulated fantasy humanoid meshes, no server or rendering dependency. */
final class BossSkinPlan {
 static final int PELVIS=0,CHEST=1,HEAD=2,LU=3,LF=4,LH=5,RU=6,RF=7,RH=8,LT=9,LS=10,LB=11,RT=12,RS=13,RB=14,HAIR=15,CAPE=16,SKIRT=17,WINGL=18,WINGR=19;
 static final int[][] PARENTS={{-1},{0},{1},{1},{3},{4},{1},{6},{7},{0},{9},{10},{0},{12},{13},{2},{1},{0},{1},{1}};
 record Identity(UUID uuid,int floor,long seen,int roomX,int lo,int hi){
  boolean inside(double x,double z){return Double.isFinite(x+z)&&x>=roomX+lo&&x<=roomX+hi+1&&z>=lo&&z<=hi+1;}
  boolean matches(UUID actual,long tick,double viewerX,double viewerZ,double actorX,double actorZ){
   return tick>=seen&&tick-seen<=100&&uuid.equals(actual)&&inside(viewerX,viewerZ)&&inside(actorX,actorZ);
  }
 }
 record V(float x,float y,float z,float u,float v){}
 record Quad(int part,int mat,V a,V b,V c,V d,float nx,float ny,float nz){}
 record Pivot(float x,float y,float z,int parent,int flex){}
 record Model(String name,List<Pivot> pivots,List<Quad> faces,List<List<Quad>> parts,List<List<Integer>> children){}
 static final String[] NAMES={"Mossbound Sentinel","Dune Reaper","Frost Oracle","Infernal Archivist","Tide Sovereign","Ember Herald","Coral Huntress","Lunar Knight","Void Seraph","Astral Emperor"};
 static int family(int floor){return Math.floorMod((Math.max(5,floor)-5)/10,10);}
 static int skin(int floor){return Math.floorMod((Math.max(5,floor)-5)/5,500);}
 static final Model[] MODELS=new Model[10];
 static {for(int i=0;i<10;i++)MODELS[i]=make(i,i*2);}
 // Keep only current room families in memory. All 500 milestone skins have
 // independent geometry/texture seed; beyond floor 2500 the catalogue cycles.
 private static final LinkedHashMap<Integer,Model> VARIANTS=new LinkedHashMap<>(8,.75f,true);
 static synchronized Model get(int floor){int skin=skin(floor);var m=VARIANTS.get(skin);if(m!=null)return m;
  if(VARIANTS.size()>=8)VARIANTS.remove(VARIANTS.keySet().iterator().next());
  m=make(family(5+skin*5),skin);VARIANTS.put(skin,m);return m;
 }
 static class B {
  final int f; final List<Quad> faces=new ArrayList<>(); final List<Pivot> p=new ArrayList<>();
  B(int f){this.f=f;}
  void pivot(float x,float y,float z){p.add(new Pivot(x,y,z,PARENTS[p.size()][0],0));}
  int bone(int parent,int flex,double x,double y,double z){int id=p.size();p.add(new Pivot((float)x,(float)y,(float)z,parent,flex));return id;}
  static V v(double x,double y,double z,float u,float v){return new V((float)x,(float)y,(float)z,u,v);}
  void quad(int part,int mat,V a,V b,V c,V d){float x=b.x-a.x,y=b.y-a.y,z=b.z-a.z,X=c.x-a.x,Y=c.y-a.y,Z=c.z-a.z;float nx=y*Z-z*Y,ny=z*X-x*Z,nz=x*Y-y*X;float ln=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);if(ln<1e-7)return;faces.add(new Quad(part,mat,a,b,c,d,nx/ln,ny/ln,nz/ln));}
  // Upright tapered elliptical section along Y. Chamfered, not cube chains.
  void rings(int part,int mat,int sides,float ox,float oz,float[][] r) {
   // close both ends using triangle quads, including scalp and feet.
   for(int end=0;end<=1;end++){
    float[] q=r[end==0?0:r.length-1];
    for(int j=0;j<sides;j++){
     double a=2*Math.PI*j/sides,b=2*Math.PI*(j+1)/sides;
     V center=v(ox,q[0],oz,.5f,.5f),l=v(ox+q[1]*Math.sin(a),q[0],oz+q[2]*Math.cos(a),(float)(.5+.5*Math.sin(a)),(float)(.5+.5*Math.cos(a))),h=v(ox+q[1]*Math.sin(b),q[0],oz+q[2]*Math.cos(b),(float)(.5+.5*Math.sin(b)),(float)(.5+.5*Math.cos(b)));
     if(end==0)quad(part,mat,center,h,l,l);else quad(part,mat,center,l,h,h);
    }
   }
   for(int row=0;row<r.length-1;row++)for(int j=0;j<sides;j++){
    float[] lo=r[row],hi=r[row+1];double a=2*Math.PI*j/sides,b=2*Math.PI*(j+1)/sides;
    float u=j/(float)sides,U=(j+1)/(float)sides,v=(float)row/(r.length-1),V=(float)(row+1)/(r.length-1);
    quad(part,mat,v(ox+lo[1]*Math.sin(a),lo[0],oz+lo[2]*Math.cos(a),u,v),v(ox+lo[1]*Math.sin(b),lo[0],oz+lo[2]*Math.cos(b),U,v),v(ox+hi[1]*Math.sin(b),hi[0],oz+hi[2]*Math.cos(b),U,V),v(ox+hi[1]*Math.sin(a),hi[0],oz+hi[2]*Math.cos(a),u,V));
   }
  }
  // Tapered plate/strand along any vector; hair, blades and layered jewelry.
  void shard(int part,int mat,double x,double y,double z,double tx,double ty,double tz,double width,double depth){
   double dx=tx-x,dy=ty-y,dz=tz-z,l=Math.sqrt(dx*dx+dy*dy+dz*dz);if(l<1e-6)return;dx/=l;dy/=l;dz/=l;
   double ux=-dy,uy=dx,uz=0,ul=Math.hypot(ux,uy);if(ul<.001){ux=1;uy=0;ul=1;}ux/=ul;uy/=ul;
   double vx=dy*uz-dz*uy,vy=dz*ux-dx*uz,vz=dx*uy-dy*ux;
   final int n=6;for(int j=0;j<n;j++){double a=2*Math.PI*j/n,b=2*Math.PI*(j+1)/n;
    V[] q=new V[4];double[] angles={a,b,b,a};for(int k=0;k<4;k++){boolean tip=k>=2;double t=tip?.06:1,co=Math.cos(angles[k])*width*t,si=Math.sin(angles[k])*depth*t;
     q[k]=v((tip?tx:x)+ux*co+vx*si,(tip?ty:y)+uy*co+vy*si,(tip?tz:z)+uz*co+vz*si,k==0||k==3?0:1,tip?1:0);}
    quad(part,mat,q[0],q[1],q[2],q[3]);
   }
  }
  void panel(int part,int mat,double[][] q){quad(part,mat,v(q[0][0],q[0][1],q[0][2],0,0),v(q[1][0],q[1][1],q[1][2],1,0),v(q[2][0],q[2][1],q[2][2],1,1),v(q[3][0],q[3][1],q[3][2],0,1));}
 }
 static Model make(int f,int design){
  B b=new B(f);double ornament=.92+.025*(design%7);float broad=new float[]{1.16f,.89f,.91f,.98f,1.10f,1.08f,.86f,1.02f,.94f,1.22f}[f]*(.94f+.012f*(design%11));
  float shoulder=.18f*broad;boolean robe=f==2||f==3||f==8;boolean hunter=f==1||f==6;boolean armor=f==0||f==5||f==7||f==9;
  b.pivot(0,.50f,0); b.pivot(0,.075f,0); b.pivot(0,.30f,0);
  for(int s=-1;s<=1;s+=2){b.pivot(s*shoulder,.24f,0);b.pivot(0,-.16f,0);b.pivot(0,-.145f,0);}
  for(int s=-1;s<=1;s+=2){b.pivot(s*.084f,0,0);b.pivot(0,-.24f,0);b.pivot(0,-.21f,0);}
  b.pivot(0,0,0);b.pivot(0,.25f,-.085f);b.pivot(0,0,0);b.pivot(-.14f,.20f,-.07f);b.pivot(.14f,.20f,-.07f);
  b.rings(PELVIS,1,10,0,0,new float[][]{{-.06f,.08f,.06f},{0,.15f,.085f},{.09f,.13f,.081f}});
  b.rings(CHEST,armor?2:1,16,0,0,new float[][]{{0,.099f*broad,.066f},{.05f,.113f*broad,.074f},{.11f,.132f*broad,.084f},{.19f,.172f*broad,.103f},{.23f,.173f*broad,.089f},{.28f,.127f*broad,.075f},{.30f,.063f,.050f}});
  if(armor){
   b.rings(CHEST,3,12,0,.014f,new float[][]{{.065f,.103f*broad,.072f},{.082f,.114f*broad,.08f},{.10f,.125f*broad,.083f}});
   b.rings(CHEST,2,12,0,.024f,new float[][]{{.10f,.102f*broad,.077f},{.155f,.156f*broad,.085f},{.22f,.166f*broad,.086f},{.255f,.127f*broad,.071f}});
  }else{
   for(int side=-1;side<=1;side+=2)b.shard(CHEST,3,side*.052,.285,.045,side*.09,.02,.069,.018,.009);
  }
  b.rings(CHEST,0,10,0,0,new float[][]{{.29f,.042f,.044f},{.34f,.041f,.045f}});
  b.rings(HEAD,0,16,0,0,new float[][]{{0,.040f,.039f},{.026f,.068f,.057f},{.073f,.084f,.068f},{.122f,.081f,.064f},{.158f,.066f,.047f},{.174f,.025f,.023f}});
  // Anime-inspired angular eyes, eyebrows and facial contour in separate textured planes.
  for(int s=-1;s<=1;s+=2){double x=s*.035;
   b.panel(HEAD,6,new double[][]{{x-.028,.087,.065},{x+.028,.085,.065},{x+.023,.105,.067},{x-.023,.107,.067}});
   b.shard(HEAD,7,x-.025,.111,.066,x+.026,.112,.066,.005,.004);
   b.shard(HEAD,0,s*.075,.085,0,s*.097,.106,-.002,.016,.012);
  }
  b.panel(HEAD,7,new double[][]{{-.017,.037,.052},{.017,.037,.052},{.014,.041,.054},{-.014,.041,.054}});
  // Crown of separate organic hair strands. Different fringe and long back
  // silhouettes for mages/reapers vs plated knights.
  // cap forms the coherent scalp; individually shaped locks drape over it.
  b.rings(HAIR,4,20,0,-.009f,new float[][]{{.102f,.082f,.071f},{.145f,.089f,.072f},{.172f,.070f,.057f},{.185f,.035f,.033f},{.190f,.006f,.008f}});
  int strands=(f==2||f==6||f==8?27:18)+Math.floorMod(design,5);
  for(int j=0;j<strands;j++){
   double a=(j+.11*(design%5))*2*Math.PI/strands, x=.066*Math.sin(a),z=.050*Math.cos(a), front=z>.02?1:0;
   double end=front==1?.12+.019*Math.sin(j*3):f==2||f==6||f==8?-.19:f==3?-.10: -.015;
   if(front==1&&Math.abs(x)>.045)end-=.035; if(front==0)end-=.004*(design%13);
   int lock=b.bone(HAIR,1,x,.169,z);
   double dx=x*.19,dy=end-.169,dz=z*.31;
   b.shard(lock,4,0,0,0,dx,dy*.61,dz*.70,.019,.017);
   int tip=b.bone(lock,2,dx,dy*.54,dz*.64);
   b.shard(tip,j%2==0?5:4,0,0,0,dx*.29,dy*.46,dz*.36,.010,.009);
   if(j%2==0)b.shard(lock,5,-x*.13,-.002,-z*.10,dx*.93,dy*.44,dz*.65,.010,.008);
  }
  for(int s=-1;s<=1;s+=2){
   int u=s<0?LU:RU,v=u+1,h=u+2,t=s<0?LT:RT,k=t+1,g=t+2;
   b.rings(u,1,10,0,0,new float[][]{{-.16f,.045f,.049f},{-.075f,.058f,.061f},{.0f,.078f,.074f},{.037f,.047f,.050f}});
   b.rings(v,2,10,0,0,new float[][]{{-.145f,.038f,.042f},{-.10f,.052f,.050f},{-.018f,.053f,.059f},{.015f,.037f,.040f}});
   b.rings(h,0,10,0,.008f,new float[][]{{-.073f,.024f,.022f},{-.036f,.036f,.034f},{.0f,.029f,.028f}});
   for(int j=0;j<4;j++){
    int finger=b.bone(h,3,-.023+j*.016,-.036,.009);
    b.shard(finger,0,0,0,0,-.001,-.032,.009,.008,.008);
    int tip=b.bone(finger,4,0,-.025,.007);
    b.shard(tip,0,0,0,0,-.002,-.031,.011,.006,.007);
   }
   b.rings(t,1,10,0,0,new float[][]{{-.24f,.046f,.053f},{-.12f,.072f,.075f},{-.02f,.081f,.080f}});
   b.rings(k,2,10,0,0,new float[][]{{-.21f,.040f,.048f},{-.14f,.054f,.059f},{-.04f,.064f,.065f},{0,.046f,.05f}});
   b.rings(g,2,10,0,.03f,new float[][]{{-.05f,.055f,.093f},{-.025f,.061f,.10f},{.03f,.044f,.065f}});
   // Individual nested pauldrons and shin leaves, stronger silhouette on guard/dragon.
   for(int j=0;j<(armor?3:robe?1:2);j++){
    b.shard(u,2,s*.018,.025-j*.022,-.045,s*((armor?.11:.076)+.012*j)*broad,-.048-j*.02,.028,.040,.032);
    b.shard(u,3,s*.01,.031-j*.022,.047,s*((armor?.12:.085)+.010*j)*broad,-.048-j*.02,.046,.012,.012);
   }
   b.shard(v,3,0,-.01,.052,s*.026,-.12,.053,.019,.008);
   b.shard(k,3,0,-.013,.065,0,-.185,.043,.02,.009);
   if(armor)for(int j=0;j<2;j++)b.shard(CHEST,3,s*(.11+j*.02),.222-j*.038,.11,s*(.021+j*.038),.158-j*.048,.11,.012,.006);
   else if(robe)b.shard(CHEST,5,s*.08,.25,.095,s*.02,.09,.093,.021,.008);
   // Family-specific head ornament: horns vs slender tiara vs feather crests.
   if(f==0||f==5||f==9)b.shard(HEAD,3,s*.058,.135,-.022,s*.126*ornament,.245+design%5*.008,-.045,.033,.024);
   else if(f==2||f==6||f==8){for(int j=0;j<4;j++)b.shard(HEAD,j%2==0?3:5,s*(.025+j*.013),.136,-.01,s*(.04+j*.025),.177+j*.012,.0,.012,.010);}
   else b.shard(HEAD,3,s*.065,.14,-.022,s*.09,.18,-.01,.017,.018);
  }
  // Layered skirt/coat with split panels and cape geometry; cloth can flap independently.
  int n=(robe?12:armor?8:hunter?4:6)+(design%2)*2;
  for(int i=0;i<n;i++){double a=(i+.25)*2*Math.PI/n, d=robe?.28:armor?.26:.20, w=robe?.24:armor?.18:.165;
   double length=(robe?(f==8?.39:.35):armor?.16:hunter?(i%2==0?.11:.18):.24)*ornament;
   double bx=.135*Math.sin(a),by=.03,bz=.093*Math.cos(a);
   int panel=b.bone(SKIRT,5,bx,by,bz);
   b.panel(panel,1,new double[][]{{.135*Math.sin(a-d)-bx,0,.093*Math.cos(a-d)-bz},{.135*Math.sin(a+d)-bx,0,.093*Math.cos(a+d)-bz},{w*Math.sin(a+d)-bx,-length-by,.15*Math.cos(a+d)-bz},{w*Math.sin(a-d)-bx,-length-by,.15*Math.cos(a-d)-bz}});
   b.shard(panel,3,.139*Math.sin(a)-bx,.025-by,.10*Math.cos(a)-bz,w*.95*Math.sin(a)-bx,-length+.02-by,.16*Math.cos(a)-bz,.009,.007);
  }
  if(f!=1&&f!=4&&f!=6){for(int j=0;j<7;j++){double x=(j-3)*.045; double length=robe?.57:f==9?.55:.36;
   int ribbon=b.bone(CAPE,6,x,0,-.01);
   b.panel(ribbon,1,new double[][]{{-.025,0,0},{.025,0,0},{x*.3+.035,-length*.55,-.07},{x*.3-.035,-length*.55,-.07}});
   int lower=b.bone(ribbon,7,x*.3,-length*.55,-.07);
   b.panel(lower,1,new double[][]{{-.035,0,0},{.035,0,0},{x*.3+.045,-length*.45,-.05},{x*.3-.045,-length*.45,-.05}});
   b.shard(lower,3,0,0,-.001,x*.3,-length*.45+.03,-.052,.008,.005);
  }}
  // Distinct silhouette families: guardian shield, scythe, spell rod,
  // grimoire, trident, glaive, bow, saber, feather wings, imperial lance.
  switch(f){
   case 0 -> {b.shard(RH,2,0,-.045,.03,0,.33,.03,.046,.022);for(int i=0;i<8;i++){double a=i*Math.PI/4;b.shard(LH,2,.06*Math.sin(a),-.025+.06*Math.cos(a),.055,.15*Math.sin(a),-.035+.17*Math.cos(a),.06,.05,.018);}b.shard(LH,3,0,.10,.09,0,-.19,.09,.02,.011);}
   case 1 -> {b.shard(RH,2,0,-.35,.035,0,.34,.035,.022,.022);for(int j=0;j<5;j++)b.shard(RH,5,j*.04,.30-j*.008,.035,(j+1)*.05,.24-j*.037,.035,.025,.012);}
   case 2,3,8 -> {b.shard(RH,3,0,-.29,.025,0,.39,.025,.018,.019);for(int j=0;j<8;j++){double a=j*Math.PI/4;b.shard(RH,5,.055*Math.sin(a),.36,.055*Math.cos(a),.010*Math.sin(a),.49,.010*Math.cos(a),.016,.013);}if(f==3)b.rings(LH,2,6,0,.09f,new float[][]{{-.11f,.086f,.024f},{.064f,.086f,.024f}});}
   case 4 -> {b.shard(RH,3,0,-.31,.03,0,.35,.03,.022,.02);for(int j=-1;j<=1;j++)b.shard(RH,5,j*.052,.30,.03,j*.086,.48,.03,.021,.011);}
   case 5,7,9 -> {b.shard(RH,3,0,-.18,.02,0,.17,.02,.025,.025);b.shard(RH,2,-.045,.08,.02,.045,.08,.02,.026,.020);b.shard(RH,5,0,.1,.02,.025,.53+(f==9?.12:0),.02,.057,.020);}
   case 6 -> {for(int j=-4;j<4;j++){double a=j*.23,aa=(j+1)*.23;b.shard(LH,3,.17*Math.cos(a),.25*Math.sin(a),.05,.17*Math.cos(aa),.25*Math.sin(aa),.05,.014,.014);}b.shard(LH,5,.1,-.20,.05,.1,.20,.05,.004,.004);}
  }
  if(f==5||f==6||f==8||f==9)for(int s=-1;s<=1;s+=2)for(int j=0;j<7+design%3;j++){
   int feather=b.bone(s<0?WINGL:WINGR,8,s*(.025+j*.024),.03-j*.01,-.04);
   double dx=s*(.175+j*.014),dy=.18-j*.048;
   b.shard(feather,j%3==0?3:4,0,0,0,dx,dy,-.05,.044,.017);
   b.shard(feather,5,0,0,-.012,dx*.80,dy*.8,-.052,.013,.006);
  }
  for(int j=0;j<5;j++)if(((design+1)&(1<<j))!=0){
   double a=(j-2)*.032;b.shard(CHEST,3,a,.136,.112,a,.101,.106,.013,.006);
  }
  if(design%3!=0)for(int side=-1;side<=1;side+=2)b.shard(HEAD,3,side*.081,.074,0,side*.086,.03-(design%4)*.009,.012,.010,.007);
  List<List<Quad>> byPart=new ArrayList<>();List<List<Integer>> children=new ArrayList<>();
  for(int i=0;i<b.p.size();i++){byPart.add(new ArrayList<>());children.add(new ArrayList<>());}
  for(var q:b.faces)byPart.get(q.part()).add(q);
  for(int j=1;j<b.p.size();j++)children.get(b.p.get(j).parent()).add(j);
  return new Model(NAMES[f],List.copyOf(b.p),List.copyOf(b.faces),byPart.stream().map(List::copyOf).toList(),children.stream().map(List::copyOf).toList());
 }
}
