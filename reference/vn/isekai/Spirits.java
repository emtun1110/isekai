/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 */
package vn.isekai;

import java.math.BigInteger;
import net.minecraft.network.FriendlyByteBuf;
import vn.isekai.Journey;

final class Spirits {
    static final int ALL = 4095;
    static final int STEP = 20;
    static final String[] NAME = new String[]{"M\u1ea7m", "M\u00e2y", "Lam", "\u0110\u1ed1m", "S\u01b0\u01a1ng", "M\u1eadt", "Th\u1ea1ch", "\u0110\u00e8n", "B\u1ea5c", "Ng\u00e2n", "L\u1ed9c", "Nh\u1eadt"};
    static final String[] SPECIES = new String[]{"Th\u1ecf l\u00e1", "C\u00e1o hoa", "C\u00e1 voi", "R\u1ed3ng l\u1eeda", "C\u00fa \u0111\u00eam", "Ong m\u1eadt", "Slime \u0111\u00e1", "\u0110om \u0111\u00f3m", "M\u00e8o tuy\u1ebft", "S\u1ee9a tr\u0103ng", "H\u01b0\u01a1u sao", "M\u1eb7t tr\u1eddi"};
    static final String[] EFFECT = new String[]{"\u0110\u00e0o nhanh I 35s \u2022 H\u1ed3i m\u00e1u I 6s", "T\u1ed1c \u0111\u1ed9 II 25s \u2022 R\u01a1i ch\u1eadm 25s", "Th\u1edf d\u01b0\u1edbi n\u01b0\u1edbc v\u00e0 nh\u00ecn \u0111\u00eam 50s", "S\u1ee9c m\u1ea1nh I 16s \u2022 H\u1ea5p th\u1ee5 II 20s", "Nh\u00ecn \u0111\u00eam + \u0111\u00e0o nhanh II 35s", "No b\u1ee5ng 1s + h\u1ed3i ph\u1ee5c 8s", "Kh\u00e1ng I 14s + h\u1ea5p th\u1ee5 16s", "R\u01a1i ch\u1eadm 30s + nh\u1ea3y cao 25s", "Kh\u00e1ng l\u1eeda 45s + t\u1ed1c \u0111\u1ed9 20s", "B\u01a1i nhanh + th\u1edf d\u01b0\u1edbi n\u01b0\u1edbc 40s", "H\u1ed3i ph\u1ee5c \u0111\u1ed3ng \u0111\u1ed9i g\u1ea7n 8s", "S\u1ee9c m\u1ea1nh II 10s + kh\u00e1ng I 12s"};
    static final String[] SOUL = new String[]{"H\u00f4m nay, m\u00ecnh tr\u1ed3ng g\u00ec nh\u1ec9?", "C\u00f3 th\u01b0 t\u1eeb l\u00e0ng b\u00ean kia \u0111\u00e8o!", "Nghe k\u00eca, bi\u1ec3n \u0111ang h\u00e1t.", "Ta s\u1ebd canh l\u01b0ng cho c\u1eadu.", "Nh\u00ecn k\u00eca, s\u00e2u trong \u0111\u00e1 c\u00f3 \u00e1nh s\u00e1ng.", "T\u1edb \u0111em theo m\u1eadt ong \u0111\u1ea5y.", "N\u1ea5p sau t\u1edb n\u00e0o.", "Nh\u1eb9 nh\u01b0 gi\u00f3 nh\u00e9!", "\u0110i qua l\u1eeda c\u00f9ng t\u1edb.", "B\u01a1i theo tr\u0103ng l\u00ean.", "M\u1ecdi ng\u01b0\u1eddi l\u1ea1i g\u1ea7n n\u00e0o.", "Ng\u00e0y m\u1edbi \u0111\u00e3 \u0111\u1ebfn."};
    static final String[] STAMPS = new String[]{"N\u1eafng s\u1edbm", "\u0110\u1ec9nh tr\u1eddi", "Bi\u1ec3n xanh", "Hang s\u00e2u", "R\u1eebng hoa", "Qu\u00e1n tr\u1ecd", "Su\u1ed1i \u1ea5m", "C\u00e1 c\u1eafn c\u00e2u", "Giao h\u00e0ng", "L\u1eeda \u0111\u1ecba ng\u1ee5c", "Th\u1ee7 l\u0129nh", "C\u1ed5ng \u0111\u1ecf"};
    static final String[] HINT = new String[]{"Ngo\u00e0i tr\u1eddi \u1edf th\u1ebf gi\u1edbi ch\u00ednh l\u00fac 06\u201308 gi\u1edd game", "\u0110\u1ee9ng tr\u00ean m\u1eb7t \u0111\u1ea5t ngo\u00e0i tr\u1eddi t\u1eeb Y 150 \u1edf th\u1ebf gi\u1edbi ch\u00ednh", "L\u1eb7n d\u01b0\u1edbi n\u01b0\u1edbc t\u1ea1i m\u1ed9t v\u00f9ng \u0111\u1ea1i d\u01b0\u01a1ng", "Xu\u1ed1ng d\u01b0\u1edbi Y -20 \u1edf th\u1ebf gi\u1edbi ch\u00ednh", "T\u00ecm r\u1eebng hoa, r\u1eebng anh \u0111\u00e0o ho\u1eb7c \u0111\u1ed3ng c\u1ecf tr\u00ean n\u00fai", "B\u01b0\u1edbc v\u00e0o trong qu\u00e1n tr\u1ecd c\u1ee7a Yui tr\u00ean \u0110\u1ea3o M\u00e2y \u0110\u00e0o", "Ng\u00e2m m\u00ecnh trong su\u1ed1i \u1ea5m tr\u00ean \u0111\u1ea3o", "C\u00e2u \u0111\u01b0\u1ee3c m\u1ed9t con c\u00e1 b\u1eb1ng c\u1ea7n c\u00e2u", "Ho\u00e0n th\u00e0nh m\u1ed9t \u0111\u01a1n c\u1ee7a Hana, Ren ho\u1eb7c Yui", "\u0110\u1eb7t ch\u00e2n t\u1edbi Nether", "V\u01b0\u1ee3t m\u1ed9t t\u1ea7ng m\u1edbi c\u00f3 th\u1ee7 l\u0129nh", "V\u01b0\u1ee3t m\u1ed9t t\u1ea7ng m\u1edbi c\u00f3 c\u1ed5ng \u0111\u1ecf"};
    static final String[] GIFTS = new String[]{"Hai gh\u1ebf anh \u0111\u00e0o", "B\u00e0n anh \u0111\u00e0o", "T\u1ee7 s\u00e1ch anh \u0111\u00e0o", "T\u1ee7 \u00e1o anh \u0111\u00e0o", "C\u1ea7n c\u00e2u s\u1eaft", "M\u00f3c c\u00e2u ph\u00e1t s\u00e1ng", "Tinh th\u1ec3 bi\u1ec3n \u00d712", "\u0110\u00e8n bi\u1ec3n \u00d78"};
    static final String[] ITEM = new String[]{"mcwfurnitures:cherry_chair 2", "mcwfurnitures:cherry_table", "mcwfurnitures:cherry_bookshelf", "mcwfurnitures:cherry_wardrobe", "aquaculture:iron_fishing_rod", "aquaculture:glowstone_hook", "minecraft:prismarine_crystals 12", "minecraft:sea_lantern 8"};
    static final int[] COST = new int[]{2, 2, 3, 3, 3, 2, 3, 4};
    static final int[] COLOR = new int[]{-6688089, -21563, -8135425, -20622, -5592065, -21438, -9705292, -1180287, -6035457, -681253, -1470103, -31397};

