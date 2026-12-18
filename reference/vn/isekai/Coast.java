/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import vn.isekai.Archipelago;

final class Coast {
    static final String stone = "polished_blackstone_bricks";
    static final String wood = "spruce_planks";
    static final String pearl = "calcite";
    static final String ochre = "ochre_froglight";
    static final String sky = "warped_planks";
    static final String rim = "polished_deepslate";
    static final String fire = "shroomlight";
    static final String red = "red_nether_bricks";
    static final int[][] lots = new int[][]{{-10, 77}, {10, 77}, {-10, 95}, {10, 95}};
    static final int[][] farms = new int[][]{{36, 80}, {43, 80}, {36, 92}, {43, 92}};
    static final int[][] ore = new int[][]{{-14, 86}, {14, 86}, {-3, 73}, {3, 73}, {-3, 99}, {3, 99}};
    static final int[][] seals = new int[][]{{-48, 78}, {-32, 78}, {-48, 94}};
    static final int[][] gates = new int[][]{{-5, 60}, {0, 83}, {39, 86}, {-28, 86}, {0, 116}, {-5, 51}};
    static final int[][] pillars = new int[][]{{-6, 121}, {6, 121}, {-6, 129}, {6, 129}};
    static final String[] dye = new String[]{"pink", "cyan", "lime", "orange"};
    static final String[] mineral = new String[]{"stripped_oak_log", "stripped_oak_log", "raw_iron_block", "raw_iron_block", "stripped_oak_log", "raw_iron_block"};

    Coast() {
    }

    static void island(Archipelago archipelago, int n, int n2, int n3, int n4, int n5) {
        Random random = new Random(n * 7 + n2);
        for (int i = -n3; i <= n3; ++i) {
            for (int j = -n4; j <= n4; ++j) {
                String string;
                double d = Math.pow(Math.pow((double)Math.abs(i) / ((double)n3 + 0.4), 3.0) + Math.pow((double)Math.abs(j) / ((double)n4 + 0.4), 3.0), 0.3333333333333333);
                if (d > 1.0) continue;
                int n6 = n + i;
                int n7 = n2 + j;
                int n8 = 2 + (int)((1.0 - d) * 8.0) + random.nextInt(3);
                archipelago.col(n6, n7, -n8, -2, n5 == 3 ? (random.nextBoolean() ? "blackstone" : "basalt") : (random.nextBoolean() ? "stone" : "tuff"));
                archipelago.at(n6, -1, n7, n5 == 3 ? rim : "dirt");
                String string2 = n5 == 3 ? stone : (n5 == 2 ? "moss_block" : (string = n5 == 1 ? "mossy_stone_bricks" : "grass_block"));
                archipelago.at(n6, 0, n7, Math.abs(i) <= 2 || Math.abs(j) <= 2 ? (n5 == 3 ? rim : (n5 == 2 ? "bamboo_planks" : "smooth_sandstone")) : string);
                if (d > 0.934) {
                    archipelago.at(n6, 1, n7, n5 == 3 ? "nether_brick_fence" : "dark_oak_fence");
                    if (random.nextInt(6) != 0) continue;
                    archipelago.col(n6, n7, -n8 - 2, -n8 - 1, n5 == 3 ? "magma_block" : "flowering_azalea_leaves");
                    continue;
                }
                if (!(d > 0.866) || Math.abs(j) <= 3 || Math.abs(i) <= 3 || random.nextInt(4) != 0) continue;
                archipelago.at(n6, 1, n7, n5 == 3 ? "gilded_blackstone" : "flowering_azalea");
            }
        }
    }

    static void path(Archipelago archipelago, int n, int n2, int n3, int n4, String string) {
        int n5 = Math.max(Math.abs(n - n3), Math.abs(n2 - n4));
        for (int i = 0; i <= n5; ++i) {
            for (int j = -2; j <= 2; ++j) {
                boolean bl;
                int n6 = n + Integer.signum(n3 - n) * i + (n3 == n ? j : 0);
                int n7 = n2 + Integer.signum(n4 - n2) * i + (n3 == n ? 0 : j);
                boolean bl2 = bl = Math.abs(j) == 2;
                archipelago.at(n6, 0, n7, bl ? "stripped_dark_oak_log" : (j == 0 && i % 4 == 0 ? ochre : string));
                archipelago.blocks.remove(new Archipelago.P(n6, 1, n7));
                if (!bl) continue;
                archipelago.at(n6, 1, n7, "dark_oak_fence");
                if (i % 6 != 3) continue;
                archipelago.col(n6, n7, 1, 3, "stripped_dark_oak_log");
                archipelago.at(n6, 4, n7, "pearlescent_froglight");
                archipelago.at(n6, 5, n7, "dark_prismarine_slab");
            }
        }
    }

    static void tree(Archipelago archipelago, int n, int n2, int n3) {
        archipelago.col(n, n2, 1, 5, "cherry_log");
        for (int i = -3; i <= 3; ++i) {
            for (int j = -3; j <= 3; ++j) {
                for (int k = 4; k <= 7; ++k) {
                    if (i * i + j * j + 2 * (k - 5) * (k - 5) > 10) continue;
                    archipelago.at(n + i, k, n2 + j, n3 == 0 ? "cherry_leaves" : "flowering_azalea_leaves");
                }
            }
        }
        archipelago.at(n + 1, 3, n2 + 1, ochre);
    }

