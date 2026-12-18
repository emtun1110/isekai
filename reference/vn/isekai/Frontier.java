/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.monster.Enemy
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$ServerTickEvent
 *  net.minecraftforge.event.entity.EntityJoinLevelEvent
 *  net.minecraftforge.event.entity.living.LivingDamageEvent
 *  net.minecraftforge.event.entity.living.LivingDeathEvent
 *  net.minecraftforge.event.entity.living.LivingHurtEvent
 *  net.minecraftforge.event.server.ServerStoppedEvent
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Artisan;
import vn.isekai.Chime;
import vn.isekai.Constellation;
import vn.isekai.Dawn;
import vn.isekai.Economy;
import vn.isekai.Eternal;
import vn.isekai.Guardian;
import vn.isekai.Isekai;
import vn.isekai.Keeper;
import vn.isekai.Realm;
import vn.isekai.Retreat;
import vn.isekai.Rift;
import vn.isekai.Routes;

@Mod.EventBusSubscriber(modid="isekai")
public final class Frontier {
    static final String[] EVENTS = new String[]{"M\u01b0a sao b\u0103ng", "Tr\u0103ng m\u00e1u", "Kho b\u00e1u th\u1ea5t l\u1ea1c", "X\u00e2m l\u0103ng l\u00e0ng"};
    static final String TAG = "vt_event7";
    static final Map<UUID, Hunt> hunts = new HashMap<UUID, Hunt>();
    static int tick;

    static int window() {
        return (int)(System.currentTimeMillis() / 1200000L);
    }

    static int special(int n) {
        int n2 = Math.floorDiv(n, 4);
        int n3 = Integer.rotateLeft(n2 * -1640531527, 11);
        return Math.floorMod((n3 < 0 ? -1 : 1) * n + (n3 >>> 4), 4);
    }

    static boolean weekend(int n) {
        return Math.floorMod(n + 3, 7) >= 5;
    }

    static String forecast() {
        return EVENTS[Frontier.special(Frontier.window())] + " \u2022 " + (20L - System.currentTimeMillis() / 60000L % 20L) + " ph\u00fat";
    }

    static List<ServerPlayer> nearby(ServerLevel serverLevel, Entity entity, int n) {
        ArrayList<ServerPlayer> arrayList = new ArrayList<ServerPlayer>();
        for (ServerPlayer serverPlayer : serverLevel.m_7654_().m_6846_().m_11314_()) {
            if (serverPlayer.m_284548_() != serverLevel || !Realm.ready7(serverPlayer) || !(serverPlayer.m_20280_(entity) <= (double)(n * n))) continue;
            arrayList.add(serverPlayer);
        }
        return arrayList;
    }

