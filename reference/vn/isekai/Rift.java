/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.phys.AABB
 */
package vn.isekai;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import vn.isekai.ArenaCache;
import vn.isekai.Beacon;
import vn.isekai.Cycle;
import vn.isekai.Dawn;
import vn.isekai.Eternal;
import vn.isekai.Expedition;
import vn.isekai.Frontier;
import vn.isekai.Isekai;
import vn.isekai.Journey;
import vn.isekai.Realm;
import vn.isekai.Stage;
import vn.isekai.Titan;
import vn.isekai.Tower;
import vn.isekai.Zones;

final class Rift {
    static final String[] color = new String[]{"flame", "snowflake", "happy_villager", "electric_spark", "end_rod"};
    static final String[] penalty = new String[]{"weakness", "slowness", "mining_fatigue", "glowing", "darkness"};
    static final Map<Isekai.Room, Run> runs = new WeakHashMap<Isekai.Room, Run>();
    static final Map<Isekai.Room, Set<UUID>> rosters = new WeakHashMap<Isekai.Room, Set<UUID>>();
    static final Map<Isekai.Room, Set<UUID>> paid = new WeakHashMap<Isekai.Room, Set<UUID>>();
    static final Map<ArenaCache.Entry, Integer> cache = Collections.synchronizedMap(new WeakHashMap());

    Rift() {
    }

    static void capture(Isekai.Room room, List<ServerPlayer> list) {
        LinkedHashSet<UUID> linkedHashSet = new LinkedHashSet<UUID>();
        for (ServerPlayer serverPlayer : list) {
            linkedHashSet.add(Isekai.id((Entity)serverPlayer));
        }
        rosters.put(room, Collections.unmodifiableSet(linkedHashSet));
    }

    static Set<UUID> finishers(Isekai.Room room) {
        return rosters.getOrDefault(room, room.party);
    }

    static boolean firstAward(Isekai.Room room2, ServerPlayer serverPlayer) {
        return paid.computeIfAbsent(room2, room -> new HashSet()).add(Isekai.id((Entity)serverPlayer));
    }

    static void page(ServerPlayer serverPlayer) {
        Journey journey = Isekai.book((Player)serverPlayer);
        Realm.msg(serverPlayer, "\u00a7bB\u00ed c\u1ea3nh \u00b7 " + (new String[]{"T\u1eaft", "\u0110\u01b0\u1eddng ng\u1eafn", "\u0110\u01b0\u1eddng s\u00e2u"})[Math.min(2, Eternal.n(serverPlayer, "road"))]);
        Realm.msg(serverPlayer, "Boss t\u1eeb t\u1ea7ng 20. \u0110\u1ebfn lu\u1ed3ng h\u1ea1t trong m\u1ed7i \u0111\u1ee3t, tr\u01b0\u1edbc khi k\u1ebft th\u00fac \u0111\u1ee3t. M\u1ed9t d\u1ea5u m\u1ed7i \u0111\u1ee3t.");
        Realm.msg(serverPlayer, "Ng\u1eafn \u00b7 1 d\u1ea5u. S\u00e2u \u00b7 2 d\u1ea5u. Kho \u1ea9n t\u1eeb t\u1ea7ng 505 c\u1ea7n 2 d\u1ea5u v\u00e0 n\u00e9 \u0111\u00fang lu\u1eadt \u00edt nh\u1ea5t 1 l\u1ea7n \u1edf c\u1ea3 hai \u0111\u01b0\u1eddng.");
        if (journey.next().compareTo(Stage.END) > 0) {
            Realm.msg(serverPlayer, "Khu ti\u1ebfp \u00b7 " + Cycle.regions[Cycle.region(journey.next())] + " \u00b7 M\u00f9a " + Cycle.season[Cycle.theme(Cycle.day())]);
        }
        Isekai.btn(serverPlayer, "T\u1eaft", "zxroad0", "Ng\u1eafn", "zxroad1", "S\u00e2u", "zxroad2");
    }

    static int palette(Stage stage) {
        return Tower.key(stage);
    }

    static void remember(ArenaCache.Entry entry, Stage stage) {
        cache.put(entry, Rift.palette(stage));
    }

