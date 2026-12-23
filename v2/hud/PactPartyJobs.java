package vn.isekai;

import java.util.*;
import java.nio.file.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;

/** Server-authoritative career uniqueness limited to a specific roster, never the whole world. */
final class PactPartyJobs {
 private PactPartyJobs(){}
 static int id(PactJobSkills.Kit k){return k==null?-1:k.id();}
 static int role(ServerPlayer p){return id(PactJobCombat.kit(p));}
 static int role(CompoundTag data){
  var legacy=PactJobSkills.journey(data.m_128451_("job"));
  if(legacy!=null)return id(legacy);
  var pact=data.m_128469_("pact6");
  return id(PactJobSkills.kit(pact.m_128451_("base"),pact.m_128451_("job")-1));
 }
 static int role(ServerPlayer ref,UUID uuid){
  if(Isekai.id(ref).equals(uuid))return role(ref);
  var p=ref.m_20194_().m_6846_().m_11259_(uuid);
  if(p!=null)return role(p);
  try{
   Path path=ref.m_20194_().m_129843_(LevelResource.f_78182_).resolve("playerdata").resolve(uuid+".dat");
   if(!Files.isRegularFile(path))return -2;
   CompoundTag tag=NbtIo.m_128937_(path.toFile());
   if(!tag.m_128403_("UUID")||!uuid.equals(tag.m_128342_("UUID")))return -2;
   return role(tag.m_128469_("ForgeData").m_128469_("PlayerPersisted").m_128469_("isekai"));
  }catch(Exception e){return -2;}
 }
 static String message(int role){
  return role==-2?"Chưa kiểm tra được nghề thành viên offline. Hãy thử lại khi họ online.":
    "Tổ đội đã có người dùng cùng nghề. Hãy đổi đội hình hoặc chọn nghề khác.";
 }
 static List<Integer> roster(ServerPlayer ref,Iterable<UUID> uuids){
  var roles=new ArrayList<Integer>();
  for(UUID uuid:uuids)if(!Isekai.id(ref).equals(uuid))roles.add(role(ref,uuid));
  return roles;
 }
 static List<UUID> socialRoster(CompoundTag group){
  var list=new ArrayList<UUID>();
  for(String s:Pact.members(group))try{list.add(UUID.fromString(s));}catch(IllegalArgumentException e){return null;}
  return list;
 }
 static boolean social(ServerPlayer p,CompoundTag group,int candidate){return social(p,group,candidate,p);}
 static boolean social(ServerPlayer p,CompoundTag group,int candidate,ServerPlayer feedback){
  if(candidate==-1)return true;
  var members=socialRoster(group);
  if(members==null){Pact.menuSay(feedback,message(-2));return false;}
  var roles=roster(p,members);
  if(PactPartyJobRules.conflicts(candidate,roles)){
   Pact.menuSay(feedback,message(roles.contains(-2)?-2:candidate));return false;
  }
  return true;
 }
 static boolean choose(ServerPlayer p,PactJobSkills.Kit next){
  int candidate=id(next);
  if(candidate==role(p))return true;
  if(Isekai.val(p,"inside")!=0){Pact.menuSay(p,"Hãy về thế giới chính trước khi đổi nghề.");return false;}
  return Pact.team(p,false).isEmpty()||social(p,Pact.group(p,false),candidate);
 }
 static boolean choosePact(ServerPlayer p,int base,int job){
  var actual=PactJobSkills.journey(Isekai.val(p,"job"));
  return choose(p,actual!=null?actual:PactJobSkills.kit(base,job));
 }
 static boolean beforeLegacy(ServerPlayer p,String raw){
  int current=Isekai.val(p,"job");
  if(current==0&&raw.matches("n[1-7]")&&Isekai.val(p,"race")>0)
   return choose(p,PactJobSkills.journey(raw.charAt(1)-'0'));
  if(raw.equals("xnan")&&current>0&&Isekai.val(p,"secret")==1)
   return choose(p,PactJobSkills.journey(current==8?Math.max(1,Math.min(7,Isekai.val(p,"oldJob"))):8));
  return true;
 }
 static boolean queue(Squad squad,UUID uuid,long ticks,ServerPlayer p){
  var roles=roster(p,squad.members());
  if(PactPartyJobRules.conflicts(role(p),roles)){Pact.menuSay(p,message(roles.contains(-2)?-2:role(p)));return false;}
  return squad.add(uuid,ticks);
 }
 static boolean depart(List<ServerPlayer> players){
  int duplicate=PactPartyJobRules.duplicate(players.stream().map(PactPartyJobs::role).toList());
  if(duplicate==-1)return true;
  for(var p:players)Pact.menuSay(p,message(duplicate));
  return false;
 }
 static boolean join(ServerPlayer p,Isekai.Room room){
  if(room==null||room.party.isEmpty()||room.party.contains(Isekai.id(p)))return true;
  var roles=roster(p,room.party);
  if(PactPartyJobRules.conflicts(role(p),roles)){Pact.menuSay(p,message(roles.contains(-2)?-2:role(p)));return false;}
  return true;
 }
 static boolean existingParty(ServerPlayer p){
  if(Pact.team(p,false).isEmpty())return true;
  var members=socialRoster(Pact.group(p,false));
  if(members==null){Pact.menuSay(p,message(-2));return false;}
  var roles=roster(p,members);roles.add(role(p));
  int duplicate=PactPartyJobRules.duplicate(roles);
  if(duplicate==-1)return true;
  Pact.menuSay(p,message(duplicate));return false;
 }
}
