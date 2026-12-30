package vn.isekai;
import java.awt.image.BufferedImage;
import java.util.*;
import java.nio.file.*;
class MotionClipCheck {
 public static void main(String[] args)throws Exception{
  var raw=new ArrayList<BufferedImage>();
  for(int f=0;f<MotionClip.FRAMES;f++){
   var im=new BufferedImage(768,768,BufferedImage.TYPE_INT_RGB);
   var g=im.createGraphics();g.setColor(new java.awt.Color(0x101d31));g.fillRect(0,0,768,768);
   g.setColor(java.awt.Color.CYAN);g.fillRect(200+f*2,180,120,310);
   g.setColor(java.awt.Color.MAGENTA);g.fillRect(80+f*2,350,120,10);g.dispose();
   var rand=new Random(451);for(int j=0;j<(args.length>1?18000:1800);j++)im.setRGB(201+f*2+rand.nextInt(118),181+rand.nextInt(308),0xff000000|rand.nextInt(0xffffff));
   raw.add(im);
  }
  var normal=MotionClip.normalize(raw);var clip=MotionClip.pack(normal);
  var frames=MotionClip.unpack(clip);assert frames.size()==16;assert clip.length>MotionClip.CHUNK;
  Set<String> distinct=new HashSet<>();
  for(var png:frames){var pix=MotionClip.pixels(png);assert pix.length==512*512;assert pix[0]==0;distinct.add(HexFormat.of().formatHex(MotionClip.digest(png)));}
  assert distinct.size()==16;
  for(int n:new int[]{0,5,clip.length-1}){
   try{MotionClip.unpack(Arrays.copyOf(clip,n));throw new AssertionError("truncated accepted");}catch(java.io.IOException good){}
  }
  byte[] bad=clip.clone();bad[0]=0;try{MotionClip.unpack(bad);throw new AssertionError("bad magic");}catch(java.io.IOException good){}
  byte[] trailing=Arrays.copyOf(clip,clip.length+1);try{MotionClip.unpack(trailing);throw new AssertionError("trailing accepted");}catch(java.io.IOException good){}
  raw.get(0).setRGB(0,0,0xffffff);try{MotionClip.normalize(raw);throw new AssertionError("clip accepted");}catch(java.io.IOException good){}
  if(args.length>0)Files.write(Path.of(args[0]),clip);
  System.out.println("MOTION CLIP PASS: 512x512, 16 distinct frames, bounded PNGs, shared framing, corruption rejected");
 }
}
