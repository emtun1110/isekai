package vn.isekai;

import java.math.BigInteger;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;

/** Deterministic slot tactics. Existing zone mobs remain where the director chose them. */
final class TowerCombatRoles {
 enum Role {
  FRONTLINE("Tiền tuyến"), PROTECTOR("Hộ vệ"), RANGED("Xạ thủ"), CASTER("Pháp sư"), SUMMONER("Triệu hồi"), SCOUT("Trinh sát"), ELITE("Tinh anh");
  final String label;Role(String s){label=s;}
 }
 static Role pick(BigInteger floor,int wave,int slot,boolean elite){
  if(elite)return Role.ELITE;
  if(!enabled(floor))return Role.FRONTLINE;
  // The six roles open gradually, so the first region is still approachable.
  Role[] unlocked=floor.compareTo(BigInteger.valueOf(15))<0?new Role[]{Role.FRONTLINE,Role.PROTECTOR,Role.RANGED}:
   floor.compareTo(BigInteger.valueOf(25))<0?new Role[]{Role.FRONTLINE,Role.PROTECTOR,Role.RANGED,Role.SCOUT}:
   floor.compareTo(BigInteger.valueOf(40))<0?new Role[]{Role.FRONTLINE,Role.PROTECTOR,Role.RANGED,Role.CASTER,Role.SCOUT}:
   new Role[]{Role.FRONTLINE,Role.PROTECTOR,Role.RANGED,Role.CASTER,Role.SUMMONER,Role.SCOUT};
  return unlocked[Math.floorMod(floor.mod(BigInteger.valueOf(unlocked.length)).intValue()+wave+slot,unlocked.length)];
 }
 static Role of(LivingEntity e){
  for(var r:Role.values())if(e.m_19880_().contains("ik_role_"+r.name()))return r;
  return Role.FRONTLINE;
 }
 // The legacy district's named story actor and echo retain their native
 // species. Label and modify a role that species can actually perform.
 static Role nativeRole(LivingEntity actor,Role intended){
  if(actor instanceof net.minecraft.world.entity.monster.AbstractSkeleton||actor instanceof net.minecraft.world.entity.monster.Pillager)return Role.RANGED;
  if(actor instanceof net.minecraft.world.entity.monster.Witch)return Role.CASTER;
  if(actor instanceof net.minecraft.world.entity.monster.Evoker)return Role.SUMMONER;
  return switch(intended){case RANGED,CASTER,SUMMONER->Role.FRONTLINE;default->intended;};
 }
 static boolean enabled(BigInteger floor){return floor.compareTo(BigInteger.valueOf(5))>=0;}
 static String command(String cmd,Role r){
  // Ranged/caster/summoner slots select a species that actually has matching
  // native AI. Keep health/armor/damage and exact original room tags.
  if(r!=Role.RANGED&&r!=Role.CASTER&&r!=Role.SUMMONER)return cmd;
  if(!cmd.startsWith("summon minecraft:"))return cmd;
  int split=cmd.indexOf(' ',7);if(split<0||!cmd.endsWith("}"))return cmd;
  String type=r==Role.RANGED?"skeleton":r==Role.CASTER?"witch":"evoker";
  String result="summon minecraft:"+type+cmd.substring(split);
  int hand=result.indexOf(",HandItems:");if(hand>=0)result=result.substring(0,hand)+"}";
  // Do not allow native Evoker vex stacking; the native fangs still cast.
  String add=r==Role.RANGED?",HandItems:[{id:\"minecraft:bow\",Count:1b},{}],HandDropChances:[0f,0f]":"";
  return result.substring(0,result.length()-1)+add+",DeathLootTable:\"minecraft:empty\"}";
 }
 static void apply(LivingEntity actor,Role r){
  actor.m_19880_().add("ik_role_"+r.name());
  if(actor.m_21051_(Attributes.f_22276_)!=null&&r==Role.FRONTLINE){
   var attr=actor.m_21051_(Attributes.f_22276_);double value=attr.m_22115_();
   attr.m_22100_(Math.min(1024,value*1.08));actor.m_21153_(actor.m_21233_());
  }
  if(actor.m_21051_(Attributes.f_22284_)!=null&&r==Role.PROTECTOR){
   var attr=actor.m_21051_(Attributes.f_22284_);attr.m_22100_(Math.min(20,attr.m_22115_()+3));
  }
  if(actor.m_21051_(Attributes.f_22279_)!=null&&r==Role.SCOUT){
   var attr=actor.m_21051_(Attributes.f_22279_);attr.m_22100_(Math.min(.38,attr.m_22115_()*1.16));
  }
  if(actor instanceof Mob&&r==Role.RANGED&&actor instanceof net.minecraft.world.entity.monster.AbstractSkeleton)
   actor.m_8061_(EquipmentSlot.MAINHAND,new ItemStack(Economy.item("minecraft:bow")));
  actor.m_6593_(Component.m_237113_(r.label+" • "+actor.m_7755_().getString()));
 }
}
