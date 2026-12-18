/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraftforge.event.level.BlockEvent$BreakEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Isekai;
import vn.isekai.Stage;
import vn.isekai.Tower;

@Mod.EventBusSubscriber(modid="isekai")
public final class Expedition {
    static final String[] NAME = new String[]{"R\u1eebng v\u00f2m ng\u1ecdc", "\u0110\u1ea5u tr\u01b0\u1eddng b\u1eadc thang", "C\u1ea7u t\u00e0u th\u1ee7y tinh", "\u0110\u01b0\u1eddng h\u1ea7m m\u1ecf", "H\u1ebbm th\u1ea1ch anh", "S\u00e2n \u0111\u1ec1n m\u1eb7t tr\u1eddi", "Ph\u1ebf th\u00e0nh chia c\u00e1nh", "\u0110\u1ed9ng b\u0103ng lam"};
    static final String[] TIP = new String[]{"N\u00fap sau th\u00e2n c\u00e2y r\u1ed3i \u0111\u1ed5i ph\u00eda khi x\u1ea1 th\u1ee7 ng\u1eafm.", "B\u1eadc cao \u1edf r\u00eca. D\u00f9ng l\u1ed1i gi\u1eefa \u0111\u1ec3 \u0111\u1ed5i c\u00e1nh.", "\u0110\u01b0\u1eddng g\u1ed7 ch\u1ea1y gi\u1eefa hai d\u1ea3i k\u00ednh. N\u00e9 ngang qua c\u1ea7u.", "D\u00f9ng gi\u00e0n g\u1ed7 hai b\u00ean l\u00e0m m\u1ed1c v\u00e0 tr\u00e1nh b\u1ecb d\u1ed3n v\u00e0o g\u00f3c.", "\u0110\u00e1nh d\u1ecdc hai tr\u1ee5c tr\u1ed1ng. C\u00e1c c\u1ee5m \u0111\u00e1 che t\u1ea7m nh\u00ecn.", "C\u00e1c c\u1ed5ng \u0111\u00e1nh d\u1ea5u b\u1ed1n h\u01b0\u1edbng. Gi\u1eef l\u1ed1i v\u1ec1 t\u00e2m.", "\u0110\u1ed5i c\u00e1nh qua gi\u1eefa s\u00e2n khi b\u1ecb \u00e9p s\u00e1t t\u01b0\u1eddng.", "D\u00f9ng \u0111\u01b0\u1eddng \u0111\u00e1 gi\u1eefa s\u00e2n \u0111\u1ec3 tr\u00e1nh tr\u01b0\u1ee3t \u1edf r\u00eca."};
    static final String[] STONE = new String[]{"mossy_stone_bricks", "polished_blackstone_bricks", "dark_prismarine", "spruce_planks", "smooth_basalt", "cut_sandstone", "cracked_stone_bricks", "packed_ice"};
    static final String[] TRIM = new String[]{"moss_block", "red_nether_bricks", "prismarine_bricks", "stripped_dark_oak_wood", "amethyst_block", "smooth_sandstone", "polished_andesite", "blue_ice"};
    static final String[] LIGHT = new String[]{"verdant_froglight", "shroomlight", "sea_lantern", "ochre_froglight", "pearlescent_froglight", "glowstone", "ochre_froglight", "sea_lantern"};
    static final String[] FOES = new String[]{"cataclysm:draugr", "cataclysm:deepling", "cataclysm:elite_draugr", "cataclysm:royal_draugr", "cataclysm:deepling_brute", "irons_spellbooks:citadel_keeper", "cataclysm:ignited_berserker", "cataclysm:aptrgangr"};
    static final String[] LABEL = new String[]{"Chi\u1ebfn binh c\u1ed5", "Th\u1ee3 s\u0103n bi\u1ec3n", "Tinh binh c\u1ed5", "V\u1ec7 qu\u00e2n ho\u00e0ng gia", "H\u1ed9 v\u1ec7 bi\u1ec3n s\u00e2u", "K\u1ef5 s\u0129 c\u1ed5 th\u00e0nh", "Cu\u1ed3ng binh l\u1eeda", "C\u1ef1 nh\u00e2n c\u1ed5"};
    static final int[] GATE = new int[]{1, 3, 7, 16, 31, 51, 81, 121};
    static final Set<Integer> warned = new HashSet<Integer>();

    @SubscribeEvent
    public static void towerBreak(BlockEvent.BreakEvent breakEvent) {
        ServerLevel serverLevel;
        LevelAccessor levelAccessor = breakEvent.getLevel();
        if (levelAccessor instanceof ServerLevel && Isekai.dim(serverLevel = (ServerLevel)levelAccessor).equals("isekai:tower")) {
            breakEvent.setCanceled(true);
        }
    }

    static int theme(Stage stage) {
        return stage.depth.subtract(BigInteger.ONE).mod(BigInteger.valueOf(8L)).intValue();
    }