    static void maze(Archipelago archipelago) {
        boolean[][] blArray = new boolean[9][9];
        for (int i = -49; i <= -31; ++i) {
            for (int j = 77; j <= 95; ++j) {
                archipelago.at(i, 0, j, "mossy_stone_bricks");
                archipelago.col(i, j, 1, 3, "azalea_leaves");
                if ((i & 1) != 1 || (j & 1) != 1) continue;
                archipelago.col(i, j, 1, 3, "stripped_dark_oak_log");
                archipelago.at(i, 4, j, (i + j) % 4 == 0 ? "pearlescent_froglight" : "flowering_azalea_leaves");
            }
        }
        Coast.carve(archipelago, blArray, 8, 4, new Random(110L));
        for (int n : new int[]{-31, -30}) {
            for (int i = 1; i <= 3; ++i) {
                archipelago.blocks.remove(new Archipelago.P(n, i, 86));
            }
        }
        for (int i = 0; i < 3; ++i) {
            int[] nArray = seals[i];
            archipelago.at(nArray[0], 0, nArray[1], dye[i] + "_glazed_terracotta");
            archipelago.at(nArray[0], 3, nArray[1], "pearlescent_froglight");
        }
    }

    static void carve(Archipelago archipelago, boolean[][] blArray, int n, int n2, Random random) {
        blArray[n][n2] = true;
        int n3 = n * 2 - 48;
        int n4 = n2 * 2 + 78;
        for (int i = 1; i <= 3; ++i) {
            archipelago.blocks.remove(new Archipelago.P(n3, i, n4));
        }
        if ((n + n2) % 3 == 0) {
            archipelago.at(n3, 0, n4, "verdant_froglight");
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>(List.of(Integer.valueOf(1), Integer.valueOf(2), Integer.valueOf(3), Integer.valueOf(4)));
        Collections.shuffle(arrayList, random);
        for (int n5 : arrayList) {
            int n6;
            int n7;
            int n8 = n5 == 1 ? 1 : (n7 = n5 == 2 ? -1 : 0);
            int n9 = n5 == 3 ? 1 : (n6 = n5 == 4 ? -1 : 0);
            if (n + n7 < 0 || n + n7 >= 9 || n2 + n6 < 0 || n2 + n6 >= 9 || blArray[n + n7][n2 + n6]) continue;
            for (int i = 1; i <= 3; ++i) {
                archipelago.blocks.remove(new Archipelago.P(n3 + n7, i, n4 + n6));
            }
            Coast.carve(archipelago, blArray, n + n7, n2 + n6, random);
        }
    }

    static void draw(Archipelago archipelago) {
        int n;
        int n2;
        int n3;
        int n4;
        int n5;
        int n6;
        int n7;
        int n8;
        Coast.island(archipelago, 0, 86, 19, 19, 0);
        Coast.island(archipelago, -40, 86, 13, 13, 1);
        Coast.island(archipelago, 40, 86, 13, 13, 2);
        Coast.island(archipelago, 0, 125, 15, 15, 3);
        Coast.path(archipelago, -5, 55, -5, 69, "cherry_planks");
        Coast.path(archipelago, -18, 86, -29, 86, sky);
        Coast.path(archipelago, 18, 86, 29, 86, "bamboo_mosaic");
        Coast.path(archipelago, 0, 104, 0, 112, "crimson_planks");
        for (n8 = 67; n8 <= 72; ++n8) {
            for (n7 = -6; n7 <= 1; ++n7) {
                archipelago.at(n7, 0, n8, "smooth_sandstone");
                archipelago.blocks.remove(new Archipelago.P(n7, 1, n8));
            }
        }
        for (n8 = -5; n8 <= 5; ++n8) {
            for (n7 = 81; n7 <= 91; ++n7) {
                archipelago.at(n8, 0, n7, Math.max(Math.abs(n8), Math.abs(n7 - 86)) == 5 ? "dark_prismarine" : (Math.abs(n8) == Math.abs(n7 - 86) ? ochre : "birch_planks"));
            }
        }
        for (n8 = 0; n8 < 4; ++n8) {
            n7 = lots[n8][0];
            n6 = lots[n8][1];
            archipelago.floor(n7, 0, n6, 4, 4, "bricks");
            archipelago.floor(n7, 0, n6, 3, 3, wood);
            archipelago.at(n7 - 3, 1, n6 + (n6 < 86 ? 5 : -5), "dark_prismarine");
            archipelago.at(n7 - 3, 2, n6 + (n6 < 86 ? 5 : -5), dye[n8] + "_glazed_terracotta");
            int n9 = farms[n8][0];
            n5 = farms[n8][1];
            archipelago.floor(n9, 0, n5, 2, 2, wood);
            archipelago.floor(n9, 0, n5, 1, 1, "rooted_dirt");
            archipelago.at(n9, 0, n5, "moss_block");
            archipelago.at(n9, 1, n5, "hay_block");
            archipelago.at(n9 - 2, 1, n5 - 2, "stripped_dark_oak_log");
            archipelago.at(n9 - 2, 2, n5 - 2, ochre);
        }
        for (n8 = 0; n8 < ore.length; ++n8) {
            n7 = ore[n8][0];
            n6 = ore[n8][1];
            archipelago.at(n7, 1, n6, "dark_prismarine");
            archipelago.at(n7, 2, n6, mineral[n8]);
        }
        for (int n9 : new int[]{-1, 1}) {
            int[] nArray = new int[]{-1, 1};
            n4 = nArray.length;
            for (n3 = 0; n3 < n4; ++n3) {
                int n10 = nArray[n3];
                Coast.tree(archipelago, n9 * 16, 86 + n10 * 6, 0);
                Coast.tree(archipelago, 40 + n9 * 8, 86 + n10 * 9, 1);
                archipelago.col(n9 * 3, 86 + n10 * 3, 1, 5, "stripped_dark_oak_log");
                archipelago.at(n9 * 3, 6, 86 + n10 * 3, "gold_block");
                for (int i = -3; i <= 3; ++i) {
                    archipelago.at(i, 6, 86 + n10 * 3, sky);
                }
            }
            for (n5 = -3; n5 <= 3; ++n5) {
                archipelago.at(n9 * 3, 6, 86 + n5, sky);
            }
            for (n5 = -3; n5 <= 3; ++n5) {
                if (n5 % 2 != 0) continue;
                archipelago.at(n5, 5, 86 + 3 * n9, "pearlescent_froglight");
            }
        }
        for (int i = 0; i < 4; ++i) {
            archipelago.floor(0, 7 + i, 86, 4 - i, 4 - i, i == 3 ? "gold_block" : (i == 0 ? "dark_prismarine" : sky));
        }
        archipelago.col(0, 86, 11, 13, "stripped_dark_oak_log");
        archipelago.at(1, 13, 86, "yellow_wool");
        archipelago.at(2, 13, 86, "orange_wool");
        archipelago.at(0, 1, 86, "lapis_block");
        archipelago.at(0, 2, 86, "sea_lantern");
        int[][] nArray = lots;
        n7 = nArray.length;
        for (n6 = 0; n6 < n7; ++n6) {
            int[] nArray2 = nArray[n6];
            for (n5 = -4; n5 <= 4; ++n5) {
                for (n4 = -4; n4 <= 4; ++n4) {
                    for (n3 = 1; n3 <= 8; ++n3) {
                        archipelago.blocks.remove(new Archipelago.P(nArray2[0] + n5, n3, nArray2[1] + n4));
                    }
                }
            }
        }
        Coast.maze(archipelago);
        for (n2 = 0; n2 < 4; ++n2) {
            int[] nArray3 = pillars[n2];
            archipelago.floor(nArray3[0], 0, nArray3[1], 1, 1, dye[n2] + "_concrete");
            archipelago.at(nArray3[0], 1, nArray3[1], rim);
            archipelago.at(nArray3[0], 2, nArray3[1], dye[n2] + "_stained_glass");
        }
        for (n2 = -9; n2 <= 9; ++n2) {
            int[] nArray4 = new int[]{-1, 1};
            n6 = nArray4.length;
            for (int i = 0; i < n6; ++i) {
                n5 = nArray4[i];
                archipelago.at(n2, 0, 125 + n5 * 7, red);
                archipelago.at(n5 * 9, 0, 125 + n2, red);
                if (n2 % 4 != 0) continue;
                archipelago.col(n5 * 11, 125 + n2, 1, 4, rim);
                archipelago.at(n5 * 11, 5, 125 + n2, fire);
            }
        }
        archipelago.at(0, 1, 115, "gilded_blackstone");
        archipelago.at(0, 2, 115, "redstone_block");
        for (int n11 : new int[]{-1, 1}) {
            archipelago.floor(n11 * 3, 1, 136, 1, 1, stone);
            for (n5 = 2; n5 <= 5; ++n5) {
                archipelago.floor(n11 * 3, n5, 136, 1, 1, rim);
            }
            for (n5 = 6; n5 <= 10; ++n5) {
                archipelago.floor(n11 * 6, n5, 135, 1, 1, n5 == 7 ? "gold_block" : stone);
            }
            archipelago.col(n11 * 3, 136, 15, 18, "bone_block");
            archipelago.col(n11 * 4, 136, 17, 19, "bone_block");
        }
        for (n = 5; n <= 11; ++n) {
            archipelago.floor(0, n, 136, 4, 2, n == 6 || n == 10 ? "gold_block" : stone);
        }
        for (n = 12; n <= 16; ++n) {
            archipelago.floor(0, n, 136, 2, 2, "polished_basalt");
        }
        for (int n12 : new int[]{-1, 1}) {
            archipelago.at(n12, 14, 133, fire);
            archipelago.at(n12, 15, 133, red);
        }
        archipelago.at(0, 8, 133, "redstone_block");
        archipelago.at(0, 9, 133, fire);
        archipelago.at(0, 12, 133, red);
    }
}

