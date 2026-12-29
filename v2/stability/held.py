from pathlib import Path
from tempfile import TemporaryDirectory
import subprocess
s=Path('v2/hud038/src/PactAtlas.java').read_text()
body=s[s.index(' public boolean m_5534_'):s.index(' // Fifteen bands share')]
source="""class Test {
 int gearSlot=-1,tab,oddsView=-1,cursor,page,openingKey=78;
 boolean moving;Object choice;
 String query="",value="",pending="";
 boolean resetJobChoice(){return false;} boolean showingResult(){return false;}
 boolean secrets(){return false;} boolean orbitActive(){return false;}void filter(){}
 """+body+"""
 public static void main(String[] args){
 Test t=new Test();for(int i=0;i<12;i++)t.m_5534_('n',0);
 if(!t.query.isEmpty())throw new AssertionError("key repeat entered search: "+t.query);
 t.openingKey=-1;t.m_5534_('n',0);if(!t.query.equals("n"))throw new AssertionError("normal typing lost");
 System.out.println("HELD OPEN AND SEARCH PASS");
 }}"""
with TemporaryDirectory() as d:
 p=Path(d)/'Test.java';p.write_text(source)
 subprocess.run(['java',str(p)],check=True)
