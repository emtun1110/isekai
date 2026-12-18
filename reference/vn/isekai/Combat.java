/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 */
package vn.isekai;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import vn.isekai.Artisan;
import vn.isekai.Boss13;
import vn.isekai.CloudDay;
import vn.isekai.Dawn;
import vn.isekai.Eternal;
import vn.isekai.Frontier10;
import vn.isekai.Isekai;
import vn.isekai.MoonFair;
import vn.isekai.Myth;
import vn.isekai.Nova;
import vn.isekai.Readout;
import vn.isekai.Rift;
import vn.isekai.Saga;
import vn.isekai.Shop14;
import vn.isekai.Titan;

final class Combat {
    static final Map<ServerPlayer, Fighter> players = new WeakHashMap<ServerPlayer, Fighter>();
    static final Map<Isekai.Room, Cast> casts = new WeakHashMap<Isekai.Room, Cast>();

    Combat() {
    }

    static Fighter fighter(ServerPlayer serverPlayer2) {
        return players.computeIfAbsent(serverPlayer2, serverPlayer -> new Fighter());
    }

    static Fighter join(ServerPlayer serverPlayer, Isekai.Room room) {
        Fighter fighter = Combat.fighter(serverPlayer);
        if (fighter.session != room) {
            fighter = new Fighter();
            fighter.session = room;
            fighter.room = room.id;
            players.put(serverPlayer, fighter);
        }
        return fighter;
    }

    static int spec(ServerPlayer serverPlayer) {
        return Myth.index(Artisan.role(serverPlayer), Saga.num(serverPlayer, "branch" + Artisan.role(serverPlayer)));
    }

    static int set(ServerPlayer serverPlayer) {
        int n = 0;
        for (ItemStack itemStack : serverPlayer.m_6168_()) {
            if (itemStack == null || itemStack.m_41619_() || Dawn.tier(itemStack) <= 0) continue;
            ++n;
        }
        return n;
    }

    static float amplify(float f, ServerPlayer serverPlayer, Isekai.Room room, LivingEntity livingEntity) {
        if (room == null || f <= 0.0f || !livingEntity.m_19880_().contains("ik_foe") || !livingEntity.m_19880_().contains("ik_room_" + room.id) || !room.party.contains(Isekai.id((Entity)serverPlayer))) {
            return f;
        }
        Fighter fighter = Combat.join(serverPlayer, room);
        long l = System.nanoTime() / 1000000L;
        int n = Combat.spec(serverPlayer);
        int n2 = fighter.step(n >= 0 && n % 3 == 2 ? 2 : 1, l);
        Cast cast = casts.get(room);
        boolean bl = livingEntity == room.chief;
        double d = 1.0 + Nova.power(serverPlayer, fighter, n2) + (n >= 0 && n % 3 == 0 ? 0.045 : 0.0) + (Combat.set(serverPlayer) >= 2 ? 0.025 : 0.0);
        if (bl && cast != null && cast.window > 0) {
            d += 0.2;
        }
        if (n2 > 0) {
            if (bl && fighter.riposte > 0) {
                fighter.riposte = 0;
                d += 0.25;
                Isekai.bar(serverPlayer, "\u00a7bPh\u1ea3n k\u00edch \u2022 +25%");
                Isekai.cmd(serverPlayer, "particle minecraft:sweep_attack ~ ~1 ~ 0.25 0.1 0.25 0 3");
            }
            if (n2 == 5) {
                d += 0.32;
                Isekai.cmd(serverPlayer, "execute at @s run particle minecraft:crit ~ ~1 ~ 0.55 0.5 0.55 0.12 14");
                if (bl && cast != null && cast.armor > 0 && --cast.armor == 0) {
                    cast.window = 5;
                    Isekai.bar(serverPlayer, "\u00a76V\u1ee1 gi\u00e1p \u2022 T\u1ea5n c\u00f4ng trong 5 gi\u00e2y");
                }
            }
            if (n2 == 3 && Saga.num(serverPlayer, "gem") > 0 && Dawn.tier(serverPlayer.m_21205_()) > 0) {
                int n3 = Math.min(3, Saga.num(serverPlayer, "gem"));
                if (n3 == 1) {
                    d += 0.18;
                } else if (n3 == 2) {
                    Isekai.fx(serverPlayer, "resistance", 3, 0);
                } else {
                    Isekai.fx(serverPlayer, "speed", 4, 0);
                }
                Isekai.cmd(serverPlayer, "particle minecraft:" + Myth.ELEMENT[n3 - 1] + " ~ ~1 ~ 0.5 0.6 0.5 0.02 16");
            }
            if (n2 == 4 && Saga.num(serverPlayer, "bond" + Eternal.pet(serverPlayer)) >= 2 && fighter.petCd == 0) {
                Combat.companion(serverPlayer, fighter);
                d += 0.1;
            }
        }
        fighter.damage = Math.max(1, Math.round((float)((double)f * d)));
        fighter.crit = n2 == 5 ? 1 : 0;
        fighter.hitAt = l;
        return (float)((double)f * d);
    }

