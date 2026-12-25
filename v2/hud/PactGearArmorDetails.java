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
      add(a,Part.HEAD,x-.76,-9.38-t,-4.70,x+.76,-7.65,4.64,STEEL);
      add(a,Part.HEAD,x-.38,-9.64-t,-4.81,x+.38,-8.82,4.73,GOLDLIGHT);
     }
     if(named)add(a,Part.HEAD,-.64,-9.78-t,-4.86,.64,-8.62,-3.62,GOLDLIGHT);
    }
   }
   case 1->{
    // Sculpted shoulder caps follow the arms. Chest crest remains small
    // and does not occlude the player's hands, durability or armor trim.
    for(Part p:new Part[]{Part.RIGHT_ARM,Part.LEFT_ARM}){
     boolean right=p==Part.RIGHT_ARM;double center=right?-1:1;
     add(a,p,center-2.83-t,-3.24-t,-2.96,center+2.83+t,-1.16,2.96,STEEL);
     add(a,p,center-2.91-t,-3.30-t,-3.04,center+2.91+t,-2.79-t,3.04,GOLD);
     if(royal){
      double edge=center+(right?-1:1)*1.2;
      add(a,p,edge-1.24,-4.05-t,-2.78,edge+1.24,-2.78,2.78,EDGE);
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
    add(a,Part.BODY,a0-1.25,1.24,2.94,a0+1.25,10.45,3.48,named?STEEL:NAVY);
    add(a,Part.BODY,a0-.17,1.26,3.47,a0+.17,10.40,3.62,GOLD);
    if(royal)add(a,Part.BODY,a0-.51,8.38,3.60,a0+.51,9.43,3.78,GEM);
    add(a,Part.BODY,Math.min(0,sign*2.52),3.28,-3.28,Math.max(0,sign*2.52),3.56,-3.01,GOLDLIGHT);
   }else{
    Part leg=sign<0?Part.RIGHT_LEG:Part.LEFT_LEG;
    double x=sign*(slot==2?2.49:2.94);
    add(a,leg,x-.16,slot==2?1.3:8.44,-1.82,x+.16,slot==2?5.3:11.75,-1.21,GOLD);
   }
  }
  // Named lineages have their own silhouette: stepped crown of Tinh Ve,
  // inset Long Giap dragon ridges and Van Hanh boot wings. Keep compact
  // dimensions and the existing 25-panel per piece worst-case ceiling.
  if(named&&slot==0){
   for(int sign:new int[]{-1,1}){
    double x=sign*(royal?3.58:3.28);
    add(a,Part.HEAD,x-.35,-9.53-t,-4.75,x+.35,-8.38,-4.22,EDGE);
    if(royal)add(a,Part.HEAD,x-.21,-10.02-t,-4.65,x+.21,-9.42,-4.36,GOLDLIGHT);
   }
  }
  if(named&&slot==2){
   for(Part p:new Part[]{Part.RIGHT_LEG,Part.LEFT_LEG}){
    for(int j=0;j<(royal?3:2);j++){
     double y=4.40+j*.73;
     add(a,p,-.58-j*.14,y,-2.94-j*.035,.58+j*.14,y+.28,-2.60,j==0?GEM:EDGE);
    }
   }
  }
  if(named&&slot==3){
   for(Part p:new Part[]{Part.RIGHT_LEG,Part.LEFT_LEG}){
    double sign=p==Part.RIGHT_LEG?-1:1;
    double a0=sign*2.65;
    add(a,p,a0-.35,9.14,-1.6,a0+.35,10.33,1.2,EDGE);
    add(a,p,a0-.29,8.85,.75,a0+.29,9.78,2.02,GOLDLIGHT);
    if(royal)add(a,p,a0-.22,8.35,1.44,a0+.22,9.25,2.42,GEM);
   }
  }
  return List.copyOf(a);
 }
}

