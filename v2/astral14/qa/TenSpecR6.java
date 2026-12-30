package vn.isekai;
import java.util.*;
import java.awt.Rectangle;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import vn.isekai.PactCareerMeshPlan.V;
class TenSpecR6{
 public static void main(String[] args)throws Exception{
  var taken=new ArrayList<Rectangle>();
  var image=javax.imageio.ImageIO.read(TenSpecR6.class.getResourceAsStream("/assets/isekai/textures/fx/sigil.png"));
  assert image.getWidth()==2048&&image.getHeight()==2048;
  for(int i=0;i<103;i++){
    int x=SigilDraw.col(i),y=SigilDraw.row(i),sz=SigilDraw.size(i);var rect=new Rectangle(x,y,sz,sz);
    assert x>=0&&y>=0&&x+sz<=2048&&y+sz<=2048;
    for(var prev:taken)assert !prev.intersects(rect);
    taken.add(rect);int pixels=0;
    for(int a=x;a<x+sz;a++)for(int b=y;b<y+sz;b++)if((image.getRGB(a,b)>>>24)>25)pixels++;
    assert pixels>100:i;
  }
  int n=0,casts=0;
  var styles=new TreeSet<Integer>();
  for(int k=0;k<32;k++)if(k!=26)for(int s=0;s<5;s++){
   String type=PactCareerFxPlan.skill(k,s).effect().name();
   for(int motion=1;motion<=2;motion++)for(boolean left:new boolean[]{true,false}){
    var p=new AstralPose();p.left=left;p.perform(k,type,40,s,motion);styles.add(p.style);
    for(int i=0;i<42;i++,p.tick())for(String bone:new String[]{"leftArm","rightArm","torso","head"}){
      var v=p.get3DTransform(bone,TransformType.ROTATION,.5f,Vec3f.ZERO);
      assert Float.isFinite(v.getX()+v.getY()+v.getZ());
      if(bone.equals("head")||i>=p.life)assert v==Vec3f.ZERO;
      n++;
    }assert !p.isActive();
   }
   for(int mode=0;mode<4;mode++){
    FrameBudget.begin(100000000L,mode,0,0);
    assert FrameBudget.cinema==(mode==3);
    boolean found=false;boolean hero=s==4&&(k==2||k==9||k==10);
    for(int i=0;i<30;i++){
     var list=SigilFx.frame(k,s,i+.42,30,.8,.6,5,List.of(new V(4,0,0)),0,2,true,true);
     if(list instanceof SigilFx.Batch b){
       assert b.decals.size()<=70&&list.size()+b.decals.size()<=144;
       for(var q:b.decals){
        assert q.id()>=0&&(q.id()<103||(k==9&&s==4&&q.id()<167))&&q.opacity()>0&&q.opacity()<=1;
        if(!hero&&q.id()>=16&&q.id()!=24)found=true;
       }
     }
     if(hero&&i>=8&&i<=23&&!list.isEmpty()){
         for(var q:list){for(var v:new PactCareerMeshPlan.Vertex[]{q.a(),q.b(),q.c(),q.d()})assert v.p().valid()&&Float.isFinite(v.alpha())&&v.alpha()>=0&&v.alpha()<=1;}
         if(list.size()>=8&&(! (list instanceof SigilFx.Batch b)||b.decals.size()<=(k==9?8:2)))found=true;
       }
       casts++;
    }
    assert found:k+" slot "+s+" preset "+mode;
   }
  }assert styles.size()==10:styles;
  System.out.println("PASS 103 atlas cells; "+n+" transform checks, "+styles+"; "+casts+" fractional steps, 155 slots x 4 modes; selected three check geometry instead of mandatory decals");
 }}
