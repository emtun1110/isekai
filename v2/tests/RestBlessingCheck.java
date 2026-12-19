package vn.isekai;

import java.util.UUID;

final class RestBlessingCheck {
 public static void main(String[] args){
  if(PactRest.TRANSITION_SECONDS!=3||!PactRest.transitionText(1,5,3,PactRest.GUARD).startsWith("Xong 1/5 • Đợt 2 sau 3s"))throw new AssertionError("wave display");
  if(PactRest.roll(true,n->0)!=PactRest.STRONG||PactRest.roll(true,n->n-1)!=PactRest.GUARD)
   throw new AssertionError("full health may not heal");
  if(PactRest.roll(false,n->0)!=PactRest.HEAL||PactRest.roll(false,n->n-1)!=PactRest.GUARD)
   throw new AssertionError("injured pool");
  var rest=new PactRest.Wave();var first=new UUID(1,1);var second=new UUID(1,2);
  rest.begin(1);
  if(rest.receive(1,first,true,n->0)!=PactRest.STRONG||
     rest.receive(1,first,false,n->0)!=0||
     rest.current(first)!=PactRest.STRONG||
     rest.receive(1,second,false,n->n-1)!=PactRest.GUARD)
   throw new AssertionError("one roll per player");
  rest.remove(second);
  if(rest.current(second)!=0||rest.receive(1,second,true,n->0)!=0)
   throw new AssertionError("leaving must not carry or reroll");
  rest.begin(2);
  if(rest.current(first)!=0||rest.receive(1,first,true,n->0)!=0||
     rest.receive(2,first,false,n->0)!=PactRest.HEAL)
   throw new AssertionError("old blessing not cleared");
  System.out.println("REST BLESSING PASS");
 }
}
