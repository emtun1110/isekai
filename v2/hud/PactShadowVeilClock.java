package vn.isekai;
/** Tick-based, dimension-bound transient state; finishing is exactly-once. */
final class PactShadowVeilClock {
 private final Object world;private final long start,end;private Runnable finish;private boolean done;
 PactShadowVeilClock(Object world,long now,int seconds,Runnable finish){
  this.world=world;this.start=now;this.end=now+20L*Math.max(1,Math.min(15,seconds));this.finish=finish;
 }
 long remaining(Object level,long tick,boolean alive){return valid(level,tick,alive)?end-tick:0;}
 boolean valid(Object level,long tick,boolean alive){return !done&&alive&&level==world&&tick>=start&&tick<end;}
 void finish(){if(done)return;done=true;Runnable action=finish;finish=null;if(action!=null)action.run();}
}
