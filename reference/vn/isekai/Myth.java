/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.math.BigInteger;

final class Myth {
    static final String[] JOB = new String[]{"Ki\u1ebfm s\u0129", "Ph\u00e1p s\u01b0", "S\u00e1t th\u1ee7", "Cung th\u1ee7", "Tri\u1ec7u h\u1ed3i s\u01b0", "Tu s\u0129", "K\u1ef5 s\u0129", "K\u1ebb mang \u1ea5n"};
    static final String[] PATH = new String[]{"Ki\u1ebfm th\u00e1nh", "Cu\u1ed3ng chi\u1ebfn", "Ma ki\u1ebfm s\u0129", "\u0110\u1ea1i hi\u1ec1n gi\u1ea3", "Th\u1eddi thu\u1eadt s\u01b0", "Ph\u00e1p s\u01b0 nguy\u00ean t\u1ed1", "B\u00f3ng \u0111\u00eam", "\u0110\u1ed9c s\u01b0", "Song \u0111ao", "Th\u1ea7n x\u1ea1", "Th\u1ee3 s\u0103n", "Cung ma ph\u00e1p", "Ng\u1ef1 long", "Ch\u1ee7 r\u1eebng", "G\u1ecdi h\u1ed3n", "D\u01b0\u01a1ng quang", "Th\u1ee7 \u1ea5n", "Th\u1ea7n y", "Ti\u00ean phong", "Thi\u1ebft v\u1ec7", "H\u1ed9 v\u01b0\u01a1ng", "\u1ea4n h\u1ecfa", "\u1ea4n b\u0103ng", "\u1ea4n tinh t\u00fa"};
    static final String[] ART = new String[]{"Nh\u1ea5t ki\u1ebfm", "Li\u1ec7t huy\u1ebft", "Kh\u1eafc \u1ea5n", "H\u1ed3i nguy\u00ean", "Ng\u01b0ng th\u1eddi", "B\u00e3o tuy\u1ebft", "\u1ea8n th\u00e2n", "Suy ki\u1ec7t", "Song \u1ea3nh", "Xuy\u00ean gi\u00e1p", "Tr\u00f3i ch\u00e2n", "T\u00ean s\u1ea5m", "Long uy", "M\u1ea1ch s\u1ed1ng", "\u00c1m ch\u00fa", "Th\u00e1nh ca", "K\u1ebft gi\u1edbi", "Su\u1ed1i l\u00e0nh", "Xung phong", "Kim c\u01b0\u01a1ng", "Ph\u00f9 h\u1ed9", "H\u1ecfa v\u0169", "H\u00e0n v\u1ef1c", "Tinh quang"};
    static final String[] EFFECT = new String[]{"strength", "strength", "weakness", "regeneration", "slowness", "slowness", "invisibility", "weakness", "speed", "strength", "slowness", "glowing", "strength", "regeneration", "weakness", "regeneration", "resistance", "regeneration", "speed", "resistance", "absorption", "fire_resistance", "slowness", "absorption"};
    static final String[] ELEMENT = new String[]{"flame", "snowflake", "electric_spark", "end_rod", "happy_villager", "soul_fire_flame"};
    static final String[] FORM = new String[]{"H\u1ecfa ho\u00e0n", "L\u00f5i b\u0103ng", "Th\u1eadp l\u00f4i", "Thi\u00ean th\u1ea1ch", "Song nguy\u1ec7t", "B\u00e3o c\u00e1t", "H\u00e0nh lang s\u00e9t", "\u0110\u1ecba ch\u1ea5n", "V\u1ebft n\u1ee9t", "H\u1ea3i tri\u1ec1u", "Li\u00eam nguy\u1ec7t", "T\u1ee9 tr\u1ee5"};
    static final String[] HINT = new String[]{"Ra ngo\u00e0i v\u00f2ng 5 \u00f4", "V\u00e0o t\u00e2m trong 5 \u00f4", "N\u00e9 hai tr\u1ee5c, ch\u1ea1y ch\u00e9o", "R\u1eddi d\u1ea5u ch\u00e2n \u0111\u00e3 kh\u00f3a", "N\u00e9 c\u1ea3 hai v\u00f2ng", "Ra ph\u00eda \u0110\u00f4ng, X \u2265 2", "Tr\u00e1nh hai d\u1ea3i d\u1ecdc", "\u0110\u1ee9ng g\u1ea7n ho\u1eb7c ngo\u00e0i v\u00e0nh", "R\u1eddi c\u1ea3 hai \u0111\u01b0\u1eddng ch\u00e9o", "V\u00e0o d\u1ea3i gi\u1eefa, |Z| \u2264 3", "Ra ph\u00eda B\u1eafc, Z \u2264 -2", "Tr\u00e1nh b\u1ed1n tr\u1ee5"};
    static final String[] FX = new String[]{"flame", "snowflake", "electric_spark", "soul_fire_flame", "end_rod", "ash", "electric_spark", "crit", "dragon_breath", "splash", "reverse_portal", "wax_on"};
    static final String[] SOUND = new String[]{"item.firecharge.use", "block.glass.break", "entity.lightning_bolt.impact", "entity.blaze.shoot", "block.amethyst_block.chime", "entity.husk.ambient", "block.respawn_anchor.charge", "entity.iron_golem.attack", "entity.enderman.teleport", "entity.dolphin.splash", "block.beacon.activate", "block.anvil.land"};
    static final String[] TOWN = new String[]{"V\u00e2n L\u0129nh", "Ng\u1ecdc C\u1ea3ng", "X\u00edch Sa"};
    static final String[] EVENT = new String[]{"M\u01b0a sao", "S\u01b0\u01a1ng l\u1ea1nh", "V\u00e2y th\u00e0nh", "\u0110\u00eam h\u1ed9i"};
    static final String[] SIDE = new String[]{"Kho c\u1ed5", "Tr\u1ea1m ngh\u1ec9", "Kh\u00e1ch bu\u00f4n", "Sinh t\u1ed3n", "H\u1ed9 t\u1ed1ng", "Truy t\u00ecm", "B\u00e0n \u1ea5n", "B\u1eaby l\u1eeda"};
    static final String[] PET = new String[]{"H\u1ecfa", "B\u0103ng", "S\u00e9t", "Tinh t\u00fa", "M\u1ed9c", "Linh h\u1ed3n"};
    static final String[] CHAPTER = new String[]{"Ng\u01b0\u1eddi gi\u1eef \u0111\u00e8n", "C\u00e1nh c\u1eeda \u0111\u1ea7u ti\u00ean", "D\u1ea5u \u1ea5n th\u1ee7 l\u0129nh", "Con \u0111\u01b0\u1eddng t\u01a1 l\u1ee5a", "L\u1eddi th\u1ec1 tam th\u00e0nh", "Kh\u00fac ca b\u00ecnh minh"};
    static final String[] TASK = new String[]{"Ch\u1ecdn t\u1ed9c v\u00e0 ngh\u1ec1", "Th\u1eafng 1 t\u1ea7ng m\u1edbi", "Th\u1eafng 1 t\u1ea7ng boss m\u1edbi", "Giao 1 chuy\u1ebfn h\u00e0ng", "Gh\u00e9 \u0111\u1ee7 3 th\u00e0nh", "Th\u1eafng 3 boss m\u1edbi"};
    static final String[] BIOME = new String[]{"R\u1eebng v\u00f2m ng\u1ecdc", "\u0110\u1ea5u tr\u01b0\u1eddng b\u1eadc thang", "C\u1ea7u t\u00e0u th\u1ee7y tinh", "\u0110\u01b0\u1eddng h\u1ea7m m\u1ecf", "H\u1ebbm th\u1ea1ch anh", "S\u00e2n \u0111\u1ec1n m\u1eb7t tr\u1eddi", "Ph\u1ebf th\u00e0nh chia c\u00e1nh", "\u0110\u1ed9ng b\u0103ng lam", "T\u00e0n t\u00edch bi\u1ec3n s\u00e2u", "N\u00fai tro \u0111en", "Th\u00e0nh \u0111\u1ed3ng", "\u0110i\u1ec7n san h\u00f4", "R\u1eebng \u0111\u1ecf", "R\u1eebng lam", "M\u00e2y t\u00edm", "L\u00e2u \u0111\u00e0i tuy\u1ebft", "V\u1ef1c h\u1eafc th\u1ea1ch", "L\u0169y sa m\u1ea1c", "B\u1ea3o kh\u1ed1", "\u0110\u1ea3o n\u1ea5m", "Ph\u00e1o \u0111\u00e0i s\u1eaft", "\u0110\u1ed3i anh \u0111\u00e0o", "Hang r\u00eau", "Th\u01b0 vi\u1ec7n", "B\u1ebfn b\u00ecnh minh", "\u0110i\u1ec7n l\u01b0u ly", "L\u00e0ng tr\u00fac", "\u0110\u1ea3o cu\u1ed1i", "H\u1ea7m \u0111\u00e1 phi\u1ebfn", "Cung \u0111i\u1ec7n sao"};
    static final String[] TILE = "mossy_stone_bricks polished_blackstone_bricks dark_prismarine spruce_planks smooth_basalt cut_sandstone cracked_stone_bricks packed_ice prismarine blackstone cut_copper prismarine_bricks crimson_planks warped_planks purpur_block snow_block obsidian red_sandstone yellow_terracotta mushroom_stem iron_block cherry_planks moss_block oak_planks orange_terracotta blue_terracotta bamboo_planks end_stone_bricks deepslate_tiles quartz_bricks".split(" ");
    static final String[] TRIM = "moss_block red_nether_bricks prismarine stripped_dark_oak_log amethyst_block smooth_sandstone polished_andesite blue_ice cyan_terracotta magma_block oxidized_copper pink_terracotta nether_wart_block warped_wart_block purple_concrete light_blue_concrete crying_obsidian cut_red_sandstone gold_block red_mushroom_block gray_concrete white_terracotta rooted_dirt bookshelf acacia_planks lapis_block bamboo_mosaic purpur_pillar polished_deepslate black_concrete".replace("magma_block", "nether_bricks").split(" ");
    static final String[] GLOW = new String[]{"sea_lantern", "shroomlight", "glowstone", "pearlescent_froglight", "verdant_froglight", "ochre_froglight"};
    static final String[] FAMILY = new String[]{"H\u1ecfa t\u01b0\u1edbng", "B\u0103ng v\u1ec7", "L\u00f4i \u1ea3nh", "Nguy\u1ec7t s\u01b0", "\u0110\u1ecba v\u01b0\u01a1ng", "Tinh \u0110\u1ebf"};
    static final String[] TRAIT = new String[]{"Xung k\u00edch sau chi\u00eau", "Khi\u00ean b\u0103ng \u2022 N\u00e9 \u0111\u1ec3 ph\u00e1", "Chu\u1ed7i s\u00e9t nhanh", "\u1ea2o \u1ea3nh \u2022 \u0110\u1ecdc v\u00f2ng th\u1eadt", "\u0110\u1ecba gi\u00e1p \u2022 N\u00e9 \u0111\u1ec3 b\u00e0o", "Tinh v\u00e2n \u2022 Li\u00ean chi\u00eau"};

