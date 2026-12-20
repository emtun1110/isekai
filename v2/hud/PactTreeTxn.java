package vn.isekai;

import java.math.BigInteger;
import java.util.EnumSet;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.IntPredicate;
import static vn.isekai.PactTreeBalance.*;

/** Serial, server-owned confirmation state; stat availability is explicit. */
final class PactTreeTxn {
 static final int VIEW=0,BUY=1,PREVIEW=2,CONFIRM=3,CANCEL=4;
 static final long QUOTE_NANOS=15_000_000_000L;
 private static final EnumSet<Stat> ENABLED=EnumSet.of(Stat.ROOT,Stat.DAMAGE,Stat.RANGED_DAMAGE,Stat.GUARD,Stat.PROJECTILE_GUARD,Stat.SUPPORT_HEAL,Stat.CRIT_CHANCE,Stat.CRIT_DAMAGE,Stat.RIPOSTE_DAMAGE,Stat.BOSS_DAMAGE,Stat.SPELL_RANGE,Stat.BOSS_GUARD,Stat.FALL_GUARD,Stat.HAZARD_GUARD,Stat.SUPPORT_WARD,Stat.WARD_DURATION,Stat.ALLY_MANA,Stat.RESCUE_SPEED,Stat.ATTACK_SPEED,Stat.MAP_PRESET,Stat.MANA_CAP,Stat.MANA_COST,Stat.REGEN_MANA,Stat.EFFECT_DURATION,Stat.MAX_HEALTH,Stat.KNOCKBACK_RESIST,Stat.AID_RANGE,Stat.CLEANSE_COOLDOWN,Stat.RECOVERY,Stat.CAST_SPEED);
 static boolean enabled(int id){return id>=0&&id<COUNT&&ENABLED.contains(node(id).stat());}
 static String effects(){return String.join(",",ENABLED.stream().map(Enum::name).toList());}
 static int level(int rpg,boolean ascension,BigInteger rank){
  int capped=Math.min(500,Math.max(1,rpg));
  if(capped<500||!ascension)return capped;
  return capped+rank.max(BigInteger.ZERO).min(BigInteger.valueOf(Integer.MAX_VALUE-500L)).intValue();
 }
 // Persistent and packet representations share a strict one-digit-per-node schema.
 static String encode(State s){
  var buf=new StringBuilder(COUNT-1);
  for(int id=1;id<COUNT;id++)buf.append((char)('0'+s.rank(id)));
  return buf.toString();
 }
 static State decode(String value,int highest,int revision){
  var ranks=new int[COUNT];
  if(value.length()==COUNT-1)for(int id=1;id<COUNT;id++){
   int n=value.charAt(id-1)-'0';
   if(n<0||n>MASTERY_RANKS)return new State(highest,new int[COUNT],revision);
   ranks[id]=n;
  }
  return new State(highest,ranks,revision);
 }
 record Reply(State state,int quote,int refund,String status){}
 private record Pending(PactTreeReset.Quote detail,int nonce,long until){}
 static final class Session {
  private Pending pending;
  void clear(){pending=null;}
  Reply request(State s,int op,int nodeId,int revision,int quote,long now,IntPredicate charge,boolean eligible){
   if(op==VIEW)return new Reply(s,0,0,"");
   if(op==CANCEL){clear();return new Reply(s,0,0,"Đã hủy đặt lại");}
   if(!eligible){clear();return new Reply(s,0,0,"Chỉ nâng hoặc đặt lại khi an toàn ngoài trận");}
   if(revision!=s.revision()){clear();return new Reply(s,0,0,"Dữ liệu cây đã đổi. Vui lòng kiểm tra lại");}
   if(op==BUY){
    clear();
    if(nodeId<=0||nodeId>=COUNT||quote!=0)return new Reply(s,0,0,"Nút không hợp lệ");
    if(!enabled(nodeId))return new Reply(s,0,0,"Hiệu ứng chưa bật trong bản thử, không trừ điểm");
    State upgraded=s.buy(nodeId,revision);
    if(upgraded==s)return new Reply(s,0,0,s.missing(nodeId).length>0?"Chưa đủ nút tiên quyết":
       s.rank(nodeId)>=(node(nodeId).mastery()?MASTERY_RANKS:1)?"Nút đã tối đa":"Không đủ Điểm Cây");
    return new Reply(upgraded,0,0,"Đã nâng "+node(nodeId).name());
   }
   if(nodeId!=0)return new Reply(s,0,0,"Thao tác không hợp lệ");
   if(op==PREVIEW){
    if(quote!=0)return new Reply(s,0,0,"Xác nhận không hợp lệ");
    var detail=PactTreeReset.quote(s);
    if(detail==null){clear();return new Reply(s,0,0,"Không có điểm đã dùng để đặt lại");}
    int token=ThreadLocalRandom.current().nextInt(1,Integer.MAX_VALUE-1);
    pending=new Pending(detail,token,now+QUOTE_NANOS);
    return new Reply(s,pending.nonce,detail.refund(),"Xác nhận trong 15 giây • Phí 10.000 xu");
   }
   if(op==CONFIRM){
    var current=pending;
    if(current==null||quote!=current.nonce||now-current.until>=0)return new Reply(s,0,0,"Xác nhận đã hết hạn hoặc không khớp");
    clear();
    var result=PactTreeReset.commit(s,current.detail,charge);
    return new Reply(result.state(),0,0,switch(result.status()){
     case APPLIED->"Đã trả "+current.detail.refund()+" Điểm Cây • Đã trừ 10.000 xu";
     case NOTHING->"Không có điểm đã dùng để đặt lại";
     case STALE->"Dữ liệu cây đã đổi. Vui lòng kiểm tra lại";
     case NOT_ENOUGH->"Ví không đủ 10.000 xu hoặc đang bị khóa";
    });
   }
   return new Reply(s,0,0,"Thao tác không hợp lệ");
  }
 }
}
