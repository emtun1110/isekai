package vn.isekai;

import java.util.Arrays;

/** Per-session input edge tracking and an unextendable three-second notice. */
final class PactSkillPulse {
 static final long WINDOW=3_000_000_000L;
 static final long BURST=150_000_000L;
 private final long[] blocked=new long[6],next=new long[6];
 private final boolean[] held=new boolean[6];
 private long expires=Long.MIN_VALUE;
 private String message="";
 PactSkillPulse(){clear();}
 void clear(){
  Arrays.fill(held,false);Arrays.fill(blocked,Long.MIN_VALUE);Arrays.fill(next,Long.MIN_VALUE);
  expires=Long.MIN_VALUE;message="";
 }
 boolean press(int slot,boolean down,boolean clicked,long now){
  if(slot<1||slot>5)return false;
  boolean edge=clicked&&!held[slot];
  held[slot]=down;
  if(!edge||now<blocked[slot]||now<next[slot])return false;
  next[slot]=now+BURST;return true;
 }
 boolean reject(int slot,String text,long now){
  if(slot<0||slot>5||text==null||text.isBlank())return false;
  if(now>=blocked[slot])blocked[slot]=now+WINDOW;
  if(now<expires)return false;
  expires=now+WINDOW;message=text;return true;
 }
 String notice(long now){return now<expires?message:"";}
}
