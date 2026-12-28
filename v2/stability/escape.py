from pathlib import Path
from tempfile import TemporaryDirectory
import subprocess
src=Path('v2/hud038/src/PactAtlas.java').read_text()
start=src.index(' private final java.util.Set<Integer> heldActions')
end=src.index('  if(resetJobChoice())return true;',start)
body=src[start:end]
program="""class Parent {public static void main(String[] args){Test.main(args);} public boolean m_7920_(int k,int s,int m){return false;}}
class Test extends Parent {
 int openingKey=-1,closed;
 void escape(){closed++;}
 """+body+"""
 return false;}
 public static void main(String[] args){
 Test t=new Test();
 for(int i=0;i<20;i++){
 t.m_7933_(256,0,0);
 if(t.closed!=0)throw new AssertionError("repeat routed to next screen");
 }
 t.m_7920_(256,0,0);t.m_7920_(256,0,0);
 if(t.closed!=1)throw new AssertionError("duplicate close");System.out.println("ESC SINGLE RELEASE PASS");
 }}"""
with TemporaryDirectory() as d:
 p=Path(d)/'Test.java';p.write_text(program)
 subprocess.run(['java',str(p)],check=True)