    static boolean matches(ArenaCache.Entry entry, Stage stage) {
        return entry.fits(stage) && cache.getOrDefault(entry, -1) == Rift.palette(stage);
    }

    static void rim(ServerLevel serverLevel, Isekai.Room room, int n, int n2, String string) {
        for (int n3 : new int[]{-n2, n2}) {
            Isekai.at(serverLevel, room, "fill ~" + -n2 + " " + n + " ~" + n3 + " ~" + n2 + " " + n + " ~" + n3 + " " + string);
            Isekai.at(serverLevel, room, "fill ~" + n3 + " " + n + " ~" + (1 - n2) + " ~" + n3 + " " + n + " ~" + (n2 - 1) + " " + string);
        }
    }

    static void buildRoom(ServerLevel serverLevel, Isekai.Room room) {
        new Expedition.Builder(serverLevel, room).build();
        Rift.decorate(serverLevel, room);
    }

    static void decorate(ServerLevel serverLevel, Isekai.Room room) {
        if (!room.plan.late) {
            return;
        }
        int n = Cycle.region(room.plan.depth);
        String string = (new String[]{"red_nether_bricks", "blue_ice", "moss_block", "oxidized_copper", "chiseled_quartz_block"})[n];
        String string2 = (new String[]{"shroomlight", "sea_lantern", "verdant_froglight", "pearlescent_froglight", "ochre_froglight"})[n];
        Rift.rim(serverLevel, room, 79, 10, string);
        Rift.rim(serverLevel, room, 91, 7, string);
        for (int n2 : new int[]{-6, 6}) {
            for (int n3 : new int[]{-6, 6}) {
                Isekai.at(serverLevel, room, "fill ~" + n2 + " 91 ~" + n3 + " ~" + n2 / 2 + " 91 ~" + n3 + " " + string2);
                Isekai.at(serverLevel, room, "setblock ~" + n2 + " 79 ~" + n3 + " " + string2);
            }
        }
    }

    static String title(Stage stage) {
        return stage.late ? Cycle.names[Cycle.boss(stage.depth)] + " \u00b7 " + Zones.boss(stage) : Zones.boss(stage);
    }

    static int sign(int n) {
        return n % 2 == 0 ? 1 : -1;
    }

    static void effect(ServerPlayer serverPlayer, int n) {
        switch (n) {
            case 0: {
                Isekai.fx(serverPlayer, "speed", 5, 0);
                break;
            }
            case 1: {
                Isekai.fx(serverPlayer, "resistance", 4, 0);
                break;
            }
            case 2: {
                Isekai.fx(serverPlayer, "regeneration", 5, 0);
                break;
            }
            default: {
                Isekai.fx(serverPlayer, "haste", 5, 0);
            }
        }
    }

    static void start(Run run, Isekai.Room room, List<ServerPlayer> list) {
        run.soloStart = list.size() == 1 && room.required <= 1 && room.party.size() <= 1;
        Stage stage = room.plan;
        int n = Cycle.region(stage.depth);
        int n2 = Cycle.boss(stage.depth) % 4;
        run.period = (new int[]{18, 16, 15, 14})[n2] - (stage.risk ? 1 : 0) - (Cycle.rank(stage.depth) > 0 ? 2 : 0);
        for (ServerPlayer serverPlayer : list) {
            Expedition.brief(serverPlayer, stage);
            if (stage.late) {
                Realm.msg(serverPlayer, "\u00a7b" + Cycle.regions[n] + " \u00b7 " + (stage.boss ? Cycle.names[Cycle.boss(stage.depth)] : "\u1ea4n \u0111\u1ecba m\u1ea1ch") + " \u00b7 " + Cycle.season[Cycle.theme(Cycle.day())]);
            }
            if (room.training || !stage.boss || stage.n < 20 || Eternal.n(serverPlayer, "road") <= 0) continue;
            run.paths.put(Isekai.id((Entity)serverPlayer), Math.min(2, Eternal.n(serverPlayer, "road")));
        }
    }