    static boolean spawn(ServerPlayer serverPlayer, int n, int n2) {
        Mob mob;
        ServerLevel serverLevel = serverPlayer.m_284548_();
        if (serverLevel != serverPlayer.m_20194_().m_129783_() || !Realm.ready7(serverPlayer) || !hunts.isEmpty()) {
            return false;
        }
        List<ServerPlayer> list = Frontier.nearby(serverLevel, (Entity)serverPlayer, 24);
        if (n == 5 && list.size() < 2) {
            return false;
        }
        Mob mob2 = n == 5 ? (Mob)EntityType.f_20518_.m_20615_((Level)serverLevel) : (mob = n == 3 ? (Mob)EntityType.f_20493_.m_20615_((Level)serverLevel) : (Mob)EntityType.f_20458_.m_20615_((Level)serverLevel));
        if (mob == null) {
            return false;
        }
        boolean bl = false;
        block0: for (int[] object : new int[][]{{8, 0}, {-8, 0}, {0, 8}, {0, -8}, {6, 6}, {-6, -6}, {-6, 6}, {6, -6}}) {
            int n3 = serverPlayer.m_146903_() + object[0];
            int n4 = serverPlayer.m_146907_() + object[1];
            if (Realm.of(serverPlayer).plots().m_128441_(Realm.tile(n3, n4))) continue;
            for (int n5 : new int[]{0, 1, -1, 2, -2, 3, -3}) {
                int n6 = serverPlayer.m_146904_() + n5;
                if (!Retreat.safe(serverLevel, n3, n6, n4)) continue;
                mob.m_6034_((double)n3 + 0.5, (double)n6, (double)n4 + 0.5);
                if (!serverLevel.m_45786_((Entity)mob)) continue;
                bl = true;
                break block0;
            }
        }
        if (!bl) {
            return false;
        }
        int n7 = Math.min(960, (n == 3 ? 90 : (n == 4 ? 160 : 340)) + 40 * Math.min(6, Isekai.book((Player)serverPlayer).best().min(BigInteger.valueOf(600L)).intValue() / 100) + 70 * Math.max(0, list.size() - 1));
        mob.m_19880_().add(TAG);
        mob.m_6593_((Component)Component.m_237113_((String)("\u00a76" + (n == 3 ? "K\u1ebb ph\u00e1 c\u1ed5ng" : (n == 4 ? "Vua \u0111\u1ed3ng hoang" : "Th\u00fa th\u1ea7n Song Nguy\u1ec7t")))));
        mob.m_21051_(Attributes.f_22276_).m_22100_((double)n7);
        mob.m_21153_((float)n7);
        mob.m_6710_((LivingEntity)serverPlayer);
        Hunt hunt = new Hunt(mob, n, n2);
        hunts.put(Isekai.id((Entity)mob), hunt);
        if (!serverLevel.m_7967_((Entity)mob)) {
            hunts.remove(Isekai.id((Entity)mob));
            return false;
        }
        mob.m_21051_(Attributes.f_22276_).m_22100_((double)n7);
        mob.m_21153_((float)n7);
        for (ServerPlayer serverPlayer2 : list) {
            Isekai.bar(serverPlayer2, "\u00a76" + mob.m_7755_().getString() + " \u2022 " + n7 + " HP \u2022 5 ph\u00fat");
            Chime.sound(serverPlayer2, "block.bell.use", 0.7f);
        }
        return true;
    }

    static boolean pay(ServerPlayer serverPlayer, int n, int n2) {
        boolean bl;
        if (Isekai.val((Player)serverPlayer, "v7ed") != Economy.day()) {
            Isekai.set((Player)serverPlayer, "v7ed", Economy.day());
            Isekai.set((Player)serverPlayer, "v7ec", 0);
        }
        if (Isekai.val((Player)serverPlayer, "v7ec") >= 4 || Isekai.val((Player)serverPlayer, "v7ew") >= n2) {
            return false;
        }
        Isekai.set((Player)serverPlayer, "v7ew", n2);
        Realm.add(serverPlayer, "v7ec", 1);
        int n3 = (n == 5 ? 90 : (n >= 3 ? 60 : 35)) + (Frontier.weekend(Economy.day()) ? 15 : 0);
        int n4 = n == 5 ? 5 : (n >= 3 ? 3 : 2);
        Realm.credit(serverPlayer, n3);
        Dawn.give(serverPlayer, n4);
        Artisan.xp(serverPlayer, 10);
        Realm.of(serverPlayer).guildPoint(serverPlayer, 3);
        if (n >= 3) {
            Artisan.hunt(serverPlayer, ThreadLocalRandom.current().nextInt(100));
            Routes.unlock(serverPlayer, n == 3 ? 11 : 10);
        }
        boolean bl2 = bl = n == 5 && Isekai.val((Player)serverPlayer, "v7duoticket") != Economy.day();
        if (bl) {
            Isekai.set((Player)serverPlayer, "v7duoticket", Economy.day());
            Constellation.grant(serverPlayer, 1);
        }
        String string = "D\u00e3 ngo\u1ea1i +" + n3 + " xu \u2022 +" + n4 + " m\u1ea3nh" + (bl ? " \u2022 +1 v\u00e9" : "");
        Dawn.record(serverPlayer, string);
        Isekai.bar(serverPlayer, "\u00a76" + string);
        Eternal.hunt(serverPlayer, n);
        return true;
    }

