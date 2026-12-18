/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 */
package vn.isekai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import vn.isekai.Chime;
import vn.isekai.Constellation;
import vn.isekai.Dawn;
import vn.isekai.Echo;
import vn.isekai.Isekai;
import vn.isekai.Realm;
import vn.isekai.Rift;
import vn.isekai.Titan;

final class Routes {
    static final String[] NAMES = new String[]{"Nguy\u1ec7t tri\u1ec1u", "B\u00e3o tinh v\u00e2n", "S\u01b0\u01a1ng \u0111\u00eam", "Tr\u0103ng \u0111\u00f4i"};
    static final String[] CHALLENGE = new String[]{"Ph\u1ea3n k\u00edch 2 l\u1ea7n", "N\u00e9 3 chi\u00eau", "H\u1ea1 boss trong 120 gi\u00e2y t\u1eeb khi xu\u1ea5t hi\u1ec7n", "Gi\u1eef \u00edt nh\u1ea5t 60% HP l\u00fac h\u1ea1 boss"};
    static final String[] TITLE = new String[]{"L\u1eef kh\u00e1ch", "Ch\u1ee7 nh\u00e2n tinh th\u00fa", "Ng\u01b0\u1eddi gi\u1eef c\u1ed5 v\u1eadt", "Kho b\u00e1u s\u1ed1ng", "B\u1eadc th\u1ea7y b\u1ed9 ngh\u1ec1", "Ngh\u1ec7 nh\u00e2n", "Kh\u00e1ch h\u1ed9i hoa", "Ng\u01b0\u1eddi m\u1edf \u0111\u01b0\u1eddng", "Song tinh", "K\u1ebb ph\u00e1 phong \u1ea5n", "Th\u1ee3 s\u0103n ngo\u1ea1i gi\u1edbi", "H\u1ed9 v\u1ec7 l\u00e0ng", "Vua b\u1ed1n m\u00f9a"};
    static final Map<Isekai.Room, Raid> raids = new WeakHashMap<Isekai.Room, Raid>();
    static final Map<LivingEntity, Raid> active = new WeakHashMap<LivingEntity, Raid>();

    Routes() {
    }

    static int season() {
        return Math.floorDiv(Constellation.week(), 4);
    }

    static int mode() {
        return Math.floorMod(Routes.season(), 4);
    }

    static String seasonName() {
        return NAMES[Routes.mode()] + " \u2022 tu\u1ea7n " + (1 + Math.floorMod(Constellation.week(), 4)) + "/4";
    }

    static void unlock(ServerPlayer serverPlayer, int n) {
        int n2 = Isekai.val((Player)serverPlayer, "v7medals");
        if ((n2 & 1 << n) == 0) {
            Isekai.set((Player)serverPlayer, "v7medals", n2 | 1 << n);
            Dawn.record(serverPlayer, "Danh hi\u1ec7u \u2022 " + TITLE[n]);
            Isekai.bar(serverPlayer, "\u00a76\u2726 " + TITLE[n]);
        }
    }

    static String badge(ServerPlayer serverPlayer) {
        int n = Isekai.val((Player)serverPlayer, "v7badge");
        return TITLE[n > 0 && n < TITLE.length ? n : 0];
    }

    static void begin(Isekai.Room room) {
        ServerPlayer serverPlayer;
        if (room.training || room.chief == null || !room.plan.boss) {
            return;
        }
        Raid raid = new Raid(room);
        raids.put(room, raid);
        active.put(room.chief, raid);
        MinecraftServer minecraftServer = room.chief.m_20194_();
        if (minecraftServer == null) {
            return;
        }
        raid.paired = raid.start.size() >= 2 && room.plan.n >= 30;
        for (UUID uUID : raid.start) {
            serverPlayer = minecraftServer.m_6846_().m_11259_(uUID);
            if (serverPlayer != null && Isekai.val((Player)serverPlayer, "v7duo") == 1) continue;
            raid.paired = false;
        }
        if (raid.secret) {
            room.chief.m_6593_((Component)Component.m_237113_((String)"\u00a75D\u1ea1 V\u01b0\u01a1ng \u2022 K\u1ebb tr\u1ed9m sao"));
        }
        for (UUID uUID : raid.start) {
            serverPlayer = minecraftServer.m_6846_().m_11259_(uUID);
            if (serverPlayer == null) continue;
            if (raid.secret) {
                Isekai.title(serverPlayer, "\u00a75D\u1ea1 V\u01b0\u01a1ng \u2022 N\u00e9 \u0111\u1ec3 ph\u00e1 \u1ea5n");
            }
            if (!raid.paired) continue;
            Isekai.bar(serverPlayer, "\u00a7bSong th\u00e0nh \u2022 Chia hai n\u1eeda \u0110\u00f4ng / T\u00e2y khi chu\u00f4ng reo");
        }
    }

