/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.world.entity.player.Player
 */
package vn.isekai;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.ZoneId;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import vn.isekai.Isekai;
import vn.isekai.Journey;
import vn.isekai.Realm;

final class Cycle {
    static final ZoneId VN = ZoneId.of("Asia/Ho_Chi_Minh");
    static final String[] regions = new String[]{"Mi\u1ec7ng N\u00fai H\u1ed3ng", "Th\u1ec1m B\u0103ng Lam", "R\u1eebng L\u01b0u Ly", "Bi\u1ec3n S\u1ea5m", "\u0110\u00e0i Thi\u00ean Nh\u1eadt"};
    static final String[] names = new String[]{"H\u1ed3ng Nha", "H\u1ecfa \u0110i\u1ec3u", "K\u1ebb R\u00e8n Tro", "L\u00e3nh Ch\u00faa Dung Nham", "Tu\u1ea7n L\u1ed9c S\u01b0\u01a1ng", "M\u1eaft B\u00e3o Tuy\u1ebft", "V\u1ec7 Th\u1ea7n B\u0103ng", "N\u1eef Ho\u00e0ng Gi\u00e1", "H\u01b0\u01a1u Ng\u1ecdc", "B\u00f3ng D\u00e2y Gai", "L\u00e3o C\u00e2y", "Ch\u00faa \u0110om \u0110\u00f3m", "Chim Ch\u1edbp", "K\u00ecnh L\u00f4i", "Ng\u01b0 \u00d4ng S\u1ea5m", "Vua H\u1ea3i V\u00e2n", "N\u1eafng V\u1ee1", "V\u1ec7 Binh Nh\u1eadt Th\u1ef1c", "K\u1ebb Nu\u1ed1t Gi\u1edd", "Ho\u00e0ng \u0110\u1ebf B\u00ecnh Minh"};
    static final String[] roles = new String[]{"", "Ki\u1ebfm th\u00e1nh", "Hi\u1ec1n gi\u1ea3", "D\u1ea1 \u1ea3nh", "Thi\u00ean x\u1ea1", "Ng\u1ef1 linh", "Th\u00e1nh \u0111\u1ed3", "Thi\u1ebft v\u1ec7", "S\u1ee9 gi\u1ea3"};
    static final String[] season = new String[]{"L\u1eeda", "Tuy\u1ebft", "M\u1ea7m", "S\u1ea5m"};
    static final String[] festival = new String[]{"Ng\u00e0y Giao h\u00e0ng", "Ch\u1ee3 N\u00f4ng s\u1ea3n", "L\u1ec5 \u0110\u1ea3o", "H\u1ed9i C\u00e2u"};
    static final String[] task = new String[]{"boss t\u1ea7ng m\u1edbi", "thu ho\u1ea1ch \u0111\u00e0o", "b\u00e1n l\u00f4", "c\u00e2u c\u00e1", "giao \u0111\u01a1n", "d\u00e3 ngo\u1ea1i"};
    static final int[] needs = new int[]{1, 1, 2, 4, 2, 1};
    static final String[] medal = new String[]{"B\u01b0\u1edbc \u0111\u1ea7u", "\u0110\u1ec9nh th\u00e1p", "Thi\u00ean t\u1ea7ng", "B\u00e1ch t\u1ea7ng", "Chinh ph\u1ee5c", "D\u1eabn \u0111\u01b0\u1eddng", "B\u1ea3n \u0111\u1ed3 \u0111\u1ee7 s\u1eafc", "\u0110\u1ed3ng t\u00e2m", "Ng\u01b0\u1eddi gi\u1eef l\u00e0ng", "Kh\u1ebf \u01b0\u1edbc", "Th\u1ee3 kh\u1eafc", "H\u1ed9 th\u1ebf"};
    static final int[] milestones = new int[]{1000, 2000, 5000, 10000};

    Cycle() {
    }

    static int day() {
        return (int)LocalDate.now(VN).toEpochDay();
    }

    static int week(int n) {
        return Math.floorDiv(n + 3, 7);
    }

    static int month(int n) {
        LocalDate localDate = LocalDate.ofEpochDay(n);
        return localDate.getYear() * 12 + localDate.getMonthValue() - 1;
    }

    static int theme(int n) {
        return Math.floorMod(Math.floorDiv(Cycle.week(n), 4), 4);
    }

    static int region(BigInteger bigInteger) {
        return bigInteger.subtract(BigInteger.valueOf(501L)).mod(BigInteger.valueOf(250L)).intValue() / 50;
    }

    static int boss(BigInteger bigInteger) {
        return Cycle.region(bigInteger) * 4 + bigInteger.divide(BigInteger.valueOf(5L)).mod(BigInteger.valueOf(4L)).intValue();
    }

    static int rank(BigInteger bigInteger) {
        for (int i = 0; i < 4; ++i) {
            if (!bigInteger.equals(BigInteger.valueOf(milestones[i]))) continue;
            return i + 1;
        }
        return 0;
    }

    static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    static boolean once(CompoundTag compoundTag, String string, int n) {
        if (Realm.get(compoundTag, string) >= n) {
            return false;
        }
        Realm.put(compoundTag, string, n);
        return true;
    }

    static boolean flag(CompoundTag compoundTag, String string, int n) {
        int n2 = Realm.get(compoundTag, string);
        if ((n2 & 1 << n) != 0) {
            return false;
        }
        Realm.put(compoundTag, string, n2 | 1 << n);
        return true;
    }

    static int event(int n) {
        return switch (n) {
            case 0, 1, 2 -> n;
            case 4 -> 3;
            case 5 -> 4;
            default -> -1;
        };
    }