    static void menu(ServerPlayer serverPlayer, String string, boolean bl) {
        boolean bl2;
        int n = Frontier.window();
        int n2 = Frontier.special(n);
        int n3 = Isekai.val((Player)serverPlayer, "v7ex");
        int n4 = Isekai.val((Player)serverPlayer, "v7ez");
        boolean bl3 = bl2 = Isekai.val((Player)serverPlayer, "v7trip") == n;
        if (!string.equals("ze")) {
            if (serverPlayer.m_284548_() != serverPlayer.m_20194_().m_129783_()) {
                Realm.msg(serverPlayer, "Tr\u1edf v\u1ec1 th\u1ebf gi\u1edbi ch\u00ednh.");
            } else if (Isekai.val((Player)serverPlayer, "v7ew") >= n || Isekai.val((Player)serverPlayer, "v7ed") == Economy.day() && Isekai.val((Player)serverPlayer, "v7ec") >= 4) {
                Realm.msg(serverPlayer, "\u0110\u00e3 c\u00f3 qu\u00e0 k\u1ef3 n\u00e0y ho\u1eb7c \u0111\u00e3 \u0111\u1ee7 4 l\u01b0\u1ee3t h\u00f4m nay.");
            } else if (string.equals("zetrip") && n2 < 3) {
                if (!bl2) {
                    Random random = new Random(Isekai.id((Entity)serverPlayer).getLeastSignificantBits() ^ (long)n);
                    n3 = serverPlayer.m_146903_() + (random.nextBoolean() ? 1 : -1) * (50 + random.nextInt(70));
                    n4 = serverPlayer.m_146907_() + (random.nextBoolean() ? 1 : -1) * (50 + random.nextInt(70));
                    Isekai.set((Player)serverPlayer, "v7ex", n3);
                    Isekai.set((Player)serverPlayer, "v7ez", n4);
                    Isekai.set((Player)serverPlayer, "v7trip", n);
                    Isekai.set((Player)serverPlayer, "v7kills", 0);
                    bl2 = true;
                }
                if (n2 != 1 && Math.abs((long)n3 - (long)serverPlayer.m_146903_()) <= 8L && Math.abs((long)n4 - (long)serverPlayer.m_146907_()) <= 8L) {
                    Frontier.pay(serverPlayer, n2, n);
                    Realm.msg(serverPlayer, "\u00a7a\u0110\u00e3 t\u00ecm th\u1ea5y ph\u1ea7n th\u01b0\u1edfng.");
                }
            } else if (string.equals("zeboss") || string.equals("zeduo") || string.equals("zetrip") && n2 == 3) {
                int n5;
                int n6 = string.equals("zeboss") ? 4 : (n5 = string.equals("zeduo") ? 5 : 3);
                if (n5 == 3 && !serverPlayer.m_284548_().m_8802_(serverPlayer.m_20183_())) {
                    Realm.msg(serverPlayer, "\u0110\u1ebfn g\u1ea7n l\u00e0ng c\u00f3 d\u00e2n l\u00e0ng tr\u01b0\u1edbc.");
                } else {
                    if (!bl) {
                        Realm.confirm(serverPlayer, string, "G\u1ecdi th\u1ee7 l\u0129nh ngo\u00e0i tr\u1eddi \u2022 t\u1ed1i \u0111a 5 ph\u00fat?", false);
                        return;
                    }
                    if (!Frontier.spawn(serverPlayer, n5, n)) {
                        Realm.msg(serverPlayer, "C\u1ea7n s\u00e2n r\u1ed9ng ngo\u00e0i \u0111\u1ea5t b\u1ea3o v\u1ec7, \u0111\u1ee7 ng\u01b0\u1eddi v\u00e0 kh\u00f4ng c\u00f3 tr\u1eadn kh\u00e1c.");
                    } else {
                        Realm.msg(serverPlayer, "\u0110\u00e3 tri\u1ec7u h\u1ed3i. Tham chi\u1ebfn v\u00e0 \u1edf g\u1ea7n khi th\u1ee7 l\u0129nh g\u1ee5c.");
                        return;
                    }
                }
            }
        }
        Realm.msg(serverPlayer, "\u00a76" + Frontier.forecast() + " \u2022 " + (Frontier.weekend(Economy.day()) ? "Cu\u1ed1i tu\u1ea7n +15 xu" : "Ng\u00e0y th\u01b0\u1eddng"));
        Realm.msg(serverPlayer, "Ch\u1ecdn m\u1ed9t ho\u1ea1t \u0111\u1ed9ng m\u1ed7i 20 ph\u00fat \u2022 4 qu\u00e0/ng\u00e0y \u2022 \u0110\u00e3 nh\u1eadn " + (Isekai.val((Player)serverPlayer, "v7ed") == Economy.day() ? Isekai.val((Player)serverPlayer, "v7ec") : 0));
        Realm.msg(serverPlayer, (String)(n2 == 1 ? "\u0110\u0103ng k\u00fd r\u1ed3i h\u1ea1 5 qu\u00e1i \u0111\u00eam \u1edf th\u1ebf gi\u1edbi ch\u00ednh \u2022 " + (bl2 ? Isekai.val((Player)serverPlayer, "v7kills") : 0) + "/5" : (n2 == 3 ? "\u0110\u1ebfn m\u1ed9t l\u00e0ng v\u00e0 g\u1ecdi K\u1ebb ph\u00e1 c\u1ed5ng." : (bl2 ? "\u0110\u1ebfn X " + n3 + " Z " + n4 + " (\u00b18 \u00f4) r\u1ed3i b\u1ea5m t\u00ecm l\u1ea1i." : "Nh\u1eadn t\u1ecda \u0111\u1ed9 r\u1ed3i \u0111i t\u00ecm tr\u00ean th\u1ebf gi\u1edbi ch\u00ednh."))));
        for (Hunt hunt : hunts.values()) {
            Realm.msg(serverPlayer, "\u0110ang \u0111\u00e1nh \u2022 X " + hunt.boss.m_146903_() + " Z " + hunt.boss.m_146907_());
        }
        Realm.msg(serverPlayer, "Song Nguy\u1ec7t c\u1ea7n 2 ng\u01b0\u1eddi trong 24 \u00f4 khi g\u1ecdi v\u00e0 2 ng\u01b0\u1eddi c\u00f9ng g\u00e2y s\u00e1t th\u01b0\u01a1ng. T\u1ed1i \u0111a 1 v\u00e9/ng\u00e0y.");
        Isekai.btn(serverPlayer, n2 == 3 ? "B\u1ea3o v\u1ec7 l\u00e0ng" : (n2 == 1 ? "\u0110\u0103ng k\u00fd s\u0103n" : "T\u00ecm kho b\u00e1u"), "zetrip", "Boss d\u00e3 ngo\u1ea1i", "zeboss", "Song Nguy\u1ec7t", "zeduo", "L\u00e0m m\u1edbi", "ze");
        Realm.nav(serverPlayer);
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void damage(LivingHurtEvent livingHurtEvent) {
        ServerPlayer serverPlayer;
        if (!livingHurtEvent.getEntity().m_19880_().contains(TAG)) {
            return;
        }
        Hunt hunt = hunts.get(Isekai.id((Entity)livingHurtEvent.getEntity()));
        if (hunt == null) {
            return;
        }
        Entity entity = livingHurtEvent.getSource().m_7639_();
        if (entity instanceof ServerPlayer && Realm.ready7(serverPlayer = (ServerPlayer)entity) && serverPlayer.m_20280_((Entity)hunt.boss) <= 2304.0 && livingHurtEvent.getAmount() > 0.0f) {
            hunt.hits.add(Isekai.id((Entity)serverPlayer));
        }
        if (hunt.type == 5 && hunt.hits.size() < 2 && livingHurtEvent.getAmount() >= hunt.boss.m_21223_() - 1.0f) {
            livingHurtEvent.setAmount(Math.max(0.0f, hunt.boss.m_21223_() - 1.0f));
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void limit(LivingDamageEvent livingDamageEvent) {
        if (!livingDamageEvent.getEntity().m_19880_().contains(TAG)) {
            return;
        }
        Hunt hunt = hunts.get(Isekai.id((Entity)livingDamageEvent.getEntity()));
        if (hunt == null) {
            return;
        }
        float f = hunt.boss.m_21233_() * (hunt.type == 5 ? 0.12f : 0.22f);
        if (hunt.type == 5 && hunt.hits.size() < 2) {
            f = Math.min(f, Math.max(0.0f, hunt.boss.m_21223_() - 1.0f));
        }
        if (livingDamageEvent.getAmount() > f) {
            livingDamageEvent.setAmount(f);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void killed(LivingDeathEvent livingDeathEvent) {
        ServerPlayer serverPlayer;
        ServerLevel serverLevel;
        Object object = livingDeathEvent.getEntity().m_9236_();
        if (!(object instanceof ServerLevel) || (serverLevel = (ServerLevel)object) != serverLevel.m_7654_().m_129783_()) {
            return;
        }
        object = hunts.remove(Isekai.id((Entity)livingDeathEvent.getEntity()));
        if (object != null) {
            List<ServerPlayer> list = Frontier.nearby(serverLevel, (Entity)object.boss, 48);
            list.removeIf(arg_0 -> Frontier.lambda$killed$0((Hunt)object, arg_0));
            if (object.type != 5 || list.size() >= 2) {
                for (ServerPlayer serverPlayer2 : list) {
                    Frontier.pay(serverPlayer2, object.type, object.win);
                }
            }
            return;
        }
        Entity entity = livingDeathEvent.getSource().m_7639_();
        if (entity instanceof ServerPlayer && Realm.ready7(serverPlayer = (ServerPlayer)entity) && livingDeathEvent.getEntity() instanceof Enemy && Isekai.val((Player)serverPlayer, "v7trip") == Frontier.window() && Frontier.special(Frontier.window()) == 1 && serverLevel.m_46462_()) {
            int n = Math.min(5, Isekai.val((Player)serverPlayer, "v7kills") + 1);
            Isekai.set((Player)serverPlayer, "v7kills", n);
            if (n == 5) {
                Frontier.pay(serverPlayer, 1, Frontier.window());
            } else {
                Isekai.bar(serverPlayer, "\u00a7cTr\u0103ng m\u00e1u \u2022 " + n + "/5");
            }
        }
    }

    @SubscribeEvent
    public static void load(EntityJoinLevelEvent entityJoinLevelEvent) {
        Entity entity = entityJoinLevelEvent.getEntity();
        if (entityJoinLevelEvent.getLevel() instanceof ServerLevel && entity.m_19880_().contains(TAG) && !hunts.containsKey(Isekai.id(entity))) {
            entityJoinLevelEvent.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void step(TickEvent.ServerTickEvent serverTickEvent) {
        if (serverTickEvent.phase != TickEvent.Phase.END || ++tick % 20 != 0) {
            return;
        }
        MinecraftServer minecraftServer = serverTickEvent.getServer();
        long l = minecraftServer.m_129783_().m_46467_();
        for (Hunt hunt : new ArrayList<Hunt>(hunts.values())) {
            int n;
            Mob mob = hunt.boss;
            if (!mob.m_6084_() || l >= hunt.until) {
                hunts.remove(Isekai.id((Entity)mob));
                mob.m_146870_();
                continue;
            }
            if ((n = ++hunt.pulse % 12) == 8 || n == 11) {
                if (n == 8) {
                    hunt.bx = mob.m_20185_();
                    hunt.bz = mob.m_20189_();
                }
                for (ServerPlayer serverPlayer : Frontier.nearby(minecraftServer.m_129783_(), (Entity)mob, 32)) {
                    if (!hunt.hits.contains(Isekai.id((Entity)serverPlayer))) continue;
                    if (n == 8) {
                        Isekai.bar(serverPlayer, "\u00a76Ch\u1ea5n \u0111\u1ed9ng \u2022 R\u1eddi v\u00f2ng 5 \u00f4 quanh v\u1ecb tr\u00ed boss trong 3s");
                        Chime.sound(serverPlayer, "block.bell.use", 0.6f);
                        continue;
                    }
                    if (Math.pow(serverPlayer.m_20185_() - hunt.bx, 2.0) + Math.pow(serverPlayer.m_20189_() - hunt.bz, 2.0) < 25.0) {
                        Isekai.fx(serverPlayer, "slowness", 3, 1);
                        Isekai.fx(serverPlayer, "weakness", 4, 0);
                        continue;
                    }
                    Isekai.fx(serverPlayer, "speed", 3, 0);
                }
            }
            if (n >= 8 && n < 11) {
                for (int i = 0; i < 24; ++i) {
                    minecraftServer.m_129783_().m_8767_((ParticleOptions)ParticleTypes.f_123744_, hunt.bx + 5.0 * Math.cos(Math.PI * (double)i / 12.0), mob.m_20186_() + 0.15, hunt.bz + 5.0 * Math.sin(Math.PI * (double)i / 12.0), 1, 0.0, 0.05, 0.0, 0.0);
                }
            }
            if (tick % 100 != 0) continue;
            for (ServerPlayer serverPlayer : Frontier.nearby(minecraftServer.m_129783_(), (Entity)mob, 24)) {
                if (hunt.type == 5 && hunt.hits.size() < 2) {
                    Isekai.bar(serverPlayer, "\u00a7eSong Nguy\u1ec7t \u2022 C\u1ea7n hai ng\u01b0\u1eddi c\u00f9ng \u0111\u00e1nh");
                }
                if (!(serverPlayer.m_20280_((Entity)mob) < 16.0)) continue;
                Isekai.fx(serverPlayer, "slowness", 2, 0);
            }
        }
        if (Frontier.special(Frontier.window()) == 0 && tick % 80 == 0) {
            for (Hunt hunt : minecraftServer.m_6846_().m_11314_()) {
                if (hunt.m_284548_() != minecraftServer.m_129783_() || Isekai.val((Player)hunt, "v7trip") != Frontier.window() || Isekai.val((Player)hunt, "v7ew") == Frontier.window()) continue;
                Isekai.cmd((ServerPlayer)hunt, "particle minecraft:end_rod ~ ~10 ~ 4 3 4 0.06 14");
            }
        }
        Guardian.clock(minecraftServer);
        Rift.wild();
    }

    @SubscribeEvent
    public static void clear(ServerStoppedEvent serverStoppedEvent) {
        Guardian.reset();
        hunts.clear();
        Routes.active.clear();
        Routes.raids.clear();
        Realm.pending.clear();
        Artisan.next.clear();
        Artisan.burst.clear();
        tick = 0;
        Keeper.reset();
    }

    private static /* synthetic */ boolean lambda$killed$0(Hunt hunt, ServerPlayer serverPlayer) {
        return !hunt.hits.contains(Isekai.id((Entity)serverPlayer));
    }

    static class Hunt {
        final Mob boss;
        final long until;
        final int type;
        final int win;
        int pulse;
        double bx;
        double bz;
        final Set<UUID> hits = new HashSet<UUID>();

        Hunt(Mob mob, int n, int n2) {
            this.boss = mob;
            this.type = n;
            this.win = n2;
            this.until = mob.m_9236_().m_46467_() + 6000L;
        }
    }
}