    static int pick(Stage stage, boolean bl, int n, int n2) {
        int n3;
        if (bl) {
            if (stage.n < 35 || stage.n % 100 == 0 || stage.late || stage.n % 10 == 0) {
                return -1;
            }
            return stage.n >= 125 && stage.n % 20 == 5 ? 7 : (stage.n >= 85 ? 6 : (stage.n >= 55 ? 4 : 3));
        }
        if ((n & 1) != 0) {
            return -1;
        }
        for (n3 = 1; n3 < FOES.length && stage.n >= GATE[n3]; ++n3) {
        }
        int n4 = Math.floorMod(stage.depth.mod(BigInteger.valueOf(840L)).intValue() + n2 * 3 + n / 2, n3);
        if (n4 >= 5 && (n != 0 || stage.bossWave(n2))) {
            n4 -= 4;
        }
        return n4;
    }

    static int summon(ServerLevel serverLevel, Isekai.Room room, String string, boolean bl, int n) {
        int n2;
        string = Tower.sovereign(string, room, bl);
        int n3 = Expedition.pick(room.plan, bl, n, room.phase);
        if (n3 >= 0 && string.startsWith("summon minecraft:") && (n2 = string.indexOf(32, 7)) > 7) {
            int n4;
            String string2 = "summon " + FOES[n3] + string.substring(n2);
            int n5 = string2.indexOf(",HandItems:");
            if (n5 >= 0) {
                string2 = string2.substring(0, n5) + "}";
            }
            if ((n4 = Isekai.at(serverLevel, room, string2 = string2.substring(0, string2.length() - 1) + ",DeathLootTable:\"minecraft:empty\",ArmorDropChances:[0f,0f,0f,0f],HandDropChances:[0f,0f]}")) > 0) {
                return n4;
            }
            if (warned.add(n3)) {
                System.err.println("[ISEKAI] Using fallback for " + FOES[n3]);
            }
        }
        return Isekai.at(serverLevel, room, string);
    }

    static void brief(ServerPlayer serverPlayer, Stage stage) {
        Tower.info(serverPlayer, stage);
    }

    static class Builder {
        final ServerLevel l;
        final Isekai.Room r;
        final int t;
        final String base;
        final String accent;
        final String light;

        Builder(ServerLevel serverLevel, Isekai.Room room) {
            this.l = serverLevel;
            this.r = room;
            this.t = Expedition.theme(room.plan);
            this.base = STONE[this.t];
            this.accent = TRIM[this.t];
            this.light = LIGHT[this.t];
        }

        void fill(int n, int n2, int n3, int n4, int n5, int n6, String string) {
            if (Math.max(Math.max(Math.abs(n), Math.abs(n4)), Math.max(Math.abs(n3), Math.abs(n6))) > 12 || n2 < 79 || n5 > 90 || n2 > n5) {
                throw new IllegalArgumentException("arena limits");
            }
            Isekai.at(this.l, this.r, "fill ~" + n + " " + n2 + " ~" + n3 + " ~" + n4 + " " + n5 + " ~" + n6 + " " + string);
        }

        void pole(int n, int n2, int n3, String string) {
            this.fill(n, 80, n2, n, n3, n2, string);
            this.fill(n, n3 + 1, n2, n, n3 + 1, n2, this.light);
        }

