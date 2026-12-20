package vn.isekai;
import net.minecraft.client.gui.Font;
final class SkillHotbarRenderCheck {
 public static void main(String[] args){
  for(int w:new int[]{180,240,480,854})for(int h:new int[]{144,220,360}){
   var canvas=new HudCheck(w,h);
   var font=new Font(){public int m_92895_(String s){return canvas.ctx.getFontMetrics().stringWidth(s);}};
   var overlay=new PactOverlay(canvas,font);
   PactWire.skillPulse.clear();
   PactWire.receive("~k1|Chưa học kỹ năng.");
   PactWire.receive("~k1|Thiếu mana");
   PactWire.receive("~sMột thông báo giao dịch");
   overlay.skillNotice(PactWire.skillPulse.notice(System.nanoTime()));
   if(!canvas.text.equals(java.util.List.of("Chưa học kỹ năng.")))throw new AssertionError(canvas.text);
   if(!"Một thông báo giao dịch".equals(PactWire.reply))throw new AssertionError("Unrelated notices changed");
   overlay.skillNotice(PactWire.skillPulse.notice(System.nanoTime()+PactSkillPulse.WINDOW));
   if(canvas.text.size()!=1)throw new AssertionError("Expired notice was painted");
  }
  System.out.println("SKILL HOTBAR RENDER PASS");
 }
}
