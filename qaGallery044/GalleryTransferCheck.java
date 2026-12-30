package vn.isekai;
public final class GalleryTransferCheck {
 public static void main(String[] args) {
  var t=new GallerySync.Transfer();
  t.age=59;
  if(t.request(-1L)||t.done())throw new AssertionError("preoffer");
  t.age=2400;
  if(t.done()||!t.request(-1L)||Long.bitCount(t.mask)!=58)throw new AssertionError("late request");
  if(t.request(0))throw new AssertionError("duplicate request");
  for(int i=0;i<58;i++){
   t.age+=4;
   if(t.done())throw new AssertionError("premature completion");
   t.mask&=t.mask-1;
  }
  if(!t.done())throw new AssertionError("completion");
  var cached=new GallerySync.Transfer();cached.age=6000;
  if(!cached.request(0)||!cached.done())throw new AssertionError("cached client");
  System.out.println("GALLERY LATE REQUEST + COMPLETE TRANSFER PASS");
 }
}
