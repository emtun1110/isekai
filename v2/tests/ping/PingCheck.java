package vn.isekai;
final class PingCheck {
 static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[] args){
  String land="minecraft:overworld",other="minecraft:the_nether";
  var ping=new PactPing.Mark(land,-30,74,112,"Tuân");
  check(ping.equals(PactPing.Mark.decode(ping.encode())),"packet round-trip with negative x and Vietnamese name");
  check(PactPing.Mark.decode("junk")==null&&PactPing.Mark.decode("minecraft:overworld|x|5|8|Moi")==null,"malformed ignored");
  check(PactPing.Mark.decode("minecraft:overworld|30000001|5|8|Moi")==null,"invalid coordinate");
  check(PactPing.sameWorld(land,land)&&!PactPing.sameWorld(land,other)&&!PactPing.sameWorld(land,null),"world must match");
  var throttle=new PactPing.Gate();
  long s=1_000_000_000L;
  check(throttle.press(0)==0&&throttle.press(1)==0&&throttle.press(2)==0,"three rapid pings");
  check(throttle.press(s)==-1,"one second burst gate");
  check(throttle.press(s+2)==0&&throttle.press(s+3)==0,"fourth and fifth ping");
  check(throttle.press(s+4)==29,"sixth ping produces rounded cooldown");
  check(throttle.press(4*s+3)==-1&&throttle.press(4*s+4)==26,"notice at most every three seconds");
  check(throttle.press(29*s)==1,"last second shown accurately");
  check(throttle.press(30*s)==0,"30-second window resets exactly");
  var miss=new PactPing.Gate();
  check(miss.press(0,()->false)==-1,"missing a block has no ping");
  for(int i=0;i<3;i++)check(miss.press(i+1,()->true)==0,"invalid click must not use a burst slot");
  check(miss.press(s+3,()->true)==0&&miss.press(s+4,()->true)==0,"invalid click must not use a quota slot");
  check(miss.press(s+5,()->false)==29,"sixth click shows quota even when not aiming at a block");
  var rates=new PactPing.Rates();var first=java.util.UUID.randomUUID();var second=java.util.UUID.randomUUID();
  for(int i=0;i<3;i++)check(rates.press(first,i)==0,"per-player burst");
  check(rates.press(first,3)==-1&&rates.press(second,3)==0,"players have independent limits");
  var life=new PactPing.Client();
  var receiver=new PactPing.Display(){
   PactPing.Mark current;
   public boolean show(PactPing.Mark m){check(current==null,"one marker at a time");current=m;return true;}
   public void hide(){current=null;}
  };
  life.receive(ping,0);life.tick(land,0,receiver);
  check(life.accent(land,0,-29.5,74.5,112.5)==ping,"gold highlight uses the exact pinged block");
  check(life.accent(land,0,70.5,74.5,112.5)==ping,"100-block highlight boundary included");
  check(life.accent(land,0,70.501,74.5,112.5)==null,"no highlight past 100 blocks");
  check(life.accent(other,0,-29.5,74.5,112.5)==null,"no highlight in a different dimension");
  check(life.accent(land,10_000_000_000L,-29.5,74.5,112.5)==null,"accent expires even before next UI tick");
  life.tick(land,9_999_999_999L,receiver);
  life.tick(land,10_000_000_000L,receiver);
  check(!life.active()&&receiver.current==null,"expired marker is also removed from map");
  life.receive(ping,12_000_000_000L);life.tick(other,12_000_000_000L,receiver);
  check(receiver.current==null,"different dimension never renders");
  life.receive(ping,13_000_000_000L);life.tick(land,13_000_000_000L,receiver);
  life.receive(new PactPing.Mark(land,12,70,12,"Sora"),15_000_000_000L);life.tick(land,15_000_000_000L,receiver);
  check(receiver.current!=null&&receiver.current.name().equals("Sora"),"latest marker replaces first");
  life.clear(receiver);
  check(!life.active(),"after logout no marker");
  life.receive(ping,20_000_000_000L);life.tick(land,20_000_000_000L,receiver);
  check(life.active(),"marker queued after login");
  life.tick(other,20_000_000_001L,receiver);
  check(!life.active(),"world switch discards marker");
  System.out.println("PARTY MAP PING LOGIC PASS");
 }
}
