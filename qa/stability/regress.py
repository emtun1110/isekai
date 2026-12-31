"""Execute production method bodies with disposable navigation, block and network fixtures."""
from pathlib import Path as P
import subprocess,tempfile
def cut(file,start,end):
 s=P(file).read_text()
 i=s.index(start)
 return s[i:s.index(end,i)]
h='v2/hud/PactHarborScreen.java'
a='v2/hud038/src/PactAtlas.java'
v='v2/hud/PactIsles.java'
code="""package vn.isekai;
import java.util.*;
class Audit{
 static class Minecraft{static Minecraft m_91087_(){return new Minecraft();}void m_91152_(Object o){}}
 static class PactWire{record Harbor(int id,int slot){} static PactWire channel=new PactWire(); int calls;void sendToServer(Harbor h){calls++;}}
 """+cut(h,' record Hit(',' PactHarborScreen(){')+cut(h,' void load(',' public void m_88315_')+cut(h,' public boolean m_6375_','\n}')+"""
 int left,top,width,height=300,cursor,gearGroup,page0,towerGroup;boolean gearGroups(){return true;}boolean towerGroups(){return false;}
 void switchTab(int i){} int last(){return 5;} void filter(){} void groupTower(int x){}
 static class PactTowerMenu{static int groupHit(int a,int b){return -1;}}
 void click(int x,int y){if(false){
 """+cut(a,'  }else if(gearGroups()&&y>=','  }else{\n   int id=hit(')+"""
 }}
 record BlockPos(int n){}
 record BlockState(String name){boolean m_60795_(){return name.equals("air");}}
 static class Island{static Map<String,BlockState> map=new HashMap<>();static BlockState block(String s){return map.computeIfAbsent(s,BlockState::new);}}
 static class Pact{static String[] list(String s){return s.split("[|]");}}
 static BlockPos pos(int id,int x,int y,int z){return new BlockPos(1);}
 static class ServerLevel{
  int writes,fail=2;boolean exception,unloaded;Map<BlockPos,BlockState> blocks=new HashMap<>();
  BlockState m_8055_(BlockPos q){return blocks.getOrDefault(q,Island.block("air"));}
  boolean m_46805_(BlockPos q){return !unloaded;} ServerLevel m_6857_(){return this;}boolean m_61937_(BlockPos q){return true;}
  Object m_7702_(BlockPos q){return null;}
  boolean m_7731_(BlockPos q,BlockState a,int flag){if(++writes==fail){if(exception)throw new IllegalStateException();return false;}blocks.put(q,a);return true;}}
 static class PactIsles{Map<BlockPos,String> cells=new LinkedHashMap<>();PactIsles(int i){}void house(int x,int y,int t){if(t==1)for(int i=1;i<=5;i++)cells.put(new BlockPos(i),"a");}}
 """+cut(v,' static boolean improve(',' static void exhibit(')+"""
 static int errors;
 static void check(boolean ok,String label){if(!ok){errors++;System.out.println("FAIL "+label);}}
 public static void main(String[] args){
 var f=new Audit();f.hits.add(new Hit(4,4,26,15,2));f.waiting=1;f.load("12\\n4\\nhead\\nnote\\na\\nb\\nc");f.m_6375_(7,7,0);
 check(PactWire.channel.calls==0,"stale hit");
 int gaps=0,bad=0;for(int w=180;w<=1000;w++){f.width=w;for(int i=1;i<3;i++)for(int x=6+(w-12)*i/3-2;x<6+(w-12)*i/3;x++){f.gearGroup=-1;f.click(x,47);if(f.gearGroup!=-1)gaps++;}
 for(int i=0;i<3;i++){f.gearGroup=-1;f.click(10+(w-12)*i/3,47);assert f.gearGroup==i;}
 f.page=1;f.click(w-74,286);if(f.page!=1)bad++;
 f.page=1;f.click(w-94,286);assert f.page==0;f.click(w-17,286);assert f.page==1;}
 check(gaps==0,"gaps "+gaps);check(bad==0,"counter "+bad);
 var l=new ServerLevel();check(!improve(l,7,0)&&l.m_8055_(new BlockPos(1)).m_60795_(),"partial upgrade");
 l=new ServerLevel();l.blocks.put(new BlockPos(1),Island.block("lantern"));check(!decorate(l,7,0)&&l.writes==0,"unowned lamp");
 EXTRA
 if(errors>0)throw new AssertionError(errors);
 System.out.println("PASS harbor, 821 widths, protected decorations and rollback");
 }
}"""
if 'boolean recorded' in code:
 code=code.replace('!decorate(l,7,0)','!decorate(l,7,0,false)').replace('EXTRA','''
 for(int i=1;i<=5;i++)for(boolean fault:new boolean[]{false,true}){
  l=new ServerLevel();l.fail=i;l.exception=fault;
  assert !improve(l,7,0);
  for(int k=1;k<=5;k++)assert l.m_8055_(new BlockPos(k)).m_60795_();
 }
 l=new ServerLevel();l.fail=0;assert improve(l,7,0)&&l.writes==5;
 l=new ServerLevel();l.unloaded=true;assert !improve(l,7,0)&&l.writes==0;
 l=new ServerLevel();l.fail=0;assert decorate(l,7,0,false);
 assert !decorate(l,7,0,false);assert decorate(l,7,0,true);
 assert l.m_8055_(new BlockPos(1)).m_60795_();
 ''')
else:code=code.replace('EXTRA','')
with tempfile.TemporaryDirectory() as d:
 f=P(d)/'Audit.java';f.write_text(code)
 subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-d',d,str(f),'v2/hud038/src/MenuFrame.java'],check=True)
 subprocess.run(['java','-ea','-cp',d,'vn.isekai.Audit'],check=True)