    Spirits() {
    }

    static int small(Journey journey, String string) {
        return journey.read(string).min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue();
    }

    static int pet(Journey journey) {
        return Math.min(11, Spirits.small(journey, "activeSpirit"));
    }

    static int timer(int n) {
        return 90 - Math.min(10, n / 20) * 3;
    }

    static State state(Journey journey) {
        return new State(Spirits.pet(journey), Spirits.small(journey, "spiritCd"), Spirits.small(journey, "stamps") & 0xFFF, Spirits.small(journey, "angler"), Spirits.small(journey, "deliveries"), journey.best().min(BigInteger.valueOf(100L)).intValue(), Spirits.small(journey, "seeds"), Spirits.small(journey, "bond0"), Spirits.small(journey, "bond1"), Spirits.small(journey, "bond2"), Spirits.small(journey, "bond3"), Spirits.small(journey, "bond4"), Spirits.small(journey, "bond5"), Spirits.small(journey, "bond6"), Spirits.small(journey, "bond7"), Spirits.small(journey, "bond8"), Spirits.small(journey, "bond9"), Spirits.small(journey, "bond10"), Spirits.small(journey, "bond11"));
    }

    static boolean select(Journey journey, int n) {
        if (!Spirits.state(journey).open(n)) {
            return false;
        }
        journey.save("activeSpirit", BigInteger.valueOf(n));
        return true;
    }

    static boolean activate(Journey journey) {
        State state = Spirits.state(journey);
        if (state.cd != 0 || !state.open(state.pet)) {
            return false;
        }
        journey.save("spiritCd", BigInteger.valueOf(Spirits.timer(state.bond(state.pet))));
        return true;
    }

    static boolean spend(Journey journey, int n) {
        if (n < 0 || n >= COST.length || Spirits.small(journey, "seeds") < COST[n]) {
            return false;
        }
        journey.add("seeds", -COST[n]);
        return true;
    }

    static int mark(Journey journey, int n) {
        int n2 = Spirits.small(journey, "stamps") & 0xFFF;
        int n3 = n & ~n2 & 0xFFF;
        if (n3 == 0) {
            return 0;
        }
        journey.save("stamps", BigInteger.valueOf(n2 | n3));
        journey.add("seeds", Integer.bitCount(n3) + ((n2 | n3) == 4095 ? 8 : 0));
        return n3;
    }