    static int progress(CompoundTag compoundTag, int n, int n2) {
        int n3 = 0;
        int n4 = Cycle.week(n2);
        int n5 = Cycle.month(n2);
        if (n == Math.floorMod(n2, 6) && Realm.get(compoundTag, "day") <= n2) {
            if (Realm.get(compoundTag, "day") != n2) {
                Realm.put(compoundTag, "day", n2);
                Realm.put(compoundTag, "count", 0);
            }
            int n6 = Math.min(needs[n], Math.min(100, Realm.get(compoundTag, "count")) + 1);
            Realm.put(compoundTag, "count", n6);
            if (n6 >= needs[n] && Cycle.once(compoundTag, "rewardDay", n2)) {
                n3 |= 1;
            }
        }
        if (Realm.get(compoundTag, "month") <= n5) {
            if (Realm.get(compoundTag, "month") != n5) {
                Realm.put(compoundTag, "month", n5);
                Realm.put(compoundTag, "marks", 0);
            }
            Cycle.flag(compoundTag, "marks", n);
            if (Integer.bitCount(Realm.get(compoundTag, "marks") & 0x3F) >= 4 && Cycle.once(compoundTag, "rewardMonth", n5)) {
                n3 |= 2;
            }
        }
        if (Realm.get(compoundTag, "divWeek") <= n4) {
            if (Realm.get(compoundTag, "divWeek") != n4) {
                Realm.put(compoundTag, "divWeek", n4);
                Realm.put(compoundTag, "div", 0);
            }
            Cycle.flag(compoundTag, "div", n);
            if (Integer.bitCount(Realm.get(compoundTag, "div") & 0x3F) >= 3 && Cycle.once(compoundTag, "rewardWeek", n4)) {
                n3 |= 4;
            }
        }
        return n3;
    }

    static boolean transfer(Journey journey, int n, boolean bl) {
        if (n != 100 && n != 1000 && n != 10000) {
            return false;
        }
        String string = bl ? "coin" : "vault7";
        String string2 = bl ? "vault7" : "coin";
        BigInteger bigInteger = journey.read(string);
        BigInteger bigInteger2 = journey.read(string2);
        BigInteger bigInteger3 = BigInteger.valueOf(n);
        if (bigInteger.compareTo(bigInteger3) < 0 || !journey.spend(0)) {
            return false;
        }
        journey.save(string, bigInteger.subtract(bigInteger3));
        journey.save(string2, bigInteger2.add(bigInteger3));
        return true;
    }

    static BigInteger record(Journey journey) {
        return journey.depth().max(journey.read("best"));
    }

    static int earned(Journey journey) {
        return journey.best().min(BigInteger.valueOf(3000L)).intValue() / 100;
    }

    static int points(Journey journey) {
        return Math.max(Cycle.earned(journey), journey.read("savedPoints901").min(BigInteger.valueOf(30L)).intValue());
    }

    static int force(Journey journey) {
        return Math.max(Cycle.earned(journey) / 3, journey.read("savedForce901").min(BigInteger.TEN).intValue());
    }

    static int strength(Player player) {
        return Cycle.force(Isekai.book(player));
    }

    static void migrate(CompoundTag compoundTag) {
        int n;
        if (Realm.get(compoundTag, "floorPlan901") == 1) {
            return;
        }
        Journey journey = new Journey(compoundTag);
        int n2 = journey.read("life").min(BigInteger.TEN).intValue();
        if (n2 > 0 && journey.best().compareTo(BigInteger.valueOf(100L)) < 0) {
            journey.save("best", BigInteger.valueOf(100L));
        }
        int n3 = 2 * n2 + Math.min(10, Cycle.earned(journey));
        CompoundTag compoundTag2 = compoundTag.m_128469_("eternal8");
        int n4 = 0;
        for (n = 0; n < 3; ++n) {
            n4 += Math.min(10, Realm.get(compoundTag2, "path" + n));
        }
        n = Math.max(n4, n3);
        if (n > Cycle.points(journey)) {
            journey.save("savedPoints901", BigInteger.valueOf(n));
        }
        if (n2 > Cycle.force(journey)) {
            journey.save("savedForce901", BigInteger.valueOf(n2));
        }
        Realm.put(compoundTag, "floorPlan901", 1);
    }

    static boolean allocate(CompoundTag compoundTag, int n, int n2) {
        int n3 = 0;
        for (int i = 0; i < 3; ++i) {
            n3 += Math.min(10, Realm.get(compoundTag, "path" + i));
        }
        if (n < 0 || n >= 3 || n3 >= n2 || Realm.get(compoundTag, "path" + n) >= 10) {
            return false;
        }
        Realm.put(compoundTag, "path" + n, Realm.get(compoundTag, "path" + n) + 1);
        return true;
    }

    static boolean safe(int n, double d, double d2, double d3, double d4, int n2) {
        return switch (n) {
            case 0 -> {
                if (d * d + d2 * d2 >= (double)(n2 * n2)) {
                    yield true;
                }
                yield false;
            }
            case 1 -> {
                if (d * d + d2 * d2 <= (double)(n2 * n2)) {
                    yield true;
                }
                yield false;
            }
            case 2 -> {
                if (Math.abs(d) > 2.0 && Math.abs(d2) > 2.0) {
                    yield true;
                }
                yield false;
            }
            case 3 -> {
                if (Math.abs(d - d3) + Math.abs(d2 - d4) >= (double)n2) {
                    yield true;
                }
                yield false;
            }
            default -> d * d3 + d2 * d4 >= 2.0;
        };
    }
}