    static void counter(LivingEntity livingEntity, ServerPlayer serverPlayer) {
        Raid raid = active.get(livingEntity);
        if (raid != null) {
            int[] nArray = raid.points(serverPlayer);
            nArray[0] = nArray[0] + 1;
        }
    }

    static void dodge(Isekai.Room room, ServerPlayer serverPlayer) {
        Raid raid = raids.get(room);
        if (raid != null) {
            int[] nArray = raid.points(serverPlayer);
            nArray[1] = nArray[1] + 1;
        }
    }

    static boolean together(Isekai.Room room, Raid raid, List<ServerPlayer> list) {
        boolean bl = false;
        boolean bl2 = false;
        HashSet<UUID> hashSet = new HashSet<UUID>();
        for (ServerPlayer serverPlayer : list) {
            double d;
            if (!serverPlayer.m_6084_() || !room.party.contains(Isekai.id((Entity)serverPlayer)) || !raid.start.contains(Isekai.id((Entity)serverPlayer)) || !(Math.abs(d = serverPlayer.m_20185_() - (double)room.x - 0.5) >= 2.0)) continue;
            if (d < 0.0) {
                bl2 = true;
            } else {
                bl = true;
            }
            hashSet.add(Isekai.id((Entity)serverPlayer));
        }
        if (bl && bl2) {
            raid.linked.addAll(hashSet);
            return true;
        }
        return false;
    }

    static void beat(Isekai.Room room, List<ServerPlayer> list, Titan.Life life) {
        Raid raid = raids.get(room);
        if (raid == null || life.hp <= 0) {
            return;
        }
        ++raid.seconds;
        if (life.lock > 0) {
            return;
        }
        if (raid.paired && raid.success < 2) {
            int n = raid.seconds % 20;
            if (n == 4 || n == 5) {
                for (Object object : list) {
                    Isekai.bar(object, "\u00a7bSong th\u00e0nh \u2022 Hai ng\u01b0\u1eddi c\u00e1ch t\u00e2m \u22652 \u00f4 v\u1ec1 \u0110\u00f4ng v\u00e0 T\u00e2y \u2022 " + (10 - n) + "s");
                    if (n != 4) continue;
                    Chime.sound(object, "block.bell.use", 1.3f);
                }
            }
            if (n == 10 && Routes.together(room, raid, list)) {
                ++raid.success;
                for (Object object : list) {
                    Isekai.fx(object, "regeneration", 4, 0);
                    Isekai.bar(object, "\u00a7aSong th\u00e0nh \u2022 M\u1edf kh\u00f3a " + raid.success + "/2");
                }
            }
        }
        if (raid.secret && raid.seconds % 18 == 0) {
            for (ServerPlayer serverPlayer : list) {
                Object object;
                if (!room.party.contains(Isekai.id((Entity)serverPlayer)) || !serverPlayer.m_6084_()) continue;
                object = raid.points(serverPlayer);
                if (object[1] == false) {
                    Isekai.fx(serverPlayer, "weakness", 4, 0);
                    Isekai.bar(serverPlayer, "\u00a75D\u1ea1 \u1ea5n \u2022 N\u00e9 m\u1ed9t chi\u00eau \u0111\u1ec3 gi\u1ea3i \u1ea5n");
                    continue;
                }
                if (object[0] <= 0) continue;
                Isekai.fx(serverPlayer, "speed", 4, 0);
            }
            if (life.phase >= 2 && !list.isEmpty()) {
                Echo.spawn((ServerLevel)room.chief.m_9236_(), room, list.get(0));
            }
        }
    }

    static CompoundTag board(Realm realm) {
        int n = Routes.season();
        CompoundTag compoundTag = Realm.child(realm.root, "rank");
        if (Realm.get(compoundTag, "season") != n) {
            compoundTag = new CompoundTag();
            Realm.put(compoundTag, "season", n);
            realm.root.m_128365_("rank", (Tag)compoundTag);
            realm.m_77762_();
        }
        return compoundTag;
    }

    static boolean meets(int n, int[] nArray, int n2, float f) {
        return switch (n) {
            case 0 -> {
                if (nArray[0] >= 2) {
                    yield true;
                }
                yield false;
            }
            case 1 -> {
                if (nArray[1] >= 3) {
                    yield true;
                }
                yield false;
            }
            case 2 -> {
                if (n2 > 0 && n2 <= 120) {
                    yield true;
                }
                yield false;
            }
            default -> f >= 0.6f;
        };
    }

