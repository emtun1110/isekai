package vn.isekai;
public final class CosmeticGalleryCheck{
 public static void main(String[]args){
  need(PactCosmeticGallery.pageSize(12)==6,"page size");
  need(PactCosmeticGallery.last(9)==1&&PactCosmeticGallery.last(3)==0&&PactCosmeticGallery.last(0)==0,"page bounds");
  need(PactCosmeticGallery.cardHeight(3,0)>PactCosmeticGallery.cardHeight(9,0),"featured cards");
  need(PactCosmeticGallery.filter(7,true,false,"").size()==58,"all filter");
  var enabled=PactCosmeticGallery.filterAvailable(1,true,false,"",1L);
  need(enabled.size()==1&&enabled.get(0).code().equals("C005"),"only server-authorized model visible");
  need(PactCosmeticGallery.filterAvailable(8,false,false,"",1L).isEmpty(),"unavailable tier empty");
  need(PactCosmeticGallery.filterAvailable(1,true,false,"",0L).isEmpty(),"no enabled model");
  need(PactCosmeticGallery.filter(8,false,false,"mash").size()==1,"tier search");
  need(PactCosmeticGallery.filter(7,true,false,"mash").size()==1,"global search");
  var x=PactCosmeticGallery.filter(7,false,true,"");for(int i=1;i<x.size();i++)need(PactCosmeticCatalog.fold(x.get(i-1).name()).compareTo(PactCosmeticCatalog.fold(x.get(i).name()))<=0,"sort");
  for(int n:new int[]{0,1,3,6,7,9,12,58})for(int i=0;i<Math.min(n,6);i++){
   var b=PactCosmeticGallery.card(n,i);need(b.x()>=127&&b.y()>=76&&b.x()+b.w()<=431&&b.y()+b.h()<=321,"bounds");
   need(PactCosmeticGallery.hit(n,b.x()+1,b.y()+1)==i,"hit");
  }
  var art=PactCosmeticGallery.art(12,89,197);need(art.scale()>89.0/256,"tall featured image uses visible bounds");
  System.out.println("COSMETIC GALLERY PASS");
 }
 static void need(boolean b,String m){if(!b)throw new AssertionError(m);}
}

