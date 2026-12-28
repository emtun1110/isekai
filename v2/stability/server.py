"""Matched local Forge test. Five synthetic server players, no remote socket."""
from pathlib import Path
# Use the same dependency verifier, server configuration and watchdog as regression.
common=Path('v2/visual0331/forge_qa.py').read_text().split('def files(names):')[0]
exec(compile(common,'forge_qa.py','exec'),globals())
fixture=(root/'v2/tests/tower/TowerReconnectForgeCheck.java').read_text()
prefix=fixture.split(' static Isekai game;')[0].replace('TowerReconnectForgeCheck','Measure').replace('Packet<?> p){}','Packet<?> p){packets++;}')
src=Path('work/Measure.java')
src.write_text(prefix+"""
 static final List<Player> group=new ArrayList<>();
 static final long[] ms=new long[2400];
 static long[] rolling;
 static long[] full=new long[2400];
 static int ticks=-1,packets;
 static long start,last,gc,mem;
 static long gcMs(){return java.lang.management.ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(b->Math.max(0,b.getCollectionTime())).sum();}
 static long used(){var r=Runtime.getRuntime();return (r.totalMemory()-r.freeMemory())/1048576;}
 @SubscribeEvent public static void start(ServerStartedEvent e){ticks=0;}
 @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
 public static void begin(TickEvent.ServerTickEvent e){
 if(e.phase!=TickEvent.Phase.START||ticks<0)return;
 last=System.nanoTime();
 }
 @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST)
 public static void finish(TickEvent.ServerTickEvent e){
 if(e.phase!=TickEvent.Phase.END||ticks<0)return;
 try{
 int t=++ticks;
 if(t==10)for(var f:MinecraftServer.class.getDeclaredFields()){
 if(f.getType()!=long[].class)continue;
 f.setAccessible(true);var a=(long[])f.get(e.getServer());
 if(a!=null&&a.length==100)rolling=a;
 }
 if(t>400&&t%100==0&&rolling!=null)System.arraycopy(rolling,0,full,t-500,100);
 if(t==20)for(int i=0;i<5;i++){
 var p=new Player(e.getServer(),e.getServer().m_129783_(),new UUID(19,305+i),"Bench"+i);
 p.m_7678_(i+.5,80,4.5,0,0);Isekai.set(p,"hud",1);group.add(p);
 }
 if(t%5==0)for(var p:group){
 p.m_21153_(t%200<100?18f:20f);
 PactWire.send(p);PactWire.send(p);
 }
 if(t==400){gc=gcMs();mem=used();packets=0;start=System.nanoTime();}
 if(t>400)ms[t-401]=System.nanoTime()-last;
 if(t==2800){
 long elapsed=System.nanoTime()-start;
 Arrays.sort(ms);Arrays.sort(full);
 System.out.println("MEASURE RESULT TPS="+2400e9/elapsed+" tickP95="+full[2279]/1e6+" tickP99="+full[2375]/1e6+" eventP95="+ms[2279]/1e6+" eventP99="+ms[2375]/1e6+" packets="+packets+" heapStart="+mem+" heapEnd="+used()+" gcMs="+(gcMs()-gc));
 ticks=-1;
 }
 }catch(Throwable t){ticks=-1;t.printStackTrace();System.out.println("FORGE FAIL measure");}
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