    Myth() {
    }

    static int index(int n, int n2) {
        return n > 0 && n <= 8 && n2 > 0 && n2 <= 3 ? (n - 1) * 3 + n2 - 1 : -1;
    }

    static int tier(int n) {
        return n >= 15 ? 3 : (n >= 6 ? 2 : (n >= 2 ? 1 : 0));
    }

    static int phase(int n, int n2) {
        return n2 <= 0 ? 0 : ((long)n * 100L <= 30L * (long)n2 ? 3 : ((long)n * 100L <= 65L * (long)n2 ? 2 : 1));
    }

    static int theme(BigInteger bigInteger) {
        return Math.floorMod(bigInteger.subtract(BigInteger.ONE).mod(BigInteger.valueOf(30L)).intValue() * 7, 30);
    }

    static int pattern(BigInteger bigInteger) {
        int n = bigInteger.mod(BigInteger.valueOf(100L)).intValue();
        return Math.floorMod(37 * n + 13, 100);
    }

    static int side(BigInteger bigInteger) {
        return Math.floorMod(bigInteger.hashCode() * 31 + Myth.pattern(bigInteger) / 7, 8);
    }

    static int form(BigInteger bigInteger, int n, int n2) {
        int n3 = bigInteger.mod(BigInteger.valueOf(1200L)).intValue();
        int n4 = Math.max(0, n3 / 5 - 1 - n3 / 25);
        int n5 = n3 % 100 == 0 ? 11 : (n3 % 50 == 0 ? 8 : (n3 % 25 == 0 ? 4 : (n4 * 7 + 3) % 12));
        int n6 = switch (n3 / 5 % 4) {
            case 0 -> 5;
            case 1 -> 7;
            case 2 -> 11;
            default -> 1;
        };
        return Math.floorMod(n5 + (n - 1) * 3 + n2 * n6, 12);
    }

