package vn.isekai;

import java.util.*;

/** Optional room state. Neither completing nor skipping modifies the wave, reward or combat ledger. */
final class PactSidePlan {
 enum Kind {BELLS("Hành lang ngân vang"),ESCORT("Trạm hộ tống"),MIRRORS("Sảnh gương");
  final String title;Kind(String title){this.title=title;}}
 static final int[] DX={1,0,-1,0},DZ={0,1,0,-1};
 final Kind kind;
 final int sign;
 final int[] pattern,turns;
 int progress;
 boolean done;
 final Set<UUID> helpers=new LinkedHashSet<>();
 PactSidePlan(long seed,int sign){
  if(sign!=1&&sign!=-1)throw new IllegalArgumentException("side orientation");
  this.sign=sign;
  var rng=new Random(seed^0x53A1DE091122L);
  kind=Kind.values()[rng.nextInt(3)];
  pattern=kind==Kind.BELLS?new int[]{rng.nextInt(3),rng.nextInt(3),rng.nextInt(3),rng.nextInt(3)}:
      new int[]{0,sign==1?1:3,2};
  turns=new int[]{rng.nextInt(4),rng.nextInt(4),rng.nextInt(4)};
  if(kind==Kind.MIRRORS&&Arrays.equals(pattern,turns))turns[0]=(turns[0]+1)%4;
 }
 int total(){return switch(kind){case BELLS->pattern.length;case ESCORT->3;case MIRRORS->3;};}
 int matched(){int n=0;if(kind==Kind.MIRRORS)for(int i=0;i<3;i++)if(pattern[i]==turns[i])n++;return n;}
 int visibleProgress(){return kind==Kind.MIRRORS?matched():progress;}
 boolean use(int slot,UUID actor){
  if(done||actor==null||slot<0||slot>=3||kind==Kind.ESCORT)return false;
  if(kind==Kind.BELLS){
   if(slot==pattern[progress]){progress++;credit(actor);}
   else{progress=slot==pattern[0]?1:0;helpers.clear();if(progress==1)credit(actor);}
   done=progress==pattern.length;
  }else{
   turns[slot]=(turns[slot]+1)%4;credit(actor);done=matched()==3;
  }
  return true;
 }
 // Escort only advances after the actual NPC reaches the next safe waypoint.
 // An attempted escort, a reset, or a reconnect cannot manufacture progress.
 boolean arrive(int expected,UUID actor){
  if(kind!=Kind.ESCORT||done||actor==null||expected!=progress||progress>=3)return false;
  credit(actor);progress++;done=progress==3;return true;
 }
 void credit(UUID id){if(helpers.size()<5||helpers.contains(id))helpers.add(id);}
 record State(int progress,boolean done,int[] rotations,List<UUID> helpers){}
 State state(){return new State(progress,done,turns.clone(),List.copyOf(helpers));}
 void restore(State s){
  if(s==null||s.rotations.length!=3||s.progress<0||s.progress>total()||s.helpers.size()>5||new HashSet<>(s.helpers).size()!=s.helpers.size()
   ||Arrays.stream(s.rotations).anyMatch(n->n<0||n>3))throw new IllegalArgumentException("invalid side state");
  boolean complete=kind==Kind.MIRRORS?Arrays.equals(pattern,s.rotations):s.progress==total();
  if(s.done!=complete||kind==Kind.MIRRORS&&s.progress!=0||kind!=Kind.MIRRORS&&!Arrays.equals(turns,s.rotations)||s.done&&s.helpers.isEmpty())
   throw new IllegalArgumentException("inconsistent side completion");
  progress=s.progress;done=s.done;System.arraycopy(s.rotations,0,turns,0,3);helpers.clear();helpers.addAll(s.helpers);
 }
}
