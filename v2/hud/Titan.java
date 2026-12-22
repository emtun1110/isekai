package vn.isekai;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import java.util.Set;
import java.util.HashSet;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import vn.isekai.Constellation.Run;
import vn.isekai.Isekai.Room;

@EventBusSubscriber(
   modid = "isekai"
)
public final class Titan {
   static final Map<LivingEntity, Titan.Life> alive = Collections.synchronizedMap(new WeakHashMap<>());
   static final String[] MOVE = new String[]{
      "Chấn địa • Cách tâm ≥5",
      "Bão cát • Vào tâm ≤6",
      "Thập tự • Né hai trục",
      "Sao rơi • Sang tây",
      "Mưa kim • Sang đông",
      "Hút hồn • Xa boss ≥6",
      "Trăng khuyết • Về bắc",
      "Triều dâng • Về nam",
      "Vỡ gương • Né đường chéo",
      "Vòng nguyệt • Cách tâm 3–8"
   };
   static final String[] TRAIT = new String[]{
      "Sương lạnh", "Bào mòn", "Màn đêm", "Sa lầy", "Đói khát", "Huyết ấn", "Cuồng phong", "Giáp đá", "Lôi kích", "Nguyệt thực"
   };
   static final String[] FX = new String[]{"slowness", "weakness", "darkness", "mining_fatigue", "hunger"};

   // Preserve the endless tower outside the campaign.
   static int solo(Stage stage) {
      if(stage.n>=5 && stage.n<=2500 && stage.n%5==0) return PactBossScale.solo(stage.n);
      if(stage.n<500)return PactBossScale.solo(Math.max(5,stage.n/5*5));
      return 3600000+(int)Math.round(1200000*(1-Math.exp(-(stage.n-500)/650.0)));
   }

   static long pool(Stage stage,int count) {
      int difficulty = stage.risk ? 114 : stage.red ? 108 : 100;
      count=Math.max(1,Math.min(5,count));
      if(stage.n>=5 && stage.n<=2500 && stage.n%5==0)
         return PactBossScale.total(stage.n,count,difficulty);
      return Math.round(solo(stage)*(1+.48*(count-1))*difficulty/100.0);
   }

   // Legacy Stage and HUD bytecode use int descriptors, never authoritative health.
   static int total(Stage stage,int count) {
      return (int)Math.min(Integer.MAX_VALUE,pool(stage,count));
   }

   static int limit(Room room) {
      return PactAscent.limit(room != null && room.plan.boss ? (room.plan.n == 500 ? 1200 : 450 + Math.min(500, room.plan.n)) : 450, room);
   }

   static void bind(Room room) {
      if (room.chief != null) {
         Set<UUID> members = new HashSet<>();
         boolean online = false;
         for(UUID id:room.party){
            if(PactReturn.waiting(room,id))continue;
            var player=room.chief.m_20194_().m_6846_().m_11259_(id);
            if(player==null)continue;
            online=true;
            if(!player.m_5833_() && !player.m_7500_() && PactAscent.inRoom(player,room))members.add(id);
         }
         // Practice and synthetic rooms may have no entries in the network player list.
         if(!online)for(UUID id:room.party)if(!PactReturn.waiting(room,id))members.add(id);
         alive.put(room.chief,new Life(room.plan,members.size(),members));
      }
      Routes.begin(room);
      PactEncounter.restore(room);
   }

   static int hp(LivingEntity entity) {
      Titan.Life life = alive.get(entity);
      return life == null ? (int)Math.ceil(entity.m_21223_()) : life.legacyHp();
   }

   static int max(LivingEntity entity) {
      Titan.Life life = alive.get(entity);
      return life == null ? (int)Math.ceil(entity.m_21233_()) : (int)Math.min(Integer.MAX_VALUE,life.max);
   }

   static void restore(LivingEntity entity, float health) {
      Titan.Life life = alive.get(entity);
      if (life == null) {
         entity.m_21153_(health);
      } else if (life.hp > 0) {
         life.mend(Math.round(0.03F * life.max));
         entity.m_21153_(proxy(entity, life));
      }
   }