    static boolean safe(int n, double d, double d2, double d3, double d4) {
        double d5 = d * d + d2 * d2;
        return switch (n) {
            case 0 -> {
                if (d5 > 25.0) {
                    yield true;
                }
                yield false;
            }
            case 1 -> {
                if (d5 <= 25.0) {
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
                if (Math.hypot(d - d3, d2 - d4) > 3.5) {
                    yield true;
                }
                yield false;
            }
            case 4 -> {
                if (Math.hypot(d - 5.0, d2) > 4.0 && Math.hypot(d + 5.0, d2) > 4.0) {
                    yield true;
                }
                yield false;
            }
            case 5 -> {
                if (d >= 2.0) {
                    yield true;
                }
                yield false;
            }
            case 6 -> {
                if (Math.abs(Math.abs(d) - 5.0) > 1.5) {
                    yield true;
                }
                yield false;
            }
            case 7 -> {
                if (d5 < 16.0 || d5 > 49.0) {
                    yield true;
                }
                yield false;
            }
            case 8 -> {
                if (Math.abs(Math.abs(d) - Math.abs(d2)) > 2.0) {
                    yield true;
                }
                yield false;
            }
            case 9 -> {
                if (Math.abs(d2) <= 3.0) {
                    yield true;
                }
                yield false;
            }
            case 10 -> {
                if (d2 <= -2.0) {
                    yield true;
                }
                yield false;
            }
            default -> Math.hypot(Math.abs(d) - 5.0, Math.abs(d2) - 5.0) > 3.0;
        };
    }

    static int price(int n, int n2, int n3) {
        int n4 = 45 + Math.floorMod((long)n * 17L + (long)n2 * 11L, 21);
        return (int)Math.max(15L, (long)n4 - 3L * (long)Math.max(0, n3));
    }

    static int production(int n, int n2, int n3, int n4) {
        return Math.min(30, n4 + Math.min(3, Math.max(0, n)) * Math.min(n2, 3) * Math.min(n3, 3));
    }

    static int city(double d, double d2) {
        int n = (int)Math.round(d / 64.0) + 1;
        return n >= 0 && n < 3 && Math.abs(d - (double)((n - 1) * 64)) <= 15.0 && Math.abs(d2) <= 15.0 ? n : -1;
    }
}

