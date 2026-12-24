package vn.isekai;
import java.util.*;
/** Pure additional native armor shapes; local pixels relative to animated body
 * parts. No item/player data is written, and no gameplay properties are read. */
final class PactGearArmorDetails {
 enum Part {HEAD,BODY,RIGHT_ARM,LEFT_ARM,RIGHT_LEG,LEFT_LEG}
 record Box(Part part,float x0,float y0,float z0,float x1,float y1,float z1,int material){}
 static final int STEEL=0,EDGE=1,NAVY=2,GOLD=4,GOLDLIGHT=5,GEM=8,GEMLIGHT=9;
 static void add(List<Box> a,Part p,double x0,double y0,double z0,double x1,double y1,double z1,int mat){
  a.add(new Box(p,(float)x0,(float)y0,(float)z0,(float)x1,(float)y1,(float)z1,mat));
 }
 static final Map<Integer,List<Box>> CACHE=cache();
 private static Map<Integer,List<Box>> cache(){var map=new HashMap<Integer,List<Box>>();for(int f=1;f<=46;f++)if(PactGearVisualProfile.armor(f))for(int g=5;g<=10;g++)map.put(f*16+g,build(f,g));return Map.copyOf(map);}
 static List<Box> boxes(int family,int grade){return family<1||family>46||grade<5||grade>10?List.of():CACHE.getOrDefault(family*16+grade,List.of());}
 private static List<Box> build(int family,int grade){
  int slot=family>=43?family-43:family-13;boolean named=family>=43,royal=grade>=9;double t=(grade-5)*.055;var a=new ArrayList<Box>();
  switch(slot){
   case 0->{
    // Open-face helm: only forehead brow and crown, never over the eyes.
    add(a,Part.HEAD,-3.65,-8.6,-5.17,3.65,-7.3,-4.82,STEEL);
    add(a,Part.HEAD,-1.0,-9.0-t,-5.28,1.0,-7.08,-4.78,GOLD);
    add(a,Part.HEAD,-.52,-8.54,-5.54,.52,-7.53,-5.22,GEM);
    if(royal){
     for(int sign:new int[]{-1,1}){
      double x=sign*2.9;
      add(a,Part.HEAD,x-.65,-9.18-t,-4.70,x+.65,-7.65,4.64,STEEL);
      add(a,Part.HEAD,x-.48,-9.36-t,-4.81,x+.48,-8.82,4.73,GOLDLIGHT);
     }
     if(named)add(a,Part.HEAD,-.64,-9.78-t,-4.86,.64,-8.62,-3.62,GOLDLIGHT);
    }
   }
   case 1->{
    // Sculpted shoulder caps follow the arms. Chest crest remains small
    // and does not occlude the player's hands, durability or armor trim.
    for(Part p:new Part[]{Part.RIGHT_ARM,Part.LEFT_ARM}){
     boolean right=p==Part.RIGHT_ARM;double center=right?-1:1;
     add(a,p,center-2.69-t,-3.08-t,-2.88,center+2.69+t,-1.16,2.88,STEEL);
     add(a,p,center-2.80-t,-3.14-t,-2.98,center+2.80+t,-2.69-t,2.98,GOLD);
     if(royal){
      double edge=center+(right?-1:1)*1.2;
      add(a,p,edge-1.50,-3.69-t,-2.82,edge+1.50,-2.78,2.82,EDGE);
      add(a,p,center-2.72,-1.12,-3.13,center+2.72,-.58,-2.90,GOLDLIGHT);
     }
     if(named)add(a,p,center-.65,-2.27,-3.32,center+.65,-.88,-3.07,GEM);
    }
    add(a,Part.BODY,-1.42,2.13,-3.30,1.42,4.90,-2.78,STEEL);
    add(a,Part.BODY,-.82,2.66,-3.52,.82,4.28,-3.26,GOLD);
    add(a,Part.BODY,-.47,3.08,-3.70,.47,3.85,-3.49,GEMLIGHT);
   }
   case 2->{
    for(Part p:new Part[]{Part.RIGHT_LEG,Part.LEFT_LEG}){
     add(a,p,-1.51,3.96,-2.67,1.51,6.86+t,-2.34,STEEL);
     add(a,p,-1.63,3.65,-2.80,1.63,4.38,-2.48,GOLD);
     if(royal)add(a,p,-.91,4.35,-2.88,.91,5.55,-2.59,named?GEM:EDGE);
    }
   }
   case 3->{
    for(Part p:new Part[]{Part.RIGHT_LEG,Part.LEFT_LEG}){
     add(a,p,-2.73-t,8.14,-2.73,2.73+t,8.94,2.73,STEEL);
     add(a,p,-2.81-t,8.10,-2.81,2.81+t,8.44,2.81,GOLD);
     if(royal)add(a,p,-1.62,9.14,-3.05,1.62,10.38,-2.69,named?GEM:EDGE);
    }
   }
  }
  // Twin lamellae on the outside of the wrists, an inset breast star
  // and a narrow split mantle. Leave arms, eyes and boot joints free.
  for(int sign:new int[]{-1,1}){
   if(slot==0){
    double x=sign*4.48;
    // Compact temple plate: keep the eye/cheek line free from the
    // thick gold strip. It hugs the existing inflated helmet upper rim.
    add(a,Part.HEAD,x-.28,-8.80-t,-4.10,x+.28,-7.05,-3.35,GOLD);
    if(royal)add(a,Part.HEAD,x-.21,-9.45-t,-4.20,x+.21,-7.3,-3.89,GEM);
   }else if(slot==1){
    Part arm=sign<0?Part.RIGHT_ARM:Part.LEFT_ARM;
    double x=sign*3.92;
    for(int j=0;j<2;j++)
     add(a,arm,x-.24,4.22+j*1.08,-2.4,x+.24,5.13+j*1.08,2.4,j==0?GOLD:STEEL);
    double a0=sign*2.32;
    add(a,Part.BODY,a0-1.25,1.24,2.94,a0+1.25,10.92,3.28,named?STEEL:NAVY);
    add(a,Part.BODY,a0-.14,1.26,3.26,a0+.14,10.89,3.39,GOLD);
    if(royal)add(a,Part.BODY,a0-.51,8.38,3.37,a0+.51,9.43,3.52,GEM);
    add(a,Part.BODY,Math.min(0,sign*2.52),3.28,-3.28,Math.max(0,sign*2.52),3.56,-3.01,GOLDLIGHT);
   }else{
    Part leg=sign<0?Part.RIGHT_LEG:Part.LEFT_LEG;
    double x=sign*(slot==2?2.49:2.94);
    add(a,leg,x-.16,slot==2?1.3:8.44,-1.82,x+.16,slot==2?5.3:11.75,-1.21,GOLD);
   }
  }
  return List.copyOf(a);
 }
}

