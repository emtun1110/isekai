/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.nbt.CompoundTag;
import vn.isekai.Parcel;
import vn.isekai.Rarity;
import vn.isekai.Titan;

final class Stage {
    static final String[] CONDITIONS = new String[]{"B\u00ecnh th\u01b0\u1eddng", "Cu\u1ed3ng phong", "S\u01b0\u01a1ng gi\u00e1", "\u0110\u00eam m\u00f9", "Thi\u1ebft gi\u00e1p", "H\u1ed3i sinh l\u1ef1c", "Truy k\u00edch"};
    static final String[] HINT = new String[]{"Qu\u00e9t s\u1ea1ch c\u00e1c \u0111\u1ee3t qu\u00e1i", "Qu\u00e1i ch\u1ea1y nhanh h\u01a1n", "L\u00e0m ch\u1eadm m\u1ed7i 12 gi\u00e2y", "B\u00f3ng t\u1ed1i ng\u1eafn m\u1ed7i 14 gi\u00e2y", "Qu\u00e1i c\u00f3 th\u00eam gi\u00e1p", "Qu\u00e1i h\u1ed3i m\u00e1u m\u1ed7i 9 gi\u00e2y", "\u0110\u1ecbch m\u1ea1nh l\u00ean m\u1ed7i 15 gi\u00e2y"};
    static final String[] LAYOUT = new String[]{"S\u1ea3nh m\u1edf", "C\u1ed9t \u0111\u00f4i", "B\u1ed1n ph\u01b0\u01a1ng", "H\u00e0nh lang g\u00e3y", "C\u00e1nh cung", "Tr\u0103ng \u0111\u00f4i", "B\u00e0n c\u1edd", "\u0110\u00e0i sen", "C\u00e1nh chim"};
    final BigInteger depth;
    final BigInteger cycle;
    final double growth;
    final int local;
    final int zone;
    final int layout;
    final int condition;
    final int waves;
    final int pressure;
    final int n;
    final boolean late;
    final boolean red;
    final boolean risk;
    final boolean boss;
    static final String[] RANK = new String[]{"F", "E", "D", "C", "B", "A", "S", "SS", "SSS"};
    static final int[] MARK = new int[]{0, 10, 30, 60, 100, 150, 200, 300, 500};
    static final BigInteger END = BigInteger.valueOf(500L);

    Stage(BigInteger bigInteger, boolean bl, boolean bl2) {
        if (bigInteger.signum() <= 0) {
            throw new IllegalArgumentException();
        }
        this.depth = bigInteger;
        this.n = bigInteger.min(BigInteger.valueOf(100000000L)).intValue();
        BigInteger[] bigIntegerArray = bigInteger.subtract(BigInteger.ONE).divideAndRemainder(BigInteger.valueOf(100L));
        this.cycle = bigIntegerArray[0];
        this.local = bigIntegerArray[1].intValue() + 1;
        this.late = this.n > 500;
        this.growth = this.late ? Math.log((double)this.n / 500.0) / Math.log(2.0) : 0.0;
        this.boss = this.local % 5 == 0;
        this.risk = this.late && bl2;
        this.red = bl || this.risk;
        int n = this.cycle.hashCode() * 17498321 + this.local * 9377;
        n ^= n >>> 15;
        int n2 = this.zone = this.late ? Math.floorMod(n, 50) : (this.n - 1) / 10;
        int n3 = this.late ? Math.floorMod(n >>> 3, 9) : (this.layout = (this.zone * 5 + (this.local % 10 == 0 ? 1 : 0)) % 9);
        this.condition = this.n <= 30 ? 0 : (this.n == 500 ? 4 : 1 + Math.floorMod(n >>> 2, 6));
        this.pressure = this.late ? Math.min(18, 3 + this.cycle.subtract(BigInteger.valueOf(4L)).bitLength()) : 0;
        this.waves = 2 + (this.n >= 100 && this.local % 25 == 0 || this.n >= 301 ? 1 : 0) + (this.risk ? 1 : 0);
    }

    boolean bossWave(int n) {
        return this.boss && n == this.waves;
    }