    static void post(CompoundTag compoundTag, String string, String string2, int n) {
        CompoundTag compoundTag2 = Realm.child(compoundTag, string);
        Realm.put(compoundTag2, "name", string2);
        Realm.put(compoundTag2, "score", Constellation.addCap(Realm.get(compoundTag2, "score"), n));
    }

    static void finish(ServerPlayer serverPlayer, Isekai.Room room) {
        boolean bl;
        if (room.training || !room.plan.boss || !Isekai.book((Player)serverPlayer).depth().equals(room.plan.depth)) {
            return;
        }
        Raid raid = raids.get(room);
        if (raid == null || !raid.start.contains(Isekai.id((Entity)serverPlayer)) || !raid.paid.add(Isekai.id((Entity)serverPlayer))) {
            return;
        }
        if (Isekai.book((Player)serverPlayer).read("v7highest").compareTo(room.plan.depth) >= 0) {
            return;
        }
        Isekai.book((Player)serverPlayer).save("v7highest", room.plan.depth);
        int n = 10 + Math.min(10, room.plan.n / 50) + (room.plan.risk ? 4 : 0);
        boolean bl2 = Routes.meets(Routes.mode(), raid.points(serverPlayer), raid.seconds, serverPlayer.m_21223_() / serverPlayer.m_21233_()) && Routes.season() == raid.season;
        int n2 = 0;
        if (bl2) {
            n2 += 2;
            n += 5;
        }
        if (raid.secret) {
            n += 10;
            n2 += 5;
            Routes.unlock(serverPlayer, 9);
        }
        boolean bl3 = bl = raid.paired && raid.success >= 2 && raid.linked.contains(Isekai.id((Entity)serverPlayer)) && room.finishers >= 2;
        if (bl) {
            n2 += 4;
            n += 6;
            Routes.unlock(serverPlayer, 8);
        }
        Realm realm = Realm.of(serverPlayer);
        CompoundTag compoundTag = Routes.board(realm);
        CompoundTag compoundTag2 = Realm.child(compoundTag, "solo");
        int n3 = Realm.get(compoundTag2.m_128469_(Realm.uid(serverPlayer)), "score");
        Routes.post(compoundTag2, Realm.uid(serverPlayer), Realm.name(serverPlayer), n);
        if (!raid.scored && room.finishers >= 2 && Rift.finishers(room).size() >= 2) {
            ArrayList<String> arrayList = new ArrayList<String>();
            ArrayList arrayList2 = new ArrayList();
            for (UUID uUID : Rift.finishers(room)) {
                ServerPlayer serverPlayer2 = serverPlayer.m_20194_().m_6846_().m_11259_(uUID);
                if (serverPlayer2 == null || !serverPlayer2.m_6084_() || !raid.start.contains(uUID)) continue;
                arrayList.add(uUID.toString());
                arrayList2.add(Realm.name(serverPlayer2));
            }
            if (arrayList.size() >= 2) {
                Collections.sort(arrayList);
                Collections.sort(arrayList2);
                Routes.post(Realm.child(compoundTag, "team"), String.join((CharSequence)"_", arrayList), String.join((CharSequence)" + ", arrayList2), 10 + Math.min(10, room.plan.n / 50) + (raid.success >= 2 ? 6 : 0));
                raid.scored = true;
            }
        }
        realm.m_77762_();
        int n4 = Realm.get(compoundTag2.m_128469_(Realm.uid(serverPlayer)), "score");
        for (Object object : (ArrayList)new int[]{50, 150, 350, 700}) {
            if (n3 >= object || n4 < object) continue;
            Constellation.grant(serverPlayer, 1);
            n2 += 5;
            if (object == 50) {
                Routes.unlock(serverPlayer, 7);
            }
            if (object != 700) continue;
            Routes.unlock(serverPlayer, 12);
        }
        Dawn.give(serverPlayer, n2);
        Dawn.record(serverPlayer, "M\u00f9a \u2022 " + n4 + " \u0111i\u1ec3m \u2022 +" + n2 + " m\u1ea3nh");
        Isekai.bar(serverPlayer, "\u00a7b" + Routes.badge(serverPlayer) + " \u2022 M\u00f9a +" + n + " \u0111i\u1ec3m \u2022 +" + n2 + " m\u1ea3nh");
    }

    static void top(ServerPlayer serverPlayer, CompoundTag compoundTag, String string2) {
        Realm.msg(serverPlayer, "\u00a76" + string2);
        ArrayList<String> arrayList = new ArrayList<String>(compoundTag.m_128431_());
        Collections.sort(arrayList);
        arrayList.sort(Comparator.comparingInt(string -> Realm.get(compoundTag.m_128469_(string), "score")).reversed());
        for (int i = 0; i < Math.min(5, arrayList.size()); ++i) {
            CompoundTag compoundTag2 = compoundTag.m_128469_((String)arrayList.get(i));
            Realm.msg(serverPlayer, i + 1 + ". " + Realm.str(compoundTag2, "name") + " \u2022 " + Realm.get(compoundTag2, "score"));
        }
        if (arrayList.isEmpty()) {
            Realm.msg(serverPlayer, "H\u00e3y h\u1ea1 m\u1ed9t boss m\u1edbi.");
        }
    }

