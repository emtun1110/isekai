/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 */
package vn.isekai;

import net.minecraft.nbt.CompoundTag;
import vn.isekai.Cycle;
import vn.isekai.Realm;

final class Chart {
    static final int FLOOR = 6;
    static final int PAIRS = 7;
    static final int FAST = 8;
    static final int SIGNAL = 9;
    static final int LAMP = 10;
    static final int[] counts = new int[]{1, 2, 3, 5, 2, 1, 2, 1, 1, 1, 1};
    static final String[] jobs = new String[]{"H\u1ea1 boss t\u1ea7ng m\u1edbi", "Thu \u0111\u00e0o", "B\u00e1n l\u00f4 n\u00f4ng s\u1ea3n", "C\u00e2u \u0111\u01b0\u1ee3c c\u00e1", "Giao \u0111\u01a1n", "Nh\u1eadn th\u01b0\u1edfng d\u00e3 ngo\u1ea1i", "Qua t\u1ea7ng m\u1edbi", "T\u1ea7ng m\u1edbi c\u00f9ng \u0111\u1ed9i", "T\u1ea7ng m\u1edbi trong 90 gi\u00e2y", "B\u1eaft hai t\u00edn hi\u1ec7u r\u1ed3i th\u1eafng t\u1ea7ng m\u1edbi", "Gi\u1ea3i b\u1ea3ng \u0111\u00e8n"};
    static final String[] land = new String[]{"V\u1ecbnh G\u1ed1m", "R\u1eebng Chu\u00f4ng", "B\u1ebfn C\u00e1 Bay", "Th\u00e0nh Mu\u1ed1i", "\u0110\u1ea3o Sao Ch\u00ecm", "M\u0169i B\u00ecnh Minh"};
    static final String[] wind = new String[]{"N\u1ed3m", "S\u01b0\u01a1ng", "Tri\u1ec1u", "Gi\u00f4ng"};
    static final String[] tale = new String[]{"Nh\u1eefng m\u00e1i ng\u00f3i n\u1ee9t h\u1ee9ng t\u1eebng gi\u1ecdt m\u01b0a \u0111\u1ea7u m\u00f9a. X\u00f3m ch\u00e0i c\u1ea7n m\u1ed9t l\u00f2 nung m\u1edbi.", "Chu\u00f4ng trong t\u00e1n c\u00e2y ch\u1ec9 ng\u00e2n khi c\u00f3 ng\u01b0\u1eddi \u0111i l\u1ea1c. \u0110\u00eam nay c\u1ea3 khu r\u1eebng \u0111\u1ed5 chu\u00f4ng.", "\u0110\u00e0n c\u00e1 r\u1eddi m\u1eb7t n\u01b0\u1edbc, mang theo nh\u1eefng l\u00e1 th\u01b0 \u01b0\u1edbt. Tr\u00ean b\u1ebfn c\u00f3 m\u1ed9t h\u00f2m th\u01b0 r\u1ed7ng.", "Ng\u01b0\u1eddi g\u00e1c c\u1ed5ng \u0111ang v\u00e1 \u0111\u00ea b\u1eb1ng mu\u1ed1i. M\u1ed7i con s\u00f3ng l\u1ea1i x\u00f3a \u0111i m\u1ed9t ph\u1ea7n t\u01b0\u1eddng th\u00e0nh.", "M\u1ed9t v\u00ec sao n\u1eb1m d\u01b0\u1edbi \u0111\u00e1y gi\u1ebfng. B\u00f3ng n\u00f3 tr\u00ean m\u1eb7t n\u01b0\u1edbc v\u1eabn \u0111i theo tr\u1eddi \u0111\u00eam.", "\u0110\u00e8n b\u1edd \u0111\u00e3 t\u1eaft. Ngo\u00e0i kh\u01a1i, s\u00e1u c\u00e1nh bu\u1ed3m \u0111ang d\u00f2 \u0111\u01b0\u1eddng b\u1eb1ng m\u1ed9t que di\u00eam."};
    static final String[] cards = new String[]{"M\u00e1i nh\u00e0 \u0111\u1ecf \u2022 Tr\u1ebb con in d\u1ea5u tay l\u00ean vi\u00ean ng\u00f3i cu\u1ed1i. C\u01a1n m\u01b0a sau kh\u00f4ng c\u00f2n l\u00e0m c\u1ea3 l\u00e0ng th\u1ee9c gi\u1ea5c.", "L\u1eeda ngo\u00e0i kh\u01a1i \u2022 B\u1ea1n \u0111\u01b0a l\u00f2 nung l\u00ean m\u0169i \u0111\u00e1. M\u1ebb g\u1ed1m \u0111\u1ea7u ti\u00ean d\u1eabn ba con thuy\u1ec1n qua s\u01b0\u01a1ng.", "V\u01b0\u1eddn gi\u00f3 \u2022 B\u1ea1n treo chu\u00f4ng th\u1ea5p xu\u1ed1ng. Gi\u1edd ai c\u0169ng c\u00f3 th\u1ec3 rung m\u1ed9t ti\u1ebfng b\u00e1o m\u00ecnh \u0111\u00e3 v\u1ec1.", "Ti\u1ebfng v\u1ecdng \u2022 B\u1ea1n theo h\u1ed3i chu\u00f4ng nh\u1ecf nh\u1ea5t \u0111\u1ebfn hang \u0111\u00e1. \u0110o\u00e0n l\u1eef kh\u00e1ch b\u01b0\u1edbc ra c\u00f9ng \u00e1nh ban mai.", "Th\u01b0 nh\u00e0 \u2022 M\u1ed7i l\u00e1 th\u01b0 \u0111\u01b0\u1ee3c hong b\u1eb1ng h\u01a1i b\u1ebfp. C\u1ea3 b\u1ebfn t\u00e0u \u0103n t\u1ed1i mu\u1ed9n \u0111\u1ec3 nghe \u0111\u1ecdc th\u01b0.", "C\u00e1nh b\u1ea1c \u2022 B\u1ea1n \u0111u\u1ed5i theo con c\u00e1 cu\u1ed1i \u0111\u00e0n. L\u00e1 th\u01b0 trong mi\u1ec7ng n\u00f3 mang \u0111\u1ecba ch\u1ec9 c\u1ee7a ch\u00ednh b\u1ea1n.", "V\u01b0\u1eddn m\u1eb7n \u2022 D\u01b0\u1edbi ch\u00e2n \u0111\u00ea m\u1ecdc h\u00e0ng c\u00e2y ch\u1ecbu m\u1eb7n. Ng\u01b0\u1eddi g\u00e1c c\u1ed5ng \u0111\u1ed5i c\u00e2y gi\u00e1o l\u1ea5y chi\u1ebfc b\u00ecnh t\u01b0\u1edbi.", "C\u1eeda bi\u1ec3n \u2022 B\u1ea1n m\u1edf m\u1ed9t l\u1ed1i cho tri\u1ec1u \u0111i qua. L\u1ea7n \u0111\u1ea7u ti\u00ean thuy\u1ec1n \u0111\u00e1nh c\u00e1 c\u1eadp b\u1ebfn ngay gi\u1eefa ch\u1ee3.", "Tr\u1eddi d\u01b0\u1edbi gi\u1ebfng \u2022 B\u1ea1n t\u1eb7ng m\u1ed7i nh\u00e0 m\u1ed9t g\u01b0\u01a1ng nh\u1ecf. Khi m\u00e0n \u0111\u00eam bu\u00f4ng xu\u1ed1ng, c\u1ea3 \u0111\u1ea3o th\u00e0nh d\u1ea3i ng\u00e2n h\u00e0.", "D\u00e2y neo \u2022 B\u1ea1n th\u1ea3 d\u00e2y xu\u1ed1ng gi\u1ebfng. L\u00fac k\u00e9o l\u00ean, m\u1ed9t ch\u00f2m sao m\u1edbi hi\u1ec7n ra tr\u00ean tr\u1eddi.", "S\u00e1u b\u1ebfp l\u1eeda \u2022 M\u1ed7i nh\u00e0 nh\u00f3m m\u1ed9t ng\u1ecdn l\u1eeda b\u00ean b\u1edd. S\u00e1u c\u00e1nh bu\u1ed3m l\u1ea7n l\u01b0\u1ee3t tr\u1edf v\u1ec1.", "Ng\u01b0\u1eddi d\u1eabn \u0111\u01b0\u1eddng \u2022 B\u1ea1n rong bu\u1ed3m ra bi\u1ec3n t\u1ed1i. Khi ngo\u1ea3nh l\u1ea1i, nh\u1eefng con t\u00e0u \u0111\u00e3 x\u1ebfp h\u00e0ng theo sau."};
    static final int[][] press = new int[4][9];
    static final int[][] solve = new int[4][512];
    static final String[] rule = new String[]{"Ch\u1eef th\u1eadp \u00b7 \u00f4 ch\u1ecdn v\u00e0 b\u1ed1n \u00f4 k\u1ec1 ngang d\u1ecdc", "C\u00e1nh b\u01b0\u1edbm \u00b7 \u00f4 ch\u1ecdn v\u00e0 c\u00e1c \u00f4 k\u1ec1 ch\u00e9o", "M\u00f3ng ng\u1ef1a \u00b7 \u00f4 ch\u1ecdn v\u00e0 c\u00e1c \u00f4 c\u00e1ch 2 ngang 1 d\u1ecdc ho\u1eb7c ng\u01b0\u1ee3c l\u1ea1i", "V\u1ea7ng tr\u0103ng \u00b7 \u00f4 ch\u1ecdn v\u00e0 m\u1ecdi \u00f4 ti\u1ebfp gi\u00e1p, k\u1ec3 c\u1ea3 ch\u00e9o"};

