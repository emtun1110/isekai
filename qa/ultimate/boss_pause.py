"""Isolated extracted focus bookkeeping; no server or performance claim."""
from pathlib import Path
import tempfile, subprocess
r=Path(__file__).resolve().parents[2]
src=(r/'v2/hud/PactBossFocus.java').read_text()
if ' void noteRecoveryPause(' in src:
    a=src.index(' void noteRecoveryPause(');b=src.index(' boolean recover(',a)
    body=src[a:b]
else:
    assert 'if(holding(life)||p==null||!valid(r,boss,p))return;' in src
    body=' void noteRecoveryPause(boolean paused,int phase,long now){}'
test="""class BossPauseProbe{
 int recoveryPhase=1,stalled=3;
 boolean tracked=true;
 Object escape=new Object();
 long nextEscape;
 static class PactBossRecovery{static final int RETRY=40;}
 static void need(boolean ok,String s){if(!ok)throw new AssertionError(s);}
 public static void main(String[] args){
  var s=new BossPauseProbe();
  s.noteRecoveryPause(true,1,100);
  need(s.stalled==0&&!s.tracked&&s.escape==null&&s.nextEscape==140,"legitimate cast cancels stale recovery sample and warning");
  s.noteRecoveryPause(false,1,150);s.stalled=2;s.tracked=true;
  s.noteRecoveryPause(false,1,160);need(s.stalled==2&&s.tracked&&s.nextEscape==140,"ordinary pursuit retains samples");
  s.escape=new Object();s.nextEscape=250;s.noteRecoveryPause(false,2,190);
  need(s.stalled==0&&!s.tracked&&s.escape==null&&s.nextEscape==250,"phase switch resets samples without shortening cooldown");
  s.noteRecoveryPause(false,2,200);need(s.recoveryPhase==2,"phase remembered");
  System.out.println("Boss pause/phase bookkeeping: 4 detached checks PASS");
 }
"""+body+"\n}"
with tempfile.TemporaryDirectory() as d:
 p=Path(d)/'BossPauseProbe.java';p.write_text(test)
 subprocess.run(['java','-ea',str(p)],check=True)
assert 'if(!paused){' in src and 'noteRecoveryPause(paused,life.phase,now);' in src
