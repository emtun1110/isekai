package vn.isekai;
public final class Leech051Check {
 public static void main(String[] args){
  for(int i=-20;i<=100;i++) {
   int expected=Math.max(0,Math.min(8,i));
   if(PactGearCatalog.leechPercent(i)!=expected)throw new AssertionError("leech "+i);
  }
  System.out.println("LEECH CAP 8 PASS");
 }
}