    Chart() {
    }

    static int leg(CompoundTag compoundTag) {
        return Math.min(2, Realm.get(compoundTag, "leg"));
    }

    static int trip(CompoundTag compoundTag) {
        return Math.min(999999999, Realm.get(compoundTag, "trip"));
    }

    static int island(CompoundTag compoundTag) {
        return Chart.trip(compoundTag) % 6;
    }

    static int weather(CompoundTag compoundTag) {
        return (Chart.trip(compoundTag) / 6 + Chart.island(compoundTag) + Chart.leg(compoundTag)) % 4;
    }

    static int offer(CompoundTag compoundTag, int n) {
        int n2 = Chart.trip(compoundTag);
        int n3 = Chart.leg(compoundTag);
        if (n == 3) {
            return 10;
        }
        if (n == 1) {
            return 1 + (int)(((long)n2 + 3L * (long)n3 + (long)(n2 / 6 % 3)) % 4L);
        }
        return switch ((int)((2L * (long)n2 + (long)n3 + (long)(n2 / 6)) % 6L)) {
            case 0 -> 6;
            case 1 -> 9;
            case 2 -> 0;
            case 3 -> 8;
            case 4 -> 7;
            default -> 5;
        };
    }

    static int target(CompoundTag compoundTag, int n) {
        if (n == 10) {
            return Chart.weather(compoundTag) == 3 ? 2 : 1;
        }
        return counts[n] + ((n == 2 || n == 3 || n == 6) && Chart.weather(compoundTag) == 2 ? 1 : 0);
    }

