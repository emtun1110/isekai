/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraftforge.event.entity.living.LivingDamageEvent
 *  net.minecraftforge.event.entity.living.LivingDeathEvent
 *  net.minecraftforge.event.entity.living.LivingHealEvent
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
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
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Arena;
import vn.isekai.Constellation;
import vn.isekai.Echo;
import vn.isekai.Isekai;
import vn.isekai.Legend;
import vn.isekai.Pulse;
import vn.isekai.Routes;
import vn.isekai.Season;
import vn.isekai.Stage;

@Mod.EventBusSubscriber(modid="isekai")
public final class Titan {
    static final int[] FLOOR = new int[]{5, 10, 25, 50, 100, 150, 200, 250, 300, 350, 400, 450, 495, 500};
    static final int[] HP = new int[]{192, 288, 624, 1560, 6480, 17400, 42000, 98000, 230000, 510000, 1050000, 0x200B20, 4200000, 5000000};
    static final Map<LivingEntity, Life> alive = Collections.synchronizedMap(new WeakHashMap());
    static final String[] MOVE = new String[]{"Ch\u1ea5n \u0111\u1ecba \u2022 C\u00e1ch t\u00e2m \u22655", "B\u00e3o c\u00e1t \u2022 V\u00e0o t\u00e2m \u22646", "Th\u1eadp t\u1ef1 \u2022 N\u00e9 hai tr\u1ee5c", "Sao r\u01a1i \u2022 Sang t\u00e2y", "M\u01b0a kim \u2022 Sang \u0111\u00f4ng", "H\u00fat h\u1ed3n \u2022 Xa boss \u22656", "Tr\u0103ng khuy\u1ebft \u2022 V\u1ec1 b\u1eafc", "Tri\u1ec1u d\u00e2ng \u2022 V\u1ec1 nam", "V\u1ee1 g\u01b0\u01a1ng \u2022 N\u00e9 \u0111\u01b0\u1eddng ch\u00e9o", "V\u00f2ng nguy\u1ec7t \u2022 C\u00e1ch t\u00e2m 3\u20138"};
    static final String[] TRAIT = new String[]{"S\u01b0\u01a1ng l\u1ea1nh", "B\u00e0o m\u00f2n", "M\u00e0n \u0111\u00eam", "Sa l\u1ea7y", "\u0110\u00f3i kh\u00e1t", "Huy\u1ebft \u1ea5n", "Cu\u1ed3ng phong", "Gi\u00e1p \u0111\u00e1", "L\u00f4i k\u00edch", "Nguy\u1ec7t th\u1ef1c"};
    static final String[] FX = new String[]{"slowness", "weakness", "darkness", "mining_fatigue", "hunger"};
    static final String[] PHASE = new String[]{"", "B\u00ecnh minh", "Nguy\u1ec7t tri\u1ec1u", "Nh\u1eadt th\u1ef1c", "Tinh v\u1ee1", "T\u1eadn th\u1ebf"};
    static final int[][] KING = new int[][]{new int[0], {0, 1, 3}, {6, 7, 8, 5}, {2, 4, 9, 5}, {0, 8, 2, 9, 5}, {9, 2, 5, 8, 0, 1}};

    static int solo(Stage stage) {
        if (stage.late) {
            return (int)(3600000L + Math.round(1200000.0 * (1.0 - Math.exp((double)(-(stage.n - 500)) / 650.0))));
        }
        for (int i = 1; i < FLOOR.length; ++i) {
            if (stage.n > FLOOR[i]) continue;
            return HP[i - 1] + (int)((long)(HP[i] - HP[i - 1]) * (long)(Math.max(5, stage.n) - FLOOR[i - 1]) / (long)(FLOOR[i] - FLOOR[i - 1]));
        }
        return HP[HP.length - 1];
    }

    static int total(Stage stage, int n) {
        double d = (double)Titan.solo(stage) * (1.0 + 0.48 * (double)(n - 1)) * (stage.n == 500 ? 1.0 : (stage.risk ? 1.14 : (stage.red ? 1.08 : 1.0)));
        return (int)Math.round(d);
    }

