/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 */
package vn.isekai;

import java.math.BigInteger;
import net.minecraft.nbt.CompoundTag;
import vn.isekai.Agenda;
import vn.isekai.Journey;
import vn.isekai.Stage;

final class Letters {
    static final String[] AUTHOR = new String[]{"Yui", "Ren", "Sora"};
    static final String[] TITLE = new String[]{"B\u00e1nh m\u00ec cho kh\u00e1ch l\u1ee1 \u0111\u01b0\u1eddng", "N\u1ed3i s\u00fap b\u00ean c\u1eeda s\u1ed5", "B\u1eefa s\u00e1ng c\u1ee7a ng\u01b0\u1eddi g\u00e1c b\u1ebfn", "L\u1ec5 h\u1ed9i b\u00ean hi\u00ean", "D\u1ef1ng c\u1ea7u qua su\u1ed1i", "\u0110\u00e8n trong l\u00f2ng n\u00fai", "Nh\u1eefng \u00f4 c\u1eeda nh\u00ecn ra s\u00f4ng", "G\u00f3c ngh\u1ec9 c\u1ee7a ng\u01b0\u1eddi c\u00e2u c\u00e1", "Ti\u1ebfng chu\u00f4ng tr\u00ean th\u00e1p", "\u0110\u01b0\u1eddng v\u1ec1 qua r\u1eebng t\u1ed1i", "Chi\u1ebfc khi\u00ean n\u1ee9t", "H\u1eb9n nhau \u1edf t\u1ea7ng sau"};
    static final String[] END = new String[]{"Yui \u0111\u1ec3 l\u1ea1i m\u1ed9t \u1ed5 b\u00e1nh n\u00f3ng tr\u00ean gh\u1ebf c\u1ee7a b\u1ea1n.", "M\u1ed9t v\u1ecb kh\u00e1ch vi\u1ebft t\u00ean b\u1ea1n l\u00ean th\u1ef1c \u0111\u01a1n m\u00f9a \u0111\u00f4ng.", "\u0110\u00e8n h\u1ea3i \u0111\u0103ng s\u00e1ng l\u00ean \u0111\u00fang l\u00fac tr\u00e0 v\u1eeba ngu\u1ed9i.", "Trong ti\u1ebfng c\u01b0\u1eddi, ai \u0111\u00f3 g\u1ecdi n\u01a1i n\u00e0y l\u00e0 nh\u00e0.", "Ren kh\u1eafc t\u00ean b\u1ea1n l\u00ean \u0111\u1ea7u c\u1ea7u.", "\u0110\u01b0\u1eddng h\u1ea7m \u0111\u00e3 c\u00f3 \u00e1nh \u0111\u00e8n d\u1eabn l\u1ed1i.", "M\u1ed7i \u00f4 k\u00ednh gi\u1eef l\u1ea1i m\u1ed9t m\u1ea3nh ho\u00e0ng h\u00f4n.", "Ren \u0111\u1ec3 d\u00e0nh cho b\u1ea1n m\u1ed9t ch\u1ed7 c\u1ea1nh b\u1edd s\u00f4ng.", "Chu\u00f4ng \u0111\u1ed3ng ng\u00e2n t\u1edbi t\u1eadn B\u1ebfn Sao.", "Ng\u01b0\u1eddi cu\u1ed1i c\u00f9ng trong \u0111o\u00e0n \u0111\u00e3 v\u1ec1 l\u00e0ng.", "Sora nh\u1eb7t t\u1ea5m khi\u00ean v\u00e0 m\u1ec9m c\u01b0\u1eddi.", "M\u1ed9t b\u1ee9c th\u01b0 m\u1edbi n\u1eb1m ngay b\u00ean c\u1ed5ng th\u00e1p."};
    static final int[][] STEPS = new int[][]{{30, 6, 11, 2, 47, 1}, {0, 4, 37, 3, 1, 1}, {2, 10, 10, 3, 1, 1}, {3, 1, 11, 4, 47, 1}, {7, 12, 14, 24, 56, 6}, {35, 32, 5, 4, 13, 16}, {54, 12, 58, 8, 70, 1}, {7, 10, 57, 1, 0, 4}, {44, 8, 67, 2, 20, 2}, {39, 4, 15, 8, 25, 1}, {24, 3, 44, 10, 21, 1}, {64, 2, 67, 3, 21, 1}};

    Letters() {
    }

    static Task task(CompoundTag compoundTag, int n) {
        int n2 = 4 * n + Math.floorMod(compoundTag.m_128451_("letter" + n), 4);
        int n3 = Math.floorMod(compoundTag.m_128451_("step" + n), 3);
        int[] nArray = STEPS[n2];
        int n4 = nArray[2 * n3 + 1];
        return new Task(n2, n3, Math.max(0, Math.min(n4 - 1, compoundTag.m_128451_("part" + n))), nArray[2 * n3], n4);
    }

    static void hit(Agenda agenda, int n, int n2, Agenda.Notice notice) {
        CompoundTag compoundTag = agenda.root;
        for (int i = 0; i < 3; ++i) {
            Object object;
            int n3;
            int n4 = 4 * i + Math.floorMod(compoundTag.m_128451_("letter" + i), 4);
            if (STEPS[n4][(n3 = Math.floorMod(compoundTag.m_128451_("step" + i), 3)) * 2] != n) continue;
            Task task = Letters.task(compoundTag, i);
            int n5 = Math.min(n2, task.goal - task.value);
            if (n5 <= 0) continue;
            if (task.value + n5 < task.goal) {
                compoundTag.m_128405_("part" + i, task.value + n5);
                continue;
            }
            compoundTag.m_128405_("part" + i, 0);
            compoundTag.m_128405_("step" + i, (n3 + 1) % 3);
            if (n3 < 2) {
                object = Letters.task(compoundTag, i);
                notice.win(AUTHOR[i] + " \u2022 B\u01b0\u1edbc " + (n3 + 2) + "/3 \u2022 " + Agenda.NAME[((Task)object).type] + " \u00d7" + ((Task)object).goal, 40);
                continue;
            }
            compoundTag.m_128405_("letter" + i, (n4 + 1) % 4);
            object = agenda.j;
            ((Journey)object).add("lettersDone" + i, 1);
            ((Journey)object).add("coin", 45);
            ((Journey)object).add("starlight", 20);
            ((Journey)object).add("pearls", 2);
            if (n4 % 4 == 3) {
                ((Journey)object).add("seeds", 2);
            }
            notice.win(END[n4] + " +45 xu, +20 \u00e1nh sao, +2 ng\u1ecdc" + (n4 % 4 == 3 ? ", +2 H\u1ea1t sao" : ""), 220);
        }
    }

    static BigInteger next(Journey journey) {
        return journey.depth().max(BigInteger.valueOf(100L)).divide(BigInteger.valueOf(25L)).add(BigInteger.ONE).multiply(BigInteger.valueOf(25L));
    }

    static boolean milestone(Journey journey, Stage stage) {
        if (stage.n < 125 || stage.local % 25 != 0 || !stage.depth.equals(journey.depth()) || journey.read("lastCommission").compareTo(stage.depth) >= 0) {
            return false;
        }
        journey.save("lastCommission", stage.depth);
        journey.add("coin", 95);
        journey.add("starlight", 40);
        journey.add("seeds", 2);
        return true;
    }

    record Task(int id, int step, int value, int type, int goal) {
    }
}

