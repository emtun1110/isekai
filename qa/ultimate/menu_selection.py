"""Execute the actual Atlas refresh method with a detached UI fixture (no Forge)."""
from pathlib import Path
import tempfile,subprocess
root=Path(__file__).resolve().parents[2]
source=(root/'v2/hud038/src/PactAtlas.java').read_text()
# The old update() calls filter() directly: run that exact detached behavior.
if ' static int uniqueEntry(' not in source:
    assert 'if(marker!=towerState){towerState=marker;filter();}' in source
    production=' void refreshRows(){filter();}'
else:
    start=source.index(' static int uniqueEntry(')
    end=source.index(' void filter()',start)
    production=source[start:end]
fixture="""import java.util.*;
class MenuSelectionProbe {
 record Entry(int tab,String cmd,String label,String key){}
 final List<Entry> shownRows=new ArrayList<>();
 List<Entry> replacement=List.of();
 int cursor=-1,page,capacity=2,firstCount=2;
 boolean selectionInvalidated,restoreBookReady;
 Object pendingRestore;
 Entry choice;
 String pending="",quote="",value="",error="",result="";
 long noticeUntil;
 int startIndex(){return page==0?0:firstCount+(page-1)*capacity;}
 static int pageFor(int index,int first,int rest){return index<first?0:1+(index-first)/rest;}
 void filter(){pendingRestore=null;restoreBookReady=false;selectionInvalidated=false;shownRows.clear();shownRows.addAll(replacement);}
 static Entry row(String cmd,String label){return new Entry(1,cmd,label,label);}
 static void need(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 void rows(List<Entry> old,List<Entry> next,int focus,int p){
  shownRows.clear();shownRows.addAll(old);replacement=next;cursor=focus;page=p;selectionInvalidated=false;
  choice=null;pending=quote=value=error=result="";
 }
 public static void main(String[] args){
  Entry a=row("a","A"),b=row("buy","Buy 100"),c=row("c","C"),d=row("d","D"),e=row("e","E"),changed=row("buy","Buy 200");
  var m=new MenuSelectionProbe();
  m.rows(List.of(a,b,c,d),List.of(e,a,b,c,d),1,0);m.refreshRows();
  need(m.cursor==2&&m.page==1&&!m.selectionInvalidated,"selected row follows insertion");
  m.rows(List.of(a,b,c),List.of(a,changed,c),1,0);m.refreshRows();
  need(m.cursor==-1&&m.selectionInvalidated,"changed selected price must not select replacement");
  m.replacement=List.of(a,changed,c);m.refreshRows();
  need(m.selectionInvalidated,"later server refresh does not re-arm Enter");
  m.rows(List.of(a,b,c),List.of(a,c),1,0);m.refreshRows();
  need(m.cursor==-1&&m.selectionInvalidated,"removed row cannot select neighbor");
  m.rows(List.of(a,b,c),List.of(b,b,c),1,0);m.refreshRows();
  need(m.cursor==-1&&m.selectionInvalidated,"ambiguous duplicate cannot select");
  m.rows(List.of(a,b,c,d),List.of(e,a,b,c,d),-1,1);m.refreshRows();
  need(m.page==1&&m.selectionInvalidated,"page anchor kept visible, changed default Enter blocked");
  m.rows(List.of(a,b,c,d),List.of(a,b,d,c),-1,0);m.refreshRows();
  need(m.page==0&&!m.selectionInvalidated,"unchanged default target remains valid");
  m.rows(List.of(),List.of(a,b),-1,0);m.refreshRows();
  need(!m.selectionInvalidated,"initial data load allows first selection");
  m.rows(List.of(a,b,c),List.of(a,changed,c),-1,0);
  m.choice=b;m.pending="buy";m.quote="100";m.value="1";m.refreshRows();
  need(m.choice==null&&m.pending.isEmpty()&&m.quote.isEmpty()&&m.value.isEmpty()&&m.selectionInvalidated,"changed confirmation cannot submit old quote");
  m.rows(List.of(a,b,c),List.of(a,b,c),-1,0);m.choice=b;m.pending="buy";m.refreshRows();
  need(m.choice==b&&m.pending.equals("buy"),"unchanged confirmation retained");
  System.out.println("Menu refresh: 10 detached scenarios PASS");
 }
"""+production+"\n}"
# Check these exact source entry points, not a separate reimplementation.
with tempfile.TemporaryDirectory() as d:
 p=Path(d)/'MenuSelectionProbe.java';p.write_text(fixture)
 subprocess.run(['java','-ea',str(p)],check=True)

assert 'if(choice==null&&selectionInvalidated)' in source
assert source[source.index(' void update()'):source.index(' static boolean quick(')].count('refreshRows();')==3