    static void marker(ServerLevel serverLevel, Isekai.Room room, Run run, List<ServerPlayer> list) {
        if (run.paths.isEmpty()) {
            return;
        }
        int n = Math.floorMod(run.random + room.phase - 1, 4);
        int n2 = n < 2 ? Rift.sign(n) * 5 : 0;
        int n3 = n >= 2 ? Rift.sign(n) * 5 : 0;
        boolean bl = false;
        for (ServerPlayer serverPlayer : list) {
            UUID uUID = Isekai.id((Entity)serverPlayer);
            if (!run.paths.containsKey(uUID) || run.personal.getOrDefault(uUID, 0) == room.phase) continue;
            if (!bl) {
                Isekai.at(serverLevel, room, "particle minecraft:end_rod ~" + n2 + " ~1 ~" + n3 + " 0.22 0.8 0.22 0.03 18 normal");
                bl = true;
            }
            if (serverPlayer.m_20275_((double)(room.x + n2) + 0.5, 80.0, 0.5 + (double)n3) <= 10.0) {
                run.personal.put(uUID, room.phase);
                int n4 = run.stamps.merge(uUID, 1, Integer::sum);
                Isekai.bar(serverPlayer, "\u00a7bD\u1ea5u b\u00ed c\u1ea3nh " + n4 + " / " + String.valueOf(run.paths.get(uUID)));
                Rift.effect(serverPlayer, n);
                continue;
            }
            if (run.round != 1 && run.round % 8 != 0) continue;
            Isekai.bar(serverPlayer, "\u00a7bD\u1ea5u \u00b7 " + (new String[]{"\u0110\u00f4ng", "T\u00e2y", "Nam", "B\u1eafc"})[n] + " 5 \u00f4 t\u1eeb t\u00e2m");
        }
    }

    static void checkLost(ServerLevel serverLevel, Isekai.Room room, Run run, List<ServerPlayer> list) {
        if (room.phase <= 0 || room.expected <= room.dead || run.round % 5 != 0) {
            return;
        }
        int n = room.expected - room.dead;
        AABB aABB = new AABB((double)(room.x - 39), -64.0, -39.0, (double)(room.x + 39), 320.0, 39.0);
        String string = "ik_room_" + room.id;
        for (Entity entity : serverLevel.m_45933_((Entity)null, aABB)) {
            if (!(entity instanceof LivingEntity) || !entity.m_6084_() || !entity.m_19880_().contains(string) || !entity.m_19880_().contains("ik_foe") || --n > 0) continue;
            run.missing = 0;
            return;
        }
        if (++run.missing >= 3) {
            for (ServerPlayer serverPlayer : list) {
                Realm.msg(serverPlayer, "\u00a7eM\u1ea5t d\u1ea5u qu\u00e1i. K\u1ebft th\u00fac ph\u00f2ng an to\u00e0n, ti\u1ebfn tr\u00ecnh tr\u01b0\u1edbc tr\u1eadn \u0111\u01b0\u1ee3c gi\u1eef.");
            }
            room.seconds = Titan.limit(room) + 1;
        }
    }

    static String cue(int n, int n2, double d, double d2) {
        return switch (n) {
            case 0 -> "Ra ngo\u00e0i " + n2 + " \u00f4";
            case 1 -> "V\u00e0o t\u00e2m " + n2 + " \u00f4";
            case 2 -> "R\u1eddi hai tr\u1ee5c, \u0111\u1ebfn g\u00f3c ch\u00e9o";
            case 3 -> "Tr\u00e1nh d\u1ea5u ch\u1edbp " + n2 + " \u00f4";
            default -> "Qua " + (d > 0.0 ? "\u0110\u00f4ng" : (d < 0.0 ? "T\u00e2y" : (d2 > 0.0 ? "Nam" : "B\u1eafc"))) + " \u22652 \u00f4";
        };
    }

