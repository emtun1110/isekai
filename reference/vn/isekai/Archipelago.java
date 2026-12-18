/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import vn.isekai.Chimes;
import vn.isekai.CloudGarden;
import vn.isekai.HarborFix;
import vn.isekai.SkyCourt;

final class Archipelago {
    static final int[] S = new int[]{-1, 1};
    static final int[] BX = new int[]{-41, -39, -37, -35};
    static final int[][] STARS = new int[][]{{0, -25}, {-7, -30}, {-4, -35}, {4, -35}, {7, -30}};
    static final int[][] FERRY = new int[][]{{-38, 5}, {38, 7}, {0, -29}, {0, 8}, {-25, 39}, {25, 39}};
    static final String[] DYES = new String[]{"red", "yellow", "lime", "light_blue"};
    static final String red = "red_nether_bricks";
    static final String beam = "stripped_mangrove_log";
    static final String ash = "stripped_dark_oak_log";
    static final String gold = "gold_block";
    static final String roof = "deepslate_tiles";
    static final String edge = "deepslate_tile_slab";
    static final String tile = "dark_prismarine";
    static final String lamp = "ochre_froglight";
    static final String mint = "verdant_froglight";
    static final String pink = "pearlescent_froglight";
    static final String wood = "spruce_planks";
    static final String pale = "birch_planks";
    static final String rail = "dark_oak_fence";
    static final String white = "calcite";
    static final String blue = "warped_planks";
    final Map<P, String> blocks = new LinkedHashMap<P, String>();
    final Random rng = new Random(120008L);
    static final int[][] FOX = new int[][]{{-38, 32}, {38, 32}, {0, 52}};

    void at(int n, int n2, int n3, String string) {
        this.blocks.put(new P(n, n2, n3), string);
    }

    void col(int n, int n2, int n3, int n4, String string) {
        for (int i = n3; i <= n4; ++i) {
            this.at(n, i, n2, string);
        }
    }

    void floor(int n, int n2, int n3, int n4, int n5, String string) {
        for (int i = -n4; i <= n4; ++i) {
            for (int j = -n5; j <= n5; ++j) {
                this.at(n + i, n2, n3 + j, string);
            }
        }
    }

    void island(int n, int n2, int n3, int n4, int n5) {
        String[] stringArray = new String[]{"tuff", "stone", "andesite", "cobblestone", "mossy_cobblestone", "smooth_basalt"};
        for (int i = -n3; i <= n3; ++i) {
            for (int j = -n4; j <= n4; ++j) {
                int n6;
                double d = Math.hypot((double)i / (double)n3, (double)j / (double)n4);
                if (d > 0.96 + 0.07 * this.rng.nextDouble()) continue;
                int n7 = n + i;
                int n8 = n2 + j;
                for (int k = n6 = 2 + (int)((1.0 - d) * 9.0) + this.rng.nextInt(3); k > 0; --k) {
                    this.at(n7, -k, n8, k == 1 ? "dirt" : stringArray[this.rng.nextInt(stringArray.length)]);
                }
                if (d > 0.83 && this.rng.nextInt(5) == 0) {
                    this.col(n7, n8, -n6 - 1 - this.rng.nextInt(4), -n6, "azalea_leaves");
                }
                this.at(n7, 0, n8, n5 == 3 ? "cherry_planks" : (this.rng.nextInt(4) == 0 ? "moss_block" : "grass_block"));
                if (!(d > 0.75) || this.rng.nextInt(3) != 0) continue;
                this.at(n7, 1, n8, this.rng.nextBoolean() ? "flowering_azalea" : "azalea");
            }
        }
    }

