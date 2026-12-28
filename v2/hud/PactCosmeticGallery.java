package vn.isekai;
import java.util.*;
/** Pure gallery layout and filtering rules, no Minecraft or transaction state. */
final class PactCosmeticGallery {
 record Art(double scale,double x,double y){}
 private static final int[][] ART_BOUNDS={
  {0,0,256,256},
  {85,54,170,201},
  {59,5,196,251},
  {66,5,190,251},
  {0,0,256,256},
  {53,5,203,251},
  {69,5,186,251},
  {0,0,256,256},
  {70,5,185,251},
  {18,5,237,251},
  {80,5,176,251},
  {0,0,256,256},
  {58,5,197,251},
  {35,5,220,251},
  {50,5,205,251},
  {79,5,177,251},
  {20,5,235,251},
  {40,5,215,251},
  {26,5,230,251},
  {55,5,200,251},
  {38,5,218,251},
  {42,5,214,251},
  {43,5,212,251},
  {0,0,256,256},
  {78,5,178,251},
  {0,0,256,256},
  {72,5,184,251},
  {55,5,201,251},
  {54,5,202,251},
  {48,5,208,251},
  {0,0,256,256},
  {47,5,208,251},
  {57,5,199,251},
  {57,5,199,251},
  {0,0,256,256},
  {77,5,179,251},
  {46,5,210,251},
  {77,5,179,251},
  {12,5,243,251},
  {52,5,203,251},
  {76,5,180,251},
  {66,5,189,251},
  {32,5,224,251},
  {49,5,206,251},
  {0,0,256,256},
  {50,5,206,251},
  {31,5,224,251},
  {0,0,256,256},
  {76,5,180,251},
  {59,5,196,251},
  {51,5,205,251},
  {0,0,256,256},
  {0,0,256,256},
  {5,5,251,251},
  {31,5,224,251},
  {31,5,224,251},
  {0,0,256,256},
  {0,0,256,256},
  {31,5,224,251},
  {33,5,222,251},
  {63,5,192,251},
  {59,5,196,251},
  {38,5,217,251},
  {10,5,245,251},
  {68,5,188,251},
  {22,5,233,251},
  {33,5,222,251},
  {0,0,256,256},
  {65,5,191,251},
  {49,5,206,251},
  {63,5,193,251},
  {69,5,186,251},
  {28,5,228,251}
 };
 static Art art(int id,int w,int h){
  int[] b=ART_BOUNDS[id];double scale=Math.min(w/(double)(b[2]-b[0]),h/(double)(b[3]-b[1]));
  return new Art(scale,(w-(b[2]-b[0])*scale)/2-b[0]*scale,(h-(b[3]-b[1])*scale)/2-b[1]*scale);
 }
 record Box(int x,int y,int w,int h){boolean contains(double a,double b){return a>=x&&a<x+w&&b>=y&&b<y+h;}}
 static int pageSize(int total){return 6;}
 static int last(int total){return Math.max(0,(total-1)/6);}
 static int cardHeight(int total,int page){return Math.min(6,Math.max(0,total-page*6))<=3?239:117;}
 static Box card(int total,int index){return card(total,0,index);}
 static Box card(int total,int page,int index){int h=cardHeight(total,page);return new Box(127+(index%3)*101,76+(index/3)*(h+5),97,h);}
 static int hit(int total,double x,double y){return hit(total,0,x,y);}
 static int hit(int total,int page,double x,double y){for(int i=0;i<Math.min(6,Math.max(0,total-page*6));i++)if(card(total,page,i).contains(x,y))return i;return -1;}
 static List<PactCosmeticCatalog.Model> filterAvailable(int tier,boolean allTiers,boolean sortName,String query,long visible){
  var all=PactCosmeticCatalog.models();
  return filter(tier,allTiers,sortName,query).stream().filter(model->(visible&(1L<<all.indexOf(model)))!=0).toList();
 }
 static List<PactCosmeticCatalog.Model> filter(int tier,boolean allTiers,boolean sortName,String query){
  String q=PactCosmeticCatalog.fold(query==null?"":query.trim());
  var stream=(allTiers?PactCosmeticCatalog.models():PactCosmeticCatalog.tier(tier)).stream().filter(r->PactCosmeticCatalog.fold(r.name()+" "+r.code()).contains(q));
  if(sortName)stream=stream.sorted(Comparator.comparing(r->PactCosmeticCatalog.fold(r.name())));
  else if(allTiers)stream=stream.sorted(Comparator.comparingInt(PactCosmeticCatalog.Model::tier).reversed());
  return stream.toList();
 }
}

