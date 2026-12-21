package vn.isekai;

import net.minecraft.client.gui.Font;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class EquipmentAtlasCheck {
 static void require(boolean ok,String detail){if(!ok)throw new AssertionError(detail);}
 public static void main(String[] args){
  for(int width:new int[]{320,599,600,854}){
   boolean wide=width>=600;
   var g=new HudCheck(width,180+(wide?50:0));var p=new PactOverlay(g,new Font(){
    public int m_92895_(String s){return g.ctx.getFontMetrics().stringWidth(s);}
   });
   var atlas=new PactAtlas(null);atlas.select(8);
   var info=new String[30];Arrays.fill(info,"");info[10]="Chân • Giày Mầm xanh • Bền 65/100";
   var details=new ArrayList<>(List.of("Độ hiếm: Tinh xảo (2/10)","Độ bền: 65/100","Giáp: +3"));
   for(int i=1;i<=8;i++) details.add("Hiệu ứng "+i+" trong tháp");
   info[29]=PactGearDetail.encode(2,"Giày Mầm xanh",details);
   PactWire.profile=info;PactWire.updated=System.nanoTime();
   atlas.paint(p,0,0);
   int entry=-1;
   for(int i=0;i<atlas.shownRows.size();i++)if(PactAtlas.equipmentSlot(atlas.shownRows.get(i))==2){entry=i;break;}
   require(entry>=0,"equipment row present");
   atlas.page=entry/atlas.capacity;int local=entry%atlas.capacity;
   int x=atlas.left+9+local%atlas.cols*atlas.cw,y=atlas.top+atlas.gridTop()+local/atlas.cols*PactAtlas.ROW_STEP+1;
   g.text.clear();atlas.paint(p,x,y);
   String hover=String.join(" ",g.text);
   require(!hover.contains("Dữ liệu từ máy chủ"),"placeholder removed");
   require(wide?hover.contains("65/100")&&hover.contains("Giáp: +3"):hover.contains("Bấm để xem độ bền"),"hover panel or narrow hint");
   atlas.m_6375_(x,y,0);g.text.clear();atlas.paint(p,x,y);
   require(atlas.gearSlot==2&&g.text.contains("Giày Mầm xanh")&&g.text.contains("Độ bền: 65/100"),"open full details at "+width);
   if(atlas.gearMaxScroll>0){
    for(int i=0;i<8;i++)atlas.m_6050_(x,y,-1);
    g.text.clear();atlas.paint(p,x,y);
    require(g.text.contains("Hiệu ứng 8 trong tháp"),"scroll reaches last effect");
   }
   atlas.m_7933_(256,0,0);
   require(atlas.tab==8&&atlas.gearSlot==-1&&atlas.choice==null,"keep tab on close");
  }
  PactWire.profile=new String[0];
  System.out.println("EQUIPMENT ATLAS WIDE/NARROW PASS");
 }
}