    void tree(int n, int n2, int n3, boolean bl) {
        this.col(n, n2, 1, n3, "cherry_log");
        for (int i = 0; i < 5; ++i) {
            int n4;
            int n5 = (new int[]{-2, 2, 0, 0, 0})[i];
            int n6 = (new int[]{0, 0, -2, 2, 0})[i];
            int n7 = n3 + (i == 4 ? 2 : 0);
            for (n4 = 1; n4 <= 2; ++n4) {
                this.col(n + n5 * n4 / 2, n2 + n6 * n4 / 2, n3 - 3 + n4, n3 - 2 + n4, "cherry_log");
            }
            n4 = bl ? 3 : 2;
            for (int j = -n4; j <= n4; ++j) {
                for (int k = -n4; k <= n4; ++k) {
                    for (int i2 = -1; i2 <= 1; ++i2) {
                        if (j * j + k * k + 3 * i2 * i2 > n4 * n4 + this.rng.nextInt(3)) continue;
                        this.at(n + n5 + j, n7 + i2, n2 + n6 + k, "cherry_leaves");
                    }
                }
            }
        }
        for (int n7 : S) {
            this.at(n + 3 * n7, n3 - 2, n2, "chain");
            this.at(n + 3 * n7, n3 - 3, n2, pink);
        }
    }

    void post(int n, int n2, int n3) {
        this.col(n, n2, 1, n3 - 1, ash);
        this.at(n, n3, n2, lamp);
        this.at(n, n3 + 1, n2, edge);
    }

    void lantern(int n, int n2, int n3, String string) {
        this.at(n, n2 + 1, n3, "chain");
        this.at(n, n2, n3, string);
        this.at(n, n2 - 1, n3, "red_stained_glass");
        this.at(n, n2 - 2, n3, gold);
    }

    void arch(int n, int n2, int n3, int n4, boolean bl) {
        for (int n5 : S) {
            int n6 = n + (bl ? n3 * n5 : 0);
            int n7 = n2 + (bl ? 0 : n3 * n5);
            this.col(n6, n7, 1, n4, beam);
            this.at(n6, 1, n7, roof);
            this.at(n6, n4 - 2, n7, gold);
            this.lantern(n + (bl ? n5 * (n3 - 1) : 0), n4 - 3, n2 + (bl ? 0 : n5 * (n3 - 1)), lamp);
        }
        for (int i = -n3 - 2; i <= n3 + 2; ++i) {
            int n8 = n + (bl ? i : 0);
            int n9 = n2 + (bl ? 0 : i);
            if (Math.abs(i) <= n3 + 1) {
                this.at(n8, n4 - 1, n9, red);
            }
            this.at(n8, n4, n9, roof);
            this.at(n8, n4 + 1, n9, Math.abs(i) == n3 + 2 ? gold : edge);
        }
        this.at(n, n4 - 1, n2, gold);
        this.at(n, n4 - 2, n2, red);
    }

    void span(int n, int n2, int n3, int n4) {
        int n5 = Math.max(Math.abs(n - n3), Math.abs(n2 - n4));
        for (int i = 0; i <= n5; ++i) {
            int n6 = n + Math.round((float)((n3 - n) * i) / (float)n5);
            int n7 = n2 + Math.round((float)((n4 - n2) * i) / (float)n5);
            for (int j = -2; j <= 2; ++j) {
                int n8 = n6 + (n == n3 ? j : 0);
                int n9 = n7 + (n == n3 ? 0 : j);
                this.at(n8, 0, n9, Math.abs(j) == 2 ? beam : (j == 0 ? pale : wood));
                if (Math.abs(j) != 2 || i <= 0 || i >= n5) continue;
                this.at(n8, 1, n9, rail);
                this.at(n8, -1, n9, ash);
                if (i % 6 != 3) continue;
                this.post(n8, n9, 3);
                this.col(n8, n9, -3, -1, beam);
                this.at(n8, -4, n9, lamp);
            }
        }
    }

    void diagonal(int n) {
        for (int i = 0; i <= 30; ++i) {
            int n2 = n == 1 ? 30 - Math.round((float)i * 22.0f / 30.0f) : (38 - i) * n;
            int n3 = -4 - i;
            for (int j = -3; j <= 3; ++j) {
                int n4 = n2 + j * n;
                this.at(n4, 0, n3, Math.abs(j) == 3 ? beam : (Math.abs(j) <= 1 ? pale : wood));
                if (Math.abs(j) != 3 || i <= 1 || i >= 29) continue;
                this.at(n4, 1, n3, rail);
                this.at(n4, -1, n3, ash);
                if (i % 6 != 3) continue;
                this.post(n4, n3, 3);
                this.at(n4, -2, n3, lamp);
            }
        }
    }

