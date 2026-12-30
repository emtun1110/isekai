package vn.isekai;
import java.util.HashMap;
import java.util.UUID;

/** Main server thread only. A common clock avoids synchronized bursts on group login. */
final class GalleryPacer {
 private final HashMap<UUID,Integer> assignments = new HashMap<>();
 private final int[] load = new int[4];
 private int phase;
 void advance(){phase=(phase+1)&3;}
 void leave(UUID id){
  Integer lane=assignments.remove(id);
  if(lane!=null)load[lane]--;
 }
 void clear(){
  assignments.clear();
  java.util.Arrays.fill(load,0);
  phase=0;
 }
 boolean due(UUID id,boolean motion){
  Integer lane=assignments.get(id);
  if(lane==null){
   int best=0;
   for(int i=1;i<4;i++)if(load[i]<load[best])best=i;
   load[best]++;
   lane=best;
   assignments.put(id,lane);
  }
  return phase==((lane+(motion?2:0))&3);
 }
}
