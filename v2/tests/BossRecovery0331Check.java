package vn.isekai;
public final class BossRecovery0331Check{
 static void ck(boolean ok,String s){if(!ok)throw new AssertionError(s);}
 public static void main(String[] args){
  ck(PactBossRecovery.blocked(2,false,0)&&!PactBossRecovery.blocked(2,true,0),"near wall vs actual melee");
  ck(!PactBossRecovery.blocked(10,false,1),"progress clears blocked state");
  ck(!PactBossRecovery.due(2,100,0)&&!PactBossRecovery.due(4,100,101)&&PactBossRecovery.due(3,100,100),"stall and cooldown");
  var spot=PactBossRecovery.choose(-12,-12,0,0,(x,z)->x>0&&z>0);
  ck(spot!=null&&spot.x()>0&&spot.z()>0,"valid alternative");
  ck(PactBossRecovery.choose(-12,-12,0,0,(x,z)->false)==null,"no unsafe fallback");
  var intermediate=PactBossRecovery.choose(-100,-100,0,0,(x,z)->true);
  ck(intermediate!=null&&Math.hypot(intermediate.x()+100,intermediate.z()+100)<=24.000001&&Math.hypot(intermediate.x(),intermediate.z())<Math.hypot(100,100)-3,"large arena bounded approach");
  for(int f=5;f<=3000;f+=5)for(int p=1;p<=20;p++){
   boolean k=f==500;int old=k?6+p*2:2+Math.min(8,f/55)+p;
   int n=PactBossRecovery.damage(f,p,0,k);
   ck(n>=old&&n<=old+3&&(f>=50||n==old),"bounded damage");
  }
  System.out.println("BOSS RECOVERY 0331 PURE PASS");
 }
}
