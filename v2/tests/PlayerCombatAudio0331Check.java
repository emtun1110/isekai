package vn.isekai;
import java.util.*;
public final class PlayerCombatAudio0331Check{
 static void ck(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[]args){
  var ids=new HashSet<String>();for(String s:PactGearFxPlan.SOUND_IDS)ids.add("isekai:"+s);
  int custom=0;
  for(var theme:PactCareerCatalog.Theme.values()){
   String sound=PactCareerVisualServer.audioId(theme);
   if(theme==PactCareerCatalog.Theme.MUSIC)ck(sound.equals("minecraft:block.note_block.chime"),"native music-theme cue untouched");
   else{ck(ids.contains(sound),"original registered cue for "+theme);custom++;}
  }
  ck(custom==30,"every non-music career theme covered");
  ck(PactShadowFxServer.audioId(PactShadowFxPlan.VANISH).isEmpty(),"vanish remains silent");
  for(int kind=1;kind<=8;kind++)ck(ids.contains(PactShadowFxServer.audioId(kind)),"registered shadow cue "+kind);
  ck(!PactShadowFxServer.audioId(PactShadowFxPlan.STAB).equals(PactShadowFxServer.audioId(PactShadowFxPlan.IMPACT)),"different shadow action and impact");
  System.out.println("PLAYER COMBAT AUDIO 0331 PASS: 30 career themes + 8 shadow cues routed to registered originals; MUSIC and silent vanish unchanged");
 }
}
