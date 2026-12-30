package vn.isekai;
/** Two named resources; never infer profession MP from an old ambiguous profile. */
final class PactEnergyWire {
 private PactEnergyWire(){}
 record Pair(int current,int cap){
  boolean known(){return current>=0&&cap>0;}
  String display(){return known()?current+"/"+cap:current>=0?Integer.toString(current):"—";}
 }
 static final Pair UNKNOWN=new Pair(-1,0);
 private static int decimal(String s,int start,int end){
  if(end<=start||end-start>10)return -1;
  long n=0;
  for(int i=start;i<end;i++){
   char ch=s.charAt(i);if(ch<'0'||ch>'9')return -1;
   n=n*10+ch-'0';if(n>Integer.MAX_VALUE)return -1;
  }
  return (int)n;
 }
 static Pair parse(String value){
  if(value==null)return UNKNOWN;
  int sep=value.indexOf('/');
  if(sep<0){int current=decimal(value,0,value.length());return current>=0?new Pair(current,0):UNKNOWN;}
  int current=decimal(value,0,sep),cap=decimal(value,sep+1,value.length());
  return current>=0&&cap>0?new Pair(current,cap):UNKNOWN;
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
   Pair pair=parse(frame[1]);if(pair.current()>=0)return pair;
  }
  // Old profile MP meant character mana for non-shadow professions.
  // New profile has explicit Mana as a separate marker.
  return profileFresh&&hasName(profile,"Mana")?named(profile,"MP"):UNKNOWN;
 }
}