    void eave(int n, int n2, int n3, int n4, int n5, boolean bl) {
        for (int i = -n4; i <= n4; ++i) {
            for (int j = -n5; j <= n5; ++j) {
                int n6 = Math.min(n4 - Math.abs(i), n5 - Math.abs(j));
                int n7 = n2 + n6 / 2 + (n6 == 0 && Math.abs(i) == n4 && Math.abs(j) == n5 ? 1 : 0);
                if (n6 == 0 && n7 > n2) {
                    this.at(n + i, n2, n3 + j, gold);
                }
                this.at(n + i, n7, n3 + j, n6 % 2 == 0 ? (bl ? "dark_prismarine_slab" : edge) : (bl ? tile : roof));
                if (n6 != 1) continue;
                this.at(n + i, n7 - 1, n3 + j, beam);
            }
        }
    }

    void pagoda() {
        int n;
        int n2;
        int n3;
        int n4;
        int n5 = -41;
        for (n4 = 0; n4 < 3; ++n4) {
            int n6;
            n3 = n4 * 6;
            n2 = 5 - n4;
            this.floor(0, n3, n5, n2, n2, n4 == 0 ? "polished_andesite" : wood);
            for (int n7 : S) {
                for (int i = -n2; i <= n2; ++i) {
                    for (n6 = 1; n6 <= 5; ++n6) {
                        String string;
                        String string2 = Math.abs(i) == n2 ? beam : (n6 == 1 || n6 == 5 ? red : (Math.abs(i) % 2 == 0 ? ash : (string = n6 == 3 ? lamp : white)));
                        if (n4 != 0 || Math.abs(i) > 1 || n6 >= 5) {
                            this.at(i, n3 + n6, n5 + n7 * n2, string);
                        }
                        this.at(n7 * n2, n3 + n6, n5 + i, string);
                    }
                }
            }
            this.eave(0, n3 + 6, n5, n2 + 2, n2 + 2, n4 == 1);
            for (int n7 : S) {
                int[] nArray = S;
                n6 = nArray.length;
                for (int i = 0; i < n6; ++i) {
                    int n8 = nArray[i];
                    this.lantern(n7 * (n2 + 1), n3 + 4, n5 + n8 * (n2 + 1), lamp);
                }
            }
        }
        this.col(0, n5, 20, 27, ash);
        for (n4 = 21; n4 < 26; n4 += 2) {
            this.floor(0, n4, n5, 1, 0, gold);
            this.floor(0, n4, n5, 0, 1, gold);
        }
        this.at(0, 28, n5, lamp);
        for (int n9 : S) {
            this.tree(n9 * 10, -42, 7, false);
            this.post(n9 * 8, -36, 4);
            this.post(n9 * 3, -25, 3);
            this.floor(n9 * 3, 1, n5, 0, 2, "bookshelf");
            this.at(n9 * 2, 1, n5, "cartography_table");
        }
        this.arch(0, -27, 4, 8, true);
        for (n = 0; n < 5; ++n) {
            n3 = STARS[n][0];
            n2 = STARS[n][1];
            this.floor(n3, 0, n2, 1, 1, tile);
            this.at(n3, 0, n2, pink);
            for (int n7 : S) {
                this.at(n3 + n7, 0, n2, white);
                this.at(n3, 0, n2 + n7, white);
            }
        }
        for (n = 0; n < 25; ++n) {
            double d = Math.PI * (0.3 + 1.4 * (double)n / 24.0);
            int n10 = (int)Math.round(Math.cos(d) * 4.0);
            int n11 = 12 + (int)Math.round(Math.sin(d) * 4.0);
            this.at(n10, n11, -32, gold);
            this.at(n10 - 1, n11, -32, n % 4 == 0 ? lamp : gold);
        }
    }