    static int pick(CompoundTag compoundTag) {
        return Math.min(3, Realm.get(compoundTag, "pick"));
    }

    static boolean select(CompoundTag compoundTag, int n) {
        if (n < 1 || n > 3 || n == Chart.pick(compoundTag) || Chart.sealed(compoundTag, n)) {
            return false;
        }
        Realm.put(compoundTag, "pick", n);
        Realm.put(compoundTag, "done", 0);
        return true;
    }

    static void add(CompoundTag compoundTag, String string, int n) {
        Realm.put(compoundTag, string, (int)Math.min(1000000000L, (long)Realm.get(compoundTag, string) + (long)n));
    }

    static int limit(CompoundTag compoundTag, String string, int n, int n2) {
        if (Realm.get(compoundTag, string) > n) {
            return 0;
        }
        if (Realm.get(compoundTag, string) < n) {
            Realm.put(compoundTag, string, n);
            Realm.put(compoundTag, string + "N", 0);
        }
        if (Realm.get(compoundTag, string + "N") >= n2) {
            return 0;
        }
        Chart.add(compoundTag, string + "N", 1);
        return Realm.get(compoundTag, string + "N");
    }

    static boolean sealed(CompoundTag compoundTag, int n) {
        return Realm.get(compoundTag, "trial") == 1 && (Realm.get(compoundTag, "used") & 1 << n) != 0;
    }

    static boolean trial(CompoundTag compoundTag, boolean bl) {
        if (bl && (Chart.leg(compoundTag) != 0 || Realm.get(compoundTag, "done") != 0 || Realm.get(compoundTag, "trial") == 1)) {
            return false;
        }
        if (!bl && Realm.get(compoundTag, "trial") == 0) {
            return false;
        }
        Realm.put(compoundTag, "trial", bl ? 1 : 0);
        Realm.put(compoundTag, "used", 0);
        Chart.bump(compoundTag);
        return true;
    }