    static void pulse(ServerLevel serverLevel, Isekai.Room room, List<ServerPlayer> list) {
        int n;
        int n2;
        int n3;
        Zones.pulse(serverLevel, room, list);
        if (room.phase < 1 || list.isEmpty()) {
            return;
        }
        Run run = runs.get(room);
        if (run == null) {
            run = new Run();
            runs.put(room, run);
            Rift.start(run, room, list);
        }
        if (run.last != room.phase) {
            run.last = room.phase;
            run.round = 0;
            run.missing = 0;
            run.trigger = 0;
        }
        ++run.round;
        Rift.checkLost(serverLevel, room, run, list);
        Rift.marker(serverLevel, room, run, list);
        Beacon.pulse(serverLevel, room, run, list);
        Stage stage = room.plan;
        if (run.round == 1) {
            for (ServerPlayer serverPlayer : list) {
                if (Eternal.n(serverPlayer, "relic") > 0) {
                    Isekai.cmd(serverPlayer, "particle minecraft:" + (Eternal.n(serverPlayer, "relic") == 1 ? "flame" : "end_rod") + " ~ ~1 ~ 0.4 0.5 0.4 0.01 9 normal");
                }
                if ((n3 = Eternal.role(serverPlayer)) > 0 && Eternal.n(serverPlayer, "class" + n3) > 0) {
                    Isekai.fx(serverPlayer, (new String[]{"", "strength", "haste", "speed", "night_vision", "absorption", "regeneration", "resistance", "fire_resistance"})[n3], 8, 0);
                }
                n2 = Eternal.pet(serverPlayer);
                if (Eternal.n(serverPlayer, "cross") != n2 + 1) continue;
                Rift.effect(serverPlayer, Math.floorMod(Eternal.n(serverPlayer, "blood") + n2, 4));
            }
        }
        if (!stage.late) {
            return;
        }
        int n4 = Cycle.region(stage.depth);
        int n5 = Cycle.boss(stage.depth) % 4;
        if (run.round == 1 || run.round % 12 == 0) {
            Isekai.at(serverLevel, room, "particle minecraft:" + color[n4] + " ~ ~1 ~ 5 0.5 5 0.01 36 normal");
        }
        if (!stage.bossWave(room.phase)) {
            if (run.round % 20 == 5) {
                for (ServerPlayer serverPlayer : list) {
                    if (!Cycle.safe(n4, serverPlayer.m_20185_() - (double)room.x - 0.5, serverPlayer.m_20189_() - 0.5, 1.0, 0.0, 5)) continue;
                    Rift.effect(serverPlayer, n4 % 4);
                }
            }
            return;
        }
        if (room.chief == null || !room.chief.m_6084_()) {
            return;
        }
        if (run.round == 1 || run.round % run.period == 1) {
            n3 = run.round / run.period;
            int n6 = n2 = (long)Titan.hp(room.chief) * 2L < (long)Titan.max(room.chief) ? 1 : 0;
            run.shape = (n4 + (n5 == 0 ? 0 : (n5 == 1 ? n3 % 2 : (n5 == 2 ? n2 * 2 : n3))) + Cycle.rank(stage.depth)) % 5;
            run.radius = 4 + (Cycle.theme(Cycle.day()) + n5 + n3) % 3;
            run.trigger = run.round + 5;
            n = (n3 + n5 + Cycle.theme(Cycle.day())) % 4;
            run.x = n < 2 ? (double)Rift.sign(n) : 0.0;
            double d = run.z = n >= 2 ? (double)Rift.sign(n) : 0.0;
            if (run.shape == 3) {
                ServerPlayer serverPlayer = list.get(n3 % list.size());
                run.x = serverPlayer.m_20185_() - (double)room.x - 0.5;
                run.z = serverPlayer.m_20189_() - 0.5;
            }
        }
        if (run.trigger > 0 && run.round <= run.trigger) {
            if (run.shape == 3) {
                serverLevel.m_8767_((ParticleOptions)ParticleTypes.f_123744_, (double)room.x + 0.5 + run.x, 81.0, 0.5 + run.z, 40, 1.0, 0.6, 1.0, 0.01);
            }
            for (ServerPlayer serverPlayer : list) {
                n = Cycle.safe(run.shape, serverPlayer.m_20185_() - (double)room.x - 0.5, serverPlayer.m_20189_() - 0.5, run.x, run.z, run.radius);
                if (run.round < run.trigger) {
                    Isekai.bar(serverPlayer, (n != 0 ? "\u00a7a\u2713 " : "\u00a7e") + Rift.cue(run.shape, run.radius, run.x, run.z) + " \u00b7 " + (run.trigger - run.round) + "s");
                    continue;
                }
                if (n != 0) {
                    run.safeCount.merge(Isekai.id((Entity)serverPlayer), 1, Integer::sum);
                    Rift.effect(serverPlayer, Cycle.theme(Cycle.day()));
                    continue;
                }
                Isekai.fx(serverPlayer, penalty[n4], 4, 0);
                if (n4 != 3) continue;
                Isekai.fx(serverPlayer, "weakness", 4, 0);
            }
        }
    }

