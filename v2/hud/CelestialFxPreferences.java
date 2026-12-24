package vn.isekai;
import java.util.Properties;
/** Client-local rendering limits. No server setting or gameplay value. */
final class CelestialFxPreferences {
 enum Layer { CAST,IMPACT,TRAIL,HALO,DROP,AUDIO }
 static final int ALL=(1<<Layer.values().length)-1;
 record Value(int mode,int mask){
  Value{mode=Math.max(0,Math.min(3,mode));mask&=ALL;}
  boolean enabled(Layer layer){return mode<3&&(mask&(1<<layer.ordinal()))!=0;}
  int density(int vanilla){return Math.min(2,Math.max(Math.max(0,Math.min(2,vanilla)),mode));}
  Value toggle(Layer x){return new Value(mode,mask^(1<<x.ordinal()));}
  Value preset(int n){return new Value(n,ALL);}
 }
 static final Value DEFAULT=new Value(0,ALL);
 static Value load(Properties p){
  try{int mode=Integer.parseInt(p.getProperty("mode","0")),mask=Integer.parseInt(p.getProperty("layers",Integer.toString(ALL)));if(mode<0||mode>3||mask<0||mask>ALL)return DEFAULT;return new Value(mode,mask);}catch(NumberFormatException bad){return DEFAULT;}
 }
 static Properties save(Value v){var p=new Properties();p.setProperty("mode",Integer.toString(v.mode()));p.setProperty("layers",Integer.toString(v.mask()));return p;}
}
