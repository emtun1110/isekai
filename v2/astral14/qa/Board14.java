package vn.isekai;
class Board14 {
 public static void main(String[] a){
 var b=new PulseBoard();
 for(int i=0;i<10000;i++){
 long now=i*10000000L;
 assert PulseBoard.parse("!7,1,0,0,0,1,0,0,0",now)==null;
 b.accept(PulseBoard.parse("!7,"+(i%9)+",0,1,0,1,2,"+(i%64)+",123",now),false);
 assert b.labels.size()<=12&&b.bursts.size()<=12;
 b.placed=0;
 for(int j=0;j<12;j++)if(b.place(145+(j*7)%40,80+i%45,38,14,320,180,1)){
 int x=b.x[b.placed-1],y=b.y[b.placed-1];
 assert Math.abs(x+19-160)>=43||Math.abs(y+7-90)>=28;
 }
 }
 b.expire(110000000000L);assert b.labels.isEmpty()&&b.bursts.isEmpty();
 System.out.println("PASS 10000 synthetic events, zero loss discarded, reticle margin, caps and expiry");
 }}
