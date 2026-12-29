"""Measure target choice and path decisions, separate from real tick telemetry."""
from pathlib import Path
common=Path('v2/visual0331/forge_qa.py').read_text().split('def files(names):')[0]
__file__=str(Path("v2/visual0331/forge_qa.py").resolve())
exec(compile(common,'forge_qa.py','exec'),globals())
fixture=(root/'v2/tests/tower/BossRecovery0331ForgeCheck.java').read_text()
src=Path('work/Measure.java')
prefix=fixture.split('   var p=player(server,level,1331);')[0].replace('BossRecovery0331ForgeCheck','Measure')
src.write_text(prefix+"""
   var team=new ArrayList<ServerPlayer>();
   for(int i=0;i<5;i++){
    var p=player(server,level,1331+i);team.add(p);
    r.party.add(Isekai.id(p));Isekai.set(p,"inside",1);r.spire.enter(r,p);
    p.m_7678_(r.x+.5+i,80,3.5,0,0);
   }
   PactAscent.runs.get(r).count=5;
   Isekai.at(level,r,"forceload add ~-14 ~-14 ~14 ~14");
   ck(new ArenaCache().prepare(level,r),"arena");
   PactTerrain.start(level,r,team);r.phase=r.plan.waves-1;
   ck(Isekai.wave(level,r)&&r.chief instanceof Mob,"boss wave");
   var boss=(Mob)r.chief;var life=Titan.alive.get(boss);
   for(var p:team)ck(PactBossFocus.valid(r,boss,p),"valid party");
   life.cast=-1;life.lock=0;life.stun=0;var hp=life.hp;int phase=life.phase;
   Isekai.at(level,r,"fill "+(r.x-10)+" 80 -10 "+(r.x+10)+" 84 10 air");
   Isekai.at(level,r,"fill "+(r.x-10)+" 79 -10 "+(r.x+10)+" 79 10 stone");
   Isekai.at(level,r,"fill "+r.x+" 80 -3 "+r.x+" 83 3 stone");
   int hash=1;var picked=new HashSet<Integer>();long[] samples=new long[1500];
   for(int t=0;t<1800;t++){
    boss.m_6021_(r.x-5+.6*Math.cos(t*.09),80,.5+4*Math.sin(t*.02));
    for(int i=0;i<5;i++){
     double a=t*.021+i*Math.PI*.4;
     team.get(i).m_7678_(r.x+.5+8*Math.cos(a),80,.5+8*Math.sin(a),0,0);
    }
    long start=System.nanoTime();
    if(t%10==0)life.focus.choose(r,boss,life,team,t);
    else life.focus.pursue(r,boss,life,(ServerPlayer)boss.m_5448_(),t);
    if(t>=300)samples[t-300]=System.nanoTime()-start;
    int id=team.indexOf(boss.m_5448_());ck(id>=0,"lost target");
    hash=31*hash+id;picked.add(id);
   }
   ck(life.hp==hp&&life.phase==phase&&picked.size()>1,"hp/phase/rotation");
   Arrays.sort(samples);
   System.out.println("MEASURE RESULT picks="+picked.size()+" trace="+hash+" p50us="+samples[749]/1e3+" p95us="+samples[1424]/1e3+" p99us="+samples[1484]/1e3);
  }catch(Throwable t){t.printStackTrace();System.out.println("FORGE FAIL decisions");}
  finally{Isekai.at(level,r,"forceload remove ~-14 ~-14 ~14 ~14");game.rooms.remove(r.id);PactAscent.runs.remove(r);}
 }
}
""")
(server/'eula.txt').write_text('eula=true\n')
jvm.write_text('-Xms768M\n-Xmx3G\n-XX:ActiveProcessorCount=4\n')
for entry in external:shutil.copy2(deps/entry['name'],mods/entry['name'])
old.unlink()
for label,source in [('before',Path('work/baseline.jar').resolve()),('after',candidate)]:
 classes=Path('work/measure-'+label)
 compile(classes,source,[src])
 overlay(source,target,classes)
 settings(label)
 boot(label,{},['MEASURE RESULT'])
 for line in (logs/(label+'.log')).read_text().splitlines():
  if 'MEASURE RESULT' in line: print(label,line.split('MEASURE RESULT')[-1])