    void wind() {
        int n;
        int n2;
        int n3;
        int n4;
        int n5;
        int n6 = -38;
        int n7 = -4;
        for (n5 = 1; n5 <= 12; ++n5) {
            n4 = n5 < 5 ? 3 : 2;
            for (n3 = -n4; n3 <= n4; ++n3) {
                for (n2 = -n4; n2 <= n4; ++n2) {
                    if (Math.abs(n3) != n4 && Math.abs(n2) != n4 || n2 == n4 && n3 == 0 && n5 <= 3) continue;
                    this.at(n6 + n3, n5, n7 + n2, n5 == 1 || n5 % 5 == 0 ? wood : (Math.abs(n3) == n4 && Math.abs(n2) == n4 ? ash : (n5 % 5 == 3 && (n3 == 0 || n2 == 0) ? lamp : white)));
                }
            }
        }
        this.floor(n6, 5, n7, 2, 2, wood);
        this.eave(n6, 13, n7, 4, 4, true);
        for (n5 = 15; n5 <= 17; ++n5) {
            this.floor(n6, n5, n7, 17 - n5, 17 - n5, tile);
        }
        this.at(n6, 18, n7, gold);
        n5 = 10;
        for (n4 = 0; n4 < 4; ++n4) {
            for (n3 = 1; n3 <= 7; ++n3) {
                for (n2 = 0; n2 <= 2; ++n2) {
                    n = n3;
                    int n8 = n3 / 2 + n2;
                    for (int i = 0; i < n4; ++i) {
                        int n9 = n;
                        n = -n8;
                        n8 = n9;
                    }
                    if (n2 != 0 && n3 <= 1) continue;
                    this.at(n6 + n, n5 + n8, 0, n2 == 0 ? ash : (n3 == 7 || n2 == 2 ? "orange_wool" : "white_wool"));
                }
            }
        }
        for (n4 = -2; n4 <= 1; ++n4) {
            this.at(n6, n5, n4, n4 == 1 ? lamp : gold);
        }
        for (n4 = 0; n4 < 4; ++n4) {
            n3 = BX[n4];
            this.at(n3, 1, 1, ash);
            this.at(n3, 2, 1, DYES[n4] + "_concrete");
            this.at(n3, 3, 1, edge);
            this.at(n3, 0, 2, DYES[n4] + "_wool");
        }
        int[] nArray = S;
        n3 = nArray.length;
        for (n2 = 0; n2 < n3; ++n2) {
            n = nArray[n2];
            this.tree(n6 + n * 8, -2, 6, false);
            this.post(n6 + n * 5, 6, 3);
        }
        for (int i = 0; i < 11; ++i) {
            for (n3 = 0; n3 < 4; ++n3) {
                n2 = n6 - 5 + i;
                n = 9 + n3;
                if (!this.blocks.containsKey(new P(n2, 0, n))) continue;
                this.at(n2, 1, n, (i + n3) % 3 == 0 ? "poppy" : "dandelion");
            }
        }
    }

    void lagoon() {
        int n;
        int n2;
        int n3 = 38;
        for (int i = -8; i <= 8; ++i) {
            for (n2 = -6; n2 <= 5; ++n2) {
                double d = (double)(i * i) / 56.0 + (double)(n2 * n2) / 28.0;
                if (!(d < 1.22)) continue;
                this.at(n3 + i, -1, n2, (i + n2) % 5 == 0 ? mint : "prismarine");
                this.at(n3 + i, 0, n2, d < 0.91 ? "water" : "smooth_sandstone");
            }
        }
        this.floor(n3, 0, 6, 3, 2, wood);
        this.floor(n3, 0, 8, 2, 2, wood);
        for (int n4 : S) {
            this.post(n3 + 3 * n4, 4, 3);
            this.tree(n3 + 8 * n4, 7, 7, true);
        }
        this.at(38, 1, 5, mint);
        this.at(38, 0, 5, gold);
        for (n = -4; n <= 4; ++n) {
            n2 = 6 + (int)Math.round(3.0 * Math.cos((double)n * 0.9));
            for (int i = 1; i <= n2; ++i) {
                for (int n4 = -9; n4 <= -7; ++n4) {
                    this.at(n3 + n, i, n4, i == n2 ? "moss_block" : (this.rng.nextBoolean() ? "stone" : "mossy_cobblestone"));
                }
            }
            if (Math.abs(n) > 1) continue;
            this.col(n3 + n, -6, 1, n2 - 1, n == 0 ? "light_blue_stained_glass" : "cyan_stained_glass");
        }
        this.tree(38, -8, 14, true);
        for (n = 0; n < 6; ++n) {
            this.at(32 + n * 2, 1, n % 2 == 0 ? -1 : 1, "lily_pad");
        }
        for (int n4 : S) {
            this.at(n3 + n4 * 2, 1, 8, "barrel");
            this.at(n3 + n4 * 2, 2, 8, "lantern");
        }
    }

