"""Run the actual standalone permission, route and delivery guards without Forge."""
from pathlib import Path
import tempfile,subprocess
hud=Path('v2/hud')
with tempfile.TemporaryDirectory() as tmp:
 src=Path(tmp)/'IslandCheck.java'
 body=(hud/'PactStoreReceipt.java').read_text().split(' static boolean canDeliver(',1)[1].split(' static boolean finish(',1)[0]
 code="""import java.util.*;
class IslandCheck {
 static boolean canDeliver("""+body+"""
 public static void main(String[] args){
  MayaPermissionProbe.main(args);
  MayaWorkProbe.main(args);
  for(int b=0;b<8;b++){
   int next=PactMayaPermissions.toggle(b,b,4);
   assert next==(b<4?4:0);
   for(int f:new int[]{1,2})assert PactMayaPermissions.toggle(b,b,f)==(b<4?b^f:-1);
   for(int old=0;old<8;old++)if(old!=b)assert PactMayaPermissions.toggle(old,b,4)==-1;
  }
  UUID host=new UUID(0,1),guest=new UUID(0,2);
  for(int t=0;t<PactMayaWorkPlan.NAMES.length;t++)for(int mix=0;mix<16;mix++){
   var p=PactMayaWorkPlan.begin(host,t).permission(host,guest,true);
   for(int step=0;step<4;step++){
    assert !p.action().isEmpty();
    UUID actor=(mix&(1<<step))==0?host:guest;
    p=PactMayaWorkPlan.decode(p.step(actor,p.site()).encode());
    assert p.progress()==step+1&&p.contributors().get(step).equals(actor);
   }
   assert p.complete()&&p.step(host,4)==p;
  }
  assert canDeliver(true,12,12,false,4,5,0,0,1);
  assert !canDeliver(true,13,12,true,0,0,0,0,1);
  assert !canDeliver(false,0,0,false,0,0,0,0,1);
  assert !canDeliver(false,0,0,true,1,2,0,0,1);
  assert canDeliver(false,0,0,true,1,2,1,2,1);
  for(int n=-1;n<=10001;n++)assert canDeliver(true,1,1,true,n,n,0,0,3)==(n>=0&&n<=9997);
  System.out.println("PASS 8 ACL states, 128 route schedules, mail recovery guards");
 }
}
"""
 for f in [hud/'PactMayaWorkPlan.java',hud/'PactMayaPermissions.java',Path('qa/ultimate/MayaPermissionProbe.java'),Path('qa/ultimate/MayaWorkProbe.java')]:
  code+='\n'.join(line for line in f.read_text().replace('public class MayaPermissionProbe','class MayaPermissionProbe').splitlines() if not line.startswith(('package ','import ')))+'\n'
 src.write_text(code)
 subprocess.run(['java','-ea',str(src)],check=True)
