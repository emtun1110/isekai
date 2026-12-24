package vn.isekai;

import java.io.IOException;
import java.util.*;
import net.minecraft.nbt.*;

/** Chest entitlement snapshots use the existing durable Giftcode3 receipt. */
final class TreasureGift {
 static final String KEY="treasureIssued0323";
 static boolean is(PactGiftConfig.Item i){return i.family()==0&&i.id().startsWith("chest:");}
 static TreasureConfig.Definition definition(PactGiftConfig.Item i){if(!is(i))throw new IllegalArgumentException("Invalid chest");return PactTreasure.definition(i.id().substring(6));}
 static void validate(PactGiftConfig.Reward r){
  for(var group:r.items())for(var i:group){
   if(is(i)){if(group.size()!=1||i.count()>16)throw new IllegalArgumentException("Invalid chest group");definition(i);}
   else PactGiftItems.prototype(i);
  }
 }
 static void freeze(PactGiftConfig.Reward r,UUID owner,String code,CompoundTag q,ListTag items)throws IOException{
  int n=0;TreasureLedger staged=null;
  for(var group:r.items())for(var i:group)if(is(i)){
   if(owner==null||code==null||group.size()!=1)throw new IllegalArgumentException("Chest owner required");
   if(staged==null)staged=new TreasureLedger(owner);
   var d=definition(i);
   for(int k=0;k<i.count();k++){
    if(n>=64||items.size()>=512)throw new IllegalArgumentException("Too many chests");
    UUID id=staged.issue(TreasureSourceRules.campaignKey(code)+":"+n++,d);
    items.add(TreasureToken.make(owner,id,d).m_41739_(new CompoundTag()));
   }
  }
  if(staged!=null)q.m_128382_(KEY,staged.encode());
 }
 static void merge(CompoundTag w,CompoundTag q,UUID owner)throws IOException{
  if(!q.m_128441_(KEY))return;
  if(!q.m_128425_(KEY,7))throw new IOException("Invalid chest receipt");
  var incoming=TreasureLedger.decode(owner,q.m_128463_(KEY));
  var l=PactTreasure.book(owner,w);l.mergeIssued(incoming);PactTreasure.save(w,l);
 }
}
