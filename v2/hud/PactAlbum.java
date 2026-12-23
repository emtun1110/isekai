package vn.isekai;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

final class PactAlbum {
 static final int CLASSIC=1023, ALL=4095;
 static final String[] names=PactOrbit.titles(Rarity.NAME);
 static int mask(ServerPlayer p){return Isekai.val(p,"v7catalog")&ALL;}
 static void sync(ServerPlayer p){
  int bits=mask(p);
  if(bits==0)return;
  int medals=Isekai.val(p,"v7medals");
  if(Integer.bitCount(bits)>=7&&(medals&4)==0)Routes.unlock(p,2);
  // Medal 3 was granted together with the two tickets by the original album.
  if((bits&CLASSIC)==CLASSIC&&(medals&8)==0){
   Routes.unlock(p,3);
   Constellation.grant(p,2);
  }
  int old=Isekai.val(p,"albumStars372");
  int added=(bits>>10)&~old;
  if(added!=0){
   Isekai.set(p,"albumStars372",old|added);
   for(int i=0;i<2;i++)if((added&(1<<i))!=0)
    Realm.log(p,"Thành tựu sưu tập • "+names[10+i]+" "+PactGearDetail.roman(11+i));
  }
 }
 static void collect(ServerPlayer p,ItemStack stack){
  int tier=Dawn.tier(stack);
  if(tier<1||tier>12){Isekai.say(p,"Cầm trang bị tháp I–XII.");return;}
  int bit=1<<(tier-1), previous=Isekai.val(p,"v7catalog");
  if((previous&bit)==0){
   Isekai.set(p,"v7catalog",previous|bit);
   Dawn.give(p,2);
   Realm.log(p,"Sưu tầm "+names[tier-1]+" "+PactGearDetail.roman(tier)+" • +2 mảnh");
  }
  sync(p);
 }
 static boolean menu(ServerPlayer p,String action){
  if(!action.startsWith("zalbum"))return false;
  if(action.equals("zalbumadd"))collect(p,p.m_21205_());else sync(p);
  int bits=mask(p);
  Realm.msg(p,"§bSưu tập "+Integer.bitCount(bits)+"/12 • Bộ gốc "+Integer.bitCount(bits&CLASSIC)+"/10 • Giữ nguyên món");
  for(int i=0;i<12;i+=2)Realm.msg(p,row(bits,i)+"   "+row(bits,i+1));
  Realm.msg(p,"§6Thành tựu • "+row(bits,10)+"   "+row(bits,11));
  Isekai.btn(p,"Ghi nhận tay chính","zalbumadd","Danh hiệu","zrbadge");
  return true;
 }
 static String row(int bits,int i){return ((bits&(1<<i))!=0?"§a✓ ":"§7○ ")+names[i]+" "+PactGearDetail.roman(i+1);}
}
