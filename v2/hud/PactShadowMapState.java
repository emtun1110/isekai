package vn.isekai;
import java.util.*;

/** Client render visibility only. Never mutates map configuration or waypoint lists. */
final class PactShadowMapState {
 private final Map<Integer,UUID> hidden=new HashMap<>();
 void receive(String payload){
  String[] p=payload.split("\\|",-1);if(p.length<2||p.length>3)return;
  if(!p[1].equals("1")&&!p[1].equals("0"))return;
  try{
   int id=Integer.parseInt(p[0]);if(id<0)return;
   UUID uuid=p.length==3?UUID.fromString(p[2]):null;
   if(p[1].equals("1"))hidden.put(id,uuid);
   else if(uuid==null)hidden.remove(id);
   else hidden.remove(id,uuid);
  }catch(IllegalArgumentException ignored){}
 }
 boolean hidden(int id){return hidden.containsKey(id);}
 boolean hidden(UUID id){return id!=null&&hidden.containsValue(id);}
 void clear(){hidden.clear();}
}
