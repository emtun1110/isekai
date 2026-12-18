/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import vn.isekai.Combat;
import vn.isekai.Isekai;
import vn.isekai.Myth;

final class Boss13 {
    static final String[] NAME = Myth.FAMILY;
    static final String[] CUE = Myth.TRAIT;
    static final int[] SIGN = new int[]{0, 1, 2, 4, 7, 11};

    Boss13() {
    }

    static int family(BigInteger bigInteger) {
        return bigInteger.equals(BigInteger.valueOf(500L)) ? 5 : bigInteger.divide(BigInteger.valueOf(5L)).subtract(BigInteger.ONE).mod(BigInteger.valueOf(6L)).intValue();
    }

    static int pick(BigInteger bigInteger, int n, int n2) {
        int n3;
        int n4 = Myth.form(bigInteger, n, 0);
        int n5 = Myth.form(bigInteger, n, 1);
        int n6 = SIGN[Boss13.family(bigInteger)];
        if (n6 == n4) {
            n6 = (n6 + 6) % 12;
        }
        return (n3 = Myth.form(bigInteger, n, n2 % 12)) == n5 ? n6 : (n3 == n6 ? n5 : n3);
    }

    static int next(Isekai.Room room, Combat.Cast cast) {
        int n = Boss13.pick(room.plan.depth, cast.phase, cast.cycle);
        if (n == cast.form) {
            n = Boss13.pick(room.plan.depth, cast.phase, cast.cycle + 1);
        }
        return n;
    }

    static void phase(ServerLevel serverLevel, Isekai.Room room, Combat.Cast cast, List<ServerPlayer> list) {
        int n = Boss13.family(room.plan.depth);
        Isekai.at(serverLevel, room, "function isekai:myth/sigil" + n);
        for (ServerPlayer serverPlayer : list) {
            Isekai.bar(serverPlayer, "\u00a76" + NAME[n] + " \u2022 Pha " + cast.phase + " \u2022 " + CUE[n]);
        }
    }

    static void show(ServerLevel serverLevel, Isekai.Room room, List<ServerPlayer> list, Combat.Cast cast, String string) {
        int n = Boss13.family(room.plan.depth);
        Isekai.at(serverLevel, room, string + "function isekai:myth/" + (cast.left == 0 ? "hit" : "cast") + cast.form);
        if (cast.left == 1) {
            Isekai.at(serverLevel, room, "playsound minecraft:block.note_block.bell hostile @a[distance=..24] ~ ~ ~ 0.8 1.8");
        }
        if (cast.left == 2 && n == 3) {
            Isekai.at(serverLevel, room, "function isekai:myth/mirrors");
        }
    }

    static void resolve(ServerLevel serverLevel, Isekai.Room room, Combat.Cast cast, List<ServerPlayer> list) {
        int n = Boss13.family(room.plan.depth);
        if (n == 0 || n == 1) {
            Isekai.at(serverLevel, room, "effect give @e[tag=ik_room_" + room.id + ",tag=ik_foe,distance=..22] " + (n == 0 ? "speed" : "resistance") + " 3 0 true");
        }
        if (n == 4 && cast.window == 0 && cast.phase >= 2) {
            cast.armor = Math.min(3, cast.armor + 1);
        }
        if (n == 5 && cast.phase == 3) {
            Isekai.at(serverLevel, room, "function isekai:myth/crown");
        }
    }

    static void success(ServerPlayer serverPlayer, Isekai.Room room, Combat.Fighter fighter, Combat.Cast cast) {
        int n = Boss13.family(room.plan.depth);
        if (n == 1) {
            Isekai.cmd(serverPlayer, "effect clear @e[tag=ik_room_" + room.id + ",tag=ik_foe,distance=..32] minecraft:resistance");
        }
        if (n == 4 && cast.armor > 0 && --cast.armor == 0) {
            cast.window = 5;
        }
        if (n == 2) {
            fighter.energy = Math.min(10, fighter.energy + 1);
        }
        if (n == 3) {
            Isekai.fx(serverPlayer, "strength", 3, 0);
        }
        if (n == 5) {
            Isekai.fx(serverPlayer, "regeneration", 3, 0);
        }
        if (!room.training) {
            cast.dodges.merge(Isekai.id((Entity)serverPlayer), 1, Integer::sum);
        }
    }

    static int delay(Isekai.Room room, Combat.Cast cast) {
        int n = Boss13.family(room.plan.depth);
        if (cast.cycle % 2 == 1 && (n == 2 || n == 5 && cast.phase >= 2)) {
            return 2;
        }
        return Math.max(4, 9 - cast.phase - (room.plan.depth.mod(BigInteger.valueOf(25L)).signum() == 0 ? 2 : 0));
    }
}

