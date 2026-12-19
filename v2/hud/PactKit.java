package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import static vn.isekai.Pact.*;

final class PactKit {
 static boolean matches(ItemStack x,int set,int slot){
  var tag=x.m_41783_();
  return tag!=null&&x.m_41720_() instanceof ArmorItem a&&a.m_40402_().m_20749_()==slot-36&&
   (tag.m_128451_("kit33_"+set)==slot||tag.m_128461_("fit6").equals("outfit"+set+"."+slot));
 }
 static int locate(ServerPlayer p,int set,int slot){
  var inv=p.m_150109_();
  if(matches(inv.m_8020_(slot),set,slot))return slot;
  for(int j=0;j<36;j++)if(matches(inv.m_8020_(j),set,slot))return j;
  return -1;
 }
 static void save(ServerPlayer p,int set){
  var inv=p.m_150109_();
  for(int slot=36;slot<40;slot++){
   var current=inv.m_8020_(slot);
   if(current.m_41619_())continue;
   for(int j=0;j<36;j++){
    var prev=inv.m_8020_(j);
    if(!matches(prev,set,slot))continue;
    var tag=prev.m_41783_();
    tag.m_128473_("kit33_"+set);
    if(tag.m_128461_("fit6").equals("outfit"+set+"."+slot))tag.m_128473_("fit6");
   }
   current.m_41784_().m_128405_("kit33_"+set,slot);
  }
 }
 static String compare(ServerPlayer p){
  StringJoiner text=new StringJoiner("|");
  for(int set=1;set<=3;set++){
   int count=0,diff=0,armor=0;
   for(int slot=36;slot<40;slot++){
    int idx=locate(p,set,slot);if(idx<0)continue;
    var current=p.m_150109_().m_8020_(slot);
    var next=p.m_150109_().m_8020_(idx);
    count++;diff+=PactAwake.tier(next)-PactAwake.tier(current);
    armor+=((ArmorItem)next.m_41720_()).m_40404_()-(current.m_41720_() instanceof ArmorItem a?a.m_40404_():0);
   }
   text.add(count+"/4 • Giáp "+(armor>=0?"+":"")+armor+" • Rèn "+(diff>=0?"+":"")+diff);
  }
  return text.toString();
 }
 static int category(ItemStack x){
  if(x.m_41619_())return 9;
  var item=x.m_41720_();
  if(item instanceof ArmorItem)return 0;
  if(x.m_41776_()>0)return 1;
  if(x.m_41720_() instanceof BlockItem)return 3;
  return 2;
 }
 static void sort(ServerPlayer p){
  var inv=p.m_150109_();
  List<Integer> slots=new ArrayList<>();
  List<ItemStack> items=new ArrayList<>();
  for(int i=9;i<36;i++){
   var x=inv.m_8020_(i);
   if(locked(x))continue;
   slots.add(i);items.add(x);
  }
  items.sort(Comparator.comparingInt(PactKit::category).thenComparing(x->x.m_41720_().toString()));
  for(int i=0;i<items.size();i++)inv.m_6836_(slots.get(i),items.get(i));
 }
}
