package vn.isekai;

import java.util.*;
import java.util.function.IntUnaryOperator;

/** Floor-local combat bonuses; nothing is written into player stats or vanilla effects. */
final class PactRest {
 static final int HEAL=1,STRONG=2,GUARD=3,TRANSITION_SECONDS=3;
 static String transitionText(int completed,int waves,int seconds,int gift){
  String effect=label(gift);
  return "Xong "+completed+"/"+waves+" • Đợt "+(completed+1)+" sau "+seconds+"s"+
    (effect.isEmpty()?"":" • "+effect);
 }
 static int roll(boolean full,IntUnaryOperator draw){return (full?STRONG:HEAL)+draw.applyAsInt(full?2:3);}
 static String label(int gift){
  return switch(gift){case HEAL->"Hồi tối đa 6 HP";case STRONG->"Sức mạnh +3 sát thương cận chiến";case GUARD->"Kháng đòn −20%";default->"";};
 }
 static float outgoing(int gift,float damage){return gift==STRONG&&damage>0 ? damage+3 : damage;}
 static float incoming(int gift,float damage){return gift==GUARD&&damage>0 ? damage*.8f : damage;}
 static final class Wave {
  int number;
  final Map<UUID,Integer> active=new HashMap<>();
  final Set<UUID> dealt=new HashSet<>();
  void begin(int wave){if(number==wave)return;number=wave;active.clear();dealt.clear();}
  int receive(int wave,UUID id,boolean full,IntUnaryOperator draw){
   if(wave<1||wave!=number||!dealt.add(id))return 0;
   int reward=roll(full,draw);
   active.put(id,reward);
   return reward;
  }
  int current(UUID id){return active.getOrDefault(id,0);}
  void remove(UUID id){active.remove(id);}
 }
}