        void build() {
            int n;
            this.fill(-12, 80, -12, 12, 90, 12, "air");
            this.fill(-12, 79, -12, 12, 79, 12, this.base);
            this.fill(-1, 79, -12, 1, 79, 12, this.accent);
            this.fill(-12, 79, -1, 12, 79, 1, this.accent);
            for (int n8 : new int[]{-1, 1}) {
                n = 12 * n8;
                this.fill(n, 80, -12, n, 82, 12, this.accent);
                this.fill(-11, 80, n, 11, 82, n, this.accent);
                this.fill(n, 86, -12, n, 86, 12, this.light);
                this.fill(-11, 86, n, 11, 86, n, this.light);
                block11: for (int n2 : new int[]{-1, 1}) {
                    int n3 = 8 * n8;
                    int n4 = 8 * n2;
                    switch (this.t) {
                        case 0: {
                            this.pole(n3, n4, 86, "dark_oak_log");
                            this.fill(n3 - 3, 87, n4 - 2, n3 + 3, 88, n4 + 2, "azalea_leaves[persistent=true]");
                            this.fill(n3 - 2, 86, n4 - 3, n3 + 2, 87, n4 + 3, "flowering_azalea_leaves[persistent=true]");
                            this.fill(n3, 85, n4 - n2, n3, 85, n4 - n2, this.light);
                            this.fill(4 * n8, 80, 4 * n2, 5 * n8, 80, 5 * n2, "moss_block");
                            continue block11;
                        }
                        case 1: {
                            this.fill(9 * n8, 80, 6 * n2, 11 * n8, 80, 11 * n2, this.accent);
                            this.fill(10 * n8, 81, 7 * n2, 11 * n8, 81, 11 * n2, this.base);
                            this.fill(11 * n8, 82, 8 * n2, 11 * n8, 82, 11 * n2, this.light);
                            this.fill(7 * n8, 80, 9 * n2, 8 * n8, 80, 11 * n2, this.base);
                            this.pole(9 * n8, 5 * n2, 86, "basalt");
                            continue block11;
                        }
                        case 2: {
                            this.fill(3 * n8, 79, 2 * n2, 9 * n8, 79, 10 * n2, "cyan_stained_glass");
                            this.fill(4 * n8, 79, 3 * n2, 8 * n8, 79, 3 * n2, this.light);
                            this.pole(10 * n8, 7 * n2, 85, "stripped_spruce_log");
                            this.fill(10 * n8, 86, 7 * n2, 10 * n8, 90, 7 * n2, "light_blue_stained_glass");
                            this.fill(3 * n8, 80, 8 * n2, 5 * n8, 80, 8 * n2, "dark_prismarine_slab");
                            continue block11;
                        }
                        case 3: {
                            this.pole(9 * n8, 5 * n2, 85, "dark_oak_log");
                            this.fill(9 * n8, 86, 5 * n2, 0, 86, 5 * n2, "stripped_spruce_log");
                            this.fill(7 * n8, 85, 5 * n2, 7 * n8, 85, 5 * n2, this.light);
                            this.fill(7 * n8, 80, 8 * n2, 10 * n8, 81, 10 * n2, "tuff");
                            this.fill(6 * n8, 80, 8 * n2, 6 * n8, 80, 10 * n2, "cobblestone_slab");
                            continue block11;
                        }
                        case 4: {
                            this.fill(8 * n8, 80, 8 * n2, 11 * n8, 83, 11 * n2, "calcite");
                            this.fill(9 * n8, 84, 9 * n2, 11 * n8, 86, 11 * n2, this.accent);
                            this.pole(7 * n8, 7 * n2, 84, "amethyst_block");
                            this.fill(4 * n8, 80, 4 * n2, 4 * n8, 81, 5 * n2, this.base);
                            this.fill(4 * n8, 82, 4 * n2, 4 * n8, 82, 5 * n2, this.light);
                            continue block11;
                        }
                        case 5: {
                            this.pole(4 * n8, 9 * n2, 86, "chiseled_sandstone");
                            this.pole(10 * n8, 4 * n2, 86, "cut_sandstone");
                            this.fill(4 * n8, 88, 9 * n2, 0, 88, 9 * n2, "smooth_red_sandstone");
                            this.fill(10 * n8, 88, 4 * n2, 10 * n8, 88, 0, "smooth_red_sandstone");
                            this.fill(6 * n8, 80, 7 * n2, 9 * n8, 80, 10 * n2, "sandstone_slab");
                            continue block11;
                        }
                        case 6: {
                            int n5 = n8 == n2 ? 84 : 81;
                            this.fill(4 * n8, 80, 3 * n2, 7 * n8, n5, 3 * n2, this.base);
                            this.pole(4 * n8, 3 * n2, n5 + 1, "stone_bricks");
                            this.fill(9 * n8, 80, 6 * n2, 9 * n8, 82, 9 * n2, this.accent);
                            this.fill(9 * n8, 83, 6 * n2, 9 * n8, 83, 9 * n2, "stone_brick_slab");
                            continue block11;
                        }
                        case 7: {
                            this.fill(8 * n8, 80, 8 * n2, 11 * n8, 82, 11 * n2, "snow_block");
                            this.pole(8 * n8, 8 * n2, 85, this.accent);
                            this.fill(5 * n8, 86, 4 * n2, 5 * n8, 90, 4 * n2, "light_blue_stained_glass");
                            this.fill(5 * n8, 85, 4 * n2, 5 * n8, 85, 4 * n2, this.light);
                            this.fill(3 * n8, 80, 9 * n2, 5 * n8, 80, 11 * n2, "smooth_quartz_slab");
                        }
                    }
                }
            }
            if (this.t == 2) {
                this.fill(-2, 79, -11, 2, 79, 11, "spruce_planks");
                this.fill(-11, 79, -1, 11, 79, 1, "spruce_planks");
            }
            if (this.t == 7) {
                this.fill(-2, 79, -11, 2, 79, 11, "smooth_quartz");
                this.fill(-11, 79, -1, 11, 79, 1, "smooth_quartz");
            }
            for (int[] nArray : Isekai.layout(this.r.plan.layout)) {
                n = nArray[0];
                int n6 = nArray[1];
                this.fill(n, 87, n6, n, 90, n6, this.accent);
                this.fill(n, 86, n6, n, 86, n6, this.light);
                if (Math.abs(n) <= 2 || Math.abs(n6) <= 2) continue;
                this.fill(n, 80, n6, n, 80, n6, this.accent);
            }
            this.fill(0, 79, 0, 0, 79, 0, Isekai.FLOOR[this.r.plan.zone]);
            for (int n7 : new int[]{-1, 1}) {
                this.fill(n7 * 5, 79, 0, n7 * 5, 79, 0, this.light);
                this.fill(0, 79, n7 * 5, 0, 79, n7 * 5, this.light);
            }
            Tower.expand(this);
        }
    }
}

