package vn.isekai;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Coordinates relative to the new plaza. No replacement of the original settlement. */
final class PactVale {
 static final int Y=285,Z=-96;
 static BlockPos at(int x,int y,int z){return new BlockPos(x,Y+y,z+Z);}
 static boolean zone(BlockPos p){
  return p.m_123341_()>=-32&&p.m_123341_()<32&&p.m_123343_()>=-128&&p.m_123343_()<-64&&p.m_123342_()>=273&&p.m_123342_()<=305;
 }
 static int section(BlockPos p){return ((p.m_123341_()+32)>>4)+4*((p.m_123343_()+128)>>4);}
 final List<Map<BlockPos,BlockState>> sections=new ArrayList<>();
 final Map<String,BlockState> palette=new HashMap<>();
 void put(int x,int y,int z,String s){
  BlockPos p=at(x,y,z);
  if(!zone(p))throw new IllegalArgumentException(p.toString());
  var state=palette.computeIfAbsent(s,Island::block);
  if(state.m_60795_())throw new IllegalArgumentException(s);
  sections.get(section(p)).put(p,state);
 }
 void box(int x,int y,int z,int r,int t,int b,String s){
  for(int j=y;j<=t;j++)for(int i=x;i<=r;i++)for(int k=z;k<=b;k++)put(i,j,k,s);
 }
 void rock(int cx,int cz,int rx,int rz,int h){
  for(int x=-rx;x<=rx;x++)for(int z=-rz;z<=rz;z++){
   double d=Math.hypot((double)x/rx,(double)z/rz);
   if(d>1+.035*Math.sin(x*2+z*3))continue;
   int depth=1+(int)((1-d)*h);
   for(int i=depth;i>=0;i--)put(cx+x,-i,cz+z,i==0?"grass_block":i==1?"moss_block":i==depth?"calcite":(x+z+i)%6==0?"tuff":"stone");
  }
 }
 void tree(int x,int z,int h){
  for(int i=-3;i<=3;i++)for(int k=-3;k<=3;k++)for(int j=-1;j<=2;j++)
   if(i*i+k*k+3*j*j<=13)put(x+i,h+j,z+k,"cherry_leaves");
  box(x,1,z,x,h,z,"cherry_log");
  for(int d:new int[]{-1,1}){
   box(x+2*d,h-1,z,x+2*d,h,z,"cherry_log");
   put(x+d,h-1,z,"cherry_log");put(x+2*d,h-2,z,"pearlescent_froglight");
  }
 }
 void gate(int x,int z){
  for(int d:new int[]{-1,1}){
   box(x+d*2,1,z,x+d*2,5,z,"red_nether_bricks");
   put(x+d*3,3,z,"shroomlight");put(x+d*4,6,z,"dark_prismarine");
  }
  box(x-3,4,z,x+3,4,z,"mangrove_planks");
  box(x-4,5,z,x+4,5,z,"deepslate_tiles");put(x,3,z,"gold_block");
 }
 void house(int x,int z,int w,boolean shrine){
  box(x-w,0,z-3,x+w,0,z+3,"cherry_planks");
  for(int d:new int[]{-1,1}){
   box(x+w*d,1,z-3,x+w*d,3,z+3,"birch_planks");
   box(x+w*d,2,z-1,x+w*d,2,z+1,"white_stained_glass");
   for(int k:new int[]{-3,3}){
    box(x+w*d,1,z+k,x+w*d,4,z+k,"stripped_dark_oak_log");
    put(x+d*(w-1),3,z+k,"shroomlight");
   }
   box(x+2*d,1,z+3,x+2*d,4,z+3,"stripped_mangrove_log");
  }
  box(x-w+1,1,z-3,x+w-1,3,z-3,"stripped_birch_log");
  box(x-1,2,z-3,x+1,2,z-3,"yellow_stained_glass");
  for(int y=0;y<4;y++){
   int r=w+1-y;
   box(x-r,4+y,z-4+y,x+r,4+y,z+4-y,y==1?"mangrove_planks":"deepslate_tiles");
   for(int d:new int[]{-1,1})for(int k:new int[]{-1,1})put(x+d*r,5+y,z+k*(4-y),"dark_prismarine_slab");
  }
  box(x-1,8,z,x+1,8,z,"dark_prismarine");
  if(shrine){
   box(x-2,9,z-1,x+2,10,z+1,"red_nether_bricks");
   box(x-3,11,z-2,x+3,11,z+2,"deepslate_tiles");
   box(x-1,12,z-1,x+1,12,z+1,"dark_prismarine");
   box(x,13,z,x,14,z,"gold_block");put(x,1,z-1,"enchanting_table");
  }else{put(x-2,1,z-1,"loom");put(x+2,1,z-1,"crafting_table");}
 }
 void stall(int x,int z,String color){
  for(int d:new int[]{-2,2})box(x+d,1,z,x+d,3,z,"spruce_fence");
  box(x-2,1,z+1,x+2,1,z+1,"spruce_planks");
  for(int d=-2;d<=2;d++)box(x+d,4,z-1,x+d,4,z+1,d%2==0?color:"white_wool");
  put(x,3,z,"ochre_froglight");put(x,2,z+1,"flower_pot");
 }
 PactVale(){
  for(int i=0;i<16;i++)sections.add(new LinkedHashMap<>());
  rock(0,0,19,21,10);rock(-26,0,5,7,5);rock(26,0,5,7,5);rock(0,-27,6,4,5);rock(0,27,7,4,5);
  for(int k=-28;k<=28;k++){
   for(int d=-1;d<=1;d++){
    put(k,0,d,Math.abs(k)>16?"spruce_planks":"polished_andesite");
    put(d,0,k,Math.abs(k)>18?"spruce_planks":"polished_andesite");
   }
   if(Math.abs(k)>16&&Math.abs(k)<24)for(int d:new int[]{-2,2}){
    put(k,1,d,"cherry_fence");put(d,1,k,"cherry_fence");
    if(k%3==0){put(k,2,d,"lantern");put(d,2,k,"lantern");}
   }
  }
  for(int d:new int[]{-1,1}){
   house(8*d,-9,3,false);
   box(Math.min(0,8*d),0,-5,Math.max(0,8*d),0,-4,"cherry_planks");
   stall(5*d,-2,d==1?"cyan_wool":"pink_wool");
   tree(14*d,-6,5);tree(5*d,-15,5);tree(12*d,10,6);tree(6*d,16,5);tree(16*d,5,6);
   tree(26*d,-3,5);
   tree(4*d,27,5);
  }
  house(0,-27,4,true);gate(0,-17);gate(0,15);
  // Stepped waterfall captured by a stone basin, away from the footpaths.
  box(-29,0,1,-23,0,5,"prismarine");
  for(int y=1;y<=2;y++){
   box(-29,y,1,-29,y,5,"mossy_cobblestone");box(-23,y,1,-23,y,5,"mossy_cobblestone");
   box(-29,y,5,-23,y,5,"mossy_cobblestone");box(-29,y,1,-23,y,1,"mossy_cobblestone");
  }
  box(-28,1,4,-24,7,4,"moss_block");
  for(int d:new int[]{-28,-24})box(d,1,3,d,7,3,"calcite");
  box(-27,1,2,-25,7,2,"light_blue_stained_glass");
  box(-27,7,3,-25,7,3,"water");
  for(int x=-10;x<=-4;x++)for(int z=4;z<=12;z++)put(x,0,z,x==-7?"water":x==-8||x==-6?"grass_block":"moss_block");
  put(-7,0,12,"moss_block");put(-7,0,4,"moss_block");
  for(int z=4;z<=12;z++)for(int x=4;x<=10;x++)if((x==4||x==10||z==4||z==12)&&!(x==4&&z==7))put(x,1,z,"cherry_fence");
  box(8,1,10,9,1,11,"hay_block");
  stall(26,2,"orange_wool");
 }
 static boolean vacant(ServerLevel l,int n){
  int x=(n%4-2)*16,z=(n/4-8)*16;
  for(int i=x;i<x+16;i++)for(int k=z;k<z+16;k++)for(int y=273;y<=305;y++){
   var p=new BlockPos(i,y,k);
   if(!l.m_6857_().m_61937_(p)||!l.m_8055_(p).m_60795_())return false;
  }
  return true;
 }
 boolean install(ServerLevel l,int n){
  var cells=sections.get(n);
  for(var e:cells.entrySet()){
   var state=l.m_8055_(e.getKey());
   if(!state.m_60795_()&&state!=e.getValue())return false;
  }
  for(var e:cells.entrySet())if(l.m_8055_(e.getKey()).m_60795_()&&!l.m_7731_(e.getKey(),e.getValue(),2))return false;
  return true;
 }
}