    static float guard(float f, ServerPlayer serverPlayer) {
        if (f <= 0.0f || Isekai.val((Player)serverPlayer, "inside") == 0) {
            return f;
        }
        int n = Combat.spec(serverPlayer);
        Fighter fighter = Combat.fighter(serverPlayer);
        return f * (float)(1.0 - Nova.defense(serverPlayer, fighter) - (n >= 0 && n % 3 == 1 ? 0.045 : 0.0) - (Combat.set(serverPlayer) >= 4 ? 0.04 : 0.0) - (fighter.guard > 0 ? 0.2 : 0.0));
    }

    static void companion(ServerPlayer serverPlayer, Fighter fighter) {
        int n = Eternal.pet(serverPlayer);
        int n2 = Myth.tier(Saga.num(serverPlayer, "bond" + n));
        if (n2 == 0 || fighter.petCd > 0) {
            return;
        }
        fighter.petCd = 22 - 3 * n2 - Nova.petSpeed(serverPlayer);
        Isekai.fx(serverPlayer, (new String[]{"strength", "resistance", "speed", "absorption", "regeneration", "haste"})[n % 6], 2 + n2, 0);
        Isekai.cmd(serverPlayer, "particle minecraft:" + Myth.ELEMENT[n % 6] + " ~ ~1 ~ 0.4 0.8 0.4 0.03 " + (10 + n2 * 10));
    }

    static void skill(ServerPlayer serverPlayer) {
        Fighter fighter = Combat.fighter(serverPlayer);
        int n = Combat.spec(serverPlayer);
        if (n < 0) {
            return;
        }
        boolean bl = fighter.energy >= 10;
        int n2 = Nova.duration(serverPlayer) + 3 + n / 3 % 3 + (bl ? 4 : 0);
        String string = Myth.EFFECT[n];
        if (string.equals("weakness") || string.equals("slowness") || string.equals("glowing")) {
            Isekai.cmd(serverPlayer, "effect give @e[tag=ik_foe,distance=.." + (bl ? 12 : 7) + "] " + string + " " + n2 + " " + (bl ? 1 : 0) + " true");
        } else {
            Isekai.fx(serverPlayer, string, n2, 0);
        }
        if (bl) {
            fighter.energy = 0;
            fighter.guard = 4;
            Isekai.fx(serverPlayer, "regeneration", 4, 0);
            Isekai.cmd(serverPlayer, "playsound minecraft:block.beacon.activate player @s ~ ~ ~ 0.7 1.4");
        }
        Isekai.cmd(serverPlayer, "particle minecraft:" + Myth.ELEMENT[n % 6] + " ~ ~1 ~ 0.8 0.65 0.8 0.08 " + (bl ? 48 : 18));
        Isekai.bar(serverPlayer, (bl ? "\u00a76TUY\u1ec6T K\u1ef8  " : "\u00a7b") + Myth.ART[n] + " \u00b7 " + n2 + "s");
    }

