package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import java.io.*;
import java.security.MessageDigest;

final class ChapterLayoutCheck {
 // Strip empty margins, collapse duplicate strips, compare the eight square symmetries.
 static String geometry(TowerLayout t)throws Exception{
  int n=t.size;
  boolean[][] a=new boolean[n][n];
  for(var p:t.pieces)for(int x=p.x();x<=p.u();x++)for(int z=p.z();z<=p.w();z++)a[x-t.lo][z-t.lo]=true;
  int[] xs=changes(a),zs=changes(transpose(a));
  String best=null;
  for(int k=0;k<8;k++){
   int[] rows=k<4?xs:zs,cols=k<4?zs:xs;
   var b=new StringBuilder();
   for(int i=0;i<rows.length;i++){
    for(int j=0;j<cols.length;j++){
     int x=rows[(k&1)==0?i:rows.length-1-i],z=cols[(k&2)==0?j:cols.length-1-j];
     b.append((k<4?a[x][z]:a[z][x])?'#':'.');
    }
    b.append('/');
   }
   String value=b.toString();
   if(best==null||value.compareTo(best)<0)best=value;
  }
  return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(best.getBytes(java.nio.charset.StandardCharsets.US_ASCII)));
 }
 static int[] changes(boolean[][] a){
  return java.util.stream.IntStream.range(0,a.length).filter(i->i==0||!Arrays.equals(a[i-1],a[i])).toArray();
 }
 static boolean[][] transpose(boolean[][] a){
  var b=new boolean[a.length][a.length];
  for(int i=0;i<a.length;i++)for(int j=0;j<a.length;j++)b[j][i]=a[i][j];
  return b;
 }
 public static void main(String[] args)throws Exception{
  Set<String> seen=new HashSet<>();
  Set<PactSignals.Voice> voices=new HashSet<>();
  int[] chapters=new int[5];
  try(var out=new PrintWriter("output/geometry.csv")){
   out.println("floor,version,seed,size,canonical,style,crossing,blocks_x_z_u_w_height");
   for(int f=1;f<=2500;f++){
    var s=new Stage(BigInteger.valueOf(f),false,false);
    var r=new Isekai.Room(1,s,false);
    var m=PactFrontier.map(r);
    var t=new TowerLayout(m.seed,f,5,s.groupSize(5,1),s.boss,m.kind!=0,PactSky.active(r));
    String hash=geometry(t);
    if(seen.add(hash))chapters[(f-1)/500]++;
    if(s.boss)voices.add(PactSignals.voice(f));
    var replay=new TowerLayout(m.seed,f,1,s.groupSize(1,1),s.boss,m.kind!=0,PactSky.active(r));
    if(t.size!=replay.size||!t.pieces.equals(replay.pieces)||t.style!=replay.style||t.crossing!=replay.crossing)throw new AssertionError("replay "+f);
    if(s.boss){
     var life=new Titan.Life(s,5);
     for(int phase=1;phase<=life.phases;phase++){
      life.phase=phase;
      if(PactChapters.label(f,phase).isBlank())throw new AssertionError("phase "+f);
      for(int j=0;j<10;j++){
       life.turn=j;
       PactAscent.skill(life);
       if(life.cast<0||life.cast>=Titan.MOVE.length)throw new AssertionError("cast "+f);
      }
     }
    }
    var pieces=new StringJoiner("|");
    for(var b:t.pieces)pieces.add(b.x()+" "+b.z()+" "+b.u()+" "+b.w()+" "+b.height());
    out.println(f+","+TowerLayout.VERSION+","+m.seed+","+t.size+","+hash+","+t.style+","+t.crossing+","+pieces);
   }
  }
  System.out.println("Geometry "+Arrays.toString(chapters)+" voices "+voices.size());
  if(Arrays.stream(chapters).min().getAsInt()<200||voices.size()!=500)throw new AssertionError();
 }
}
