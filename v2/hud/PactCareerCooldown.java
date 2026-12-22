package vn.isekai;
/** Wall clock deadline for all non-shadow careers; preserves the older integer NBT key for migration. */
final class PactCareerCooldown {
 private PactCareerCooldown(){}
 static long deadline(long now,int ticks,int recovery){
  return now+50L*PactTreeBalance.careerCooldownTicks(Math.max(0,Math.min(3000,ticks)),recovery);
 }
 static int secondsLeft(long deadline,long now){
  long delta=Math.max(0,deadline-now);
  return (int)Math.min(150,(delta+999)/1000);
 }
 static int legacyCeil(long end){return (int)Math.min(Integer.MAX_VALUE,Math.max(0,(end+999)/1000));}
 static long resolve(long precise,int legacy){
  return legacy<=0?0:precise>0&&legacyCeil(precise)==legacy?precise:legacy*1000L;
 }
}
