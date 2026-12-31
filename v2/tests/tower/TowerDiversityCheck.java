package vn.isekai;
import java.math.BigInteger;
import java.util.HashSet;
import java.util.Set;

final class TowerDiversityCheck {
 static void check(boolean v, String why){if(!v)throw new AssertionError(why);}
 public static void main(String[] args){
   Set<TowerProfiles.Profile> common=new HashSet<>(), elite=new HashSet<>(), bosses=new HashSet<>();
   for(int n=1;n<=5000;n++){
     var d=BigInteger.valueOf(n);
     var boss=TowerProfiles.pick(d,2,true,false,0);
     var troop=n%5==0?null:TowerProfiles.pick(d,2,false,false,1);
     var captain=TowerProfiles.pick(d,1,false,true,0);
     if(n<10)check(troop==null,"early mobs at "+n);
     if(n<15)check(captain==null,"early elites at "+n);
     if(n<105||n%25==0||n%10==0||n%5!=0)check(boss==null,"protected boss at "+n);
     if(boss!=null)bosses.add(boss);
     if(troop!=null)common.add(troop);
     if(captain!=null)elite.add(captain);
     check(TowerProfiles.pick(d,1,false,false,2)==null,"extra spell source");
     check(TowerProfiles.pick(d,2,false,true,0)==null,"no stacked elite on common wave");
   }
   check(TowerProfiles.pick(BigInteger.valueOf(15),1,false,true,0)!=null,"early elite now has unique skill");
   check(TowerProfiles.pick(BigInteger.valueOf(12),2,false,false,1)!=null || TowerProfiles.pick(BigInteger.valueOf(13),2,false,false,1)!=null,"early wave profile");
   check(common.size()==92&&elite.size()==8&&bosses.size()==8,"catalog reachability");
   var pairs=new HashSet<String>();var models=new HashSet<Integer>();
   for(var group:java.util.List.of(common,elite))for(var p:group){
     check(pairs.add(p.move()+"/"+p.hit()),"duplicate "+p);
     check(models.add(TowerProfiles.model(p)),"duplicate mask");
   }
   check(models.size()==100&&pairs.size()==100,"caster coverage");
   var bossShapes=new HashSet<String>();
   for(var p:bosses)for(int phase=1;phase<=3;phase++)for(int round=1;round<=8;round++){
     var flags=new StringBuilder();
     int unsafe=0;
     for(int x=-10;x<=10;x++)for(int z=-10;z<=10;z++){
       boolean hazard=TowerProfiles.danger(p,x,z,3,-4,round,phase);
       if(hazard)unsafe++;
       flags.append(hazard?'x':'.');
     }
     check(unsafe>=40&&unsafe<=310,"unfair/empty boss pattern "+p+" phase "+phase+" round "+round+" size "+unsafe);
     int roomUnsafe=0;
     for(int x=-14;x<=14;x++)for(int z=-14;z<=14;z++)
       if(TowerProfiles.danger(p,x,z,3,-4,round,phase))roomUnsafe++;
     check(roomUnsafe>=40&&roomUnsafe<=29*29-95,"unsafe entire arena");
     if(phase==1&&round==1)check(bossShapes.add(flags.toString()),"duplicate boss geography");
   }
   for(int team=1;team<=5;team++)
     check(TowerProfiles.mobCooldown(true,team)>=12&&TowerProfiles.mobCooldown(false,team)>=15,"cadence");
   // Pressure only changes after the campaign and never removes reaction windows.
   var campaign=BigInteger.valueOf(2500);
   check(TowerProfiles.endlessPressure(campaign)==0&&TowerProfiles.endlessPressure(BigInteger.valueOf(2505))==0,"campaign continuity");
   int prior=0;
   for(int power=4;power<=90;power++){
     var floor=BigInteger.TEN.pow(power);
     int pressure=TowerProfiles.endlessPressure(floor);
     check(pressure>=prior&&pressure<=5,"bounded high floor progression "+power);
     check(TowerProfiles.mobCooldown(false,5,floor)>=11&&TowerProfiles.mobCooldown(true,5,floor)>=7,"bounded recovery");
     check(TowerProfiles.bossDelay(2,floor)==2&&TowerProfiles.bossDelay(8,floor)>=4,"preserve fast attack and reaction windows");
     prior=pressure;
   }
   check(TowerProfiles.mobCooldown(false,1,BigInteger.TEN.pow(12))<TowerProfiles.mobCooldown(false,1,campaign),"high floor cadence progresses");
   var huge=BigInteger.TEN.pow(90).add(BigInteger.valueOf(15));
   check(TowerProfiles.pick(huge,2,true,false,0)!=null,"infinite depth floor selection");
   System.out.println("TOWER DIVERSITY LOGIC PASS: 92 common / 8 elite / 8 boss; 192 phase/round layouts");
 }
}
