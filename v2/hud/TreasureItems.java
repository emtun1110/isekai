package vn.isekai;

import java.io.*;
import java.math.BigInteger;
import net.minecraft.nbt.*;
import net.minecraft.world.item.ItemStack;

/** Build actual legal ISEKAI loot with the existing TowerKit and Relics makers.
 * Preserve native affixes, model and tier; do not stamp a raw foreign item. */
final class TreasureItems {
 static ItemStack make(TreasureLedger.Candidate c){
  var e=c.entry();int g=c.grade();
  if(g<1||g>12||e.armor()&&g>10)throw new IllegalArgumentException("Invalid native grade");
  if(!e.armor())return PactGiftItems.prototype(new PactGiftConfig.Item(1,"",e.id(),g,0,0,0,0));
  // Rarity.item chooses native slot using the boss floor's rotating index.
  String text=Rarity.item(new Stage(BigInteger.valueOf(5L*(e.id()-32)),false,false),g);
  int brace=text.indexOf('{');if(brace<=0)throw new IllegalArgumentException("Invalid relic generation");
  String id=text.substring(0,brace);
  if(!id.contains(":"))id="minecraft:"+id;
  String suffix=new String[]{"helmet","chestplate","leggings","boots"}[e.id()-33];
  if(!id.endsWith("_"+suffix))throw new IllegalArgumentException("Wrong native armor slot");
  try{
   var x=new ItemStack(Economy.item(id));
   if(x.m_41619_())throw new IllegalArgumentException("Native item unavailable");
   x.m_41751_(TagParser.m_129359_(text.substring(brace)));
   if(Relics.tier(x)!=g)throw new IllegalArgumentException("Relic rarity mismatch");
   PactGearAffixes.ensure(x);
   return x;
  }catch(com.mojang.brigadier.exceptions.CommandSyntaxException bad){throw new IllegalArgumentException("Native relic data invalid",bad);}
 }
 static byte[] materialize(TreasureLedger.Candidate c){
  try{
   ItemStack x=make(c);
   if(x.m_41619_()||PactGearAffixes.grade(x)!=c.grade())throw new IllegalArgumentException("Invalid treasure item");
   var stream=new ByteArrayOutputStream();
   NbtIo.m_128941_(x.m_41739_(new CompoundTag()),new DataOutputStream(stream));
   byte[] bytes=stream.toByteArray();if(bytes.length>TreasureLedger.MAX_ITEM)throw new IllegalArgumentException("Item too large");
   return bytes;
  }catch(IOException e){throw new IllegalArgumentException("Cannot serialize treasure",e);}
 }
 static ItemStack decode(byte[] bytes)throws IOException{
  if(bytes.length<1||bytes.length>TreasureLedger.MAX_ITEM)throw new IOException("Invalid item size");
  var input=new ByteArrayInputStream(bytes);
  var stack=ItemStack.m_41712_(NbtIo.m_128934_(new DataInputStream(input),new NbtAccounter(2L*1024*1024)));
  if(stack.m_41619_()||stack.m_41613_()!=1||input.available()!=0)throw new IOException("Invalid native reward: "+PactGearIdentity.key(stack)+" count="+stack.m_41613_()+" unread="+input.available());
  return stack;
 }
}
