/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 */
package vn.isekai;

import java.math.BigInteger;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.Boss13;
import vn.isekai.Cycle;
import vn.isekai.Expedition;
import vn.isekai.Isekai;
import vn.isekai.Myth;
import vn.isekai.Rooms;
import vn.isekai.Saga;
import vn.isekai.Stage;

final class Tower {
    Tower() {
    }

    static String sovereign(String string, Isekai.Room room, boolean bl) {
        if (!bl || !string.startsWith("summon minecraft:")) {
            return string;
        }
        int n = string.indexOf(32, 7);
        if (n < 0) {
            return string;
        }
        BigInteger bigInteger = room.plan.depth;
        int n2 = Boss13.family(bigInteger);
        return "summon isekai:sovereign_" + n2 + string.substring(n);
    }

    static int key(Stage stage) {
        return ((Tower.design(stage.depth) * 30 + Myth.theme(stage.depth)) * 8 + Expedition.theme(stage)) * 6 + (stage.late ? Cycle.region(stage.depth) + 1 : 0);
    }

    static void info(ServerPlayer serverPlayer, Stage stage) {
        int n = Myth.theme(stage.depth);
        Isekai.say(serverPlayer, "\u00a7b" + Myth.BIOME[n] + " \u2022 " + Rooms.NAMES[Tower.design(stage.depth)] + " #" + (Tower.design(stage.depth) + 1) + " \u2022 " + stage.waves + " \u0111\u1ee3t");
        Isekai.say(serverPlayer, "\u00a76" + Myth.SIDE[Myth.side(stage.depth)] + " \u2022 " + Saga.sideTip(Myth.side(stage.depth)));
        Isekai.say(serverPlayer, Expedition.LABEL[Expedition.pick(stage, false, 0, 1)] + " \u2022 " + Stage.HINT[stage.condition]);
        if (stage.boss) {
            Isekai.say(serverPlayer, "\u00a7c" + Boss13.NAME[Boss13.family(stage.depth)] + " \u2022 " + Myth.FORM[Myth.form(stage.depth, 1, 0)] + " \u2022 " + Myth.HINT[Myth.form(stage.depth, 1, 0)]);
        }
    }

    static int design(BigInteger bigInteger) {
        return bigInteger.subtract(BigInteger.ONE).mod(BigInteger.valueOf(100L)).intValue();
    }