    void balloon(int n, int n2, int n3, String string) {
        this.floor(n, n2, n3, 2, 1, wood);
        this.floor(n, n2, n3, 1, 2, wood);
        for (int n4 : S) {
            for (int n5 : S) {
                this.col(n + n4, n3 + n5, n2 + 1, n2 + 6, rail);
            }
        }
        for (int i = 0; i < 10; ++i) {
            int n6 = (new int[]{1, 2, 3, 4, 4, 4, 4, 3, 2, 1})[i];
            for (int j = -n6; j <= n6; ++j) {
                for (int n4 = -n6; n4 <= n6; ++n4) {
                    if (j * j + n4 * n4 > n6 * n6 + 1) continue;
                    this.at(n + j, n2 + 5 + i, n3 + n4, i == 2 || i == 8 ? gold : (i == 0 || i == 5 ? lamp : (Math.abs(j) == Math.abs(n4) || j == 0 || n4 == 0 ? "white_wool" : string)));
                }
            }
        }
    }

    void fox(int n, int n2) {
        this.floor(n, 0, n2, 2, 2, tile);
        this.floor(n, 1, n2, 1, 1, roof);
        this.floor(n, 2, n2, 1, 0, "orange_terracotta");
        this.floor(n, 3, n2, 1, 0, "orange_concrete");
        this.at(n, 3, n2 - 1, "white_terracotta");
        this.at(n, 3, n2 - 2, "black_concrete");
        this.at(n, 2, n2 + 1, "orange_wool");
        this.at(n + 1, 3, n2 + 1, "white_wool");
        for (int n3 : S) {
            this.at(n + n3, 4, n2, "orange_terracotta");
            this.at(n + n3, 3, n2 - 1, "blackstone");
            this.at(n + n3, 2, n2 - 1, white);
        }
        this.at(n, 1, n2 - 1, pink);
    }

    void bazaar() {
        int n;
        this.island(0, 39, 16, 15, 3);
        for (int n2 : S) {
            this.tree(n2 * 12, 38, 7, false);
            for (int n3 : new int[]{31, 47}) {
                this.post(11 * n2, n3, 4);
            }
            for (int n3 : new int[]{35, 39, 43}) {
                String string = n3 == 39 ? "red_wool" : (n2 == -1 ? "orange_wool" : "cyan_wool");
                for (int i = 3; i <= 8; ++i) {
                    this.at(n2 * i, 6, n3, i % 2 == 0 ? string : "white_wool");
                }
                this.lantern(n2 * 3, 4, n3, lamp);
            }
        }
        for (int n2 : new int[]{32, 46}) {
            this.arch(0, n2, 3, 8, true);
        }
        for (int i = -10; i <= 10; ++i) {
            n = 9 + Math.abs(i) / 3;
            this.at(i, n, 39, ash);
            if (i % 3 != 0) continue;
            this.lantern(i, n - 2, 39, i % 2 == 0 ? pink : lamp);
        }
        int[] nArray = S;
        n = nArray.length;
        for (int i = 0; i < n; ++i) {
            int n2;
            n2 = nArray[i];
            this.col(n2 * 10, 39, 1, 12, ash);
        }
        for (int i = -8; i <= 8; ++i) {
            for (n = 50; n <= 54; ++n) {
                if (i * i + (n - 50) * (n - 50) * 3 >= 69) continue;
                this.at(i, 0, n, wood);
            }
        }
    }

