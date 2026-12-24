package vn.isekai;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class TreasureClientCheck{
 static int phase;static long at;static boolean burst;static java.util.UUID id;
 static void step(int n){phase=n;at=System.nanoTime();System.out.println("TREASURE CLIENT STEP "+n);}
 static boolean waited(double s){return System.nanoTime()-at>s*1e9;}
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static int token(Minecraft mc,String kind){
  for(int i=0;i<36;i++){var x=mc.f_91074_.m_150109_().m_8020_(i);if(TreasureToken.is(x)&&x.m_41783_()!=null&&x.m_41783_().m_128461_("ikTreasureKind").equals(kind))return i;}return -1;
 }
 static boolean selectChest(Minecraft mc,String kind){
  int slot=token(mc,kind);if(slot<0)return false;
  if(slot>=9){
   mc.f_91072_.m_171799_(0,slot,8,net.minecraft.world.inventory.ClickType.SWAP,mc.f_91074_);
   return false;
  }
  clickChest(mc,slot);return true;
 }
 static void clickChest(Minecraft mc,int slot){
  mc.f_91074_.m_150109_().f_35977_=slot;
  mc.f_91072_.m_233721_(mc.f_91074_,InteractionHand.MAIN_HAND);
 }
 static void clickAction(TreasureScreen screen){var b=screen.layout.button();check(screen.m_6375_(b.x()+b.w()/2,b.y()+b.h()/2,0)&&screen.waiting,"actual confirmation button click");}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.m_91087_();if(mc.m_91092_()==null||mc.f_91074_==null||mc.f_91073_==null)return;
  try{
   if(phase==0)step(1);
   else if(phase==1&&waited(4)){
    PactAtlas.open(mc,0);var atlas=(PactAtlas)mc.f_91080_;
    atlas.pick(PactIndex.all.stream().filter(a->a.cmd().equals(PactGiftScreen.ENTRY)&&a.tab()==0).findFirst().orElseThrow());step(2);
   }else if(phase==2&&waited(2)&&mc.f_91080_ instanceof PactGiftScreen screen&&screen.waiting==0){
    screen.code.m_94144_("CHESTQA");screen.m_7933_(257,0,0);step(3);
   }else if(phase==3&&waited(2)&&mc.f_91080_ instanceof PactGiftScreen screen&&screen.waiting==0){
    check(screen.notice.startsWith("Đã nhận"),"gift receives chest tokens "+screen.notice);
    mc.m_91152_(null);step(4);
   }else if(phase==4&&waited(1)&&selectChest(mc,"gift_v")){
    step(5);
   }else if(phase==5&&waited(1)&&mc.f_91080_ instanceof TreasureScreen screen){
    check(screen.phase==TreasureNet.PREVIEW&&screen.items.isEmpty()&&screen.m_6913_()&&!screen.detail.contains("dòng trang bị")&&screen.detail.toLowerCase(java.util.Locale.ROOT).contains("ngẫu nhiên"),"right click previews without reveal");
    id=screen.id;System.out.println("TREASURE CLIENT CAPTURE CONFIRM");step(6);
   }else if(phase==6&&waited(3)&&mc.f_91080_ instanceof TreasureScreen screen){
    clickAction(screen);step(7);
   }else if(phase==7&&mc.f_91080_ instanceof TreasureScreen screen&&screen.phase==TreasureNet.REVEAL){
    check(screen.id.equals(id)&&screen.items.size()==1&&screen.grade==5,"authoritative actual V reward");
    check(!screen.m_6913_()&&!screen.revealed(),"mandatory reveal, ESC blocked");
    screen.m_7379_();check(mc.f_91080_==screen,"cannot dismiss reward");
    screen.request();check(!screen.waiting,"cannot claim early");
    System.out.println("TREASURE CLIENT CAPTURE REVEAL");step(8);
   }else if(phase==8&&waited(2.2)&&!waited(2.8)&&mc.f_91080_ instanceof TreasureScreen screen&&!screen.revealed()){
    if(!burst){burst=true;System.out.println("TREASURE CLIENT CAPTURE BURST");}
   }else if(phase==8&&waited(3.7)&&mc.f_91080_ instanceof TreasureScreen screen&&screen.revealed()){
    check(!screen.items.get(0).m_41619_(),"real preview stack");
    System.out.println("TREASURE CLIENT CAPTURE REWARD");step(9);
   }else if(phase==9&&waited(3)&&mc.f_91080_ instanceof TreasureScreen screen){
    clickAction(screen);step(10);
   }else if(phase==10&&waited(2)&&mc.f_91080_==null){
    check(token(mc,"gift_v")<0,"consumed physical chest after claim");
    if(selectChest(mc,"armor_v"))step(11);
   }else if(phase==11&&waited(1)&&mc.f_91080_ instanceof TreasureScreen screen&&screen.phase==TreasureNet.PREVIEW){
    clickAction(screen);step(12);
   }else if(phase==12&&waited(4)&&mc.f_91080_ instanceof TreasureScreen screen&&screen.revealed()){
    check(screen.items.size()==1&&screen.canAct()&&screen.grade==5&&screen.items.get(0).m_41720_() instanceof net.minecraft.world.item.ArmorItem,"random armor exactly one item, no selection");
    System.out.println("TREASURE CLIENT CAPTURE ARMOR");step(13);
   }else if(phase==13&&waited(3)&&mc.f_91080_ instanceof TreasureScreen screen){clickAction(screen);step(14);}
   else if(phase==14&&waited(2)&&mc.f_91080_==null){
    check(token(mc,"armor_v")<0,"armor chest consumed");
    System.out.println("TREASURE CLIENT PASS actual gift packet, native right-click, confirm, mandatory reveal, claim, random-only armor");step(99);mc.m_91395_();
   }
   if(phase<99&&waited(45))throw new AssertionError("timeout "+phase+" "+mc.f_91080_);
  }catch(Throwable t){System.out.println("TREASURE CLIENT FAIL "+t);t.printStackTrace();step(99);mc.m_91395_();}
 }
}
