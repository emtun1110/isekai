package vn.isekai;
public final class GearOrdinaryInputCheck {
 static void ck(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  for(boolean better:new boolean[]{false,true})for(boolean block:new boolean[]{false,true}){
   ck(PactOrdinaryInput.vanilla(better,block)==(!better&&!block),"Vanilla route exact "+better+"/"+block);
  }
  for(boolean local:new boolean[]{false,true})for(boolean valid:new boolean[]{false,true})for(boolean bow:new boolean[]{false,true})for(boolean off:new boolean[]{false,true})for(boolean launch:new boolean[]{false,true}){
   ck(PactOrdinaryInput.actual(local,valid,bow,off,launch)==(local&&valid&&!bow&&!(off&&launch)),"Actual attack route exact");
  }
  System.out.println("GEAR ORDINARY INPUT PASS 36 cases mining, air/target, BC actual, passive native bow, offhand launch exclusion");
 }
}
