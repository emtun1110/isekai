package vn.isekai;
import java.util.*;
import net.minecraft.client.gui.Font;
import net.minecraft.world.item.ItemStack;
/** Headless instrumentation checks the real screen passes exact frame stacks to native rendering hooks. */
final class AppraisalScreenCheck {
 static void check(boolean yes,String why){if(!yes)throw new AssertionError(why);}
 public static void main(String[] args){
  for(int width:new int[]{200,240,320,480,854}){
   int height=width==200?170:220;var labels=new ArrayList<String>();
   var icons=new IdentityHashMap<ItemStack,Integer>();var decorations=new IdentityHashMap<ItemStack,Integer>();
   var g=new net.minecraft.client.gui.GuiGraphics(){
    public int m_280182_(){return width;}public int m_280206_(){return height;}
    @Override public void m_280509_(int x,int y,int r,int b,int c){check(x>=0&&y>=0&&r<=width&&b<=height,"draw bounds");}
    @Override public int m_280056_(Font f,String s,int x,int y,int c,boolean shadow){check(x>=0&&y>=0&&x+f.m_92895_(s)<=width&&y+9<=height,"text bounds "+s);labels.add(s);return 0;}
    @Override public void m_280480_(ItemStack stack,int x,int y){check(x>=0&&y>=0&&x+16<=m_280182_()&&y+16<=m_280206_(),"native icon bounds");icons.merge(stack,1,Integer::sum);}
    @Override public void m_280302_(Font font,ItemStack stack,int x,int y,String text){decorations.merge(stack,1,Integer::sum);}
   };
   var font=new Font(){public int m_92895_(String s){return s.length()*5;}};var screen=new PactAppraisalScreen(null);
   var views=new ArrayList<PactAppraisalShop.View>();for(int i=0;i<41;i++){
    var stack=new ItemStack(i,i%63+1);
    views.add(new PactAppraisalShop.View(i,stack,i+10,i>=5&&i<=12?5:0,i>=36?"Đang trang bị":"","fixture"));
   }
   var first=new PactAppraisalShop.Frame(screen.client,1,1,1,false,21,"Chọn",List.of(),List.copyOf(views.subList(0,20)),0,41);
   var last=new PactAppraisalShop.Frame(screen.client,1,1,1,false,21,"Chọn",List.of(),List.copyOf(views.subList(20,41)),20,41);
   screen.load(last);check(screen.frame==null,"out-of-order chunk ignored");screen.load(first);
   screen.render(new PactOverlay(g,font),0,0);check(screen.slotHits.isEmpty()&&icons.isEmpty(),"no partial inventory visible or actionable");screen.load(last);
   check(screen.frame!=null&&screen.frame.views().size()==41,"ordered complete inventory atomically rendered");
   screen.render(new PactOverlay(g,font),0,0);check(screen.slotHits.size()==41,"all inventory and equipment slots rendered");
   for(var v:views){check(icons.getOrDefault(v.item(),0)==1,"native icon uses exact snapshot identity "+v.slot());check(decorations.getOrDefault(v.item(),0)==1,"native decorations same stack "+v.slot());}
   // Modal shows high-grade list and does not expose any underlying sell/slot actions.
   icons.clear();decorations.clear();labels.clear();screen.load(new PactAppraisalShop.Frame(screen.client,1,2,2,true,100,"confirm",List.of(5,6,7,8,9,10,11,12),List.copyOf(views)));
   screen.render(new PactOverlay(g,font),0,0);check(screen.slotHits.isEmpty(),"modal locks underlying slots");
   check(icons.keySet().stream().allMatch(item->views.stream().anyMatch(v->v.rank()>=5&&v.item()==item)),"modal renders only rare selected icons, not base inventory");
   check(icons.values().stream().allMatch(n->n==1)&&decorations.values().stream().allMatch(n->n==1),"modal renders each visible rare item exactly once");
   check(labels.stream().noneMatch(t->t.startsWith("THU MUA")||t.equals("Bán")||t.startsWith("Tổng:")),"modal must not draw the underlying panel text");
check(screen.reviewed.cardinality()>0&&screen.reviewed.cardinality()<8,"only actual visible rare items reviewed");
   for(int page=1;page<8&&screen.reviewed.cardinality()<8;page++){
    screen.confirmPage=page;screen.render(new PactOverlay(g,font),0,0);
   }
   check(screen.reviewed.cardinality()==8,"all rare identities reviewed after paging");
   screen.confirmPage=0;screen.render(new PactOverlay(g,font),0,0);
   for(var a:screen.hits)for(var b:screen.hits)if(a!=b){
    var u=a.box();var v=b.box();
    check(u.x()+u.w()<=v.x()||v.x()+v.w()<=u.x()||u.y()+u.h()<=v.y()||v.y()+v.h()<=u.y(),"modal button hitboxes overlap: "+u+" / "+v);
   }
  }
  System.out.println("APPRAISAL NATIVE SCREEN PASS 5 WIDTHS EXACT STACK HOOKS MODAL ISOLATION");
 }
}
