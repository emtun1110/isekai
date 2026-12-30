package vn.isekai;
import java.util.UUID;
public final class PactBossHudCheck {
 public static void main(String[] args){
  UUID u=UUID.randomUUID();
  var d=new PactBossHudData(15,u,"isekai:tower",3_750_000L,5_000_000L,27,2,5);
  assert d.equals(PactBossHudData.decode(d.encode()));
  assert d.ratio()==.75&&d.percent()==75;
  assert d.matches(15,u,"isekai:tower")&&!d.matches(14,u,"isekai:tower")&&!d.matches(15,UUID.randomUUID(),"isekai:tower")&&!d.matches(15,u,"minecraft:overworld");
  assert d.hpText().equals("HP 3750000 / 5000000")&&d.armorText().equals("Giáp 27");
  assert d.title("P2/5 • Titan • 3750000/5000000").equals("P2/5 • Titan");
  var huge=new PactBossHudData(16,u,"minecraft:overworld",Long.MAX_VALUE/2,Long.MAX_VALUE,Integer.MAX_VALUE,6,20);
  assert huge.equals(PactBossHudData.decode(huge.encode()));assert huge.percent()==50;
  assert PactBossHudData.decode("0")==null&&PactBossHudData.decode("1|15|"+u+"|minecraft:overworld|2|1|1|1|2")==null;
  for(int w:new int[]{240,320,480,854})for(int h:new int[]{170,220,410})for(int n=0;n<=5;n++){
   PactLayout.arrange(w,h,n,1,true);assert PactLayout.bossDisplayHeight==26;
   int[] boss=PactLayout.safeBounds[2];assert boss[0]>=0&&boss[1]>=0&&boss[0]+boss[2]<=w&&boss[1]+boss[3]<=h;
  }
  System.out.println("BOSS HUD DATA LONG, ACTUAL ARMOR, IDENTITY AND COMPACT LAYOUT PASS");
 }
}