    static boolean bond(Journey journey, int n) {
        if (n <= 0 || n > 20) {
            throw new IllegalArgumentException();
        }
        String string = "bond" + Spirits.pet(journey);
        boolean bl = journey.read(string).mod(BigInteger.valueOf(20L)).intValue() + n >= 20;
        journey.add(string, n);
        if (bl) {
            journey.add("seeds", 1);
        }
        return bl;
    }

    static int place(String string, String string2, long l, int n, int n2, int n3, boolean bl, boolean bl2, boolean bl3) {
        if (string.equals("minecraft:the_nether")) {
            return 512;
        }
        if (string.equals("isekai:maydao")) {
            if (n2 >= 285 && n2 <= 286 && n >= 4 && n <= 9 && n3 >= 13 && n3 <= 16) {
                return 64;
            }
            return n2 >= 286 && n2 < 290 && n >= -5 && n <= 5 && n3 >= -12 && n3 <= -6 ? 32 : 0;
        }
        if (!string.equals("minecraft:overworld")) {
            return 0;
        }
        int n4 = 0;
        if (bl && Math.floorMod(l, 24000) < 2000) {
            n4 |= 1;
        }
        if (bl && bl2 && n2 >= 150) {
            n4 |= 2;
        }
        if (bl3 && string2.contains("ocean")) {
            n4 |= 4;
        }
        if (n2 < -20) {
            n4 |= 8;
        }
        if (string2.endsWith(":cherry_grove") || string2.endsWith(":flower_forest") || string2.endsWith(":meadow")) {
            n4 |= 0x10;
        }
        return n4;
    }

    record State(int pet, int cd, int mask, int fish, int orders, int best, int seeds, int a, int b, int c, int d, int e, int f, int g, int h, int i, int l, int m, int n) {
        State(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, int n10, int n11) {
            this(n, n2, n3, n4, n5, n6, n7, n8, n9, n10, n11, 0, 0, 0, 0, 0, 0, 0, 0);
        }

        State {
            if (n < 0 || n > 11) {
                throw new IllegalArgumentException();
            }
        }

        int bond(int n) {
            return switch (n) {
                case 1 -> this.b;
                case 2 -> this.c;
                case 3 -> this.d;
                case 4 -> this.e;
                case 5 -> this.f;
                case 6 -> this.g;
                case 7 -> this.h;
                case 8 -> this.i;
                case 9 -> this.l;
                case 10 -> this.m;
                case 11 -> this.n;
                default -> this.a;
            };
        }

        boolean open(int n) {
            return switch (n) {
                case 0 -> true;
                case 1 -> {
                    if (this.orders >= 3) {
                        yield true;
                    }
                    yield false;
                }
                case 2 -> {
                    if (this.fish >= 5) {
                        yield true;
                    }
                    yield false;
                }
                case 3 -> {
                    if (this.best >= 5) {
                        yield true;
                    }
                    yield false;
                }
                case 4 -> {
                    if ((this.mask & 8) != 0) {
                        yield true;
                    }
                    yield false;
                }
                case 5 -> {
                    if (this.orders >= 8) {
                        yield true;
                    }
                    yield false;
                }
                case 6 -> {
                    if (this.best >= 20) {
                        yield true;
                    }
                    yield false;
                }
                case 7 -> {
                    if (Integer.bitCount(this.mask) >= 6) {
                        yield true;
                    }
                    yield false;
                }
                case 8 -> {
                    if ((this.mask & 0x200) != 0) {
                        yield true;
                    }
                    yield false;
                }
                case 9 -> {
                    if (this.fish >= 30) {
                        yield true;
                    }
                    yield false;
                }
                case 10 -> {
                    if (this.orders >= 20) {
                        yield true;
                    }
                    yield false;
                }
                case 11 -> {
                    if (this.best >= 100) {
                        yield true;
                    }
                    yield false;
                }
                default -> false;
            };
        }

        String how(int n) {
            return switch (n) {
                case 1 -> "Giao " + Math.min(3, this.orders) + "/3";
                case 2 -> "C\u00e2u " + Math.min(5, this.fish) + "/5";
                case 3 -> "T\u1ea7ng " + Math.min(5, this.best) + "/5";
                case 4 -> "Hang s\u00e2u";
                case 5 -> "Giao 8 \u0111\u01a1n";
                case 6 -> "T\u1ea7ng 20";
                case 7 -> "6 d\u1ea5u";
                case 8 -> "Nether";
                case 9 -> "C\u00e2u 30 c\u00e1";
                case 10 -> "Giao 20 \u0111\u01a1n";
                case 11 -> "T\u1ea7ng 100";
                default -> "S\u1eb5n c\u00f3";
            };
        }

        void write(FriendlyByteBuf friendlyByteBuf) {
            for (int n : new int[]{this.pet, this.cd, this.mask, this.fish, this.orders, this.best, this.seeds, this.a, this.b, this.c, this.d, this.e, this.f, this.g, this.h, this.i, this.l, this.m, this.n}) {
                friendlyByteBuf.m_130130_(n);
            }
        }

        static State read(FriendlyByteBuf friendlyByteBuf) {
            return new State(friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_(), friendlyByteBuf.m_130242_());
        }
    }
}

