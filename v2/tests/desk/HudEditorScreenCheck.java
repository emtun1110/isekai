package vn.isekai;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import com.mojang.blaze3d.vertex.PoseStack;
public final class HudEditorScreenCheck {
 public static void main(String[] args)throws Exception{
  Class.forName("vn.isekai.Overlay");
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
   PactFood.unified=true;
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
   if(PactBattleHud.foodFits(width,height)){
    if(d.zones.stream().anyMatch(h->h.cmd().equals("~hudfoodMove")))throw new AssertionError("duplicated food");
    var united=PactFood.solve(s.edit.active(),600,300,false,true);
    if(united[0]==null||united[1]!=null||united[2]!=null||united[3]!=null)throw new AssertionError("combined panels");
    PactHudEditor.action(s,d,"aurora");
    for(int size:new int[]{70,100,150})for(int ax:new int[]{0,500,1000})for(int ay:new int[]{0,500,1000}){
     var value=new PactFood.Settings(ax,ay,size,true);
     float scale=SmartPanel.scale(width,height);
     int wh=(int)(height/scale);
     var boxes=s.edit.active().solve((int)(width/scale)-16,wh-(int)Math.ceil(49/scale)-11-PactFood.reserve(wh,scale,value,true),false);
     long pos=PactFood.position(value,width,height,false,boxes,scale,true);
     int px=(int)(pos>>32),py=(int)pos;
     if(px<0||py<0||px+value.width()>width||py+value.height()>height-49||PactFood.overlaps(px,py,value,boxes,scale))
      throw new AssertionError("collision at "+width+"x"+height+" "+value);
    }
    var initial=PactFood.live;
    PactHudEditor.draw(s,d);
    var handle=d.zones.stream().filter(h->h.cmd().equals("~hudfoodMove")).findFirst().orElseThrow();
    d.mouseX=handle.x()+5;d.mouseY=handle.y()+5;
    PactHudEditor.action(s,d,"foodMove");
    PactHudEditor.dragFood(s,d,42,53);
    PactHudEditor.stopFood(s);
    PactHudEditor.dragFood(s,d,0,0);
    PactHudEditor.draw(s,d);
    var moved=d.zones.get(0);
    if(moved.equals(handle)||moved.y()<27||moved.y()+moved.h()>height-65)throw new AssertionError("drag "+moved);
    for(int i=0;i<=8;i++){
     PactHudEditor.action(s,d,"simpleSize"+i);
     PactHudEditor.draw(s,d);
     var hot=d.zones.get(0);
     for(var b:d.zones)if(b.cmd().startsWith("~hudmove")&&hot.x()<b.x()+b.w()&&hot.x()+hot.w()>b.x()&&hot.y()<b.y()+b.h()&&hot.y()+hot.h()>b.y())throw new AssertionError(hot+" overlaps "+b);
     if(hot.w()!=Math.round(Math.round(124*(70+i*10)/100f)*PactHudEditor.zoom(height))||hot.y()+hot.h()>height-65)throw new AssertionError("scale "+hot);
    }
    PactHudEditor.action(s,d,"show");
    PactHudEditor.draw(s,d);
    if(d.zones.stream().anyMatch(h->h.cmd().equals("~hudfoodMove"))||!PactFood.live.equals(initial))throw new AssertionError("draft");
    PactHudEditor.action(s,d,"save");
    var saved=PactFood.load();
    if(saved.enabled()||saved.size()!=150||saved.x()<0||saved.y()==1000)throw new AssertionError("save "+saved);
    PactHudEditor.action(s,d,"simpleGeneralPane");
    PactHudEditor.draw(s,d);
    if(d.zones.stream().noneMatch(h->h.cmd().equals("~hudfoodPick")))throw new AssertionError("hidden recovery");
    PactHudEditor.action(s,d,"foodPick");
    PactHudEditor.action(s,d,"show");
    PactHudEditor.action(s,d,"foodReset");
    PactHudEditor.action(s,d,"undo");
    PactHudEditor.action(s,d,"save");
    if(!PactFood.load().enabled()||PactFood.load().size()!=150)throw new AssertionError("undo");
    PactHudEditor.action(s,d,"export");
    PactHudEditor.action(s,d,"defaults");
    PactHudEditor.action(s,d,"undo");
    PactHudEditor.action(s,d,"redo");
    PactHudEditor.action(s,d,"import");
    PactHudEditor.action(s,d,"save");
    if(!PactFood.load().enabled()||PactFood.load().size()!=150)throw new AssertionError("exchange");
    PactFood.save(initial);
   }
  }
  System.out.println("HUD EDITOR SCREEN PASS");
 }
}
