/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import vn.isekai.Stage;
import vn.isekai.Zones;

public final class Rules {
    static final String[] RANK = new String[]{"E", "D", "C", "B", "A", "S", "SS", "SSS"};
    static final int[] MARK = new int[]{0, 5, 15, 30, 45, 60, 80, 100};
    static final String[] RACE = new String[]{"Ch\u01b0a ch\u1ecdn", "Nh\u00e2n t\u1ed9c", "Ti\u00ean t\u1ed9c", "Ma t\u1ed9c", "Long t\u1ed9c", "Th\u00fa nh\u00e2n", "Huy\u1ebft t\u1ed9c", "Slime", "B\u1ea5t t\u1eed"};
    static final String[] TRAIT = new String[]{"", "th\u00eam 25% xu th\u00e1p", "t\u0103ng t\u1ed1c", "t\u0103ng s\u00e1t th\u01b0\u01a1ng 12%", "kh\u00e1ng l\u1eeda", "nh\u1ea3y cao", "h\u00fat m\u00e1u c\u1eadn chi\u1ebfn", "gi\u1ea3m s\u00e1t th\u01b0\u01a1ng r\u01a1i", "nh\u00ecn \u0111\u00eam"};
    static final String[] SKILL = new String[]{"", "B\u1ed9c ph\u00e1t", "B\u0103ng tr\u1eadn", "\u1ea2nh b\u1ed9", "M\u01b0a t\u00ean", "V\u1ec7 th\u1ea7n", "Th\u00e1nh quang", "Th\u00e0nh tr\u00ec", "Nh\u1eadt th\u1ef1c"};
    static final String[][] JOB = new String[][]{{"T\u00e2n binh", "T\u00e2n binh", "T\u00e2n binh"}, {"Ki\u1ebfm s\u0129", "Ki\u1ebfm th\u00e1nh", "Ki\u1ebfm th\u1ea7n"}, {"Ph\u00e1p s\u01b0", "\u0110\u1ea1i ph\u00e1p s\u01b0", "Ma th\u1ea7n"}, {"S\u00e1t th\u1ee7", "\u1ea2nh s\u00e1t", "\u00c1m th\u1ea7n"}, {"Cung th\u1ee7", "Th\u1ea7n x\u1ea1", "Thi\u00ean cung"}, {"Tri\u1ec7u h\u1ed3i s\u01b0", "Ng\u1ef1 linh s\u01b0", "Ch\u00faa t\u1ec3 linh h\u1ed3n"}, {"Tu s\u0129", "Th\u00e1nh nh\u00e2n", "\u0110\u1ea1i thi\u00ean s\u1ee9"}, {"K\u1ef5 s\u0129", "Th\u00e1nh k\u1ef5 s\u0129", "Th\u1ea7n h\u1ed9 m\u1ec7nh"}, {"K\u1ebb mang \u1ea5n", "Ng\u01b0\u1eddi gi\u1eef v\u1ef1c", "Vua nh\u1eadt th\u1ef1c"}};
    static final String[] REGION = new String[]{"C\u1ed5 th\u00e0nh r\u00eau", "M\u1ecf h\u1ed5 ph\u00e1ch", "\u0110i\u1ec7n b\u0103ng", "Th\u01b0 vi\u1ec7n tro", "Th\u00e1nh \u0111\u01b0\u1eddng s\u00e2u", "L\u00f2 h\u1ecfa ng\u1ee5c", "V\u01b0\u1eddn san h\u00f4", "Th\u00e0nh tr\u0103ng", "\u0110\u00e0i h\u01b0 v\u00f4", "Ngai sao"};
    static final String[] BOSS = new String[]{"K\u1ebb gi\u1eef th\u00e0nh", "Th\u1ee3 m\u1ecf m\u00f9", "B\u00f3ng tuy\u1ebft", "H\u1ecdc gi\u1ea3 l\u01b0u \u0111\u00e0y", "Vua ch\u00ecm", "Qu\u1ef7 l\u1eeda", "L\u00e3nh ch\u00faa san h\u00f4", "K\u1ef5 s\u0129 tr\u0103ng", "S\u1ee9 gi\u1ea3 h\u01b0 kh\u00f4ng", "Ma V\u01b0\u01a1ng V\u1ecdng Tinh"};

    static int quality(int n) {
        return Rules.rank(Math.max(0, n - 5)) + (n == 100 ? 1 : 0);
    }

    static int rank(int n) {
        return Stage.rank(n);
    }

    static int tier(int n) {
        return n >= 60 ? 2 : (n >= 15 ? 1 : 0);
    }

    static int region(int n) {
        return (n - 1) / 10;
    }

    static int coins(int n, boolean bl, boolean bl2) {
        int n2 = 8 + n / 2 + (n % 5 == 0 ? 12 : 0);
        return (bl ? n2 * 5 / 4 : n2) * (bl2 ? 2 : 1);
    }

    static int xp(int n) {
        return 35 + 4 * n + n * n / 4;
    }

    static int health(int n, int n2, boolean bl, boolean bl2) {
        int n3 = bl ? 38 + n * 3 : 13 + n / 2;
        return Math.min(900, (int)((double)n3 * (1.0 + (double)(n2 - 1) * 0.38) * (bl2 ? 1.25 : 1.0)));
    }

    static int count(int n, int n2) {
        return Math.min(8, 2 + Rules.region(n) / 3 + n2 - 1);
    }

    static double bonus(int n, int n2, int n3, int n4, boolean bl) {
        return 1.0 + (double)Math.min(n4, 10) * 0.025 + (n2 == 3 ? 0.12 : 0.0) + (n == 4 && bl || n == 1 && !bl || n == 8 ? 0.12 + 0.08 * (double)Rules.tier(n3) : 0.0);
    }

    static {
        RANK = Stage.RANK;
        MARK = Stage.MARK;
        REGION = Zones.LAND;
        BOSS = Zones.LORD;
    }
}