    static void tick(ServerLevel serverLevel, Isekai.Room room2, List<ServerPlayer> list) {
        Fighter fighter;
        Object object2;
        Rift.pulse(serverLevel, room2, list);
        if (room2.phase < 1 || list.isEmpty()) {
            return;
        }
        Cast cast = casts.computeIfAbsent(room2, room -> new Cast());
        ++cast.age;
        if (cast.age == 1) {
            cast.side = Myth.side(room2.plan.depth);
            for (Object object2 : list) {
                Combat.join(object2, room2);
                cast.route.put(Isekai.id((Entity)object2), Saga.num(object2, "road"));
                cast.guilds.put(Isekai.id((Entity)object2), Frontier10.gid(object2));
                if (room2.training) continue;
                Isekai.bar(object2, "\u00a7b" + Myth.SIDE[cast.side] + " \u00b7 " + Saga.sideTip(cast.side));
            }
        }
        for (Object object2 : list) {
            fighter = Combat.join(object2, room2);
            Shop14.power(object2, fighter, cast, room2.training);
            Nova.pulse(object2, room2, fighter, cast);
            if (fighter.guard > 0) {
                --fighter.guard;
            }
            if (fighter.riposte > 0) {
                --fighter.riposte;
            }
            if (fighter.petCd > 0) {
                --fighter.petCd;
            }
            if (room2.training) continue;
            Saga.trial(object2, room2, cast);
        }
        if (room2.chief == null || !room2.chief.m_6084_() || !room2.plan.bossWave(room2.phase)) {
            cast.left = 0;
            cast.next = cast.age + 2;
            return;
        }
        int n = Myth.phase(Titan.hp(room2.chief), Titan.max(room2.chief));
        if (n != cast.phase) {
            cast.phase = n;
            Boss13.phase(serverLevel, room2, cast, list);
            cast.window = 0;
            cast.armor = Math.min(3, list.size() + n - 1);
            Isekai.at(serverLevel, room2, "function isekai:myth/phase" + n);
            object2 = n == 1 ? "enchanted_hit" : (n == 2 ? "soul_fire_flame" : "flame");
            Isekai.at(serverLevel, room2, "execute at @e[tag=ik_room_" + room2.id + ",tag=ik_foe,limit=4,sort=nearest] run particle minecraft:" + (String)object2 + " ~ ~1 ~ 0.8 1 0.8 0.07 26");
            Isekai.at(serverLevel, room2, "playsound minecraft:block.end_portal_frame.fill hostile @a[distance=..24] ~ ~ ~ 0.7 " + (0.65 + (double)n * 0.23));
        }
        if (cast.window > 0) {
            --cast.window;
        }
        object2 = Rift.runs.get(room2);
        if (room2.eclipse.timer > 0 || object2 != null && object2.trigger > 0 && object2.trigger >= object2.round) {
            if (cast.left > 0) {
                cast.left = 0;
                cast.next = cast.age + 1;
            }
            return;
        }
        if (cast.left == 0 && cast.age >= cast.next) {
            cast.form = Boss13.next(room2, cast);
            ++cast.cycle;
            cast.left = n == 3 ? 3 : 4;
            fighter = list.get((cast.cycle - 1) % list.size());
            cast.a = Math.round(fighter.m_20185_() - (double)room2.x - 0.5);
            cast.b = Math.round(fighter.m_20189_() - 0.5);
            Isekai.at(serverLevel, room2, "playsound minecraft:" + Myth.SOUND[cast.form] + " hostile @a[distance=..24] ~ ~ ~ 0.55 1.25");
        } else if (cast.left > 0) {
            --cast.left;
        } else {
            return;
        }
        int n2 = cast.form;
        String string = n2 == 3 ? "execute positioned ~" + (int)cast.a + " ~ ~" + (int)cast.b + " run " : "";
        Boss13.show(serverLevel, room2, list, cast, string);
        if (cast.left == 0) {
            Boss13.resolve(serverLevel, room2, cast, list);
        }
        if (cast.left == 0) {
            cast.next = cast.age + Boss13.delay(room2, cast);
            Isekai.at(serverLevel, room2, "playsound minecraft:" + Myth.SOUND[n2] + " hostile @a[distance=..24] ~ ~ ~ 0.7 0.7");
        }
        for (ServerPlayer serverPlayer : list) {
            boolean bl = Myth.safe(n2, serverPlayer.m_20185_() - (double)room2.x - 0.5, serverPlayer.m_20189_() - 0.5, cast.a, cast.b);
            Fighter fighter2 = Combat.fighter(serverPlayer);
            if (cast.left > 0) {
                Isekai.bar(serverPlayer, (bl ? "\u00a7aAn to\u00e0n  " : "\u00a7c") + Myth.FORM[n2] + " \u00b7 " + cast.left + "s \u00b7 " + Myth.HINT[n2]);
                continue;
            }
            if (bl) {
                Boss13.success(serverPlayer, room2, fighter2, cast);
                fighter2.riposte = 3;
                fighter2.guard = Math.max(3, fighter2.guard);
                fighter2.energy = Math.min(10, fighter2.energy + 2);
                if (object2 != null) {
                    object2.safeCount.merge(Isekai.id((Entity)serverPlayer), 1, Integer::sum);
                }
                if (n2 % 3 == 0) {
                    Isekai.fx(serverPlayer, "speed", 3, 0);
                }
                Isekai.bar(serverPlayer, "\u00a7aN\u00e9 \u0111\u00fang \u2022 +2 n\u0103ng l\u01b0\u1ee3ng \u2022 Ph\u1ea3n k\u00edch 3s");
                continue;
            }
            if (fighter2.ward > 0) {
                fighter2.ward = 0;
                fighter2.riposte = 3;
                Isekai.bar(serverPlayer, "\u00a7b\u0110\u1ee1 chu\u1ea9n \u2022 Ph\u1ea3n k\u00edch ngay");
                continue;
            }
            String string2 = (new String[]{"weakness", "slowness", "glowing", "slowness", "weakness", "mining_fatigue", "weakness", "slowness", "mining_fatigue", "slowness", "glowing", "weakness"})[n2];
            Isekai.fx(serverPlayer, string2, 2 + n, 0);
            if (n2 == 2 || n2 == 6 || n2 == 10) {
                fighter2.energy = Math.max(0, fighter2.energy - 2);
            }
            if (n2 == 0 || n2 == 3 || n2 == 7 || n2 == 11) {
                Isekai.cmd(serverPlayer, "damage @s " + (n + 1) + " minecraft:magic");
            }
            if (n2 != 1 && n2 != 4 && n2 != 5 && n2 != 8 && n2 != 9) continue;
            fighter2.chain = 0;
        }
    }

