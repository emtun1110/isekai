"""Inject native UI fixture into the disposable solo observer on QA only."""
from pathlib import Path
import os
assert os.environ.get('GITHUB_ACTIONS')=='true'
assert os.environ.get('GITHUB_REF')=='refs/heads/qa/ultimate-major-0.3.49'
r=Path(__file__).resolve().parents[2]
obs=r/'checks/Observe.java'
live=r/'checks/live.py'
s=obs.read_text()
old='pass=2;System.out.println("OBS HOME");'
assert s.count(old)==1
s=s.replace(old,'MenuNativeProbe.check();'+old)
t=live.read_text()
old="'checks/Observe.java','checks/LiveTicks.java'"
assert t.count(old)==1
t=t.replace(old,old+",'qa/ultimate/MenuNativeProbe.java'")
old=" for f in P('work/classes').rglob('Observe*.class'):z.write(f,f.relative_to('work/classes').as_posix())"
assert t.count(old)==1
t=t.replace(old,old+"\n z.write('work/classes/vn/isekai/MenuNativeProbe.class','vn/isekai/MenuNativeProbe.class')")
old="  assert 'Starting integrated minecraft server' in log('solo')"
assert t.count(old)==1
t=t.replace(old,old+"\n  assert 'OBS MENU_REFRESH_NATIVE PASS' in log('solo')")
compile(t,str(live),'exec')
obs.write_text(s);live.write_text(t)