    static int current(CompoundTag compoundTag) {
        return Chart.pick(compoundTag) == 0 ? -1 : Chart.offer(compoundTag, Chart.pick(compoundTag));
    }

    static Result advance(CompoundTag compoundTag, int n, int n2) {
        int n3;
        boolean bl;
        if (Chart.current(compoundTag) != n || n < 0) {
            return null;
        }
        Chart.add(compoundTag, "done", 1);
        Chart.bump(compoundTag);
        if (Realm.get(compoundTag, "done") < Chart.target(compoundTag, n)) {
            return null;
        }
        int n4 = Chart.leg(compoundTag);
        int n5 = Chart.pick(compoundTag);
        int n6 = Math.min(n4, Realm.get(compoundTag, "sails")) + (n5 == 2 ? 1 : 0);
        boolean bl2 = n4 == 2;
        boolean bl3 = Chart.limit(compoundTag, "lampWeek", Cycle.week(n2), 9) > 0;
        boolean bl4 = Realm.get(compoundTag, "trial") == 1;
        int n7 = Realm.get(compoundTag, "used") | 1 << n5;
        Realm.put(compoundTag, "used", bl2 ? 0 : n7);
        if (bl2) {
            Realm.put(compoundTag, "trial", 0);
        }
        int n8 = bl2 ? Chart.island(compoundTag) * 2 + (n6 >= 2 ? 1 : 0) : -1;
        boolean bl5 = bl = bl2 && Cycle.flag(compoundTag, "album", n8);
        int n9 = Chart.limit(compoundTag, "workDay", n2, 9) > 0 ? (n5 == 2 ? 3 : 2) : 0;
        Chart.add(compoundTag, "shell", n9);
        int n10 = bl2 ? Chart.limit(compoundTag, "sailDay", n2, 3) : 0;
        int n11 = n10 > 0 ? 4 : 0;
        int n12 = n3 = n10 == 1 ? 1 : 0;
        if (bl2 && bl4 && n7 == 14) {
            Chart.add(compoundTag, "champion", 1);
            if (Cycle.once(compoundTag, "trialWeek", Cycle.week(n2))) {
                n3 += 2;
                n11 += 6;
            }
        }
        if (bl) {
            n11 += 3;
            if ((Realm.get(compoundTag, "album") & 0xFFF) == 4095) {
                n3 += 3;
            }
        }
        Realm.put(compoundTag, "sails", bl2 ? 0 : n6);
        Realm.put(compoundTag, "leg", bl2 ? 0 : n4 + 1);
        if (bl2) {
            Realm.put(compoundTag, "last", n8 + 1);
            Realm.put(compoundTag, "trip", Chart.trip(compoundTag) == 999999999 ? 6 : Chart.trip(compoundTag) + 1);
        }
        Realm.put(compoundTag, "pick", 0);
        Realm.put(compoundTag, "done", 0);
        return new Result(n8, bl, n11, n3, n9, bl3);
    }

    static boolean level(CompoundTag compoundTag, int n, int n2) {
        if (n < 1 || n > 3 || n2 < 0 || n2 >= 3 || Realm.get(compoundTag, "ship" + n) != n2) {
            return false;
        }
        int n3 = 4 * (n2 + 1);
        if (Realm.get(compoundTag, "shell") < n3) {
            return false;
        }
        Realm.put(compoundTag, "shell", Realm.get(compoundTag, "shell") - n3);
        Realm.put(compoundTag, "ship" + n, n2 + 1);
        Realm.put(compoundTag, "active", n);
        return true;
    }

    static int crew(CompoundTag compoundTag, int n) {
        return Realm.get(compoundTag, "active") == n ? Math.min(3, Realm.get(compoundTag, "ship" + n)) : 0;
    }

    static boolean resetWeek(CompoundTag compoundTag, int n) {
        if (Realm.get(compoundTag, "week") >= n) {
            return false;
        }
        Realm.put(compoundTag, "week", n);
        Realm.put(compoundTag, "power", 0);
        return true;
    }

    static int collect(CompoundTag compoundTag, CompoundTag compoundTag2, int n) {
        int n2;
        int n3;
        if (Realm.get(compoundTag2, "week") != n || Realm.get(compoundTag, "lampWeek") != n || Realm.get(compoundTag, "lampWeekN") == 0 || Realm.get(compoundTag, "paidWeek") > n) {
            return 0;
        }
        if (Realm.get(compoundTag, "paidWeek") < n) {
            Realm.put(compoundTag, "paidWeek", n);
            Realm.put(compoundTag, "paid", 0);
        }
        if ((n3 = Math.max(0, (n2 = Math.min(3, Realm.get(compoundTag2, "power") / 3)) - Realm.get(compoundTag, "paid"))) > 0) {
            Realm.put(compoundTag, "paid", n2);
        }
        return n3;
    }

