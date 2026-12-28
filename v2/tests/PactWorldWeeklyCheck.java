package vn.isekai;
import net.minecraft.nbt.CompoundTag;
import java.time.*;
public final class PactWorldWeeklyCheck {
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args){
  long week=PactWorldWeekly.week(Instant.parse("2026-12-27T16:59:59Z"));
  need(PactWorldWeekly.week(Instant.parse("2026-12-27T17:00:00Z"))==week+1,"Monday Vietnam rollover");
  var w=new PactWorldWeekly(week,new CompoundTag());
  var targets=PactWorldRules.weekly(week);
  for(int i=0;i<targets[0]+20;i++)w.fish("minecraft:cod");
  need(w.count(0)==targets[0]&&w.count(3)==1,"fish target capped, duplicates not collection");
  for(int i=0;i<targets[1];i++)w.ore("minecraft:iron_ore");
  need(w.count(1)==targets[1]&&w.count(3)==2,"natural ore recorded");
  for(int i=0;i<targets[2];i++)w.biome("isekai:biome_"+i);
  w.biome("isekai:biome_0");
  need(w.count(2)==targets[2],"biomes unique");
  var reloaded=new PactWorldWeekly(week,w.tag());
  need(reloaded.count(0)==targets[0]&&reloaded.count(1)==targets[1]&&reloaded.count(2)==targets[2]&&reloaded.count(3)==2,"roundtrip");
  need(reloaded.claim(0)&&!reloaded.claim(0),"claim once");
  need(!reloaded.claim(3),"incomplete not claimed");
  var reset=new PactWorldWeekly(week+1,reloaded.tag());need(reset.count(0)==0&&!reset.claim(0)&&reset.paid==0,"week resets only weekly");
  System.out.println("WORLD WEEKLY PASS");
 }
}
