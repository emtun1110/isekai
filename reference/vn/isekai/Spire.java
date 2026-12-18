/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 */
package vn.isekai;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import vn.isekai.Atlas;
import vn.isekai.Eclipse;
import vn.isekai.Guild;
import vn.isekai.HudLink;
import vn.isekai.Isekai;
import vn.isekai.Journey;
import vn.isekai.Legend;
import vn.isekai.Letters;
import vn.isekai.Retreat;
import vn.isekai.Rules;
import vn.isekai.Stage;
import vn.isekai.Titan;
import vn.isekai.Zones;

final class Spire {
    static final String[] ELITE = new String[]{"", "Khi\u00ean s\u01b0\u01a1ng", "M\u1eaft b\u00e3o", "K\u1ebb b\u00e1m \u0111u\u1ed5i", "Qu\u1ef7 d\u01b0\u1edbi \u0111\u00e8n"};
    static final String[] GIFT = new String[]{"", "H\u1ed3i 4 HP", "Gi\u1ea3m 6s h\u1ed3i chi\u00eau", "H\u1ed3i 4 HP", "Gi\u1ea3m 6s h\u1ed3i chi\u00eau"};
    static final String[] CROWN = new String[]{"", "Nguy\u1ec7t gi\u00e1p", "\u0110\u1ed3ng h\u1ed3 c\u00e1t", "M\u1ea1ch s\u1ed1ng", "Song th\u1ef1c"};
    static final String[] LAW = new String[]{"", "Gi\u1ea3m 20% s\u00e1t th\u01b0\u01a1ng l\u00ean boss cho t\u1edbi khi ph\u00e1 th\u1ebf", "Ph\u00e1 th\u1ebf gi\u1ea3m 8s h\u1ed3i k\u1ef9 n\u0103ng c\u1ea3 \u0111\u1ed9i", "Thi\u1ebfu ng\u01b0\u1eddi \u0111\u00fang v\u1ecb tr\u00ed khi\u1ebfn boss h\u1ed3i 3% HP", "Ph\u00e1 th\u1ebf t\u0103ng s\u00e1t th\u01b0\u01a1ng l\u00ean 50%. Thi\u1ebfu ng\u01b0\u1eddi \u0111\u00fang v\u1ecb tr\u00ed khi\u1ebfn boss t\u0103ng t\u1ed1c"};
    boolean cracked;
    boolean everBroken;
    final Map<UUID, Atlas.Run> runs = new HashMap<UUID, Atlas.Run>();
    int elite;
    int fracture;
    int bossStart = -1;
    int bossTime = -1;
    boolean enraged;
    boolean fell;

    Spire() {
    }

    static int crown(Stage stage) {
        return stage.local % 25 == 0 ? stage.local / 25 : 0;
    }

    double multiplier(Stage stage, boolean bl) {
        if (this.fracture > 0) {
            return Spire.crown(stage) == 4 ? 1.5 : 1.35;
        }
        return !bl && Spire.crown(stage) == 1 && !this.cracked ? 0.8 : 1.0;
    }

    static int variant(Stage stage) {
        return Stage.variant(stage);
    }

    static double counter(int n, double d, boolean bl) {
        if (n == 0) {
            return 1.0;
        }
        boolean bl2 = switch (n) {
            case 1 -> {
                if (d <= 25.0) {
                    yield true;
                }
                yield false;
            }
            case 2 -> {
                if (d >= 25.0) {
                    yield true;
                }
                yield false;
            }
            case 3 -> {
                if (!bl) {
                    yield true;
                }
                yield false;
            }
            default -> bl;
        };
        return bl2 ? 1.35 : 0.75;
    }

    static boolean inside(ServerPlayer serverPlayer, Isekai.Room room) {
        return Eclipse.safe(1, serverPlayer.m_146903_() - room.x, serverPlayer.m_146907_());
    }