    int groupSize(int n, int n2) {
        if (n < 1 || n > 5) {
            throw new IllegalArgumentException();
        }
        int n3 = 2 + (this.n >= 15 ? 1 : 0) + (this.n >= 55 ? 1 : 0) + (this.n >= 145 ? 1 : 0) + (this.n >= 280 ? 1 : 0) + (this.n >= 425 ? 1 : 0) + (this.risk ? 1 : 0);
        int n4 = Math.min(8, n3 + n - 1);
        return this.bossWave(n2) ? (this.n == 500 ? 1 : Math.max(1, n4 / 2)) : n4;
    }

    double ascent() {
        return this.growth;
    }

    int hp(int n, boolean bl) {
        if (bl) {
            return Titan.total(this, n);
        }
        int n2 = Math.min(500, this.n);
        double d = 13.0 + 0.31 * (double)n2 + (double)Math.min(70, n2) * 0.065;
        if (this.late) {
            d += 8.0 + 48.0 * this.ascent();
        }
        return Math.min(880, (int)Math.round(d * (1.0 + 0.26 * (double)(n - 1)) * (this.red ? 1.12 : 1.0) * (this.risk ? 1.08 : 1.0)));
    }

    int coins(boolean bl) {
        int n;
        int n2 = 9 + Math.min(this.n, 500) / 4 + (this.boss ? 15 + Math.min(this.n, 500) / 10 : 0) + (this.late ? 8 + (int)(18.0 * this.ascent()) : 0);
        int n3 = n = bl ? n2 * 5 / 4 : n2;
        return this.risk ? n * 23 / 10 : (this.red ? n * 2 : n);
    }

    int xp() {
        int n = Math.min(this.n, 500);
        return 42 + n * 6 + Math.min(n, 120) * n / 6 + (this.boss ? 25 + n * 3 : 0) + this.pressure * 130 + (this.risk ? 2000 : 0) + (int)(500.0 * this.growth);
    }

    int light() {
        int n = 8 + Math.min(this.n, 500) / 25 + (this.boss ? 16 : 0) + (this.local % 25 == 0 ? 32 : 0) + (this.local == 100 ? 80 : 0) + this.pressure;
        return this.risk ? 2 * n : (this.red ? 3 * n / 2 : n);
    }

    int lootRoll(int n) {
        if (n < 0 || n >= 100) {
            throw new IllegalArgumentException();
        }
        return Math.min(5, (n < 3 ? 5 : (n < 12 ? 4 : (n < 30 ? 3 : (n < 60 ? 2 : 1)))) + (this.risk ? 1 : 0));
    }

    static int variant(Stage stage) {
        return stage.n < 6 ? 0 : 1 + Math.floorMod(stage.local - 6 + stage.local / 5 + stage.cycle.hashCode(), 4);
    }

    static boolean eligible(Stage stage, boolean bl) {
        return stage.boss && !bl && stage.n >= 20;
    }

    static int types(Stage stage) {
        return stage.n > 100 ? 8 : (stage.n >= 50 ? 6 : (stage.n >= 25 ? 4 : 2));
    }

    static int rank(int n) {
        return n >= 500 ? 8 : (n >= 300 ? 7 : (n >= 200 ? 6 : (n >= 150 ? 5 : (n >= 100 ? 4 : (n >= 60 ? 3 : (n >= 30 ? 2 : (n >= 10 ? 1 : 0)))))));
    }

    static void award(CompoundTag compoundTag, Stage stage) {
        Parcel.put(compoundTag, stage);
        if (stage.boss && ThreadLocalRandom.current().nextInt(1000) < Stage.bonus(stage)) {
            Parcel.put(compoundTag, stage);
        }
    }

    static int bonus(Stage stage) {
        return stage.late ? Math.min(850, 500 + (stage.risk ? 50 : 0) + (int)(60.0 * stage.ascent())) : stage.n;
    }

    static int extra(int n) {
        return Math.min(100, Math.max(0, n) / 5);
    }

    static int quality(int n, Stage stage) {
        if (n < 0 || n >= 1000000) {
            throw new IllegalArgumentException();
        }
        int n2 = Stage.extra(stage.n) * 4500 + Math.min(250000, (int)(45000.0 * stage.ascent()));
        return Rarity.roll(n2 + (int)((long)n * (long)(1000000 - n2) / 1000000L));
    }
}

