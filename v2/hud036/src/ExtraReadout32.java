package vn.isekai;
import net.minecraft.server.level.ServerPlayer;
class ExtraReadout32{
 static String append(String original,ServerPlayer p){
 StringBuilder out=new StringBuilder(original).append(original.split("\n",-1).length==30?"\n\nui32:":"\nui32:");
 var kit=PactJobCombat.kit(p);
 for(int j=0;j<5;j++){
 int i=kit==null?-1:PactJobCombat.bound(p,j)-1;
 if(i>=0&&i<kit.skills().size()&&PactJobCombat.active(p,i)){
 var skill=kit.skills().get(i);int rank=PactJobCombat.rank(p,i);var stats=skill.stats(rank);
 out.append(i).append(',').append(rank).append(',').append(stats.mana()).append(',').append(stats.cooldown()).append(',').append(skill.name());
 }out.append(';');}
 out.append('|');
 for(var q:Pact.mates(p))if(q!=p){out.append(q.m_7755_().getString()).append(',').append(Pact.n(q,"mana")).append(',').append(PactJobCombat.manaCap(q)).append(';');}
 out.append("|nav6:").append(navigation(p));
 return out.toString();
 }
 static String navigation(ServerPlayer p){
 int m=PactField.mission(p),k=m%10,t=m/10,x=0,y=0,z=0,mode=0;
 if(m>=30)m=-1;
 var run=Pact.runs.get(Star.id(p));
 if(m>=0){
 if(k==3||k==5||k==8){
 if(Pact.n(p,"active61")==1){
 int step=Pact.n(p,"path61"),i=(step+t)&3,d=k==5?48:32;
 x=Pact.n(p,"ix")+new int[]{d,0,-d,0}[i];z=Pact.n(p,"iz")+new int[]{0,d,0,-d}[i];mode=1;
 if(k==8){
 int[] a=PactPark.route[Math.floorMod(7*step+5*t+Pact.n(p,"ticket"),24)];
 x=PactPark.cx(8)+a[0];z=16+a[1];if(!PactMatch.onCourt(p,8))mode=3;
 }else if(!Star.open(p)&&!Retreat.here(p))mode=4;
 }}else if(k==4){mode=Star.open(p)?5:4;}
 else if(run!=null){
 var mob=k==0?PactField.villagers.get(run):null;
 if(mob==null||!mob.m_6084_())mob=run.boss;
 if(mob==null||!mob.m_6084_())for(var e:run.foes)if(e!=null&&e.m_6084_()&&(mob==null||!mob.m_6084_()||p.m_20280_(e)<p.m_20280_(mob)))mob=e;
 if(mob!=null&&mob.m_6084_()&&mob.m_9236_()==p.m_9236_()){x=mob.m_146903_();y=mob.m_146904_();z=mob.m_146907_();mode=2;}
 }}
 StringBuilder b=new StringBuilder(m+","+Pact.n(p,"progress")+","+mode+","+x+","+y+","+z+","+Pact.n(p,"active61")+","+(Star.open(p)?1:0));
 int day=PactJourney.day(Star.now());boolean today=Pact.n(p,"day64")==day;
 int[] ids=today?null:PactJourney.draw(Star.id(p),day);
 for(int i=0;i<3;i++)b.append(",").append(today?Pact.n(p,"task64_"+i):ids[i]).append(",").append(today?Pact.n(p,"count64_"+i):0);
 return b.toString();
 }
}