    static boolean handle(ServerPlayer serverPlayer, String string) {
        if (!string.equals("thap") && !Isekai.choose(string, "anhtinh", 9)) {
            return false;
        }
        Journey journey = Isekai.book((Player)serverPlayer);
        if (!string.equals("thap")) {
            int n = string.charAt(7) - 49;
            if (Isekai.val((Player)serverPlayer, "inside") != 0 || !Retreat.player(serverPlayer) || !Atlas.select(journey, n / 3, n % 3)) {
                Isekai.say(serverPlayer, "\u00a7e\u00d4 c\u00f2n kh\u00f3a ho\u1eb7c \u0111ang trong th\u00e1p. \u0110\u1ed5i \u1edf ngo\u00e0i th\u00e1p, ch\u1ebf \u0111\u1ed9 sinh t\u1ed3n.");
                return true;
            }
            int n2 = Atlas.active(Atlas.plan(journey), n / 3);
            Isekai.say(serverPlayer, "\u00a7b\u2726 " + Atlas.NAME[n2] + " \u00a7f\u2022 " + Atlas.NOTE[n2]);
            HudLink.sent.remove(Isekai.id((Entity)serverPlayer));
            return true;
        }
        int n = Atlas.plan(journey);
        Stage stage = new Stage(journey.next(), false, false);
        Isekai.say(serverPlayer, "\u00a76\u2726 TINH \u0110\u1ed2 \u2022 T\u1ea7ng m\u1edbi " + Journey.fmt(stage.depth) + " \u2022 " + Rules.REGION[stage.zone] + " \u2022 " + Stage.LAYOUT[stage.layout]);
        Isekai.say(serverPlayer, "\u00a7b" + Atlas.GOAL[Atlas.trial(n)] + " \u00a77\u2022 " + Atlas.marks(n) + "/5 d\u1ea5u \u2022 " + Journey.fmt(journey.read("perfectRuns")) + " ch\u1eb7ng tr\u1ecdn v\u1eb9n");
        if (Spire.variant(stage) > 0) {
            Isekai.say(serverPlayer, "\u00a7d" + ELITE[Spire.variant(stage)] + " \u2022 " + Atlas.COUNTER[Spire.variant(stage)] + " \u00a77\u2022 " + GIFT[Spire.variant(stage)]);
        }
        if (Spire.crown(stage) > 0) {
            Isekai.say(serverPlayer, "\u00a75\u2726 " + CROWN[Spire.crown(stage)] + " \u00a77\u2022 " + LAW[Spire.crown(stage)]);
        }
        if (stage.boss) {
            Isekai.say(serverPlayer, "\u00a76" + (stage.late ? Legend.NAME[Legend.form(stage, stage.waves)] : Zones.boss(stage)) + " \u00a77\u2022 Cu\u1ed3ng n\u1ed9 \u1edf 50% HP");
        }
        for (int i = 0; i < Atlas.rows(n); ++i) {
            int n3 = Atlas.active(n, i);
            Isekai.say(serverPlayer, "\u00a7e" + Atlas.NAME[n3] + " \u00a7f" + Atlas.NOTE[n3]);
        }
        Isekai.say(serverPlayer, "\u00a77Alt + V \u2192 Tinh \u0111\u1ed3 \u2022 \u00d4 m\u1edbi \u1edf b\u01b0\u1edbc 1, 3, 5. \u0110\u1ee7 3 ho\u1eb7c 5 d\u1ea5u nh\u1eadn th\u00eam qu\u00e0 khi th\u1eafng boss.");
        if (Isekai.val((Player)serverPlayer, "inside") == 0) {
            Isekai.btn(serverPlayer, "Solo", "nhanh", "T\u1ed5 \u0111\u1ed9i", "doi", "Luy\u1ec7n boss", "luyen");
        }
        return true;
    }

    void enter(Isekai.Room room, ServerPlayer serverPlayer) {
        Journey journey = Isekai.book((Player)serverPlayer);
        int n = Atlas.plan(journey);
        this.runs.put(Isekai.id((Entity)serverPlayer), new Atlas.Run(n));
        if (!room.training && room.plan.depth.equals(journey.next())) {
            Isekai.say(serverPlayer, "\u00a7b\u2726 D\u1ea5u " + Atlas.marks(n) + "/5 \u00a7f\u2022 " + Atlas.GOAL[Atlas.trial(n)] + " \u00a77\u2022 Th\u01b0\u1edfng th\u00eam, c\u00f3 th\u1ec3 b\u1ecf qua");
            if (Atlas.pos(n) % 2 == 0) {
                Isekai.say(serverPlayer, "\u00a76Tinh \u0111\u1ed3 \u2022 " + Atlas.NAME[Atlas.active(n, Atlas.rows(n) - 1)] + " \u00a77\u2022 Alt + V \u0111\u1ec3 \u0111\u1ed5i ngo\u00e0i th\u00e1p");
            }
        }
    }

