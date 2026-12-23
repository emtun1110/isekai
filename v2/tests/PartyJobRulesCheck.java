package vn.isekai;
import java.util.List;
public final class PartyJobRulesCheck {
 static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[] args){
  for(int i=0;i<32;i++){
   check(PactPartyJobRules.conflicts(i,List.of(i)), "same career rejected "+i);
   check(!PactPartyJobRules.conflicts(i,List.of((i+1)%32,(i+6)%32)), "different careers accepted "+i);
   check(!PactPartyJobRules.conflicts(i,List.of(-1)), "unselected member isn't a career "+i);
  }
  check(!PactPartyJobRules.conflicts(-1,List.of(-1,26)), "unselected can join");
  check(PactPartyJobRules.conflicts(26,List.of(-2)), "unknown offline data cannot authorize");
  check(PactPartyJobRules.duplicate(List.of(26,1,26))==26,"party duplicate found");
  check(PactPartyJobRules.duplicate(List.of(0,1,26,31,-1,-1))==-1,"different and unselected allowed");
  check(PactPartyJobRules.duplicate(List.of(-2,26))==-2,"unreadable roster");
  System.out.println("PARTY JOB UNIQUENESS RULES PASS");
 }
}
