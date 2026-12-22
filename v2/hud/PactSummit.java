package vn.isekai;
import java.util.List;
import net.minecraft.server.level.*;
import vn.isekai.Isekai.Room;

final class PactSummit {
 static final String[] floors={"moss_block","prismarine_bricks","polished_blackstone_bricks","purpur_block","cut_sandstone","cherry_planks"};
 static final String[] lights={"verdant_froglight","sea_lantern","shroomlight","pearlescent_froglight","ochre_froglight","glowstone"};
 static final String[] walls={"mossy_stone_bricks","dark_prismarine","red_nether_bricks","end_stone_bricks","smooth_sandstone","stripped_cherry_wood"};
 static final String[] aspects={"Địa Mạch","Hải Triều","Hỏa Ấn","Hư Không","Cát Xoáy","Đào Vũ"};
 static final String[] mobs={"zombie_villager","husk","piglin_brute","wither_skeleton","witch","stray"};
 static int theme(Stage s){
  if(s.n==1000)return 3;
  if(s.n>500&&s.n<1000){
   int zone=(s.n-501)/10;
   return (new int[]{1,2,3,4,0}[zone/10]+zone%3)%6;
  }
  return Math.floorMod(s.zone+s.layout*2+(s.red?3:0),6);}
 static final String[] names={"Aster","Neris","Kael","Veyra","Iris","Orin","Selka","Doran","Ilva","Ruen","Anka","Soren","Eira","Tavi","Yara","Oryn","Mira","Lior","Fen","Kora"};
 static final String[] houses={"Sương Lam","Trăng Tàn","Mộc Tinh","Mây Bạc","Tro Hồng","Hắc Nhật","Băng Vực","Thủy Kính","Long Mạch","Thiên Hà"};
 static String title(String base,Stage s){
  if(PactPantheon.applies(s))return PactPantheon.name(s.n);
  int i=(s.n-1)/5;
  return names[i%20]+" "+houses[i/20%10]+(i>=200?" "+(1+i/200):"")+" • "+base+(s.local%10==5?" • "+aspects[theme(s)]:"");
 }
 static String elite(String cmd,Room r){
  if(!cmd.contains("ik_elite")||r.spire.elite<=0)return cmd;
  int i=(r.plan.n*7+r.phase*13)%200;
  String type=Spire.ELITE[r.spire.elite];
  return cmd.replace(type,names[i%20]+" "+houses[i/20]+" • "+type);
 }
 static String kind(String original,Stage s,boolean boss,int slot,int wave){
  if(boss||s.n<10||slot%2==0||(s.local+wave+slot)%3!=0)return original;
  int i=Math.floorMod(s.zone+slot+wave,6);
  return s.n<50?mobs[i%2]:mobs[i];
 }
 static void fill(ServerLevel l,Room r,int x,int y,int z,int u,int v,int w,String block){
  if(x<u&&(u-x+1)*(v-y+1)*(w-z+1)>8192){
   int mid=x+(u-x)/2;
   fill(l,r,x,y,z,mid,v,w,block);
   fill(l,r,mid+1,y,z,u,v,w,block);
   return;
  }
  Isekai.at(l,r,"fill ~"+x+" "+y+" ~"+z+" ~"+u+" "+v+" ~"+w+" "+block);
 }
 // Coordinates remain inside the original 2x2 chunk ticket. Leave the spawn and puzzle core intact.
 static void expand(ServerLevel l,Room r){
  int i=r.training?theme(r.plan):PactFrontier.map(r).biome;
  for(int d:new int[]{-1,1}){
   int a=d*13,b=d*15;
   fill(l,r,b,79,-15,b,91,15,walls[i]);
   fill(l,r,-14,79,b,14,91,b,walls[i]);
   for(int y:new int[]{79,91}){
    fill(l,r,a,y,-14,14*d,y,14,y==79?floors[i]:"tinted_glass");
    fill(l,r,-12,y,a,12,y,14*d,y==79?floors[i]:"tinted_glass");
   }
   fill(l,r,a,80,-14,14*d,90,14,"air");
   fill(l,r,-12,80,a,12,90,14*d,"air");
   for(int e:new int[]{-1,1}){
    int x=12*d,z=12*e;
    fill(l,r,9*d,80,9*e,14*d,86,14*e,"air");
    fill(l,r,9*d,79,9*e,14*d,79,14*e,floors[i]);
    boolean terrace=(r.plan.layout%3==0||d==e)==(i%2==0);
    if(terrace){
     fill(l,r,9*d,80,9*e,14*d,80,14*e,floors[i]);
     fill(l,r,x,81,z,14*d,81,14*e,walls[i]);
    }else{
     fill(l,r,x,80,z,x,86,z,walls[i]);
     fill(l,r,x,86,z,14*d,86,z,lights[i]);
    }
    fill(l,r,b,82,3*e,b,82,10*e,lights[i]);
    fill(l,r,3*e,82,b,10*e,82,b,lights[i]);
   }
  }
  if(PactSky.active(r))PactSky.build(l,r);
  if(!r.training){PactFrontier.build(l,r);PactFrontier.map(r).built=true;}
 }
 static boolean danger(int i,double x,double z){
  double radius=x*x+z*z;
  return switch(i){
   case 0->Math.abs(x)<3;
   case 1->Math.abs(z)<3;
   case 2->radius<36;
   case 3->radius>100;
   case 4->Math.abs(x-z)<4;
   default->Math.abs(x+z)<4;
  };
 }
 static final String[] warnings={"Rời trục X = 0","Rời trục Z = 0","Ra xa tâm 6 ô","Vào tâm 10 ô","Tránh đường chéo X = Z","Tránh đường chéo X = −Z"};
 static final String[] curses={"slowness","weakness","blindness","slowness","mining_fatigue","weakness"};
 static void pulse(ServerLevel l,Room r,List<ServerPlayer> party){
  PactAscent.pulse(l,r,party);
  int difficulty=PactFrontier.danger(r.plan);
  if(r.chief==null||!r.chief.m_6084_()||(r.plan.local%10!=5&&difficulty==0)||r.seconds<5||party.isEmpty())return;
  int period=15-difficulty*2,tick=r.seconds%period,i=(theme(r.plan)+difficulty*(r.seconds/period))%6;
  if(tick<5||tick>8)return;
  for(var p:party){
   if(p.m_284548_()!=l||!p.m_6084_())continue;
   boolean hit=danger(i,p.m_20185_()-r.x-0.5,p.m_20189_()-0.5);
   if(tick==8){
    if(hit)Isekai.fx(p,curses[i],3,0);
   }else{
    Isekai.bar(p,(hit?"§c⚠ ":"§a✓ ")+aspects[i]+" • "+(hit?warnings[i]:"An toàn")+" • "+(8-tick)+"s");
    if(hit)Isekai.cmd(p,"particle minecraft:flame ~ ~0.2 ~ 0.5 0.1 0.5 0.01 8");
   }
  }
 }
}