    static void expand(Expedition.Builder builder) {
        int n = Myth.theme(builder.r.plan.depth);
        int n2 = Tower.design(builder.r.plan.depth);
        String string = Myth.TILE[n];
        String string2 = Myth.TRIM[n];
        String string3 = Myth.GLOW[n % 6];
        String string4 = "light_blue_stained_glass";
        builder.fill(-11, 80, -11, 11, 89, 11, "air");
        builder.fill(-11, 79, -11, 11, 79, 11, string);
        for (int n3 : new int[]{-11, 11}) {
            builder.fill(-11, 79, n3, 11, 79, n3, string2);
            builder.fill(n3, 79, -10, n3, 79, 10, string2);
            builder.fill(-11, 88, n3, 11, 89, n3, string2);
            builder.fill(n3, 88, -10, n3, 89, 10, string2);
        }
        Object object = Rooms.MAPS[n2];
        for (int i = 0; i < 49; ++i) {
            int n4;
            int n3;
            int n5 = i % 7 * 3 - 9;
            n3 = i / 7 * 3 - 9;
            int n6 = ((String)object).charAt(i);
            if (n6 == 46) continue;
            if (n6 == 45 || n6 == 43 || n6 == 126) {
                builder.fill(n5 - 1, 79, n3, n5 + 1, 79, n3, n6 == 126 ? "lapis_block" : string2);
            }
            if (n6 == 124 || n6 == 43 || n6 == 126) {
                builder.fill(n5, 79, n3 - 1, n5, 79, n3 + 1, string2);
            }
            if (n6 == 126) {
                builder.fill(n5, 79, n3, n5, 79, n3, string3);
            }
            if (n6 == 45 || n6 == 124 || n6 == 43 || n6 == 126) continue;
            boolean bl = Math.abs(n5) == 9 || Math.abs(n3) == 9;
            int n7 = n5 + n5 / 9;
            int n8 = n3 + n3 / 9;
            if (n6 == 72 || n6 == 73 || n6 == 35 || n6 == 84) {
                n4 = n6 == 73 ? 84 : (n6 == 35 ? 85 : (n6 == 72 ? 86 : 87));
                builder.fill(n7, bl ? 80 : n4, n8, n7, 89, n8, string2);
                builder.fill(n7 - 1, n4, n8 - 1, n7 + 1, n4, n8 + 1, string);
                if (bl) {
                    builder.fill(n7, 81, n8, n7, 82, n8, string3);
                }
                if (n6 == 35 || n6 == 72) {
                    builder.fill(n7 - 1, n4 + 1, n8, n7 + 1, 89, n8, string2);
                }
                if (n6 == 84 || n6 == 72) {
                    builder.fill(n7, n4 + 1, n8 - 1, n7, 89, n8 + 1, string2);
                }
                builder.fill(n7, n4, n8, n7, n4, n8, string3);
                builder.fill(n5, 79, n3, n5, 79, n3, string2);
                continue;
            }
            if (n6 == 65) {
                builder.fill(n5 - 1, 85, n3, n5 - 1, 88, n3, string2);
                builder.fill(n5 + 1, 85, n3, n5 + 1, 88, n3, string2);
                builder.fill(n5 - 1, 88, n3 - 1, n5 + 1, 89, n3 + 1, string);
                builder.fill(n5, 87, n3, n5, 87, n3, string3);
                builder.fill(n5 - 1, 79, n3, n5 + 1, 79, n3, string3);
                continue;
            }
            if (n6 == 79 || n6 == 88) {
                for (int n9 : new int[]{-1, 1}) {
                    builder.fill(n5 + n9, 86, n3 - 1, n5 + n9, 87, n3 + 1, string2);
                    builder.fill(n5, 86, n3 + n9, n5, 87, n3 + n9, string3);
                    builder.fill(n5 + n9, 79, n3 - 1, n5 + n9, 79, n3 + 1, string2);
                    if (n6 != 88) continue;
                    builder.fill(n5 + n9, 84, n3 + n9, n5 + n9, 85, n3 + n9, string3);
                }
                builder.fill(n5, 88, n3, n5, 89, n3, string4);
                builder.fill(n5, 79, n3, n5, 79, n3, string3);
                continue;
            }
            n4 = n6 == 42 ? 87 : (n6 == 68 ? 85 : 86);
            builder.fill(n5, n4 + 1, n3, n5, 89, n3, "chain");
            if (n6 == 68 || n6 == 42) {
                builder.fill(n5 - 1, n4, n3, n5 + 1, n4, n3, string4);
                builder.fill(n5, n4, n3 - 1, n5, n4, n3 + 1, string4);
                builder.fill(n5, n4 - 1, n3, n5, n4 - 1, n3, string2);
                builder.fill(n5, 79, n3 - 1, n5, 79, n3 + 1, string2);
            }
            builder.fill(n5, n4, n3, n5, n4, n3, string3);
            builder.fill(n5, 79, n3, n5, 79, n3, string3);
        }
        builder.fill(-1, 79, -1, 1, 79, 1, string2);
        for (int n6 : new int[]{-5, 5}) {
            builder.fill(n6, 79, 0, n6, 79, 0, string3);
            builder.fill(0, 79, n6, 0, 79, n6, string3);
        }
        builder.fill(0, 79, 0, 0, 79, 0, Isekai.FLOOR[builder.r.plan.zone]);
    }
}

