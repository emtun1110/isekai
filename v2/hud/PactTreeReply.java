package vn.isekai;

import java.math.BigInteger;
import java.util.*;

/** Bounded decoding of a reply to the active tree request. UI cannot mint points. */
record PactTreeReply(PactTreeBalance.State state, BigInteger xu, int quote, int refund,
                     String status, Set<PactTreeBalance.Stat> active, Set<Integer> enabledIds) {
 PactTreeReply{active=Set.copyOf(active);enabledIds=Set.copyOf(enabledIds);}
 boolean canUse(int id){
  return id>0&&id<PactTreeBalance.COUNT&&(enabledIds.contains(id)||active.contains(PactTreeBalance.node(id).stat()));
 }
 static PactTreeReply parse(String raw,int serial){
  if(raw==null||raw.length()>8192||serial<=0)return null;
  String[] ls=raw.split("\\n",-1);
  if(ls.length!=3||ls[1].length()!=PactTreeBalance.COUNT-1)return null;
  String[] h=ls[0].split("\\|",-1);
  if(h.length!=8||h[4].length()>256||h[7].length()>200)return null;
  try{
   int seen=Integer.parseInt(h[0]),rev=Integer.parseInt(h[1]),highest=Integer.parseInt(h[2]),points=Integer.parseInt(h[3]);
   BigInteger xu=new BigInteger(h[4]);
   int quote=Integer.parseInt(h[5]), refund=Integer.parseInt(h[6]);
   if(seen!=serial||highest<1||rev<0||points<0||xu.signum()<0||quote<0||refund<0||(quote==0)!=(refund==0))return null;
   int[] ranks=new int[PactTreeBalance.COUNT];
   for(int i=1;i<ranks.length;i++){
    int rank=ls[1].charAt(i-1)-'0';
    if(rank<0||rank>(PactTreeBalance.node(i).mastery()?PactTreeBalance.MASTERY_RANKS:1))return null;
    ranks[i]=rank;
   }
   var snapshot=new PactTreeBalance.State(highest,ranks,rev);
   if(snapshot.available()!=points||(quote!=0&&refund!=snapshot.spent()))return null;
   var active=EnumSet.noneOf(PactTreeBalance.Stat.class);
   var ids=new HashSet<Integer>();
   if(!ls[2].isBlank())for(String kind:ls[2].split(",")){
    if(kind.startsWith("#")){
     int id=Integer.parseInt(kind.substring(1));if(id<=0||id>=PactTreeBalance.COUNT)return null;ids.add(id);
    }else active.add(PactTreeBalance.Stat.valueOf(kind));
   }
   return new PactTreeReply(snapshot,xu,quote,refund,h[7],active,ids);
  }catch(IllegalArgumentException e){return null;}
 }
}
