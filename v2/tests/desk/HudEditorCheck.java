package vn.isekai;
public final class HudEditorCheck {
 public static void main(String[] args)throws Exception{
  if(!PactHudEditor.partName(7).equals("Thanh máu boss")||!PactHudEditor.partName(14).equals("Máu quái đang ngắm"))
   throw new AssertionError("Health controls must be distinguishable");
  for(int i=0;i<9;i++)if(PactHudEditor.percent(i)!=70+10*i)throw new AssertionError("slider");
  if(PactHudEditor.percent(-8)!=70||PactHudEditor.percent(99)!=150)throw new AssertionError("slider bounds");
  for(int width:new int[]{250,256,320,640,854})if(8+PactHudEditor.sliderStep(width)*9>width-144)throw new AssertionError("Slider overlaps other controls");
  if(PactBattleHud.foodFits(311,200)||PactBattleHud.foodFits(312,199)||!PactBattleHud.foodFits(312,200))
   throw new AssertionError("Vanilla food fallback thresholds");
  var studio=new Studio();
  studio.selected=7;
  var baseline=Plan.live.active().parts[7].size;
  PactHudEditor.action(studio,null,"simpleSize8");
  if(studio.edit.active().parts[7].size!=150||Plan.live.active().parts[7].size!=baseline)
   throw new AssertionError("Preview must not mutate live configuration");
  PactHudEditor.action(studio,null,"undo");
  if(studio.edit.active().parts[7].size!=baseline)throw new AssertionError("Undo restores draft");
  boolean initial=studio.edit.active().parts[14].enabled;
  PactHudEditor.action(studio,null,"pick14");PactHudEditor.action(studio,null,"show");
  if(studio.edit.active().parts[14].enabled==initial||Plan.live.active().parts[14].enabled!=initial)
   throw new AssertionError("Target health toggle must only alter draft");
  var desk=new SmartDesk((HudLink.Frame)null);
  Lantern.state(desk).tab=5;
  Studio.drafts.put(desk,studio);
  var part=studio.edit.active().parts[1];int oldX=part.x,oldY=part.y;
  studio.selected=1;studio.x=8;studio.y=27;
  studio.w=440;studio.h=240;studio.worldW=440;studio.worldH=240;
  studio.placed=studio.edit.active().solve(440,240,false);
  var rect=studio.placed[1];
  desk.mouseX=studio.x+rect.x()+2;desk.mouseY=studio.y+rect.y()+2;
  Studio.press(desk);PactHudEditor.action(studio,desk,"move1");
  Studio.move(desk,desk.mouseX+60d,desk.mouseY+40d,0);
  if(part.x==oldX&&part.y==oldY)throw new AssertionError("Dragging should update the preview");
  if(Plan.live.active().parts[1].x!=oldX||Plan.live.active().parts[1].y!=oldY)
   throw new AssertionError("Dragging must not apply before saving");
  PactHudEditor.action(studio,desk,"save");
  if(Plan.live.active().parts[14].enabled==initial||Plan.Book.load(Plan.FILE).active().parts[14].enabled==initial)
   throw new AssertionError("Save must persist the target toggle");
  if(Plan.Book.load(Plan.FILE).active().parts[1].x!=part.x)throw new AssertionError("Saved drag position");
  var disk=java.nio.file.Files.readAllBytes(Plan.FILE);
  var live=Plan.live;
  java.nio.file.Files.delete(PactFood.path);
  java.nio.file.Files.createDirectory(PactFood.path);
  PactHudEditor.action(studio,desk,"simpleSize0");
  PactHudEditor.action(studio,desk,"foodPick");
  PactHudEditor.action(studio,desk,"simpleSize8");
  PactHudEditor.action(studio,desk,"save");
  if(live!=Plan.live||!java.util.Arrays.equals(disk,java.nio.file.Files.readAllBytes(Plan.FILE))||!studio.message.startsWith("Lỗi"))throw new AssertionError("Partial save");
  java.nio.file.Files.delete(PactFood.path);
  System.out.println("HUD ATOMIC SAVE PASS");
  System.out.println("HUD EDITOR PASS");
 }
}