   static String name(LivingEntity entity) {
      Titan.Life life = alive.get(entity);
      String name = entity.m_7755_().getString();
      return life == null ? name : "P" + life.phase + "/" + life.phases + " " + name.split(" • ")[0];
   }

   static float proxy(LivingEntity entity, Titan.Life life) {
      return life.hp == 0 ? 0.0F : Math.max(0.01F, entity.m_21233_() * ((float)life.hp / life.max));
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void damage(LivingDamageEvent event) {
      LivingEntity boss = event.getEntity();
      Titan.Life life = alive.get(boss);
      if (life != null && life.hp != 0 && event.getAmount() > 0.0F) {
         if (life.lock > 0) {
            event.setAmount(0.0F);
         } else {
            Entity source = event.getSource().m_7639_();
            long amount = Math.min(life.max,Math.max(1L,Math.round((double)event.getAmount())));
            boolean counter = false;
            if (source instanceof ServerPlayer attacker) {
               Long expiry = life.open.remove(Isekai.id(attacker));
               if (expiry != null && expiry >= boss.m_9236_().m_46467_()) {
                  counter = true;
                  Routes.counter(boss, attacker);
                  Season.advance(attacker, 3);
                  life.run.event(attacker, life.phase, false, true, expiry - boss.m_9236_().m_46467_() >= 40L, life.hp * 2L <= life.max);
                  int extra = bonus(life.base, (int)Math.min(Integer.MAX_VALUE,amount));
                  amount += extra;
                  life.expose();
                  Isekai.bar(attacker, life.stun > 0 ? "§6✦ Vỡ giáp • Choáng 2s" : "§b✦ Phản kích • Phá giáp " + life.cracks + "/3");
               }
            }

            long dealt = life.take(life.stun > 0 && !counter ? amount * 14 / 10 : amount);
            if (source instanceof ServerPlayer player && dealt > 0) {
               var room=PactEncounter.room(player);
               if(room!=null && room.chief==boss){
                  PactEncounter.stats(room,player).damage+=dealt;
                  PactAscent.runs.get(room).hits.add(Isekai.id(player));
               }
               Pulse.hit(player, (int)Math.min(Integer.MAX_VALUE,dealt), counter, life.stun > 0 ? 3 : life.cracks);
            }

            event.setAmount(life.hp == 0 ? boss.m_21223_() + 1.0F : Math.max(0.0F, boss.m_21223_() - proxy(boss, life)));
         }
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void heal(LivingHealEvent event) {
      LivingEntity boss = event.getEntity();
      Titan.Life life = alive.get(boss);
      if (life != null && life.hp > 0 && event.getAmount() > 0.0F) {
         life.mend(Math.round(event.getAmount()));
         event.setAmount(Math.max(0.0F, proxy(boss, life) - boss.m_21223_()));
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void guard(LivingDeathEvent event) {
      LivingEntity boss = event.getEntity();
      Titan.Life life = alive.get(boss);
      if (life != null && life.hp > 0) {
         event.setCanceled(true);
         boss.m_21153_(proxy(boss, life));
      }
   }

   static int bonus(int base, int hit) {
      return (int)(base * (0.004 + 0.04 * hit / (hit + 62.0)));
   }

   static boolean unsafe(int move, double x, double z, double distance) {
      double radiusSq = x * x + z * z;

      return switch (move) {
         case 0 -> radiusSq < 25.0;
         case 1 -> radiusSq > 36.0;
         case 2 -> Math.abs(x) < 2.0 || Math.abs(z) < 2.0;
         case 3 -> x >= 0.0;
         case 4 -> x <= 0.0;
         case 5 -> distance < 36.0;
         case 6 -> z >= 0.0;
         case 7 -> z <= 0.0;
         case 8 -> Math.abs(Math.abs(x) - Math.abs(z)) < 2.0;
         default -> radiusSq < 9.0 || radiusSq > 64.0;
      };
   }

   static void tick(ServerLevel level, Room room, List<ServerPlayer> players) {
      LivingEntity boss = room.chief;
      if (boss != null && boss.m_6084_() && room.phase == room.plan.waves) {
         Titan.Life life = alive.get(boss);
         if (life != null) {
            boolean king = room.plan.n == 500;
            if (room.plan.late) {
               Legend.pulse(level, room, players);
            }

            if (life.hp > 0) {
               Routes.beat(room, players, life);
               if (Math.abs(boss.m_21223_() - proxy(boss, life)) > 0.005) {
                  boss.m_21153_(proxy(boss, life));
               }

               if (life.lock > 0) {
                  if (life.lock == 2) {
                     for (ServerPlayer player : players) {
                        Pulse.cast(player, room, life, -4, 0);
                     }

                     String title = "Giai đoạn " + life.phase + "/" + life.phases;

                     for (ServerPlayer player : players) {
                        Isekai.title(player, king ? title + " • " + PactAscent.PHASE[life.phase] : title + " • " + TRAIT[life.trait]);
                     }

                     Isekai.at(level, room, "particle minecraft:portal ~ ~1 ~ 4 1 4 0.4 80");
                     if (king) {
                        Echo.phase(level, room, life.phase, players);
                     }

                     if (king && life.phase >= 3) {
                        Isekai.at(level, room, "effect give @e[tag=ik_chief,tag=ik_room_" + room.id + ",distance=..74] speed 5 " + (life.phase - 3) + " true");
                     }
                  }

                  life.lock--;
               } else {
                  if (!life.rage && life.hp * 10L <= life.max) {
                     life.rage = true;

                     for (ServerPlayer player : players) {
                        Isekai.title(player, "§cCuồng nộ • 10% HP");
                     }

                     Isekai.at(level, room, "effect give @e[tag=ik_chief,tag=ik_room_" + room.id + ",distance=..74] speed 12 1 true");
                  }

                  if (life.stun > 0) {
                     if (life.stun == 2) {
                        Isekai.at(level, room, "effect give @e[tag=ik_chief,tag=ik_room_" + room.id + ",distance=..74] slowness 2 8 true");
                     }

                     for (ServerPlayer player : players) {
                        Pulse.cast(player, room, life, -2, life.stun);
                     }

                     life.stun--;
                  } else {
                     if (life.cast < 0) {
                        if (life.wait-- > 0) {
                           return;
                        }

                        int[] moves = PactAscent.KING[1+(life.phase-1)%20];
                        life.cast = !king && (!room.plan.late || !room.plan.risk || room.plan.local % 25 != 0)
                           ? Math.floorMod(life.signature + life.turn * (1 + life.trait % 4) + life.phase - 1, 10)
                           : moves[life.turn % moves.length];
                        PactAscent.skill(life);
                        life.anchor(boss);
                        PactSignals.cue(level,room,life,0);
                        life.turn++;
                        life.left = king && life.phase >= 4 ? 2 : (room.plan.n < 50 ? 4 : 3);
                     }

                     if (life.left > 0) {
                        for (ServerPlayer player : players) {
                           Pulse.cast(player, room, life, life.cast, life.left);
                        }

                        for (ServerPlayer player : players) {
                           Isekai.bar(
                              player, "§6" + (king ? PactAscent.PHASE[life.phase] : TRAIT[life.trait]) + "  §f" + MOVE[life.cast] + " §e" + life.left + "s"
                           );
                        }

                        Isekai.at(level, room, "particle minecraft:end_rod ~ ~1 ~ 2 0.3 2 0.02 16");
                        if(life.left==1)PactSignals.cue(level,room,life,1);
                        life.left--;
                     } else {
                        boss.m_6674_(net.minecraft.world.InteractionHand.MAIN_HAND);
                        PactSignals.cue(level,room,life,2);
                        int hits = 0;

                        for (ServerPlayer player : players) {
                           if (player.m_6084_() && player.m_284548_() == level && room.party.contains(Isekai.id(player))) {
                              double x = player.m_20185_() - room.x - 0.5;
                              double z = player.m_20189_() - 0.5;
                              if (Arena.danger(life.cast, x, z, life.centerX - room.x, life.centerZ)) {
                                 hits++;
                                 life.open.remove(Isekai.id(player));
                                 life.run.event(player, life.phase, false, false, false, false);
                                 Isekai.fx(player, FX[(life.trait + life.phase - 1) % 5], king ? 4 : 3, 0);
                                 player.m_6469_(
                                    player.m_269291_().m_269333_(boss),
                                    king ? 6 + life.phase * 2 : 2 + Math.min(8, room.plan.n / 55) + life.phase + (life.trait == 8 ? 2 : 0)
                                 );
                                 Isekai.bar(player, "§cTrúng chiêu • " + TRAIT[life.trait]);
                              } else {
                                 life.run.event(player, life.phase, true, false, false, false);
                                 Routes.dodge(room, player);
                                 life.open.put(Isekai.id(player), level.m_46467_() + 80L);
                                 Pulse.cast(player, room, life, -1, 4);
                                 Isekai.bar(player, "§b✦ Lộ điểm yếu • Đánh boss trong 4s");
                              }
                           }
                        }

                        if (hits > 0 && (life.cast == 5 || life.trait == 5 || king && life.phase >= 4)) {
                           boss.m_5634_(Math.max(1, (int)(life.base * 0.003)) * Math.min(3, hits));
                        }

                        if (life.trait == 6 || life.trait == 7 || king && life.phase >= 2) {
                           Isekai.at(
                              level,
                              room,
                              "effect give @e[tag=ik_chief,tag=ik_room_"
                                 + room.id
                                 + ",distance=..74] "
                                 + (life.trait != 6 && (!king || life.turn % 2 != 0) ? "resistance" : "speed")
                                 + " 3 0 true"
                           );
                        }

                        life.cast = -1;
                        life.wait = life.rage ? 0 : (king ? Math.max(1, 5 - life.phase) : Math.max(2, 5 - life.phase));
                     }
                  }
               }
            }
         }
      }
   }

   static final class Life {
      final long max;
      final int participants, floor;
      final Set<UUID> members;
      final PactBossFocus focus = new PactBossFocus();
      final int base;
      final int phases;
      final int signature;
      final int trait;
      final Run run;
      boolean rage;
      int cracks;
      int stun;
      int centerX;
      int centerZ;
      boolean broken;
      long hp;
      int phase = 1;
      int wait = 1;
      int cast = -1;
      int left;
      int turn;
      int lock;
      final Map<UUID, Long> open = new HashMap<>();

      void anchor(LivingEntity boss) {
         this.centerX = (int)Math.floor(boss.m_20185_());
         this.centerZ = (int)Math.floor(boss.m_20189_());
         this.broken = false;
      }

      int legacyHp() {
         return max<=Integer.MAX_VALUE ? (int)hp : (int)Math.ceil(hp*(double)Integer.MAX_VALUE/max);
      }

      long ceiling() {
         return PactBossScale.ceiling(max,phase,phases);
      }

      void mend(int amount) {
         if (this.hp > 0 && amount > 0) {
            this.hp = Math.min(this.ceiling(), this.hp + amount);
         }
      }

      boolean expose() {
         if (this.broken) {
            return false;
         } else if (++this.cracks < 3) {
            return false;
         } else {
            this.cracks = 0;
            this.stun = 2;
            this.wait = 1;
            this.cast = -1;
            this.broken = true;
            return true;
         }
      }

      Life(Stage stage,int count){this(stage,count,Set.of());}

      Life(Stage stage, int count,Set<UUID> members) {
         this.members=Set.copyOf(members);
         this.floor=stage.n;
         this.run = new Run(stage.n);
         this.base = Titan.solo(stage);
         this.participants = Math.max(1,Math.min(5,count));
         this.hp = this.max = Titan.pool(stage,participants);
         this.phases = PactAscent.phases(stage);
         this.signature = Math.floorMod(stage.n / 5 - 1, 10);
         this.trait = (stage.n / 50 + this.signature * 3) % 10;
      }

      long take(long damage) {
         damage = PactPantheon.limitHit(this, damage);
         if (this.lock > 0) {
            return 0;
         } else {
            long floor = PactBossScale.ceiling(max,phase+1,phases);
            long applied = Math.max(0L,Math.min(damage, this.hp - floor));
            this.hp -= applied;
            if (this.hp == floor && this.phase < this.phases) {
               this.phase++;
               this.lock = 2;
               this.wait = 0;
               this.cast = -1;
               this.open.clear();
               this.cracks = this.stun = 0;
            }

            return applied;
         }
      }
   }
}
