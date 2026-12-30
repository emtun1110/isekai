from pathlib import Path
import tempfile,subprocess
root=Path('v2/hud038/src')
def section(file,start,end):
 s=(root/(file+'.java')).read_text()
 i=s.index(start)
 return s[i:s.index(end,i)]
geo=section('PactAtlas',' void geometry(',' // Use the standard')
gear=section('PactAtlas',' boolean gearGroups()',' static int gearSection(')
desk=section('Desk','var f=MenuFrame.bounds','x=(int)')
atlas=(root/'PactAtlas.java').read_text()
rail=atlas[atlas.index(' static final int[] shortcuts='):atlas.index(';',atlas.index(' static final int[] shortcuts='))+1]+'\n'+section('PactAtlas',' static int railCount(',' static int railRowStart(')
row=atlas[atlas.index(' static final int ROW_STEP='):atlas.index(';',atlas.index(' static final int ROW_STEP='))+1]
frame=(root/'MenuFrame.java').read_text().replace('package vn.isekai;','')
src="""class Layout {
 static boolean toast;
 static class Royal {static boolean toast(){return toast;}}
 boolean toast(){return toast;}
 int screenW,screenH,rail,detail,width,height,left,top,cols,cw,capacity,page,cursor=-1,tab=1,towerGroup,railOffset;
 """+rail+row+"""
 java.util.List<Integer> shownRows=java.util.Collections.nCopies(43,0);
 boolean deckContext(){return false;} boolean towerLanding(){return false;}boolean towerGroups(){return false;}
 String query="";int filters;void filter(){filters++;}
 void groupTower(int g){} int gridTop(){return gearGroups()?65:height>=242?77:45;}
 """+gear+"""
 int clamp(int n,int mx){return Math.max(0,Math.min(n,mx));}
 """+geo+"""
 String state(int w,int h){geometry(w,h);if(railOffset<0||railOffset>shortcuts.length-railCount(height))throw new AssertionError("rail offset outside viewport");float z;"""+desk+"""
 if(Math.abs(z*540-f.w())>1.9||Math.abs(z*300-f.h())>1.9)throw new AssertionError("home and Atlas footprint drift");
 return top+"/"+height+"/"+capacity+"/"+z+"/"+h;}
 public static void main(String[] a){
 int failures=0,total=0;
 for(int tab:new int[]{1,16})for(int w:new int[]{320,360,426,480,557,600,810,960})for(int h=200;h<=420;h++){
 Layout l=new Layout();l.tab=tab;l.railOffset=shortcuts.length-1;toast=false;String x=l.state(w,h);toast=true;String y=l.state(w,h);
 if(!x.equals(y)){if(failures==0)System.out.println(w+"x"+h+" "+x+" -> "+y);failures++;}total++;}
 System.out.println("toast drift "+failures+"/"+total);if(failures!=0)throw new AssertionError();
 }}
"""+frame
with tempfile.TemporaryDirectory() as d:
 f=Path(d)/'Layout.java';f.write_text(src)
 subprocess.run(['java',str(f)],check=True)
