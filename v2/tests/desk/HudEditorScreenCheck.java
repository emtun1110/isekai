package vn.isekai;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import com.mojang.blaze3d.vertex.PoseStack;
public final class HudEditorScreenCheck {
 public static void main(String[] args){
  for(int width:new int[]{250,280,320,500,854})for(int height:new int[]{155,200,315}){
   var d=new SmartDesk((HudLink.Frame)null);d.w=width-12;
   var f=new Font(){public int m_92895_(String s){return s.codePointCount(0,s.length())*5;}};
   d.gui=new GuiGraphics(){
    final PoseStack transform=new PoseStack();
    public PoseStack m_280168_(){return transform;}
    public int m_280182_(){return width;}
    public int m_280206_(){return height;}
   };
   d.surface=new ClientHud.Surface(d.gui,f);
   var s=Studio.of(d);
   for(int panel=0;panel<2;panel++){
    PactHudEditor.draw(s,d);
    var control=d.zones.stream().filter(h->!h.cmd().startsWith("~hudmove")).toList();
    for(int i=0;i<control.size();i++){
     var x=control.get(i);
     if(x.x()<0||x.y()<0||x.x()+x.w()>width||x.y()+x.h()>height)throw new AssertionError("out of screen: "+x);
     for(int j=0;j<i;j++){
      var y=control.get(j);
      if(x.x()<y.x()+y.w()&&y.x()<x.x()+x.w()&&x.y()<y.y()+y.h()&&y.y()<x.y()+x.h())
       throw new AssertionError(width+"×"+height+" "+x+" overlaps "+y);
     }
    }
    var required=panel==0?"~hudpick14":"~hudsimpleGeneralMode";
    if(control.stream().noneMatch(h->h.cmd().equals(required)))throw new AssertionError("missing "+required);
    PactHudEditor.action(s,d,"simpleGeneralPane");
   }
  }
  System.out.println("HUD EDITOR SCREEN PASS");
 }
}
