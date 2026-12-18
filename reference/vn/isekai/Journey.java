/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 */
package vn.isekai;

import java.math.BigInteger;
import net.minecraft.nbt.CompoundTag;
import vn.isekai.Cycle;
import vn.isekai.Guardian;
import vn.isekai.Stage;

final class Journey {
    static final BigInteger HUNDRED = BigInteger.valueOf(100L);
    static final String[] PATH = new String[]{"H\u1ecfa \u2022 s\u00e1t th\u01b0\u01a1ng", "Th\u1ea1ch \u2022 gi\u1ea3m s\u00e1t th\u01b0\u01a1ng", "Kim \u2022 xu", "Phong \u2022 h\u1ed3i chi\u00eau"};
    static final String[] CONTRACT = new String[]{"V\u01b0\u1ee3t 5 t\u1ea7ng m\u1edbi", "H\u1ea1 th\u1ee7 l\u0129nh \u1edf 2 t\u1ea7ng m\u1edbi", "V\u01b0\u1ee3t 2 c\u1ed5ng \u0111\u1ecf m\u1edbi", "Xong 3 t\u1ea7ng m\u1edbi trong 90 gi\u00e2y m\u1ed7i t\u1ea7ng", "C\u00e2u c\u00e1 th\u00e0nh c\u00f4ng 8 l\u1ea7n", "Giao 4 \u0111\u01a1n t\u1ea1i M\u00e2y \u0110\u00e0o", "V\u01b0\u1ee3t 3 t\u1ea7ng m\u1edbi c\u00f9ng \u0111\u1ed9i", "Xong 2 ch\u01b0\u01a1ng nh\u1eadt k\u00fd m\u00f9a"};
    static final int[] NEED = new int[]{5, 2, 2, 3, 8, 4, 3, 2};
    static final int[] PAY = new int[]{45, 95, 85, 35, 24, 32, 42, 38};
    private final CompoundTag tag;
    static final String[] BOON = new String[]{"+45 \u00e1nh sao", "+90 xu", "+2 H\u1ea1t sao"};
    static final String[] SHORT = new String[]{"Leo th\u00e1p", "Th\u1ee7 l\u0129nh", "C\u1ed5ng \u0111\u1ecf", "T\u1ed1c h\u00e0nh", "C\u00e2u c\u00e1", "Giao \u0111\u01a1n", "\u0110\u1ed3ng \u0111\u1ed9i", "Nh\u1eadt k\u00fd"};

    Journey(CompoundTag compoundTag) {
        this.tag = compoundTag;
    }

    BigInteger read(String string) {
        return Guardian.read(this.tag, string);
    }

    void save(String string, BigInteger bigInteger) {
        if (bigInteger.signum() < 0) {
            throw new IllegalArgumentException("Negative balance");
        }
        this.tag.m_128359_("big_" + string, bigInteger.toString());
        this.tag.m_128405_(string, bigInteger.min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue());
    }

    void add(String string, int n) {
        this.save(string, this.read(string).add(BigInteger.valueOf(n)));
    }

    BigInteger depth() {
        return this.read("floor");
    }

    BigInteger next() {
        return this.depth().add(BigInteger.ONE);
    }

    BigInteger best() {
        return Cycle.record(this);
    }

    boolean canJoin(BigInteger bigInteger) {
        return bigInteger.signum() > 0 && this.next().compareTo(bigInteger) >= 0;
    }

    boolean advance(BigInteger bigInteger) {
        if (!bigInteger.equals(this.next())) {
            return false;
        }
        this.save("best", bigInteger.max(this.best()));
        this.save("floor", bigInteger);
        return true;
    }

    BigInteger coin() {
        return this.read("coin");
    }

    boolean spend(int n) {
        return Guardian.spend(this.tag, n);
    }

    static BigInteger threshold(BigInteger bigInteger) {
        return bigInteger.multiply(bigInteger.add(BigInteger.valueOf(19L))).multiply(BigInteger.valueOf(5L));
    }

    static BigInteger level(BigInteger bigInteger) {
        return bigInteger.divide(BigInteger.valueOf(5L)).shiftLeft(2).add(BigInteger.valueOf(361L)).sqrt().subtract(BigInteger.valueOf(19L)).shiftRight(1);
    }