    void begin(Isekai.Room room) {
        this.elite = room.phase == 1 ? Spire.variant(room.plan) : 0;
        this.fell = false;
        this.cracked = false;
        this.enraged = false;
        this.fracture = 0;
        if (room.plan.bossWave(room.phase)) {
            this.bossStart = room.seconds;
            this.bossTime = -1;
        }
    }

    void defeated(Isekai.Room room, Set<String> set) {
        if (set.contains("ik_elite") && this.elite != 0) {
            this.fell = true;
        }
        if (set.contains("ik_chief") && this.bossStart >= 0) {
            this.bossTime = room.seconds - this.bossStart;
        }
    }

    void gift(List<ServerPlayer> list) {
        if (!this.fell) {
            return;
        }
        for (ServerPlayer serverPlayer : list) {
            if (Spire.healGift(this.elite)) {
                serverPlayer.m_5634_(4.0f);
            } else {
                Isekai.set((Player)serverPlayer, "cd", Math.max(0, Isekai.val((Player)serverPlayer, "cd") - 6));
            }
            Isekai.bar(serverPlayer, "\u00a7b\u2726 Tinh anh g\u1ee5c ng\u00e3 \u2022 " + GIFT[this.elite]);
        }
        this.elite = 0;
        this.fell = false;
    }

    void tick(ServerLevel serverLevel, Isekai.Room room, List<ServerPlayer> list, boolean bl) {
        int n = Spire.crown(room.plan);
        if (bl && n != 0 && !room.training && room.plan.bossWave(room.phase)) {
            for (ServerPlayer serverPlayer : list) {
                Isekai.say(serverPlayer, "\u00a7d\u2726 " + CROWN[n] + " \u00a7f\u2022 " + LAW[n]);
            }
        }
        if (bl && room.phase > 1) {
            for (ServerPlayer serverPlayer : list) {
                if (!this.runs.get(Isekai.id((Entity)serverPlayer)).has(4)) continue;
                serverPlayer.m_5634_(2.0f);
            }
        }
        if (bl && this.elite != 0) {
            for (ServerPlayer serverPlayer : list) {
                Isekai.say(serverPlayer, "\u00a7d\u2726 " + ELITE[this.elite] + " \u2022 " + Atlas.COUNTER[this.elite] + " \u00a7b\u2022 Th\u01b0\u1edfng c\u1ea3 \u0111\u1ed9i khi h\u1ea1 tinh anh \u2022 " + GIFT[this.elite].toLowerCase(Locale.ROOT));
            }
        }
        if (this.fracture > 0) {
            --this.fracture;
        }
        if (room.chief == null || !room.chief.m_6084_()) {
            return;
        }
        if (!this.enraged && room.chief.m_21223_() <= room.chief.m_21233_() * 0.5f) {
            this.enraged = true;
            Isekai.at(serverLevel, room, "effect give @e[tag=ik_chief,tag=ik_room_" + room.id + ",distance=..30] speed 6 0 true");
            Isekai.at(serverLevel, room, "playsound minecraft:entity.evoker.prepare_attack hostile @a[distance=..25] ~ ~ ~ 0.6 1.3");
            room.eclipse.hasten();
            for (ServerPlayer serverPlayer : list) {
                Isekai.bar(serverPlayer, "\u00a7c\u2726 Cu\u1ed3ng n\u1ed9 \u2022 \u0110\u00f2n \u0111\u00e1nh m\u1ea1nh h\u01a1n");
            }
        }
    }

    static boolean healGift(int n) {
        return n == 1 || n == 3;
    }

    static boolean quorum(int n, int n2) {
        return n2 > 0 && n * 2 >= n2;
    }

