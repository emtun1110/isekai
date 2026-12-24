package vn.isekai;
import java.util.*;
final class VisualFairnessCheck{
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args){
  for(int cap:new int[]{3,4})for(int size=1;size<=20;size++){
   var list=new ArrayList<Integer>();for(int i=0;i<size;i++)list.add(i);
   var cursor=new PactFxFair.Cursor();int[] count=new int[size];
   for(int tick=0;tick<size*2;tick++){var chosen=cursor.choose(list,cap);ok(chosen.size()==Math.min(size,cap)&&new HashSet<>(chosen).size()==chosen.size(),"cap/duplicate");for(int x:chosen)count[x]++;}
   for(int c:count)ok(c>0&&c==count[0],"starvation/unfairness size "+size+" cap "+cap);
   cursor.clear();ok(cursor.choose(list,cap).equals(list.subList(0,Math.min(size,cap))),"reset on world change");
   ok(cursor.choose(List.of(),cap).isEmpty(),"empty candidates");
  }
  var moving=new ArrayList<Integer>(List.of(0,1,2,3,4));var rotation=new PactFxFair.Cursor();var seen=new HashSet<Integer>();
  for(int t=0;t<10;t++){seen.addAll(rotation.choose(moving,3));Collections.rotate(moving,3);}
  ok(seen.size()==5,"distance reorder must not starve moving actors");
  System.out.println("ROTATING HELD/DROP FX PASS 40 CAP AND FAIRNESS CASES");
 }
}