    static String wire(String string, ServerPlayer serverPlayer, Isekai.Room room) {
        int n;
        boolean bl;
        Cast cast;
        if (room == null) {
            players.remove(serverPlayer);
        }
        Fighter fighter = room == null ? new Fighter() : Combat.join(serverPlayer, room);
        long l = System.nanoTime() / 1000000L;
        int n2 = (int)Math.ceil(serverPlayer.m_21223_());
        if (fighter.lastHp > 0 && n2 > fighter.lastHp) {
            fighter.heal = n2 - fighter.lastHp;
            fighter.healAt = l;
        }
        fighter.lastHp = n2;
        Cast cast2 = cast = room == null ? null : casts.get(room);
        int n3 = cast == null || cast.left <= 0 ? 0 : (cast.form + 1) * (Myth.safe(cast.form, serverPlayer.m_20185_() - (double)room.x - 0.5, serverPlayer.m_20189_() - 0.5, cast.a, cast.b) ? 1 : -1);
        boolean bl2 = room == null && Frontier10.here(serverPlayer);
        boolean bl3 = bl = room == null && !bl2 && MoonFair.here(serverPlayer);
        int n4 = room != null ? (int)Math.round(serverPlayer.m_20185_() - (double)room.x - 0.5) : (bl ? (int)Math.floor(serverPlayer.m_20185_()) : (n = bl2 ? (int)Math.round(serverPlayer.m_20185_()) : 0));
        int n5 = room != null ? (int)Math.round(serverPlayer.m_20189_() - 0.5) : (bl ? (int)Math.floor(serverPlayer.m_20189_()) : (bl2 ? (int)Math.round(serverPlayer.m_20189_()) : 0));
        int n6 = Saga.num(serverPlayer, "chapter");
        int[] nArray = bl ? Nova.festival(serverPlayer) : new int[5];
        int[] nArray2 = new int[37];
        nArray2[0] = n3;
        nArray2[1] = cast == null ? 0 : cast.left;
        nArray2[2] = room == null ? 0 : fighter.energy;
        int n7 = nArray2[3] = l - fighter.last <= 3200L ? fighter.chain : 0;
        nArray2[4] = l - fighter.hitAt < 1300L ? fighter.damage * (fighter.crit == 1 ? -1 : 1) : 0;
        int n8 = nArray2[5] = l - fighter.healAt < 1500L ? fighter.heal : 0;
        nArray2[6] = cast == null ? 0 : (cast.window > 0 ? -cast.window : cast.armor);
        nArray2[7] = n;
        nArray2[8] = n5;
        nArray2[9] = bl2 ? Frontier10.city(serverPlayer) + 2 : 0;
        nArray2[10] = Saga.num(serverPlayer, "chapter");
        nArray2[11] = Isekai.val((Player)serverPlayer, "race");
        nArray2[12] = Combat.spec(serverPlayer) + 1;
        nArray2[13] = bl ? -1 - (Saga.num(serverPlayer, "stamps") & 7) : (cast == null ? 0 : cast.side + 1);
        nArray2[14] = bl ? CloudDay.signal(serverPlayer) : fighter.petCd;
        nArray2[15] = Saga.num(serverPlayer, "cargo");
        nArray2[16] = Saga.ready(serverPlayer, n6) ? 1 : 0;
        nArray2[17] = nArray[0];
        nArray2[18] = nArray[1];
        nArray2[19] = nArray[2];
        nArray2[20] = nArray[3];
        nArray2[21] = nArray[4];
        nArray2[22] = fighter.stanceCd;
        nArray2[23] = fighter.ward;
        nArray2[24] = fighter.riposte;
        nArray2[25] = cast == null ? 0 : Boss13.family(room.plan.depth) + 1;
        nArray2[26] = cast == null ? 0 : (int)cast.a;
        int n9 = nArray2[27] = cast == null ? 0 : (int)cast.b;
        nArray2[28] = cast == null ? 0 : (cast.success.contains(Isekai.id((Entity)serverPlayer)) ? 2 : 1);
        nArray2[29] = Saga.num(serverPlayer, "light13");
        nArray2[30] = Saga.num(serverPlayer, "trade");
        nArray2[31] = Saga.num(serverPlayer, "stock");
        nArray2[32] = Saga.num(serverPlayer, "boss");
        nArray2[33] = Saga.num(serverPlayer, "visit");
        nArray2[34] = Saga.num(serverPlayer, "foxes");
        nArray2[35] = Saga.num(serverPlayer, "lightFx");
        nArray2[36] = Nova.ready(serverPlayer) ? 1 : 0;
        return Readout.append(string, nArray2);
    }

