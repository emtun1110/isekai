package vn.isekai;

import java.util.Arrays;

final class SkillTreeSlotsCheck {
 static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);}
 public static void main(String[] args){
  int[] defaults={0,0,0,0};
  check(Arrays.equals(PactSkillSlots.rebind(defaults,0,3),new int[]{3,2,1,4}),"move existing slot by swapping");
  check(Arrays.equals(defaults,new int[4]),"input remains unchanged");
  check(Arrays.equals(PactSkillSlots.rebind(defaults,2,11),new int[]{1,2,11,4}),"learned active skill in chosen slot");
  check(PactSkillSlots.rebind(defaults,4,11)==null,"ultimate not assignable");
  check(PactSkillSlots.rebind(defaults,0,5)==null&&PactSkillSlots.rebind(defaults,0,15)==null,"passives excluded");
  check(PactSkillSlots.rebind(defaults,-1,1)==null&&PactSkillSlots.rebind(defaults,0,16)==null,"invalid IDs");
  System.out.println("SKILL SLOT SWAP PASS");
 }
}