    BigInteger stars() {
        return this.read("starlight");
    }

    BigInteger level() {
        return Journey.level(this.stars());
    }

    BigInteger path(int n) {
        return this.read("path" + n);
    }

    BigInteger free() {
        BigInteger bigInteger = this.level();
        for (int i = 0; i < PATH.length; ++i) {
            bigInteger = bigInteger.subtract(this.path(i));
        }
        return bigInteger.max(BigInteger.ZERO);
    }

    boolean invest(int n, int n2) {
        if (n < 0 || n >= PATH.length || n2 <= 0 || this.free().compareTo(BigInteger.valueOf(n2)) < 0) {
            return false;
        }
        this.add("path" + n, n2);
        return true;
    }

    boolean respec() {
        if (this.level().equals(this.free()) || !this.spend(250)) {
            return false;
        }
        for (int i = 0; i < 4; ++i) {
            this.save("path" + i, BigInteger.ZERO);
        }
        return true;
    }

    double ratio(int n) {
        BigInteger bigInteger = this.path(n);
        return 1.0 - 38.0 / (38.0 + bigInteger.doubleValue());
    }

    double attack() {
        return 0.87 * this.ratio(0);
    }

    double defence() {
        return 0.32 * this.ratio(1);
    }

    double income() {
        return 1.5 * this.ratio(2);
    }

    int cooldown() {
        return (int)Math.round(10.0 * this.ratio(3));
    }

    int contract() {
        return Math.floorMod(this.tag.m_128451_("contract"), NEED.length);
    }

    int progress() {
        return this.progress(this.contract());
    }

    int progress(int n) {
        return Math.max(0, Math.min(NEED[n] - 1, this.tag.m_128451_("progress" + n)));
    }

    int seals() {
        return this.tag.m_128451_("seals") & 0xFF;
    }

    int boon() {
        return Math.floorMod(this.tag.m_128451_("boon"), 3);
    }

    void setBoon(int n) {
        if (n >= 0 && n < 3) {
            this.tag.m_128405_("boon", n);
        }
    }

    int stride() {
        return this.read("contracts").mod(BigInteger.valueOf(5L)).intValue();
    }

    boolean select(int n) {
        if (n < 0 || n >= NEED.length) {
            return false;
        }
        this.tag.m_128405_("contract", n);
        return true;
    }

    int record(Stage stage, int n) {
        int n2 = this.contract();
        boolean bl = switch (n2) {
            case 0 -> true;
            case 1 -> stage.boss;
            case 2 -> stage.red;
            case 3 -> {
                if (n <= 90) {
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
        return bl ? this.stamp() : 0;
    }

    int activity(int n) {
        if (n < 4 || n >= NEED.length || this.contract() != n) {
            return 0;
        }
        int n2 = this.stamp();
        if (n2 > 0) {
            this.add("starlight", n2);
        }
        return n2;
    }

    private int stamp() {
        int n = this.contract();
        int n2 = this.progress() + 1;
        if (n2 < NEED[n]) {
            this.tag.m_128405_("progress" + n, n2);
            return 0;
        }
        this.tag.m_128405_("progress" + n, 0);
        this.add("contracts", 1);
        this.add("coin", 2 * PAY[n]);
        int n3 = this.seals() | 1 << n;
        if (n3 == 255) {
            n3 = 0;
            this.add("albums", 1);
            this.add("seeds", 5);
        }
        this.tag.m_128405_("seals", n3);
        if (this.stride() == 0) {
            switch (this.boon()) {
                case 0: {
                    this.add("starlight", 45);
                    break;
                }
                case 1: {
                    this.add("coin", 90);
                    break;
                }
                case 2: {
                    this.add("seeds", 2);
                }
            }
        }
        return PAY[n];
    }

    static String fmt(BigInteger bigInteger) {
        String string = bigInteger.toString();
        return string.length() > 22 ? string.substring(0, 7) + "\u2026" + string.substring(string.length() - 8) + " (" + string.length() + " s\u1ed1)" : string;
    }
}

