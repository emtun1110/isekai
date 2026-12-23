package vn.isekai;
/** Canonical kit IDs 0..31; -1 unselected, -2 unknown offline data. */
final class PactPartyJobRules {
 static boolean conflicts(int candidate,Iterable<Integer> members){
  if(candidate==-1)return false;
  if(candidate<0||candidate>=32)return true;
  for(int id:members)if(id==-2||id==candidate||id>=32||id< -2)return true;
  return false;
 }
 static int duplicate(Iterable<Integer> members){
  long seen=0;
  for(int id:members){
   if(id==-1)continue;
   if(id<0||id>=32)return -2;
   long bit=1L<<id;
   if((seen&bit)!=0)return id;
   seen|=bit;
  }
  return -1;
 }
}
