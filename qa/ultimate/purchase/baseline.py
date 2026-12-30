"""Measure the pre-queue save barrier with dummy requests; never grant an entitlement.
By default test the unmodified gate with an artificial clock. --prepare-forge edits
only temporary test sources on isolated CI clones, never release classes."""
import os,sys,subprocess as sp,tempfile
from pathlib import Path as P
root=P(__file__).resolve().parents[3]
p=root/'v2/hud/PactCosmeticServer.java'
original=p.read_text()
gate='saved&&System.nanoTime()-lastSave<2_000_000_000L'
# Immutable recipe verified against official v0.3.50 ffa9ad6, not a
# performance claim for the new FIFO/per-player save path. The older
# four-client 52778782993 actually measured 26.878–30.306ms saves.
assert 'if('+gate+')return "BUSY";' in original
if 'PactCosmeticReceiptStore' not in original:
 assert 'p.m_20194_().m_6846_().m_11302_();lastSave=System.nanoTime();saved=true;' in original
else:
 assert 'PactCosmeticReceiptStore.flush(p)' in original
# One simulated eligible request each, real player-list save in Forge mode.
measure="""
 static int qaRound;
 static long qaLast;
 static void qaMeasure(MinecraftServer server,int count){
  long now=System.nanoTime();
  if(qaRound>=3||qaRound>0&&now-qaLast<3_000_000_000L)return;
  boolean saved=false;
  long lastSave=0,saveNs=0;
  int busy=0,accepted=0;
  for(int i=0;i<count;i++){
   if(GATE){busy++;continue;}
   long start=System.nanoTime();
   server.m_6846_().m_11302_();
   lastSave=System.nanoTime();
   saved=true;
   saveNs+=lastSave-start;
   accepted++;
  }
  qaLast=System.nanoTime();qaRound++;
  if(accepted!=1||busy!=count-1)throw new AssertionError("baseline gate changed");
  System.out.println("OBS SAVE_BASELINE round="+qaRound+" requests="+count+" busy="+busy+" elapsed_us="+saveNs/1000);
 }
""".replace('GATE',gate)
if len(sys.argv)==1:
 stub="""class MinecraftServer{
 static long time=100;
 static long nanoTime(){return time;}
 MinecraftServer m_6846_(){return this;}
 void m_11302_(){time+=1000000;}
 public static void main(String[] args){
  for(int n:new int[]{2,5}){
   qaRound=0;
   for(int i=0;i<3;i++){time+=4_000_000_000L;qaMeasure(new MinecraftServer(),n);}
   assert qaRound==3;
  }
 }
 """+measure.replace("System.nanoTime()","nanoTime()")+"}"
 print("SIMULATED clock and 1 ms save; no real transactions",flush=True)
 with tempfile.TemporaryDirectory() as directory:
  f=P(directory)/'MinecraftServer.java';f.write_text(stub)
  sp.run(['java','-ea',str(f)],check=True)
elif sys.argv[1:]==['--prepare-forge']:
 if os.environ.get('GITHUB_ACTIONS')!='true' or os.environ.get('GITHUB_REF')!='refs/heads/qa/ultimate-major-0.3.49':
  raise SystemExit("isolated branch only")
 ticks=root/'netqa/delay/LiveTicks.java';s=ticks.read_text()
 test=root/'qaGallery045/test.py';t=test.read_text()
 anchor='  if(rolling==null)'
 verify="  assert 'ISEKAI motion ready=57' in log('server')"
 assert s.count(anchor)==t.count(verify)==1 and 'qaMeasure' not in s
 s=s.replace(anchor,'  if(n>=25&&qaRound<3)qaMeasure(s,Integer.getInteger("check.players",2));\n'+anchor)
 native=measure
 verify_extra=""
 if 'PactCosmeticReceiptStore' in original:
  # Same logged-in group, actual verified per-player flush twice; no debit,
  # model grant or FPS claim. Runs immediately after the baseline save (warm).
  native=native.replace('void qaMeasure(MinecraftServer server,int count){','void qaMeasure(MinecraftServer server,int count)throws Exception{')
  needle='  System.out.println("OBS SAVE_BASELINE round="+qaRound+" requests="+count+" busy="+busy+" elapsed_us="+saveNs/1000);'
  assert native.count(needle)==1
  native=native.replace(needle,needle+'''
  var player=server.m_6846_().m_11314_().get(0);
  long before=System.nanoTime();
  PactCosmeticReceiptStore.flush(player);
  long single=System.nanoTime()-before;
  PactCosmeticReceiptStore.flush(player);
  System.out.println("OBS SAVE_PLAYER_PAIR round="+qaRound+" players="+count+" single_us="+single/1000+" pair_us="+(System.nanoTime()-before)/1000);
''')
  verify_extra="\n  assert log('server').count('OBS SAVE_PLAYER_PAIR round=')==3"
 s=s.rstrip().removesuffix('}')+native+'}\n'
 t=t.replace(verify,verify+'''\n  assert log('server').count('OBS SAVE_BASELINE round=')==3'''+verify_extra)
 # Connection exercise only. 1728 MiB fails resource loading even for one client.
 # Keep the previously working 2304 MiB heap for the owner-approved four clients;
 # never apply these options to an FPS run.
 assert t.count("-Xmx2304M")==1 and t.count("  print('GROUP memory before'")==1
 t=t.replace("  print('GROUP memory before'", """  env["MALLOC_ARENA_MAX"]="2"
  args[1:1]=["-XX:ReservedCodeCacheSize=128m","-XX:G1PeriodicGCSystemLoadThreshold=0"]
  print('GROUP memory before'""")
 t=t.replace("  print('LIVE GROUP PASS',count)", """  assert all(p.poll() is None for p in players) and sv.poll() is None
  assert 'left the game' not in log('server')
  print('LIVE GROUP PASS',count)""")
 s=s.replace('+" gc="','+" over50="+Arrays.stream(window).filter(v->v>50000000L).count()+" gc="')
 assert "over50=" in s
 compile(t,str(test),"exec")
 ticks.write_text(s);test.write_text(t)
else:raise SystemExit("unexpected arguments")