    static final class Fighter {
        int chain;
        int energy;
        int damage;
        int crit;
        int lastHp;
        int heal;
        int petCd;
        int guard;
        int riposte;
        int room = -1;
        long last;
        long hitAt;
        long healAt;
        Isekai.Room session;
        int stanceCd;
        int ward;
        int link;
        boolean sneaking;

        Fighter() {
        }

        boolean live() {
            return this.session != null && this.session.phase > 0;
        }

        int step(int n, long l) {
            if (l - this.last > 3200L) {
                this.chain = 0;
            }
            if (l - this.last < 220L && this.chain > 0) {
                return 0;
            }
            this.last = l;
            this.chain = this.chain % 5 + 1;
            this.energy = Math.min(10, this.energy + n);
            return this.chain;
        }
    }

    static final class Cast {
        final Map<UUID, Integer> dodges = new HashMap<UUID, Integer>();
        int age;
        int phase;
        int cycle;
        int form = -1;
        int left;
        int next = 3;
        int window;
        int armor;
        int side;
        int task;
        int lastStage;
        double a;
        double b;
        Set<UUID> wayDone = new HashSet<UUID>();
        Set<UUID> success = new HashSet<UUID>();
        Map<UUID, Integer> ticks = new HashMap<UUID, Integer>();
        Map<UUID, String> guilds = new HashMap<UUID, String>();
        Map<UUID, Integer> route = new HashMap<UUID, Integer>();

        Cast() {
        }
    }
}