    void resolve(Isekai.Room room, List<ServerPlayer> list, int n) {
        int n2 = Spire.crown(room.plan);
        if (!Spire.quorum(n, list.size())) {
            if (n2 == 3) {
                Titan.restore(room.chief, Math.min(room.chief.m_21233_(), room.chief.m_21223_() + 0.03f * room.chief.m_21233_()));
            }
            if (n2 == 4) {
                Isekai.at(list.get(0).m_284548_(), room, "effect give @e[tag=ik_chief,tag=ik_room_" + room.id + ",distance=..30] speed 5 1 true");
            }
            if (n2 >= 3) {
                for (ServerPlayer serverPlayer : list) {
                    Isekai.bar(serverPlayer, n2 == 3 ? "\u00a7dM\u1ea1ch s\u1ed1ng \u2022 Boss h\u1ed3i 3% HP" : "\u00a7dSong th\u1ef1c \u2022 Boss t\u0103ng t\u1ed1c");
                }
            }
            return;
        }
        this.fracture = 6;
        this.everBroken = true;
        this.cracked = true;
        for (ServerPlayer serverPlayer : list) {
            if (n2 == 2) {
                Isekai.set((Player)serverPlayer, "cd", Math.max(0, Isekai.val((Player)serverPlayer, "cd") - 8));
            }
            Isekai.bar(serverPlayer, "\u00a7b\u2726 Ph\u00e1 th\u1ebf " + n + "/" + list.size() + " \u2022 \u0110\u00e1nh boss +" + (n2 == 4 ? 50 : 35) + "% trong 6s");
        }
    }

    int hint(ServerPlayer serverPlayer, Isekai.Room room) {
        if (this.fracture > 0) {
            return (Spire.crown(room.plan) == 4 ? 20 : 4) + this.fracture;
        }
        if (this.elite != 0) {
            return this.elite;
        }
        if (this.enraged && room.chief != null && room.chief.m_6084_()) {
            return 11;
        }
        if (room.training || !room.plan.depth.equals(Isekai.book((Player)serverPlayer).next())) {
            return 0;
        }
        Atlas.Run run = this.runs.get(Isekai.id((Entity)serverPlayer));
        if (run == null) {
            return 0;
        }
        return switch (Atlas.trial(run.map)) {
            case 1 -> {
                if (room.seconds > 130) {
                    yield 0;
                }
                yield 12;
            }
            case 2 -> {
                if (run.hits > 3) {
                    yield 0;
                }
                yield 13 + run.hits;
            }
            case 3 -> {
                if (run.cast) {
                    yield 17;
                }
                yield 18;
            }
            case 4 -> 19;
            default -> room.eclipse.attuned.contains(Isekai.id((Entity)serverPlayer)) ? 17 : 20;
        };
    }

    void award(ServerPlayer serverPlayer, Isekai.Room room, Journey journey) {
        Atlas.Run run = this.runs.get(Isekai.id((Entity)serverPlayer));
        if (run == null) {
            return;
        }
        boolean bl = run.success(room.seconds - 30, (double)serverPlayer.m_21223_() / (double)Math.max(1.0f, serverPlayer.m_21233_()), room.eclipse.attuned.contains(Isekai.id((Entity)serverPlayer)), this.bossTime);
        Atlas.Payout payout = Atlas.settle(journey, run.map, bl);
        if (bl) {
            Guild.hit(serverPlayer, 64);
        }
        if (this.everBroken) {
            Guild.hit(serverPlayer, 66);
        }
        if (Letters.milestone(journey, room.plan)) {
            Isekai.say(serverPlayer, "\u00a76\u2726 \u1ee6y th\u00e1c t\u1ea7ng " + Journey.fmt(room.plan.depth) + " \u2022 +95 xu, +40 \u00e1nh sao, +2 H\u1ea1t sao");
        }
        if (!bl && room.plan.boss && payout.marks() < 3) {
            Isekai.say(serverPlayer, "\u00a77H\u1ebft ch\u1eb7ng \u2022 " + payout.marks() + "/5 d\u1ea5u. Ch\u1eb7ng t\u1edbi b\u1eaft \u0111\u1ea7u t\u1eeb \u0111\u1ea7u.");
        } else if (bl || room.plan.boss) {
            Isekai.say(serverPlayer, "\u00a76\u2726 " + (payout.marks() == 5 ? "Tr\u1ecdn v\u1eb9n" : (room.plan.boss ? "H\u1ebft ch\u1eb7ng" : "D\u1ea5u sao")) + " " + payout.marks() + "/5 \u00a7b+" + payout.stars() + " \u00e1nh sao" + (String)(payout.pearls() > 0 ? " \u2022 +" + payout.pearls() + " Ng\u1ecdc bi\u1ec3n" : "") + (payout.seeds() > 0 ? " \u2022 +1 H\u1ea1t sao" : ""));
        }
        if (Atlas.pos(run.map) % 2 == 1 || room.plan.boss) {
            Isekai.btn(serverPlayer, "\u00d4 Tinh \u0111\u1ed3 m\u1edbi \u2022 Alt + V", "thap");
        }
    }
}