    Archipelago() {
        int n;
        int n2;
        int n3;
        int n4;
        this.island(-38, 3, 13, 13, 1);
        this.island(38, 3, 13, 13, 2);
        this.island(0, -36, 15, 15, 0);
        this.bazaar();
        for (int n5 : S) {
            this.span(n5 * 19, 3, n5 * 29, 3);
            this.diagonal(n5);
            this.span(38 * n5, 13, 38 * n5, 30);
            this.span(38 * n5, 30, 13 * n5, 30);
            this.floor(38 * n5, 0, 30, 2, 2, wood);
            this.floor(13 * n5, 0, 30, 2, 2, wood);
            for (n4 = 0; n4 < 5; ++n4) {
                this.at((13 + n4) * n5, 0, 30, wood);
                this.at((13 + n4) * n5, 0, 31, wood);
            }
            for (n4 = 31; n4 <= 36; ++n4) {
                this.floor(12 * n5, 0, n4, 1, 0, wood);
            }
            int[] nArray = new int[]{34, 44};
            n3 = nArray.length;
            for (n2 = 0; n2 < n3; ++n2) {
                n = nArray[n2];
                this.at(11 * n5, 1, n, wood);
                this.at(10 * n5, 2, n, wood);
                this.at(9 * n5, 1, n, wood);
            }
            this.arch(n5 * 24, 3, 2, 8, false);
            for (n4 = 0; n4 <= 19; ++n4) {
                n3 = 11 + (int)Math.round((double)Math.abs(10 - n4) * 0.36);
                this.at(n4 * n5, n3, 3, ash);
                if (n4 % 4 != 2) continue;
                this.lantern(n4 * n5, n3 - 2, 3, n4 % 8 == 2 ? lamp : pink);
            }
            this.col(19 * n5, 6, 1, 15, ash);
            for (n4 = 3; n4 <= 6; ++n4) {
                this.at(n5 * 19, 15, n4, ash);
            }
            this.balloon(n5 * 22, 11, 21, n5 == 1 ? "red_wool" : "cyan_wool");
        }
        for (int n5 : S) {
            n4 = 38 * n5;
            for (n3 = -5; n3 <= 5; ++n3) {
                for (n2 = -4; n2 <= 5; ++n2) {
                    if (n3 * n3 + n2 * n2 > 29) continue;
                    n = 30 + n2;
                    this.at(n4 + n3, 0, n, wood);
                    this.col(n4 + n3, n, -3, -1, n2 % 2 == 0 ? "tuff" : "andesite");
                    if (n3 * n3 + n2 * n2 < 22) continue;
                    this.at(n4 + n3, 1, n, rail);
                }
            }
            for (n3 = 25; n3 <= 29; ++n3) {
                for (n2 = -1; n2 <= 1; ++n2) {
                    this.blocks.remove(new P(n4 + n2, 1, n3));
                }
            }
            for (n3 = 32; n3 <= 38; ++n3) {
                for (n2 = -1; n2 <= 1; ++n2) {
                    this.blocks.remove(new P(n3 * n5, 1, 30 + n2));
                }
            }
            for (int n6 : S) {
                this.post(n4 + 4 * n6, 31, 4);
            }
            this.arch(n4, 26, 3, 7, true);
            int[] nArray = new int[]{35, 39, 43};
            n2 = nArray.length;
            for (n = 0; n < n2; ++n) {
                int n6;
                n6 = nArray[n];
                for (int i = 0; i < 3; ++i) {
                    int n7 = (5 + i) * n5;
                    this.at(n7, 1, n6, wood);
                    this.at(n7, 2, n6, i == 1 ? "lantern" : (n5 == 1 ? "melon" : "hay_block"));
                }
            }
            for (n3 = 34; n3 <= 44; ++n3) {
                this.at(n5 * 4, 5, n3, n3 % 2 == 0 ? "white_wool" : (n5 > 0 ? "cyan_wool" : "red_wool"));
                if (n3 % 3 != 0) continue;
                this.at(n5 * 4, 4, n3, "chain");
            }
        }
        for (int[] nArray : FOX) {
            this.fox(nArray[0], nArray[1]);
        }
        for (int n8 : new int[]{-3, 3}) {
            this.at(n8, 1, 48, wood);
            this.at(n8, 2, 49, wood);
            this.at(n8, 1, 50, wood);
        }
        this.span(0, -19, 0, -25);
        this.wind();
        this.lagoon();
        this.pagoda();
        CloudGarden.draw(this);
        SkyCourt.add(this);
        Chimes.expand(this);
        HarborFix.plan(this);
    }

    record P(int x, int h, int z) {
    }
}