    static int limit(Isekai.Room room) {
        return room == null || !room.plan.boss ? 450 : (room.plan.n == 500 ? 1200 : 450 + Math.min(500, room.plan.n));
    }

    static void bind(Isekai.Room room) {
        if (room.chief != null) {
            alive.put(room.chief, new Life(room.plan, room.party.size()));
        }
        Routes.begin(room);
    }

    static int hp(LivingEntity livingEntity) {
        Life life = alive.get(livingEntity);
        return life == null ? (int)Math.ceil(livingEntity.m_21223_()) : life.hp;
    }

    static int max(LivingEntity livingEntity) {
        Life life = alive.get(livingEntity);
        return life == null ? (int)Math.ceil(livingEntity.m_21233_()) : life.max;
    }

    static void restore(LivingEntity livingEntity, float f) {
        Life life = alive.get(livingEntity);
        if (life == null) {
            livingEntity.m_21153_(f);
            return;
        }
        if (life.hp <= 0) {
            return;
        }
        life.mend(Math.round(0.03f * (float)life.max));
        livingEntity.m_21153_(Titan.proxy(livingEntity, life));
    }

    static String name(LivingEntity livingEntity) {
        Life life = alive.get(livingEntity);
        String string = livingEntity.m_7755_().getString();
        return life == null ? string : "P" + life.phase + "/" + life.phases + " " + string.split(" \u2022 ")[0];
    }

