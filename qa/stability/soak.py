"""Sustain a synthetic last-phase workload in the disposable group fixture only."""
import os
from pathlib import Path
assert os.environ['GITHUB_REF']=='refs/heads/qa/ultimate-stability-053-f621e36c'
p=Path('qa/ultimate/BossGroupTicks.java')
s=p.read_text()
assert 'r.party.size()!=5' in s and s.count('if(age==9710)')==1
s=s.replace('if(age==9710){','''// Keep the arena alive past normal timeout. No production code changes.
  if(age>9000 && age%200==0){
   if(r.seconds>=Titan.limit(r)-20)r.seconds=60;
   life.hp=Math.max(life.hp,Math.max(1L,life.max/12));
   for(var member:team){
    Isekai.fx(member,"resistance",600,4);
    member.m_21153_(member.m_21233_());
   }
  }
  if(age==288120){''')
p.write_text(s)
p=Path('qa/ultimate/boss_group.py')
s=p.read_text().replace("waitfor(combat_done,720,'entry and eight arena windows'", "waitfor(combat_done,16800,'four hours of synthetic combat'").replace('started>=470','started>=14400').replace("'boss',arena,8","'boss',arena,240")
s=s.replace("  healthy()\n  return 'OBS COMBAT PASS' in log('server')","""  time.sleep(2)
  healthy()
  return 'OBS COMBAT PASS' in log('server')""")
assert 'arena,240' in s and '16800' in s
p.write_text(s)
