/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.Random;
import vn.isekai.Archipelago;

final class Fairground {
    static final int X = -40;
    static final int Z = -33;
    static final String[] paint = new String[]{"pink", "yellow", "cyan", "lime", "purple", "orange", "blue", "red", "white"};

    Fairground() {
    }

    static void add(Archipelago archipelago) {
        int n;
        int n2;
        int n32;
        int n4;
        int n5;
        int n6;
        Random random = new Random(7107L);
        for (n6 = -53; n6 <= -27; ++n6) {
            for (n5 = -47; n5 <= -20; ++n5) {
                n4 = n6 - -40;
                n32 = n5 - -33;
                double d = Math.hypot(n4, (double)n32 * 0.97);
                if (d > 12.65 + 0.6 * random.nextDouble()) continue;
                n2 = 2 + (int)((13.0 - d) * 0.74) + random.nextInt(3);
                archipelago.col(n6, n5, -n2, -2, random.nextInt(4) == 0 ? "basalt" : "tuff");
                archipelago.at(n6, -1, n5, "dirt");
                archipelago.at(n6, 0, n5, d < 10.0 || Math.abs(n4) <= 2 || n32 >= 8 && n4 < 0 && n4 >= -6 ? (d < 9.0 ? "spruce_planks" : "birch_planks") : "moss_block");
                if (d > 11.5 && (n32 <= 8 || n4 < -6 || n4 > -2)) {
                    archipelago.at(n6, 1, n5, "dark_oak_fence");
                } else if (d > 10.0 && Math.abs(n4) > 3 && (n32 < 8 || n4 < -6 || n4 > -2) && random.nextInt(3) == 0) {
                    archipelago.at(n6, 1, n5, "flowering_azalea");
                }
                if (!(d > 11.0) || random.nextInt(5) != 0) continue;
                archipelago.col(n6, n5, -n2 - 2, -n2 - 1, "amethyst_block");
            }
        }
        for (n6 = -9; n6 >= -22; --n6) {
            for (n5 = -46; n5 <= -42; ++n5) {
                int n7 = n4 = n5 == -46 || n5 == -42 ? 1 : 0;
                if (!archipelago.blocks.containsKey(new Archipelago.P(n5, 0, n6))) {
                    archipelago.at(n5, 0, n6, n4 != 0 ? "stripped_dark_oak_log" : (n5 == -44 && n6 % 3 == 0 ? "ochre_froglight" : "warped_planks"));
                }
                if (n4 == 0 || n6 > -10) continue;
                archipelago.at(n5, 1, n6, "dark_oak_fence");
                if (n6 % 5 != 0) continue;
                archipelago.col(n5, n6, 1, 3, "stripped_dark_oak_log");
                archipelago.at(n5, 4, n6, "ochre_froglight");
                archipelago.at(n5, 5, n6, "red_nether_brick_slab");
            }
        }
        for (n6 = -46; n6 <= -42; ++n6) {
            archipelago.at(n6, 6, -15, n6 % 2 == 0 ? "red_wool" : "white_wool");
        }
        for (n6 = 0; n6 < 9; ++n6) {
            n5 = -40 + (n6 % 3 - 1) * 4;
            n4 = -33 + (n6 / 3 - 1) * 4;
            archipelago.floor(n5, 0, n4, 1, 1, paint[n6] + "_concrete");
            archipelago.at(n5, 0, n4, paint[n6] + "_stained_glass");
            archipelago.at(n5, -1, n4, "sea_lantern");
        }
        for (n6 = -7; n6 <= 7; ++n6) {
            int[] nArray = new int[]{-1, 1};
            n4 = nArray.length;
            for (n32 = 0; n32 < n4; ++n32) {
                int n8 = nArray[n32];
                String string = n6 % 3 == 0 ? "pearlescent_froglight" : "dark_prismarine";
                archipelago.at(-40 + n6, 0, -33 + 7 * n8, string);
                archipelago.at(-40 + 7 * n8, 0, -33 + n6, string);
            }
        }
        for (int n32 : new int[]{-1, 1}) {
            int[] nArray = new int[]{-1, 1};
            int n9 = nArray.length;
            for (n2 = 0; n2 < n9; ++n2) {
                n = nArray[n2];
                int n10 = -40 + 7 * n32;
                int n11 = -33 + 7 * n;
                archipelago.col(n10, n11, 1, 6, "stripped_dark_oak_log");
                archipelago.at(n10, 1, n11, "gold_block");
                archipelago.at(n10, 7, n11, "pearlescent_froglight");
                archipelago.at(n10, 8, n11, "red_nether_brick_slab");
                for (int i = 1; i <= 6; ++i) {
                    int n12 = i < 3 ? 6 : 5;
                    archipelago.at(n10, n12, n11 - i * n, "chain");
                    if (i % 2 != 1) continue;
                    archipelago.at(n10, n12 - 1, n11 - i * n, i == 3 ? "pearlescent_froglight" : "ochre_froglight");
                }
                archipelago.at(n10, 5, -33, "chain");
            }
        }
        for (int n32 : new int[]{-1, 1}) {
            for (int i = -2; i <= 2; ++i) {
                int n13 = -40 + 10 * n32;
                archipelago.at(n13, 1, -33 + i, "spruce_slab");
                archipelago.at(n13 + n32, 1, -33 + i, "spruce_planks");
                if (Math.abs(i) == 2) {
                    archipelago.col(n13 + n32, -33 + i, 1, 4, "stripped_dark_oak_log");
                }
                for (n2 = -1; n2 <= 1; ++n2) {
                    archipelago.at(n13 + n2, 5 - Math.abs(n2), -33 + i, i % 2 == 0 ? "white_wool" : (n32 == 1 ? "orange_wool" : "cyan_wool"));
                }
            }
        }
        archipelago.at(-40, 1, -25, "dark_prismarine");
        archipelago.at(-40, 2, -25, "emerald_block");
        int n14 = -43;
        archipelago.floor(-40, 0, n14, 2, 2, "bamboo_mosaic");
        for (int n15 : new int[]{-1, 1}) {
            for (int i = -2; i <= 2; ++i) {
                archipelago.at(-40 + 2 * n15, 1, n14 + i, "bamboo_planks");
                if (n15 < 0 || Math.abs(i) == 2) {
                    archipelago.at(-40 + i, 1, n14 + 2 * n15, "bamboo_planks");
                }
                if (Math.abs(i) != 2) continue;
                archipelago.col(-40 + 2 * n15, n14 + i, 2, 8, "dark_oak_fence");
            }
        }
        archipelago.at(-40, 1, n14, "gold_block");
        archipelago.at(-40, 2, n14, "ochre_froglight");
        archipelago.floor(-40, 7, n14, 2, 2, "stripped_dark_oak_log");
        archipelago.at(-40, 6, n14, "pearlescent_froglight");
        int[] nArray = new int[]{2, 3, 4, 5, 6, 6, 6, 6, 5, 4, 3, 1};
        for (n4 = 0; n4 < nArray.length; ++n4) {
            for (n32 = -6; n32 <= 6; ++n32) {
                for (int i = -6; i <= 6; ++i) {
                    double d = Math.hypot(n32, i);
                    if (d > (double)nArray[n4] + 0.39 || d < (double)nArray[n4] - 1.2 && n4 > 0 && n4 < 11) continue;
                    n = (int)Math.floor(Math.atan2(i, n32) * 6.0 / Math.PI + 12.5);
                    archipelago.at(-40 + n32, 8 + n4, n14 + i, n4 == 5 || n4 == 6 ? ((n32 + i) % 3 == 0 ? "ochre_froglight" : "yellow_wool") : (n % 2 == 0 ? "red_wool" : "white_wool"));
                }
            }
        }
        archipelago.col(-40, n14, 20, 22, "stripped_dark_oak_log");
        archipelago.at(-39, 22, n14, "red_wool");
        archipelago.at(-38, 22, n14, "orange_wool");
    }
}

