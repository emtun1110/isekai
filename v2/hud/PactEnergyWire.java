package vn.isekai;
/** Two named resources; never infer profession MP from an old ambiguous profile. */
final class PactEnergyWire {
 private PactEnergyWire(){}
 record Pair(int current,int cap){
  boolean known(){return current>=0&&cap>0;}
  String display(){return known()?current+"/"+cap:"—";}
 }
 static final Pair UNKNOWN=new Pair(0,0);
 static Pair parse(String value){
  if(value==null||!value.matches("[0-9]{1,10}/[0-9]{1,10}"))return UNKNOWN;
  try{
   int sep=value.indexOf('/'),current=Integer.parseInt(value.substring(0,sep)),cap=Integer.parseInt(value.substring(sep+1));
   return cap>0?new Pair(current,cap):UNKNOWN;
  }catch(NumberFormatException ignored){return UNKNOWN;}
 }
 static Pair named(String[] profile,String name){
  if(profile==null||profile.length==0||profile[0]==null)return UNKNOWN;
  for(String field:profile[0].split(" • "))if(field.startsWith(name+" "))return parse(field.substring(name.length()+1));
  return UNKNOWN;
 }
 static boolean hasName(String[] profile,String name){
  if(profile==null||profile.length==0||profile[0]==null)return false;
  for(String field:profile[0].split(" • "))if(field.startsWith(name+" "))return true;
  return false;
 }
 static Pair mana(String[] profile,boolean fresh){return fresh?named(profile,"Mana"):UNKNOWN;}
 static Pair mp(String[] frame,boolean frameFresh,String[] profile,boolean profileFresh){
  if(frameFresh&&frame!=null&&frame.length>1){
   Pair pair=parse(frame[1]);if(pair.known())return pair;
  }
  // Old profile MP meant character mana for non-shadow professions.
  // New profile has explicit Mana as a separate marker.
  return profileFresh&&hasName(profile,"Mana")?named(profile,"MP"):UNKNOWN;
 }
}
