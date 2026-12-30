package vn.isekai;
import java.util.UUID;
record PactBossHudData(int entityId, UUID uuid, String dimension, long hp, long max, int armor, int phase, int phases) {
 PactBossHudData {
  if(entityId<0||uuid==null||dimension==null||!dimension.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")||dimension.length()>128||hp<0||max<=0||hp>max||armor<0||phase<1||phase>phases)throw new IllegalArgumentException("boss HUD stats");
 }
 double ratio(){return hp/(double)max;}
 int percent(){return (int)Math.round(ratio()*100);}
 boolean matches(int id,UUID who,String dim){return entityId==id&&uuid.equals(who)&&dimension.equals(dim);}
 String encode(){return "1|"+entityId+"|"+uuid+"|"+dimension+"|"+hp+"|"+max+"|"+armor+"|"+phase+"|"+phases;}
 static PactBossHudData decode(String body){
  if(body==null||body.length()>256)return null;
  try{String[] f=body.split("\\|",-1);if(f.length!=9||!f[0].equals("1"))return null;
   return new PactBossHudData(Integer.parseInt(f[1]),UUID.fromString(f[2]),f[3],Long.parseLong(f[4]),Long.parseLong(f[5]),Integer.parseInt(f[6]),Integer.parseInt(f[7]),Integer.parseInt(f[8]));
  }catch(IllegalArgumentException e){return null;}
 }
 String hpText(){return "HP "+hp+" / "+max;}
 String armorText(){return "Giáp "+armor;}
 String title(String original){String s=original.replaceFirst(" • [0-9]+/[0-9]+$","");return s.isBlank()?"P"+phase+"/"+phases:s;}
}
