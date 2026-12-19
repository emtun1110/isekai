package vn.isekai;

// Client only. The proxy health ratio is synchronized by Titan.
final class PactCrown {
 static void draw(Sculpt.Shape<?> model,float time,float health){
  int tier=health>.667f?0:health>.334f?1:2;
  int gem=model.glow(tier==0?0x62edff:tier==1?0xffc450:0xff5169);
  double beat=Math.sin(time*.11);
  if(tier>0)model.wings(gem,29,7,16+tier*5,.22*beat);
  int n=6+tier*3;
  for(int i=0;i<n;i++){
   double angle=time*.035+2*Math.PI*i/n;
   double x=Math.cos(angle),z=Math.sin(angle);
   model.box(gem,13*x,48+2*beat+z*4,13*z,2,i%2==0?7:4,2,0,angle,x*.4);
   if(tier==2)model.box(0xfff8bf,20*x,22+z*9-beat*3,20*z,3,8,3,z*.55,angle,-x*.55);
  }
 }
}
