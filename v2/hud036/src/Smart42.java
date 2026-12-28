package vn.isekai;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.*;
class Smart42{
 static final ThreadLocal<Integer> id=new ThreadLocal<>(),kind=new ThreadLocal<>();
 static BlockPos pick(ServerPlayer p){
 id.remove();kind.remove();
 Integer forced=Signal40.active.get();
 if(forced!=null&&forced!=1&&forced!=4)return PactPingTarget.pick(p);
 var from=p.m_146892_();var hit=p.m_19907_(100,1,false);var end=hit.m_82450_();
 double best=from.m_82557_(end);
 Entity chosen=null;
 for(Entity e:p.m_9236_().m_45933_(p,new AABB(from,end).m_82400_(1))){
 boolean item=e instanceof ItemEntity;
 if(!e.m_6084_()||e.m_20177_(p)||e.m_19880_().contains("ally6")||(!item&&!(e instanceof Enemy))||forced!=null&&forced!=(item?4:1))continue;
 var cross=e.m_20191_().m_82400_(item?.32:.09).m_82371_(from,end);
 if(cross.isEmpty())continue;
 double d=from.m_82557_(cross.get());
 if(d<best&&p.m_142582_(e)){best=d;chosen=e;}
 }
 if(chosen!=null){id.set(chosen.m_19879_());kind.set(chosen instanceof ItemEntity?4:1);return chosen.m_20183_();}
 if(hit instanceof BlockHitResult b&&hit.m_6662_()==HitResult.Type.BLOCK){
 if(forced==null&&p.m_9236_().m_8055_(b.m_82425_()).m_204336_(net.minecraftforge.common.Tags.Blocks.ORES))kind.set(4);
 return b.m_82425_();}
 return null;}
 static String encode(PactPing.Mark m){Integer i=id.get();id.remove();return (i==null?"":"@"+i+":")+m.encode();}
 static int tracked;static PactPing.Mark received;
 static PactPing.Mark decode(String s){
 int i=0;if(s.startsWith("@")){int sep=s.indexOf(':');if(sep<2||sep>12)return null;try{i=Integer.parseInt(s.substring(1,sep));}catch(NumberFormatException ex){return null;}s=s.substring(sep+1);}
 var m=PactPing.Mark.decode(s);if(m!=null){tracked=i;received=m;}return m;}
}
