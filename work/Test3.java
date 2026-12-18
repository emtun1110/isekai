package vn.isekai;
import java.util.*;
public class Test3{
 public static void main(String[] args)throws Exception{
  assert Fast.due(39.9f)==1800 && Fast.due(40f)==1860 && Fast.due(100f)==1860;
  Object[] template=new Object[9477],out=template.clone();
  Arrays.setAll(template,i->new Object());
  int[] cursor={0};
  ArenaCache.Probe p=(x,y,z)->{
   int i=((z+13)*27+x-320+13)*13+y-79;
   if(i!=cursor[0]++)throw new AssertionError();
   return template[i];
  };
  assert Fast.scan(320,out,p,true)&&Arrays.equals(template,out)&&cursor[0]==9477;
  cursor[0]=0;
  assert Fast.scan(320,out,p,false)&&cursor[0]==9477;
  for(int i:new int[]{0,13,100,5000,9476}){
    cursor[0]=0;out[i]=null;
    assert !Fast.scan(320,out,p,false)&&cursor[0]==i+1;out[i]=template[i];
  }
  for(int n:new int[]{2,3}){
    int max=Fast.budget(n);
    for(int k=0;k<6;k++){Fast.begin(n);Thread.sleep(4);Fast.end(n);}
    assert Fast.budget(n)==64;
    System.setProperty("isekai.fixedBuild","true");assert Fast.budget(n)==max;
    System.clearProperty("isekai.fixedBuild");
  }
  assert Fast.background(()->Thread.currentThread().getName()).get().equals("Isekai-live-backup");
  assert Fast.background(()->{throw new IllegalStateException();}).handle((v,e)->e!=null).get();
  Fast.reset();assert Fast.budget(2)==560&&Fast.budget(3)==400;
  System.out.println("PASS scan, first mismatch, budgets, fallback, worker, exceptional completion, reset");
 }
}
