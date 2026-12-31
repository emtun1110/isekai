"""Run against the actual preview JAR, never the unpatched dependency."""
from pathlib import Path
from tempfile import TemporaryDirectory
import os, sys, subprocess, zipfile
here=Path(__file__).resolve().parent
root=here.parent
jar,libs,ecj=map(Path,sys.argv[1:4])
forge=libs/'net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
tests=[here/'GeoTest.java',here/'HookTest.java',here/'PlanTest.java',here/'RenderTest.java',root/'astral14/qa/ExtendedVfxTest.java',
       root/'tower051/TowerProgressionCheck.java',root/'bosshud051/PactBossHudCheck.java',
       root/'tests/tower/Tower3BossCheck.java']
tests.extend(root/'tests'/(n+'.java') for n in ('BossFxPlanCheck','BossMotionPlanCheck','BossPose0331Check','BossRecovery0331Check','BossTactics051Check'))
with zipfile.ZipFile(jar) as z:
    assert b'PactBossPoseMixin' in z.read('isekai.structures.mixins.json')
    assert b'DivineBoss' in z.read('vn/isekai/mixin/PactBossPoseMixin.class')
    assert b'DivineBoss' in z.read('vn/isekai/PactBossFxClient.class')
    assert not any('PlanTest.class' in k or 'RenderTest.class' in k for k in z.namelist())
with TemporaryDirectory() as t:
    from deps import gecko
    cp=os.pathsep.join(map(str,[t,jar,forge,*gecko(sys.argv[4],t)]+[p for p in sorted(libs.rglob('*.jar'))
        if p!=forge and not any(x in p.name for x in ('-slim','-extra','installertools','-server.jar','server-'))]))
    def run(*args):
        code=subprocess.call(['java',*map(str,args)])
        if code:raise SystemExit(code)
    run('-jar',ecj,'-17','-nowarn','-encoding','UTF-8','-proc:none','-cp',cp,'-d',t,*tests)
    for test in tests:
        args=[forge,jar] if test.stem=='HookTest' else []
        run('-ea','-Xmx512m','-cp',cp,'vn.isekai.'+test.stem,*args)
