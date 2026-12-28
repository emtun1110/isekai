package vn.isekai;
import java.util.Optional;
import net.minecraftforge.network.NetworkDirection;
record Signal40(int kind){
 static final String[] labels={"Ping","Nguy hiểm","Tập hợp","Cần hỗ trợ","Có vật phẩm"};
 static final int[] colors={0xff65edf8,0xffff747b,0xff70edd0,0xff94bcff,0xffffcf72};
 static final ThreadLocal<Integer> active=new ThreadLocal<>();
 static String tag(String name){Integer k=active.get();if(k==null)k=Smart42.kind.get();Smart42.kind.remove();return k==null?name:"~"+k+"~"+name;}
 static int type(String name){return name.length()>3&&name.startsWith("~")&&name.charAt(2)=='~'&&name.charAt(1)>='1'&&name.charAt(1)<='4'?name.charAt(1)-48:0;}
 static void register(){
 PactWire.channel.registerMessage(107,Signal40.class,(m,b)->b.writeByte(m.kind),b->new Signal40(b.readUnsignedByte()),(m,s)->{
 var ctx=s.get();var p=ctx.getSender();
 if(p!=null&&m.kind>=1&&m.kind<=4)ctx.enqueueWork(()->{active.set(m.kind);try{PactWire.mapPing(p);}finally{active.remove();}});
 ctx.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_SERVER));}
}