    static int mode(CompoundTag compoundTag) {
        return Realm.get(compoundTag, "solved") % 4;
    }

    static int effect(int n, int n2) {
        int n3 = 0;
        for (int i = 0; i < 9; ++i) {
            if ((n2 & 1 << i) == 0) continue;
            n3 ^= press[n][i];
        }
        return n3;
    }

    static int start(CompoundTag compoundTag) {
        int n = Realm.get(compoundTag, "solved") % 511;
        return 0x1FF ^ Chart.effect(Chart.mode(compoundTag), 1 + (n * 193 + 17) % 511);
    }

    static int board(CompoundTag compoundTag) {
        int n = Realm.get(compoundTag, "grid");
        return n >= 1 && n <= 511 ? n - 1 : Chart.start(compoundTag);
    }

    static int hint(CompoundTag compoundTag) {
        return Integer.numberOfTrailingZeros(solve[Chart.mode(compoundTag)][0x1FF ^ Chart.board(compoundTag)]);
    }

    static void bump(CompoundTag compoundTag) {
        Realm.put(compoundTag, "rev", Realm.get(compoundTag, "rev") >= 1000000000 ? 0 : Realm.get(compoundTag, "rev") + 1);
    }

    static boolean move(CompoundTag compoundTag, int n) {
        int n2 = Chart.board(compoundTag);
        if (n < 0 || n >= 9) {
            return false;
        }
        Realm.put(compoundTag, "prev", n2 + 1);
        Chart.add(compoundTag, "moves", 1);
        Chart.bump(compoundTag);
        if ((n2 ^= press[Chart.mode(compoundTag)][n]) != 511) {
            Realm.put(compoundTag, "grid", n2 + 1);
            return false;
        }
        if (Realm.get(compoundTag, "moves") == Integer.bitCount(solve[Chart.mode(compoundTag)][Chart.start(compoundTag) ^ 0x1FF])) {
            Chart.add(compoundTag, "perfect", 1);
        }
        Realm.put(compoundTag, "solved", Realm.get(compoundTag, "solved") >= 999999999 ? 0 : Realm.get(compoundTag, "solved") + 1);
        Realm.put(compoundTag, "moves", 0);
        Realm.put(compoundTag, "prev", 0);
        Realm.put(compoundTag, "grid", 0);
        return true;
    }

    static void rewind(CompoundTag compoundTag, boolean bl) {
        if (!bl && Realm.get(compoundTag, "prev") == 0) {
            return;
        }
        Realm.put(compoundTag, "grid", bl ? 0 : Realm.get(compoundTag, "prev"));
        Realm.put(compoundTag, "prev", 0);
        Realm.put(compoundTag, "moves", bl ? 0 : Math.max(0, Realm.get(compoundTag, "moves") - 1));
        Chart.bump(compoundTag);
    }

    static {
        for (int i = 0; i < 4; ++i) {
            int n;
            for (n = 0; n < 9; ++n) {
                block7: for (int j = 0; j < 9; ++j) {
                    int n2 = Math.abs(n / 3 - j / 3);
                    int n3 = Math.abs(n % 3 - j % 3);
                    if (n != j) {
                        switch (i) {
                            case 0: {
                                if (n2 + n3 != 1) continue block7;
                                break;
                            }
                            case 1: {
                                if (n2 * n3 != 1) continue block7;
                                break;
                            }
                            case 2: {
                                if (n2 + n3 != 3) continue block7;
                                break;
                            }
                            default: {
                                if (Math.max(n2, n3) != 1) continue block7;
                            }
                        }
                    }
                    int[] nArray = press[i];
                    int n4 = n;
                    nArray[n4] = nArray[n4] | 1 << j;
                }
            }
            for (n = 0; n < 512; ++n) {
                Chart.solve[i][Chart.effect((int)i, (int)n)] = n;
            }
            for (n = 0; n < 512; ++n) {
                if (Chart.effect(i, solve[i][n]) == n) continue;
                throw new IllegalStateException("Lamp grid");
            }
        }
    }

    record Result(int card, boolean fresh, int dust, int tickets, int shells, boolean light) {
    }
}

