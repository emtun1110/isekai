package vn.isekai;
import net.minecraft.network.chat.Component;
import static vn.isekai.PactIndex.entry;

/** Only injected into the isolated observer client. No game/network actions. */
final class MenuNativeProbe {
 static void need(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 static void check(){
  var a=new PactAtlas(Component.m_237113_("Ultimate QA"));
  a.tab=4;a.query="ultimate qa focus";
  var red=entry(4,"@infoQa1","ultimate qa focus red");
  var blue=entry(4,"@infoQa2","ultimate qa focus blue");
  var green=entry(4,"@infoQa3","ultimate qa focus green");
  var changed=entry(4,"@infoQa2","ultimate qa focus blue changed");
  a.live.add(red);a.live.add(blue);a.filter();a.geometry(640,360);
  need(a.shownRows.size()==2,"fixture list");
  a.cursor=1;
  a.live.add(0,green);a.refreshRows();
  need(a.cursor==2&&a.shownRows.get(a.cursor).equals(blue),"exact selected row survived insert");
  a.choice=blue;a.pending="fixture";a.quote="old quote";a.value="1";
  a.live.set(2,changed);a.refreshRows();
  need(a.cursor<0&&a.selectionInvalidated&&a.choice==null&&a.pending.isEmpty()&&a.quote.isEmpty()&&a.value.isEmpty(),"changed confirmation cleared");
  a.m_7933_(257,0,0); // must not select a row, even without a mouse
  need(a.readingDetail==null&&a.choice==null&&a.selectionInvalidated,"Enter blocked after refresh");
  a.m_7920_(257,0,0);a.m_7933_(262,0,0);
  need(a.cursor>=0&&!a.selectionInvalidated,"deliberate arrow re-arms selection");
  var selected=a.shownRows.get(a.cursor);
  a.m_7933_(257,0,0);
  need(selected.equals(a.readingDetail),"Enter on deliberately selected informational row");
  System.out.println("OBS MENU_REFRESH_NATIVE PASS");
 }
}
