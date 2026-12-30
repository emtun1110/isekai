package vn.isekai;
import java.util.*;
public final class StaffIdentity045Check {
 static void ck(boolean b,String why){if(!b)throw new AssertionError(why);}
 public static void main(String[] args){
  var costs=new HashSet<Integer>();var times=new HashSet<Integer>();var prim=new HashSet<Integer>();var gtimes=new HashSet<Integer>();var gnames=new HashSet<String>();
  for(int f:new int[]{8,9,19,40,41}){
   var a=PactStaffSpell.profile(f); costs.add(a.mana());times.add(a.ticks());var p=PactStaffSpell.primary(f);var u=PactStaffSpell.ultimate(f);prim.add(p.mana());gtimes.add(u.cooldown());gnames.add(u.name());
   ck(p.ticks()>=16&&p.mana()>0&&u.cast()>0&&u.radius()>0&&u.targets()<=5,"bounded action");
   ck(PactGearCatalog.cd(f,12)==u.cooldown()&&PactGearCatalog.mana(f,12)==0&&PactGearCatalog.active(f,12).name().equals(u.name()),"display and payment contract");
   float total=0;for(int i=0;i<u.targets();i++)total+=PactStaffSpell.ultimateWeight(f,i,0);ck(total>0&&total<=2.1f&&PactStaffSpell.ultimateWeight(f,u.targets(),0)==0&&PactStaffSpell.ultimateWeight(f,0,u.radius()+.1)==0,"bounded area");
  }
  ck(costs.size()==5,"each secondary mana unique");
  ck(times.size()==5&&prim.size()==5&&gtimes.size()==5&&gnames.size()==5,"five unique mana costs, cooldowns and ultimate identities");
  System.out.println("STAFF IDENTITY 045 PASS");
 }
}
