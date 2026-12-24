package vn.isekai;
import java.util.*;
/** Pure model/texture and FX identity. No client classes or saved item mutation. */
final class PactGearVisualProfile {
 static final int MAX_FAMILY=46;
 static boolean bow(int f){return f==7||f==18||f==35||f==36||f==37||f==42;}
 static boolean staff(int f){return f==8||f==9||f==19||f==40||f==41;}
 static boolean armor(int f){return f>=13&&f<=16||f>=43&&f<=46;}
 static boolean visual(int f,int g){return f>=1&&f<=MAX_FAMILY&&g>=1&&g<=maxGrade(f);}
 static int maxGrade(int f){return armor(f)?10:12;}
 static int crossbowDraw(int age,int ticks){long a=age,d=Math.max(1,ticks);return a<=0?0:a*3>=d*2?3:a*3>=d?2:1;}
 static int draw(int age){return age<=0?0:age<8?1:age<15?2:3;}
 static boolean shield(int f){return f==12;}
 static boolean designated(boolean tower,boolean relic,boolean customized){return !customized&&(tower||relic);}
 static int maxDraw(int f){return bow(f)?3:shield(f)?1:0;}
 static String model(int f,int g,int draw){return visual(f,g)?"item/gear/f"+f+"_b"+g+(maxDraw(f)>0&&draw>0?"_d"+Math.min(maxDraw(f),draw):""):null;}
 static String arrow(int f,int g){return bow(f)&&visual(f,g)&&g>=5?"textures/entity/gear/arrow_f"+f+"_b"+g+".png":null;}
 static String armorBase(int f,int g){return armor(f)&&visual(f,g)?"textures/models/armor/base_f"+f+"_b"+g+".png":null;}
 static String wings(int f,int g){return f==25&&visual(f,g)?"textures/entity/gear/wings_b"+g+".png":null;}
 static String armorTexture(int f,int g){return armor(f)&&g>=5&&g<=10?"textures/models/armor/gear_f"+f+"_b"+g+".png":null;}
 static int trailPoints(int g){return g<5?0:g>=9?7:4;}
 static int slashPoints(int g){return g<5?0:g>=9?16:10;}
 static double slashRadius(int g){return Math.min(2.0,1.2+.10*(g-5));}
 static PactGearCatalog.Fx slash(int f,int g,int i,int n,double yaw){
  double t=i/(double)Math.max(1,n-1),angle=yaw+(t-.5)*(g>=9?2.5:1.85),r=slashRadius(g);
  return new PactGearCatalog.Fx(r*Math.cos(angle),.95+.55*Math.sin(Math.PI*t),r*Math.sin(angle),i%3==0?PactGearCatalog.palette(g).glow():PactGearCatalog.signatureColor(f,g));
 }
 static List<String> models(){
  var out=new ArrayList<String>();for(int f=1;f<=MAX_FAMILY;f++)for(int g=1;g<=maxGrade(f);g++)if(visual(f,g))for(int d=0;d<=maxDraw(f);d++)out.add(model(f,g,d));return List.copyOf(out);
 }
}
