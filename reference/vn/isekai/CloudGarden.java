/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import vn.isekai.Archipelago;

final class CloudGarden {
    CloudGarden() {
    }

    static void draw(Archipelago archipelago) {
        int n;
        int n2;
        int n3;
        int n4;
        int n52;
        for (int n52 : Archipelago.S) {
            int n6;
            int n7;
            int n8 = 25 * n52;
            archipelago.island(n8, 44, 11, 11, n52 < 0 ? 0 : 3);
            for (n4 = -2; n4 <= 2; ++n4) {
                for (int i = 30; i <= 40; ++i) {
                    n7 = n8 + n4;
                    for (n6 = 1; n6 < 4; ++n6) {
                        archipelago.blocks.remove(new Archipelago.P(n7, n6, i));
                    }
                    archipelago.at(n7, 0, i, Math.abs(n4) == 2 ? "stripped_dark_oak_log" : (n4 == 0 ? "birch_planks" : "spruce_planks"));
                    if (Math.abs(n4) != 2 || i <= 31 || i >= 39) continue;
                    archipelago.at(n7, 1, i, "dark_oak_fence");
                    archipelago.at(n7, -1, i, "stripped_dark_oak_log");
                    if (i % 4 != 1) continue;
                    archipelago.post(n7, i, 3);
                }
            }
            archipelago.arch(n8, 37, 3, 8, true);
            for (n4 = -2; n4 <= 2; ++n4) {
                archipelago.at(n8 + n4, 0, 30, n4 == 0 ? "ochre_froglight" : (n52 < 0 ? "dark_prismarine" : "warped_planks"));
            }
            for (n4 = 0; n4 < 8; ++n4) {
                double d = (double)n4 * Math.PI / 4.0;
                n6 = n8 + (int)Math.round(8.0 * Math.sin(d));
                int n9 = 44 + (int)Math.round(8.0 * Math.cos(d));
                if (n4 == 4) continue;
                archipelago.post(n6, n9, 3);
            }
            for (n4 = -4; n4 <= 4; ++n4) {
                for (int i = -4; i <= 4; ++i) {
                    n7 = n8 + n4;
                    n6 = 44 + i;
                    double d = Math.hypot(n4, i);
                    archipelago.at(n7, 0, n6, d < 2.0 ? "birch_planks" : (d < 3.6 ? (n52 < 0 ? "moss_block" : "spruce_planks") : (d < 4.5 ? (n52 < 0 ? "dark_prismarine" : "warped_planks") : "birch_planks")));
                    for (int j = 1; j <= 2; ++j) {
                        archipelago.blocks.remove(new Archipelago.P(n7, j, n6));
                    }
                }
            }
        }
        for (int i = 0; i < 9; ++i) {
            n3 = -27 + i % 3 * 2;
            n2 = 42 + i / 3 * 2;
            archipelago.at(n3, 0, n2, "pink_glazed_terracotta");
            archipelago.at(n3, -1, n2, "verdant_froglight");
        }
        int[] nArray = Archipelago.S;
        n3 = nArray.length;
        for (n2 = 0; n2 < n3; ++n2) {
            n52 = nArray[n2];
            archipelago.tree(-25 + n52 * 6, 47, 8, true);
            for (int i = 40; i <= 49; ++i) {
                if (i == 47) continue;
                n4 = -25 + n52 * 5;
                archipelago.at(n4, 0, i, "moss_block");
                archipelago.at(n4, 1, i, (new String[]{"pink_tulip", "allium", "blue_orchid", "lily_of_the_valley"})[i % 4]);
            }
            for (int n7 : new int[]{40, 48}) {
                archipelago.col(-25 + n52 * 5, n7, 1, 6, "stripped_cherry_log");
            }
        }
        for (n = -6; n <= 6; ++n) {
            for (n3 = 39; n3 <= 49; ++n3) {
                n2 = 11 - (n * n + 3) / 7;
                int n10 = n52 = n3 == 40 || n3 == 48 || n == 0 ? 1 : 0;
                archipelago.at(-25 + n, n2, n3, n52 != 0 ? (Math.abs(n) % 3 == 0 ? "verdant_froglight" : "warped_planks") : ((n + n3) % 3 == 0 ? "lime_stained_glass" : "white_stained_glass"));
                if (Math.abs(n) != 6 || n3 % 2 != 0) continue;
                archipelago.col(-25 + n, n3, n2 - 1 - n3 % 3, n2 - 1, "flowering_azalea_leaves");
            }
        }
        archipelago.lantern(-25, 8, 44, "pearlescent_froglight");
        archipelago.at(-25, 0, 49, "verdant_froglight");
        for (n = -4; n <= 4; ++n) {
            for (n3 = -2; n3 <= 2; ++n3) {
                archipelago.at(25 + n, 0, 44 + n3, "spruce_planks");
            }
            archipelago.at(25 + n, 0, 47, "stripped_dark_oak_log");
        }
        for (n = 0; n < 5; ++n) {
            n3 = 21 + n * 2;
            archipelago.at(n3, 1, 46, "warped_planks");
            archipelago.at(n3, 2, 46, "ochre_froglight");
            archipelago.at(n3, 3, 46, "deepslate_tile_slab");
            archipelago.at(n3, 0, 45, "gold_block");
        }
        for (n = -8; n <= 8; ++n) {
            n3 = 3 - Math.abs(n) / 3;
            for (n2 = -n3; n2 <= n3; ++n2) {
                n52 = 25 + n;
                int n11 = 50 + n2;
                n4 = Math.abs(n) > 6 ? 3 : 2;
                archipelago.col(n52, n11, 0, n4, n2 == n3 || n2 == -n3 ? "stripped_dark_oak_log" : "spruce_planks");
                archipelago.at(n52, n4, n11, Math.abs(n2) == n3 ? "stripped_mangrove_log" : "spruce_planks");
                if (Math.abs(n2) != n3) continue;
                archipelago.at(n52, n4 + 1, n11, Math.abs(n) % 3 == 0 ? "gold_block" : "dark_oak_fence");
            }
        }
        archipelago.col(25, 50, 3, 20, "stripped_dark_oak_log");
        archipelago.floor(25, 17, 50, 7, 0, "stripped_dark_oak_log");
        for (n = -6; n <= 6; ++n) {
            for (n3 = 6 + Math.abs(n) / 3; n3 < 17; ++n3) {
                n2 = 50 - (int)Math.round(2.0 * Math.sin((double)(n3 - 6) * Math.PI / 11.0));
                n52 = Math.abs(n) + Math.abs(n3 - 12);
                archipelago.at(25 + n, n3, n2, n52 == 3 ? "gold_block" : (n52 < 3 ? "cyan_wool" : (Math.abs(n) == 6 || n3 == 16 ? "blue_wool" : "white_wool")));
            }
        }
        archipelago.floor(27, 20, 50, 2, 0, "red_wool");
        archipelago.at(25, 21, 50, "ochre_froglight");
        for (int n52 : Archipelago.S) {
            archipelago.lantern(25 + n52 * 7, 15, 50, "verdant_froglight");
            archipelago.col(25 + n52 * 7, 50, 4, 12, "chain");
        }
        archipelago.balloon(34, 13, 45, "yellow_wool");
    }
}