    static void finish(ServerPlayer serverPlayer, Isekai.Room room) {
        boolean bl;
        Run run = runs.get(room);
        if (run == null) {
            return;
        }
        UUID uUID = Isekai.id((Entity)serverPlayer);
        Integer n = run.paths.remove(uUID);
        if (n == null || run.stamps.getOrDefault(uUID, 0) < n) {
            return;
        }
        int n2 = n == 1 ? 2 : 4;
        boolean bl2 = bl = run.safeCount.getOrDefault(uUID, 0) > 0 && run.stamps.get(uUID) >= 2;
        if (bl) {
            n2 += 2;
            Eternal.inc(Eternal.data(serverPlayer), "secrets");
        }
        Dawn.give(serverPlayer, n2);
        Realm.msg(serverPlayer, "\u00a7b" + (bl ? "Kho \u1ea9n" : (n == 1 ? "L\u1ed1i v\u1ec1" : "H\u1ea7m s\u00e2u")) + " \u00b7 +" + n2 + " m\u1ea3nh");
    }

    static void wild() {
        for (Frontier.Hunt hunt : Frontier.hunts.values()) {
            int n;
            if (hunt.type < 4 || !hunt.boss.m_6084_()) continue;
            int n2 = Math.floorMod(Cycle.week(Cycle.day()), 4);
            int n3 = n = hunt.boss.m_21223_() * 2.0f <= hunt.boss.m_21233_() ? 2 : 1;
            if (hunt.pulse % 12 != 3) continue;
            hunt.boss.m_6593_((Component)Component.m_237113_((String)("\u00a76" + (hunt.type == 5 ? "Song Nguy\u1ec7t" : "Vua \u0111\u1ed3ng hoang") + " \u00b7 " + Cycle.season[n2] + " " + n)));
            for (UUID uUID : hunt.hits) {
                ServerPlayer serverPlayer = hunt.boss.m_20194_().m_6846_().m_11259_(uUID);
                if (serverPlayer == null || serverPlayer.m_284548_() != hunt.boss.m_9236_() || !(serverPlayer.m_20275_(hunt.boss.m_20185_(), hunt.boss.m_20186_(), hunt.boss.m_20189_()) < 2304.0)) continue;
                if (n == 1) {
                    Rift.effect(serverPlayer, n2);
                    continue;
                }
                if (!(serverPlayer.m_20275_(hunt.boss.m_20185_(), hunt.boss.m_20186_(), hunt.boss.m_20189_()) < 36.0)) continue;
                Isekai.fx(serverPlayer, penalty[n2], 3, 0);
            }
        }
    }

    static class Run {
        int last;
        int round;
        int missing;
        int trigger;
        int shape;
        int radius;
        int period;
        int ward;
        boolean soloStart;
        double x;
        double z;
        int random = ThreadLocalRandom.current().nextInt(4);
        final Map<UUID, Integer> stamps = new HashMap<UUID, Integer>();
        final Map<UUID, Integer> paths = new HashMap<UUID, Integer>();
        final Map<UUID, Integer> safeCount = new HashMap<UUID, Integer>();
        final Map<UUID, Integer> bells = new HashMap<UUID, Integer>();
        final Map<UUID, Integer> notice = new HashMap<UUID, Integer>();
        final Map<UUID, Integer> personal = new HashMap<UUID, Integer>();

        Run() {
        }
    }
}