    static void menu(ServerPlayer serverPlayer, String string, boolean bl) {
        CompoundTag compoundTag = Routes.board(Realm.of(serverPlayer));
        if (string.equals("zrtop")) {
            Routes.top(serverPlayer, Realm.child(compoundTag, "solo"), "C\u00e1 nh\u00e2n");
            Routes.top(serverPlayer, Realm.child(compoundTag, "team"), "T\u1ed5 \u0111\u1ed9i");
            Isekai.btn(serverPlayer, "Th\u00e1p m\u00f9a", "zr");
        } else if (string.startsWith("zrbadge")) {
            int n;
            if (string.matches("zrbadge([0-9]|1[0-2])") && ((n = Integer.parseInt(string.substring(7))) == 0 || (Isekai.val((Player)serverPlayer, "v7medals") & 1 << n) != 0)) {
                Isekai.set((Player)serverPlayer, "v7badge", n);
            }
            Realm.msg(serverPlayer, "\u00a76" + Routes.badge(serverPlayer) + " \u2022 Th\u00e0nh t\u1ef1u b\u00ed m\u1eadt " + Integer.bitCount(Isekai.val((Player)serverPlayer, "v7medals")) + "/12");
            for (n = 0; n < TITLE.length; ++n) {
                if (n != 0 && (Isekai.val((Player)serverPlayer, "v7medals") & 1 << n) == 0) continue;
                Isekai.btn(serverPlayer, TITLE[n], "zrbadge" + n);
            }
        } else {
            if (string.equals("zrduo")) {
                Isekai.set((Player)serverPlayer, "v7duo", 1 - Isekai.val((Player)serverPlayer, "v7duo"));
            }
            Realm.msg(serverPlayer, "\u00a76" + Routes.seasonName() + " \u2022 " + Realm.get(Realm.child(compoundTag, "solo").m_128469_(Realm.uid(serverPlayer)), "score") + " \u0111i\u1ec3m");
            Realm.msg(serverPlayer, "Boss m\u1edbi \u2022 " + CHALLENGE[Routes.mode()] + " \u0111\u1ec3 th\u00eam 5 \u0111i\u1ec3m v\u00e0 2 m\u1ea3nh.");
            Realm.msg(serverPlayer, "M\u1ed1c 50 / 150 / 350 / 700 \u2022 1 v\u00e9 v\u00e0 5 m\u1ea3nh m\u1ed7i m\u1ed1c.");
            Realm.msg(serverPlayer, "Song th\u00e0nh \u2022 T\u1eeb boss 30, c\u1ea3 \u0111\u1ed9i b\u1eadt tr\u01b0\u1edbc khi v\u00e0o. Chia hai b\u00ean khi chu\u00f4ng reo, th\u00e0nh c\u00f4ng hai l\u1ea7n.");
            Realm.msg(serverPlayer, "D\u1ea1 V\u01b0\u01a1ng \u2022 T\u1eeb 525, ch\u1ecdn Li\u1ec1u l\u0129nh t\u1ea1i m\u1ed1c chia h\u1ebft cho 25.");
            Isekai.btn(serverPlayer, "Song th\u00e0nh \u2022 " + (Isekai.val((Player)serverPlayer, "v7duo") == 1 ? "B\u1eacT" : "T\u1eaeT"), "zrduo", "X\u1ebfp h\u1ea1ng", "zrtop", "Danh hi\u1ec7u", "zrbadge");
        }
        Realm.nav(serverPlayer);
    }

    static final class Raid {
        final boolean secret;
        final int season;
        final Set<UUID> start;
        final Map<UUID, int[]> stats = new HashMap<UUID, int[]>();
        final Set<UUID> paid = new HashSet<UUID>();
        final Set<UUID> linked = new HashSet<UUID>();
        int seconds;
        int success;
        boolean paired;
        boolean scored;

        Raid(Isekai.Room room) {
            this.secret = room.plan.late && room.plan.risk && room.plan.local % 25 == 0;
            this.start = new HashSet<UUID>(room.party);
            this.season = Routes.season();
        }

        int[] points(ServerPlayer serverPlayer) {
            return this.stats.computeIfAbsent(Isekai.id((Entity)serverPlayer), uUID -> new int[2]);
        }
    }
}

