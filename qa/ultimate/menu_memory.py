"""Test the exact safe view restore method and identity-bound session memory."""
from pathlib import Path
import tempfile, subprocess
r=Path(__file__).resolve().parents[2]
s=(r/'v2/hud038/src/PactAtlas.java').read_text()
a=s.index(' void restoreViewRows(){');b=s.index('\n static int lastTab',a)
# Method is immediately before the static bookmark fields.
body=s[a:b]
fixture="""import java.util.*;
class MenuMemoryRestoreProbe {
 record Entry(String key){}
 record Location(int page,Entry focus,boolean invalid){}
 final List<Entry> shownRows=new ArrayList<>();
 int page,cursor,capacity=2,firstCount=2;
 boolean selectionInvalidated,restoreBookReady;
 Location pendingRestore;
 static int clamp(int v,int max){return Math.max(0,Math.min(v,max));}
 static int pageFor(int i,int first,int rest){return i<first?0:1+(i-first)/rest;}
 int last(){return pageFor(shownRows.size()-1,firstCount,capacity);}
 static int uniqueEntry(List<Entry> rows,Entry e){if(e==null)return -1;int i=rows.indexOf(e);return i>=0&&i==rows.lastIndexOf(e)?i:-1;}
 static void need(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 public static void main(String[] args){
  var p=new MenuMemoryRestoreProbe();var a=new Entry("a");var b=new Entry("b");var c=new Entry("c");
  p.pendingRestore=new Location(1,c,false);p.shownRows.add(a);p.restoreViewRows();
  need(p.pendingRestore!=null&&p.page==0&&p.cursor<0&&p.selectionInvalidated,"delayed live rows cannot accidentally select");
  p.shownRows.addAll(List.of(b,c));p.restoreBookReady=true;p.restoreViewRows();
  need(p.pendingRestore==null&&p.cursor==2&&p.page==1&&!p.selectionInvalidated,"same exact row after delayed response");
  p.pendingRestore=new Location(1,c,false);p.shownRows.remove(c);p.restoreViewRows();
  need(p.page==0&&p.cursor<0&&p.selectionInvalidated,"missing prior row never selected by default");
  p.pendingRestore=new Location(0,a,true);p.restoreViewRows();
  need(p.cursor==0&&p.selectionInvalidated,"old invalidation not rearmed");
  System.out.println("Atlas delayed view restore: 4 detached cases PASS");
 }
"""+body+"\n}"
with tempfile.TemporaryDirectory() as d:
 p=Path(d)/'MenuMemoryRestoreProbe.java';p.write_text(fixture)
 subprocess.run(['java','-ea',str(p)],check=True)
 subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-d',d,str(r/'v2/hud038/src/AtlasSessionMemory.java'),str(r/'qa/ultimate/AtlasMemoryProbe.java')],check=True)
 subprocess.run(['java','-ea','-cp',d,'vn.isekai.AtlasMemoryProbe'],check=True)
