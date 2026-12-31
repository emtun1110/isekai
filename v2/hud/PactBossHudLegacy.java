package vn.isekai;
/** Display-only adapter for the retained Classic HUD widgets. */
final class PactBossHudLegacy {
 static void meter(SmartPanel p,int x,int y,int width,double hp,double max,int c){
  var d=PactBossHudClient.current();
  Lantern.meter(p,x,y,width,d==null?hp:d.hp(),d==null?max:d.max(),c);
  if(d!=null)for(int i=1,total=Math.min(20,d.phases());i<total;i++)p.box(x+i*width/total,y,1,3,0xff10243e);
 }
 static void oldMarker(SmartPanel p,int x,int y,int w,int h,int c){if(PactBossHudClient.current()==null)p.box(x,y,w,h,c);}
 static void phase(SmartPanel p,String s,int x,int y,int w,int c){
  var d=PactBossHudClient.current();p.end(d==null?s:"Pha "+d.phase()+"/"+d.phases(),x,y,w,c);
 }
 static void armor(SmartPanel p,String s,int x,int y,int w,int c){
  var d=PactBossHudClient.current();p.txt(d==null?s:d.armorText()+(s.startsWith("Vỡ giáp")?" • "+s:""),x,y,d==null?w:55,c);
 }
 static void hp(SmartPanel p,String s,int x,int y,int w,int c){
  var d=PactBossHudClient.current();p.end(d==null?s:d.hpText(),x,y,d==null?w:110,c);
 }
 static void compactDetail(SmartPanel p,String s,int x,int y,int w,int c){
  var d=PactBossHudClient.current();p.txt(d==null?s:"P"+d.phase()+"/"+d.phases()+" • "+d.armorText(),x,y,d==null?w:62,c);
 }
 static void compactHp(SmartPanel p,String s,int x,int y,int w,int c){
  var d=PactBossHudClient.current();p.end(d==null?s:d.hpText(),x,y,d==null?w:100,c);
 }
 static void compactBar(SmartPanel p,int x,int y,int w,int h,double hp,double max,int c){
  var d=PactBossHudClient.current();p.bar(x,y,w,h,d==null?hp:d.hp(),d==null?max:d.max(),c);
 }
}
