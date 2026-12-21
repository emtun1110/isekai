package vn.isekai;

/** Four programmable slots and one fixed ultimate; skill IDs are one-based. */
final class PactSkillSlots {
 static final int COUNT=4;
 static boolean active(int id){return id>=1&&id<=15&&id%5!=0;}
 static int effective(int slot,int saved){
  return active(saved)?saved:slot+1;
 }
 static int[] rebind(int[] saved,int slot,int skill){
  if(saved.length!=COUNT||slot<0||slot>=COUNT||!active(skill))return null;
  var next=new int[COUNT];
  for(int i=0;i<COUNT;i++)next[i]=effective(i,saved[i]);
  int old=next[slot];
  for(int i=0;i<COUNT;i++)if(i!=slot&&next[i]==skill)next[i]=old;
  next[slot]=skill;
  return next;
 }
}
