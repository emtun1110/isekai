package vn.isekai;
import java.util.*;
import net.minecraft.client.gui.Font;
final class TowerBoardCheck {
 static void require(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[] args){
  for(int w:new int[]{240,320,480,600,854})for(int h:new int[]{175,235,340}){
   var g=new HudCheck(w,h);
   var font=new Font(){public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}};
   var a=new PactAtlas(null);a.select(20);
   var p=new PactOverlay(g,font);
   a.paint(p,0,0);
   require(a.shownRows.stream().anyMatch(e->e.cmd().equals("khue tinh33 33")),"Keep merchant action");
   require(a.shownRows.stream().anyMatch(e->e.cmd().equals("khue tinh33 45")),"Missing legacy replay");
   for(int op:new int[]{46,47,48,49,50,51,52,53})require(a.shownRows.stream().anyMatch(e->e.cmd().equals("khue tinh33 "+op)),"Missing boss menu");
   require(a.shownRows.stream().anyMatch(e->e.cmd().equals("@41")),"Keep gateway to Mây Đào");
   if(!a.towerGroups())continue;
   require(a.hit(a.left+9,a.top+58)<0,"Filter row must not overlap a card");
   for(int i=1;i<=3;i++){
    a.m_6375_(a.left+7+(a.width-12)*(i*2+1)/8,a.top+60,0);
    final int group=i;
    require(a.towerGroup==i&&!a.shownRows.isEmpty()&&a.shownRows.stream().allMatch(e->PactTowerMenu.group(e.cmd())==group),"Click only changes group");
    a.paint(p,0,0);
    require(a.hit(a.left+9,a.top+a.gridTop()+3)==0,"First card click agrees with paint");
   }
   a.back();
   require(a.towerGroup==0,"Back resets group before leaving the tower page");
   a.groupTower(2);
   a.m_6375_(a.left+9,a.top+a.gridTop()+3,0);
   require(a.towerTitle.length()>0&&a.choice==null,"Opening a read-only row never prompts");
  }
  System.out.println("TOWER BOARD SCREEN PASS");
 }
}