    static float proxy(LivingEntity livingEntity, Life life) {
        return life.hp == 0 ? 0.0f : Math.max(0.01f, livingEntity.m_21233_() * ((float)life.hp / (float)life.max));
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void damage(LivingDamageEvent livingDamageEvent) {
        ServerPlayer serverPlayer;
        Long l;
        LivingEntity livingEntity = livingDamageEvent.getEntity();
        Life life = alive.get(livingEntity);
        if (life == null || life.hp == 0 || !(livingDamageEvent.getAmount() > 0.0f)) {
            return;
        }
        if (life.lock > 0) {
            livingDamageEvent.setAmount(0.0f);
            return;
        }
        Entity entity = livingDamageEvent.getSource().m_7639_();
        int n = Math.max(1, Math.round(livingDamageEvent.getAmount()));
        boolean bl = false;
        if (entity instanceof ServerPlayer && (l = life.open.remove(Isekai.id((Entity)(serverPlayer = (ServerPlayer)entity)))) != null && l >= livingEntity.m_9236_().m_46467_()) {
            bl = true;
            Routes.counter(livingEntity, serverPlayer);
            Season.advance(serverPlayer, 3);
            life.run.event(serverPlayer, life.phase, false, true, l - livingEntity.m_9236_().m_46467_() >= 40L, (long)life.hp * 2L <= (long)life.max);
            int n2 = Titan.bonus(life.base, n);
            n = (int)Math.min(Integer.MAX_VALUE, (long)n + (long)n2);
            life.expose();
            Isekai.bar(serverPlayer, (String)(life.stun > 0 ? "\u00a76\u2726 V\u1ee1 gi\u00e1p \u2022 Cho\u00e1ng 2s" : "\u00a7b\u2726 Ph\u1ea3n k\u00edch \u2022 Ph\u00e1 gi\u00e1p " + life.cracks + "/3"));
        }
        int n3 = life.take(life.stun > 0 && !bl ? (int)Math.min(2.147483647E9, (double)n * 1.4) : n);
        if (entity instanceof ServerPlayer) {
            l = (ServerPlayer)entity;
            if (n3 > 0) {
                Pulse.hit((ServerPlayer)l, n3, bl, life.stun > 0 ? 3 : life.cracks);
            }
        }
        livingDamageEvent.setAmount(life.hp == 0 ? livingEntity.m_21223_() + 1.0f : Math.max(0.0f, livingEntity.m_21223_() - Titan.proxy(livingEntity, life)));
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void heal(LivingHealEvent livingHealEvent) {
        LivingEntity livingEntity = livingHealEvent.getEntity();
        Life life = alive.get(livingEntity);
        if (life == null || life.hp <= 0 || !(livingHealEvent.getAmount() > 0.0f)) {
            return;
        }
        life.mend(Math.round(livingHealEvent.getAmount()));
        livingHealEvent.setAmount(Math.max(0.0f, Titan.proxy(livingEntity, life) - livingEntity.m_21223_()));
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void guard(LivingDeathEvent livingDeathEvent) {
        LivingEntity livingEntity = livingDeathEvent.getEntity();
        Life life = alive.get(livingEntity);
        if (life == null || life.hp <= 0) {
            return;
        }
        livingDeathEvent.setCanceled(true);
        livingEntity.m_21153_(Titan.proxy(livingEntity, life));
    }

    static int bonus(int n, int n2) {
        return (int)((double)n * (0.004 + 0.04 * (double)n2 / ((double)n2 + 62.0)));
    }

    static boolean unsafe(int n, double d, double d2, double d3) {
        double d4 = d * d + d2 * d2;
        return switch (n) {
            case 0 -> {
                if (d4 < 25.0) {
                    yield true;
                }
                yield false;
            }
            case 1 -> {
                if (d4 > 36.0) {
                    yield true;
                }
                yield false;
            }
            case 2 -> {
                if (Math.abs(d) < 2.0 || Math.abs(d2) < 2.0) {
                    yield true;
                }
                yield false;
            }
            case 3 -> {
                if (d >= 0.0) {
                    yield true;
                }
                yield false;
            }
            case 4 -> {
                if (d <= 0.0) {
                    yield true;
                }
                yield false;
            }
            case 5 -> {
                if (d3 < 36.0) {
                    yield true;
                }
                yield false;
            }
            case 6 -> {
                if (d2 >= 0.0) {
                    yield true;
                }
                yield false;
            }
            case 7 -> {
                if (d2 <= 0.0) {
                    yield true;
                }
                yield false;
            }
            case 8 -> {
                if (Math.abs(Math.abs(d) - Math.abs(d2)) < 2.0) {
                    yield true;
                }
                yield false;
            }
            default -> d4 < 9.0 || d4 > 64.0;
        };
    }

    /*
     * WARNING - void declaration
     */
    static void tick(ServerLevel serverLevel, Isekai.Room room, List<ServerPlayer> list) {
        boolean bl;
        LivingEntity livingEntity = room.chief;
        if (livingEntity == null || !livingEntity.m_6084_() || room.phase != room.plan.waves) {
            return;
        }
        Life life = alive.get(livingEntity);
        if (life == null) {
            return;
        }
        boolean bl2 = bl = room.plan.n == 500;
        if (room.plan.late) {
            Legend.pulse(serverLevel, room, list);
        }
        if (life.hp <= 0) {
            return;
        }
        Routes.beat(room, list, life);
        if ((double)Math.abs(livingEntity.m_21223_() - Titan.proxy(livingEntity, life)) > 0.005) {
            livingEntity.m_21153_(Titan.proxy(livingEntity, life));
        }
        if (life.lock > 0) {
            if (life.lock == 2) {
                for (ServerPlayer object : list) {
                    Pulse.cast(object, room, life, -4, 0);
                }
                String string = "Giai \u0111o\u1ea1n " + life.phase + "/" + life.phases;
                for (ServerPlayer serverPlayer : list) {
                    Isekai.title(serverPlayer, bl ? (String)string + " \u2022 " + PHASE[life.phase] : (String)string + " \u2022 " + TRAIT[life.trait]);
                }
                Isekai.at(serverLevel, room, "particle minecraft:portal ~ ~1 ~ 4 1 4 0.4 80");
                if (bl) {
                    Echo.phase(serverLevel, room, life.phase, list);
                }
                if (bl && life.phase >= 3) {
                    Isekai.at(serverLevel, room, "effect give @e[tag=ik_chief,tag=ik_room_" + room.id + ",distance=..30] speed 5 " + (life.phase - 3) + " true");
                }
            }
            --life.lock;
            return;
        }
        if (!life.rage && (long)life.hp * 10L <= (long)life.max) {
            life.rage = true;
            for (ServerPlayer serverPlayer : list) {
                Isekai.title(serverPlayer, "\u00a7cCu\u1ed3ng n\u1ed9 \u2022 10% HP");
            }
            Isekai.at(serverLevel, room, "effect give @e[tag=ik_chief,tag=ik_room_" + room.id + ",distance=..30] speed 12 1 true");
        }
        if (life.stun > 0) {
            if (life.stun == 2) {
                Isekai.at(serverLevel, room, "effect give @e[tag=ik_chief,tag=ik_room_" + room.id + ",distance=..30] slowness 2 8 true");
            }
            for (ServerPlayer serverPlayer : list) {
                Pulse.cast(serverPlayer, room, life, -2, life.stun);
            }
            --life.stun;
            return;
        }
        if (life.cast < 0) {
            if (life.wait-- > 0) {
                return;
            }
            Object object = KING[life.phase];
            life.cast = (int)(bl || room.plan.late && room.plan.risk && room.plan.local % 25 == 0 ? object[life.turn % ((Object)object).length] : (Object)Math.floorMod(life.signature + life.turn * (1 + life.trait % 4) + life.phase - 1, 10));
            if (room.plan.n >= 50 && life.turn % 3 == 2 && !list.isEmpty()) {
                void var7_15;
                Object var7_14 = null;
                double d = -1.0;
                for (ServerPlayer serverPlayer : list) {
                    if (!serverPlayer.m_6084_() || serverPlayer.m_284548_() != serverLevel || !room.party.contains(Isekai.id((Entity)serverPlayer)) || !(livingEntity.m_20280_((Entity)serverPlayer) > d)) continue;
                    ServerPlayer serverPlayer2 = serverPlayer;
                    d = livingEntity.m_20280_((Entity)serverPlayer);
                }
                if (var7_15 != null) {
                    if (livingEntity instanceof Mob) {
                        Mob mob = (Mob)livingEntity;
                        mob.m_6710_((LivingEntity)var7_15);
                    }
                    life.cast = d >= 49.0 ? 1 : (d < 16.0 ? 5 : 9);
                }
            }
            life.anchor(livingEntity);
            ++life.turn;
            int n = bl && life.phase >= 4 ? 2 : (life.left = room.plan.n < 50 ? 4 : 3);
        }
        if (life.left > 0) {
            for (ServerPlayer serverPlayer : list) {
                Pulse.cast(serverPlayer, room, life, life.cast, life.left);
            }
            for (ServerPlayer serverPlayer : list) {
                Isekai.bar(serverPlayer, "\u00a76" + (bl ? PHASE[life.phase] : TRAIT[life.trait]) + "  \u00a7f" + MOVE[life.cast] + " \u00a7e" + life.left + "s");
            }
            Isekai.at(serverLevel, room, "particle minecraft:end_rod ~ ~1 ~ 2 0.3 2 0.02 16");
            --life.left;
            return;
        }
        int n = 0;
        for (ServerPlayer serverPlayer : list) {
            double d;
            if (!serverPlayer.m_6084_() || serverPlayer.m_284548_() != serverLevel || !room.party.contains(Isekai.id((Entity)serverPlayer))) continue;
            double d2 = serverPlayer.m_20185_() - (double)room.x - 0.5;
            if (Arena.danger(life.cast, d2, d = serverPlayer.m_20189_() - 0.5, life.centerX - room.x, life.centerZ)) {
                ++n;
                life.open.remove(Isekai.id((Entity)serverPlayer));
                life.run.event(serverPlayer, life.phase, false, false, false, false);
                Isekai.fx(serverPlayer, FX[(life.trait + life.phase - 1) % 5], bl ? 4 : 3, 0);
                serverPlayer.m_6469_(serverPlayer.m_269291_().m_269333_(livingEntity), bl ? (float)(6 + life.phase * 2) : (float)(2 + Math.min(8, room.plan.n / 55) + life.phase + (life.trait == 8 ? 2 : 0)));
                Isekai.bar(serverPlayer, "\u00a7cTr\u00fang chi\u00eau \u2022 " + TRAIT[life.trait]);
                continue;
            }
            life.run.event(serverPlayer, life.phase, true, false, false, false);
            Routes.dodge(room, serverPlayer);
            life.open.put(Isekai.id((Entity)serverPlayer), serverLevel.m_46467_() + 80L);
            Pulse.cast(serverPlayer, room, life, -1, 4);
            Isekai.bar(serverPlayer, "\u00a7b\u2726 L\u1ed9 \u0111i\u1ec3m y\u1ebfu \u2022 \u0110\u00e1nh boss trong 4s");
        }
        if (n > 0 && (life.cast == 5 || life.trait == 5 || bl && life.phase >= 4)) {
            livingEntity.m_5634_((float)(Math.max(1, (int)((double)life.base * 0.003)) * Math.min(3, n)));
        }
        if (life.trait == 6 || life.trait == 7 || bl && life.phase >= 2) {
            Isekai.at(serverLevel, room, "effect give @e[tag=ik_chief,tag=ik_room_" + room.id + ",distance=..30] " + (life.trait == 6 || bl && life.turn % 2 == 0 ? "speed" : "resistance") + " 3 0 true");
        }
        life.cast = -1;
        life.wait = life.rage ? 0 : (bl ? Math.max(1, 5 - life.phase) : Math.max(2, 5 - life.phase));
    }

    static final class Life {
        final int max;
        final int base;
        final int phases;
        final int signature;
        final int trait;
        final Constellation.Run run;
        boolean rage;
        int cracks;
        int stun;
        int centerX;
        int centerZ;
        boolean broken;
        int hp;
        int phase = 1;
        int wait = 1;
        int cast = -1;
        int left;
        int turn;
        int lock;
        final Map<UUID, Long> open = new HashMap<UUID, Long>();

        void anchor(LivingEntity livingEntity) {
            this.centerX = (int)Math.floor(livingEntity.m_20185_());
            this.centerZ = (int)Math.floor(livingEntity.m_20189_());
            this.broken = false;
        }

        int ceiling() {
            return (int)((long)this.max * (long)(this.phases - this.phase + 1) / (long)this.phases);
        }

        void mend(int n) {
            if (this.hp > 0 && n > 0) {
                this.hp = (int)Math.min((long)this.ceiling(), (long)this.hp + (long)n);
            }
        }

        boolean expose() {
            if (this.broken) {
                return false;
            }
            if (++this.cracks < 3) {
                return false;
            }
            this.cracks = 0;
            this.stun = 2;
            this.wait = 1;
            this.cast = -1;
            this.broken = true;
            return true;
        }

        Life(Stage stage, int n) {
            this.run = new Constellation.Run(stage.n);
            this.base = Titan.solo(stage);
            this.hp = this.max = Titan.total(stage, n);
            this.phases = stage.n == 500 ? 5 : (stage.n >= 300 ? 4 : (stage.n >= 100 ? 3 : (stage.n >= 30 ? 2 : 1)));
            this.signature = Math.floorMod(stage.n / 5 - 1, 10);
            this.trait = (stage.n / 50 + this.signature * 3) % 10;
        }

        int take(int n) {
            if (this.lock > 0) {
                return 0;
            }
            int n2 = (int)((long)this.max * (long)(this.phases - this.phase) / (long)this.phases);
            int n3 = Math.min(n, this.hp - n2);
            this.hp -= n3;
            if (this.hp == n2 && this.phase < this.phases) {
                ++this.phase;
                this.lock = 2;
                this.wait = 0;
                this.cast = -1;
                this.open.clear();
                this.stun = 0;
                this.cracks = 0;
            }
            return n3;
        }
    }
}

