package vn.isekai;

import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.*;
import javax.imageio.ImageIO;

/** Compact bounded preview-only format. No model, player or executable assets. */
final class MotionClip {
 static final int SIDE=512,FRAMES=16,FRAME_MS=125,MAX_FRAME=512*1024,MAX_CLIP=4*1024*1024,CHUNK=64*1024;
 static final int MAGIC=0x49474d31;
 static byte[] digest(byte[] b){
  try{return MessageDigest.getInstance("SHA-256").digest(b);}catch(Exception ex){throw new IllegalStateException(ex);}
 }
 static boolean png(byte[] data){
  if(data.length<33||data.length>MAX_FRAME)return false;
  var b=ByteBuffer.wrap(data);
  return b.getLong()==0x89504e470d0a1a0aL&&b.getInt()==13&&b.getInt()==0x49484452&&b.getInt()==SIDE&&b.getInt()==SIDE;
 }
 static List<byte[]> unpack(byte[] clip)throws IOException{
  if(clip==null||clip.length>MAX_CLIP||clip.length<8+FRAMES*4)throw new IOException("clip size");
  try(var in=new DataInputStream(new ByteArrayInputStream(clip))){
   if(in.readInt()!=MAGIC||in.readInt()!=FRAMES)throw new IOException("clip header");
   var frames=new ArrayList<byte[]>(FRAMES);
   for(int i=0;i<FRAMES;i++){
    int n=in.readInt();if(n<33||n>MAX_FRAME||n>in.available())throw new IOException("frame size");
    byte[] f=in.readNBytes(n);if(!png(f))throw new IOException("PNG dimensions");frames.add(f);
   }
   if(in.available()!=0)throw new IOException("trailing bytes");
   return frames;
  }
 }
 static byte[] pack(List<BufferedImage> images)throws IOException{
  if(images.size()!=FRAMES)throw new IOException("frame count");
  var bytes=new ByteArrayOutputStream();
  try(var out=new DataOutputStream(bytes)){
   out.writeInt(MAGIC);out.writeInt(FRAMES);
   for(var im:images){
    if(im.getWidth()!=SIDE||im.getHeight()!=SIDE)throw new IOException("frame dimensions");
    var b=new ByteArrayOutputStream();if(!ImageIO.write(im,"png",b))throw new IOException("PNG encode");
    byte[] f=b.toByteArray();
    if(!png(f)||bytes.size()+4L+f.length>MAX_CLIP)throw new IOException("clip byte budget");
    out.writeInt(f.length);out.write(f);
   }
  }
  return bytes.toByteArray();
 }
 /** Exact flat-background mask and a common crop for all frames. Never pump zoom per frame. */
 record Bounds(int left,int top,int right,int bottom,int side,int bg){
  int width(){return right-left+1;}int height(){return bottom-top+1;}
  int max(){return Math.max(width(),height());}
 }
 static Bounds bounds(BufferedImage im)throws IOException{
  int side=im.getWidth();if(side!=im.getHeight()||side<SIDE||side>2048)throw new IOException("capture resolution");
  int bg=im.getRGB(0,0)&0xffffff,l=side,t=side,r=-1,b=-1;
  for(int x=0;x<side;x++)if((im.getRGB(x,0)&0xffffff)!=bg||(im.getRGB(x,side-1)&0xffffff)!=bg)throw new IOException("clipped horizontal edge");
  for(int y=0;y<side;y++)if((im.getRGB(0,y)&0xffffff)!=bg||(im.getRGB(side-1,y)&0xffffff)!=bg)throw new IOException("clipped vertical edge");
  for(int y=1;y<side-1;y++)for(int x=1;x<side-1;x++)if((im.getRGB(x,y)&0xffffff)!=bg){
   l=Math.min(l,x);t=Math.min(t,y);r=Math.max(r,x);b=Math.max(b,y);
  }
  if(r<l||b<t||(long)(r-l+1)*(b-t+1)<100)throw new IOException("empty capture");
  return new Bounds(l,t,r,b,side,bg);
 }
 static List<BufferedImage> normalize(List<BufferedImage> raw)throws IOException{
  if(raw.size()!=FRAMES)throw new IOException("frame count");
  int l=Integer.MAX_VALUE,t=Integer.MAX_VALUE,r=-1,b=-1,side=raw.get(0).getWidth();
  var boxes=new ArrayList<Bounds>();
  for(var im:raw){
   var q=bounds(im);if(q.side()!=side)throw new IOException("changed capture size");boxes.add(q);
   l=Math.min(l,q.left());t=Math.min(t,q.top());r=Math.max(r,q.right());b=Math.max(b,q.bottom());
  }
  int w=r-l+1,h=b-t+1;double scale=Math.min(464.0/w,464.0/h);
  int tw=Math.max(1,(int)Math.round(w*scale)),th=Math.max(1,(int)Math.round(h*scale));
  int ox=(SIDE-tw)/2,oy=(SIDE-th)/2;
  var result=new ArrayList<BufferedImage>(FRAMES);
  for(int i=0;i<FRAMES;i++){
   var src=raw.get(i);int bg=boxes.get(i).bg();
   var dst=new BufferedImage(SIDE,SIDE,BufferedImage.TYPE_INT_ARGB);
   for(int y=0;y<th;y++)for(int x=0;x<tw;x++){
    int sx=l+Math.min(w-1,((2*x+1)*w)/(2*tw)),sy=t+Math.min(h-1,((2*y+1)*h)/(2*th));
    int c=src.getRGB(sx,sy)&0xffffff;
    if(c!=bg)dst.setRGB(ox+x,oy+y,0xff000000|c);
   }
   result.add(dst);
  }
  return result;
 }
 static int[] pixels(byte[] f)throws IOException{
  if(!png(f))throw new IOException("invalid PNG");
  var im=ImageIO.read(new ByteArrayInputStream(f));
  if(im==null||im.getWidth()!=SIDE||im.getHeight()!=SIDE)throw new IOException("invalid frame");
  int[] out=new int[SIDE*SIDE];
  for(int y=0;y<SIDE;y++)for(int x=0;x<SIDE;x++){
   int c=im.getRGB(x,y);out[y*SIDE+x]=(c&0xff00ff00)|((c>>16)&255)|((c&255)<<16);
  }
  return out;
 }
}
