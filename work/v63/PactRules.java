package vn.isekai;
import java.util.*;

final class PactRules {
 static UUID winner(Set<UUID> players, Map<UUID,UUID> ballots){
  Map<UUID,Integer> count=new HashMap<>();
  ballots.forEach((voter,target)->{
   if(players.contains(voter)&&players.contains(target))count.merge(target,1,Integer::sum);
  });
  int best=0;
  UUID winner=null;
  for(var entry:count.entrySet()){
   int n=entry.getValue();
   if(n>best){best=n;winner=entry.getKey();}
   else if(n==best)winner=null;
  }
  return winner;
 }
 static boolean canBuy(int item,int towers,int guards,int placed){
  return item==5||item>=1&&item<=4&&placed<12&&(item!=1||towers<4)&&(item!=3||guards<4);
 }
 static boolean lostRole(int kind,UUID role,Set<UUID> ids){
  return (kind==1||kind==7)&&role!=null&&!ids.contains(role);
 }
}
