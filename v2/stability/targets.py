from pathlib import Path
import tempfile,subprocess
s=Path('v2/hud038/src/PactAtlas.java').read_text()
if 'record Footer(' in s:
 logic=s[s.index(' record Footer('):s.index(' public boolean m_6375_(')]
else:
 assert 'else if(choice!=null){\n   if(y>=top+height-32&&y<top+height-8){if(x<left+width/2)back();else submit();}' in s
 assert 'action=(x-left-8)/cell;' in s
 logic="""int hitFooter(int x,int y,int n){
 if(y<top+height-32||y>=top+height-8)return -1;
 if(n==2)return x<left+width/2?0:1;
 int action=(x-left-8)/((width-16)/3);return action>2?-1:action;}"""
src='class Test {int top=10,height=260,left=31,width;'+logic+"""
 public static void main(String[] args){
 Test a=new Test();int drift=0,submit=0;
 for(int w=308;w<=526;w++){a.width=w;
 for(int n=2;n<=3;n++)for(int x=0;x<w;x++)for(int y=227;y<253;y++){
 int wanted=-1;
 for(int i=0;i<n;i++){
 int l=n==2?(i==0?8:w/2+4):8+i*((w-16)/3);
 int len=n==2?w/2-12:(w-16)/3-3;
 if(x>=l&&x<l+len&&y>=228&&y<252)wanted=i;
 }
 int got=a.hitFooter(a.left+x,a.top+y,n);
 if(got!=wanted){drift++;if(got==1)submit++;}
 }}
 System.out.println("mismatches="+drift+" false confirmations="+submit);if(drift!=0)throw new AssertionError();
 }}"""
with tempfile.TemporaryDirectory() as d:
 f=Path(d)/'Test.java';f.write_text(src)
 subprocess.run(['java',str(f)],check=True)
