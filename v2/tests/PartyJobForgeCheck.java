package vn.isekai;

import java.util.*;
import java.nio.file.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;

final class PartyJobForgeCheck {
 static final class Probe extends ServerPlayer{
  final List<String> notices=new ArrayList<>();
  Probe(MinecraftServer s,String name){super(s,s.m_129783_(),new GameProfile(UUID.randomUUID(),name));}
  @Override public void m_213846_(Component msg){notices.add(msg.getString());}
  @Override public void m_5661_(Component msg,boolean overlay){}
 }
 static Probe player(MinecraftServer s,String name,int job){
  var p=new Probe(s,name);
  Isekai.set(p,"job",job);return p;
 }
 static void check(boolean ok,String detail){if(!ok)throw new AssertionError(detail);}
 static Path save(MinecraftServer s,ServerPlayer p)throws Exception{
  UUID uuid=Isekai.id(p);
  Path path=s.m_129843_(LevelResource.f_78182_).resolve("playerdata").resolve(uuid+".dat");
  Files.createDirectories(path.getParent());
  var tag=new CompoundTag();tag.m_128362_("UUID",uuid);
  tag.m_128365_("ForgeData",p.getPersistentData().m_6426_());
  try(var out=Files.newOutputStream(path)){NbtIo.m_128947_(tag,out);}
  return path;
 }
 static void run(MinecraftServer server)throws Exception{
  var leader=player(server,"PartyLeader",3);
  var same=player(server,"PartyShade",3);
  var other=player(server,"PartyGuard",7);
  Path saved=save(server,leader);
  try{
   Pact.social(leader,"tao",null,false,"Tổ đội");
   String team=Pact.team(leader,false);
   check(!team.isEmpty(),"party created");
   Pact.social(leader,"moi",same,false,"PartyShade");
   check(Pact.n(same,"tuntil")==0,"duplicate invitation denied");
   check(leader.notices.stream().anyMatch(x->x.contains("cùng nghề"))&&same.notices.isEmpty(),"rejection is explained to inviter");
   // Old invitations or race between invite and acceptance must be revalidated.
   Pact.d(same).m_128359_("tinvite",team);Pact.d(same).m_128359_("tfrom",Pact.uuid(leader));Pact.set(same,"tuntil",Star.now()+60);
   Pact.social(same,"nhan",null,false,"");
   check(Pact.team(same,false).isEmpty(),"duplicate acceptance denied");
   Pact.social(leader,"moi",other,false,"PartyGuard");
   check(Pact.n(other,"tuntil")>Star.now(),"distinct invite accepted");
   Pact.social(other,"nhan",null,false,"");
   check(Pact.team(other,false).equals(team),"distinct member joined");
   check(!PactPartyJobs.choose(other,PactJobSkills.journey(3))&&Isekai.val(other,"job")==7,"career switch cannot duplicate or alter old job");
   check(PactPartyJobs.depart(List.of(leader,other))&&!PactPartyJobs.depart(List.of(leader,same)),"tower departure rechecks roles");
   var squad=new Squad(3);
   check(squad.add(Isekai.id(leader),0),"seed test queue");
   check(!PactPartyJobs.queue(squad,Isekai.id(same),1,same),"duplicate queue admission");
   check(PactPartyJobs.queue(squad,Isekai.id(other),1,other),"distinct queue admission");
   var room=new Isekai.Room(1,new Stage(java.math.BigInteger.valueOf(5),false,false),false);
   room.party.add(Isekai.id(leader));
   check(!PactPartyJobs.join(same,room)&&PactPartyJobs.join(other,room),"direct room admission");
   check(PactPartyJobs.choose(same,PactJobSkills.journey(3)),"outside team may play same profession");
   Pact.social(leader,"tao",null,true,"PartyGuild");
   Pact.social(leader,"moi",same,true,"PartyShade");
   Pact.social(same,"nhan",null,true,"");
   check(!Pact.team(leader,true).isEmpty()&&Pact.team(leader,true).equals(Pact.team(same,true)),"guild members may share professions");
   Pact.social(same,"roi",null,true,"");Pact.social(leader,"roi",null,true,"");
   Isekai.set(other,"job",3);
   check(!PactPartyJobs.existingParty(other),"old duplicate roster rejected without automatic changes");
   check(Pact.team(other,false).equals(team)&&Isekai.val(other,"job")==3,"old data retained");
   System.out.println("PARTY JOB UNIQUENESS FORGE PASS");
  }finally{
   Pact.social(other,"roi",null,false,"");Pact.social(leader,"roi",null,false,"");Files.deleteIfExists(saved);
  }
 }
}
