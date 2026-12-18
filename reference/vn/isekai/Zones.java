/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 */
package vn.isekai;

import java.util.Arrays;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.Expedition;
import vn.isekai.Isekai;
import vn.isekai.Legend;
import vn.isekai.Rift;
import vn.isekai.Spire;
import vn.isekai.Stage;
import vn.isekai.Titan;

final class Zones {
    static final String[] LAND = "C\u1ed5 th\u00e0nh r\u00eau|M\u1ecf h\u1ed5 ph\u00e1ch|\u0110i\u1ec7n b\u0103ng|Th\u01b0 vi\u1ec7n tro|Th\u00e1nh \u0111\u01b0\u1eddng s\u00e2u|L\u00f2 h\u1ecfa ng\u1ee5c|V\u01b0\u1eddn san h\u00f4|Th\u00e0nh tr\u0103ng|\u0110\u00e0i h\u01b0 v\u00f4|Ngai sao|\u0110\u1ed3i th\u00f4ng b\u1ea1c|H\u1ea3i \u0111\u0103ng ch\u00ecm|Ph\u00e1o \u0111\u00e0i gi\u00f3|H\u1ebbm c\u00e1t \u0111\u1ecf|\u0110\u1ea7m tr\u0103ng non|L\u0103ng th\u1ea1ch anh|B\u1ebfn t\u00e0u ma|Hang n\u1ea5m lam|\u0110\u00e8o x\u01b0\u01a1ng tr\u1eafng|Th\u00e1p th\u1ee7y tri\u1ec1u|Th\u00e0nh \u0111\u1ed3ng \u0111\u1ecf|V\u1ef1c l\u01b0u ly|R\u1eebng b\u1ea1ch d\u01b0\u01a1ng|\u0110i\u1ec7n nguy\u1ec7t th\u1ef1c|H\u1ea7m nham th\u1ea1ch|H\u1ed3 th\u1ee7y tinh|M\u00ea cung c\u1ed5|L\u00f2 r\u00e8n s\u1ea5m|V\u01b0\u1eddn ho\u00e0ng h\u00f4n|\u0110\u1ec9nh m\u00e2y \u0111en|C\u1ea3ng b\u00ecnh minh|Ng\u1ee5c \u0111\u00e1 xanh|Th\u01b0 kh\u1ed1 \u0111\u00eam|\u0110\u1ec1n c\u1ea9m th\u1ea1ch|L\u0103ng m\u1eb7t tr\u1eddi|Ga sao ch\u1ed5i|Di t\u00edch v\u00f4 thanh|H\u00e0nh lang g\u01b0\u01a1ng|Ph\u00e1o \u0111\u00e0i tro|\u0110i\u1ec7n b\u00e3o tuy\u1ebft|Th\u00e0nh ph\u1ed1 ng\u1ee7|V\u1ef1c thi\u00ean th\u1ea1ch|C\u1ea7u ng\u00e2n h\u00e0|H\u1ea3i \u0111\u0103ng cu\u1ed1i|\u0110\u1ec1n hai tr\u0103ng|B\u1ebfn th\u1eddi gian|Cung sao v\u1ee1|T\u00e2m nh\u1eadt th\u1ef1c|Th\u1ec1m thi\u00ean gi\u1edbi|V\u01b0\u01a1ng \u0111i\u1ec7n V\u1ecdng Tinh".split("[|]");
    static final String[] LORD = "K\u1ebb gi\u1eef th\u00e0nh|Th\u1ee3 m\u1ecf m\u00f9|B\u00f3ng tuy\u1ebft|H\u1ecdc gi\u1ea3 l\u01b0u \u0111\u00e0y|Vua ch\u00ecm|Qu\u1ef7 l\u1eeda|L\u00e3nh ch\u00faa san h\u00f4|K\u1ef5 s\u0129 tr\u0103ng|S\u1ee9 gi\u1ea3 h\u01b0 kh\u00f4ng|Ma V\u01b0\u01a1ng V\u1ecdng Tinh|Lang ch\u1ee7 s\u01b0\u01a1ng|Thuy\u1ec1n tr\u01b0\u1edfng s\u00e2u|T\u01b0 t\u1ebf gi\u00f3|Th\u1ea7n c\u00e1t|B\u00f3ng lau s\u1eady|Gi\u00e1m ng\u1ee5c pha l\u00ea|K\u1ebb k\u00e9o neo|N\u1ea5m ch\u00faa|Vua x\u01b0\u01a1ng|T\u01b0\u1edbng s\u00f3ng|T\u01b0\u1ee3ng \u0111\u1ed3ng|Thi\u00ean nh\u00e3n|Th\u1ea7n r\u1eebng|S\u1ee9 gi\u1ea3 \u0111\u00eam|Qu\u1ef7 dung nham|K\u1ebb gi\u1eef g\u01b0\u01a1ng|H\u1ed9 v\u1ec7 c\u1ed5|Th\u1ee3 r\u00e8n s\u1ea5m|K\u1ebb h\u00e1i sao|L\u00f4i t\u01b0\u1edbng|Ch\u1ee7 c\u1ea3ng|V\u1ec7 binh ng\u1ecdc|Ng\u01b0\u1eddi x\u00e9 s\u00e1ch|H\u1eafc t\u01b0\u1ee3ng|Nh\u1eadt v\u01b0\u01a1ng|K\u1ebb l\u1ee1 chuy\u1ebfn|B\u00f3ng im l\u1eb7ng|Song \u1ea3nh|K\u1ef5 binh t\u00e0n l\u1eeda|Th\u1ea7n tuy\u1ebft|K\u1ebb d\u1ec7t m\u1ed9ng|Qu\u1ef7 sao|K\u1ebb canh c\u1ea7u|Ng\u01b0\u1eddi th\u1eafp \u0111\u00e8n|Song nguy\u1ec7t|Th\u1ea7n th\u1eddi gian|Vua l\u01b0u tinh|K\u1ebb nu\u1ed1t ng\u00e0y|Thi\u00ean s\u1ee9 \u0111\u1ecda l\u1ea1c|Th\u1ee7 h\u1ed9 v\u01b0\u01a1ng \u0111i\u1ec7n".split("[|]");
    static final String[] TILES = "mossy_stone_bricks cut_sandstone packed_ice dark_oak_planks polished_deepslate nether_bricks prismarine bricks end_stone_bricks polished_blackstone spruce_planks dark_prismarine polished_andesite smooth_red_sandstone mangrove_planks quartz_bricks weathered_cut_copper warped_planks bone_block prismarine_bricks cut_copper blue_terracotta birch_planks polished_blackstone_bricks red_nether_bricks cyan_terracotta mud_bricks polished_basalt cherry_planks deepslate_tiles waxed_cut_copper green_terracotta stripped_dark_oak_wood polished_diorite yellow_terracotta purpur_block chiseled_deepslate light_blue_terracotta blackstone snow_block gray_terracotta obsidian purpur_pillar oxidized_cut_copper calcite chiseled_stone_bricks amethyst_block black_concrete smooth_quartz gilded_blackstone".split(" ");
    static final String[] TRIM = "stone_bricks smooth_sandstone calcite bookshell deepslate_bricks polished_blackstone_bricks dark_prismarine purpur_block chiseled_quartz_block crying_obsidian stripped_spruce_wood oxidized_copper white_terracotta chiseled_red_sandstone mud_bricks quartz_pillar dark_oak_wood warped_wart_block basalt prismarine granite lapis_block light_gray_terracotta gray_concrete chiseled_nether_bricks prismarine_bricks mossy_cobblestone blackstone stripped_cherry_wood gray_terracotta bricks warped_planks bookshell quartz_bricks cut_sandstone end_stone_bricks polished_deepslate tinted_glass smooth_basalt blue_ice spruce_planks purple_terracotta magenta_terracotta chiseled_stone_bricks amethyst_block polished_andesite purple_concrete red_nether_bricks quartz_pillar chiseled_polished_blackstone".replace("bookshell", "bookshelf").split(" ");
    static final String[] STONE = new String[]{"lantern", "sea_lantern", "shroomlight", "ochre_froglight", "verdant_froglight", "pearlescent_froglight"};
    static final String[] WILD = "zombie husk skeleton stray drowned spider vindicator pillager wither_skeleton cave_spider piglin_brute blaze ravager".split(" ");
    static final String[] BASE = "zombie husk stray skeleton drowned wither_skeleton drowned pillager vindicator ravager".split(" ");
    static final String[] NEW = "spider drowned pillager husk cave_spider skeleton vindicator wither_skeleton stray piglin_brute blaze ravager".split(" ");
    static final int[] X = new int[]{0, -6, 6, -8, 8, 0, -4, 4, 0};
    static final int[] Z = new int[]{-7, -5, -5, 2, 2, 5, 0, 0, -2};

    Zones() {
    }

    static String[] extend(String[] stringArray) {
        String[] stringArray2 = Arrays.copyOf(stringArray, 50);
        for (int i = 10; i < 50; ++i) {
            stringArray2[i] = LAND[i] + " \u2022 " + LORD[i] + " \u0111ang gi\u1eef l\u1ed1i l\u00ean t\u1ea7ng " + (10 * i + 10) + ".";
        }
        return stringArray2;
    }

    static String boss(Stage stage) {
        if (stage.n == 500) {
            return "Tinh \u0110\u1ebf \u2022 Vua Hai M\u1eb7t Tr\u0103ng";
        }
        return stage.late ? Legend.NAME[Legend.form(stage, stage.waves)] : LORD[stage.zone];
    }

    static String mob(Stage stage, boolean bl, int n, int n2) {
        if (bl) {
            if (stage.n == 500) {
                return "ravager";
            }
            if (stage.late) {
                return Legend.BODY[Legend.form(stage, n2)];
            }
            if (stage.n <= 100) {
                return BASE[stage.zone];
            }
            return NEW[Math.floorMod(7 * stage.zone + n2, Math.min(12, 6 + stage.n / 45))];
        }
        int n3 = stage.n < 10 ? 2 : (stage.n < 25 ? 4 : (stage.n < 50 ? 6 : (stage.n < 85 ? 7 : (stage.n < 120 ? 8 : (stage.n < 155 ? 9 : (stage.n < 210 ? 10 : (stage.n < 270 ? 11 : (stage.n < 350 ? 12 : 13))))))));
        int n4 = Math.floorMod(stage.zone * 3 + n2 * 5 + n * 7 + stage.local, n3);
        if (n4 >= 11 && n != 0) {
            n4 %= 9;
        }
        return WILD[n4];
    }

    static boolean spawn(ServerLevel serverLevel, Isekai.Room room, boolean bl, int n) {
        String string;
        Stage stage = room.plan;
        boolean bl2 = !bl && n == 0 && room.spire.elite > 0;
        String string2 = Zones.mob(stage, bl, n, room.phase);
        int n2 = Math.min(1000, stage.hp(room.party.size(), bl));
        if (bl2) {
            n2 = Math.min(990, n2 * 5 / 4);
        }
        int n3 = Math.min(18, Math.min(10, stage.n / 50) + (bl ? 2 : 0) + (stage.condition == 4 ? 3 : 0) + (bl2 ? 1 : 0) + (bl && stage.n >= 200 ? room.party.size() - 1 : 0));
        int n4 = 3 + Math.min(9, stage.n / 60) + (bl2 ? 1 : 0) + (bl ? 2 : 0) + (stage.risk ? 1 : 0);
        if (stage.late) {
            n4 += Math.min(14, (int)(2.0 * stage.ascent()));
            n3 = Math.min(19, n3 + (int)stage.ascent());
        }
        if (stage.n == 500 && bl) {
            n4 = 16;
            n3 = 19;
        }
        switch (string2) {
            case "stray": 
            case "skeleton": {
                String string3 = "bow";
                break;
            }
            case "pillager": {
                String string3 = "crossbow";
                break;
            }
            case "vindicator": 
            case "piglin_brute": {
                String string3 = "iron_axe";
                break;
            }
            case "wither_skeleton": {
                String string3 = "stone_sword";
                break;
            }
            default: {
                String string3 = string = "";
            }
        }
        String string4 = bl ? ",\"ik_chief\"" : (bl2 ? ",\"ik_elite\"" : "");
        String string5 = "{PersistenceRequired:1b,CanPickUpLoot:0b,IsImmuneToZombification:1b,ForgeData:{rpgleveling_no_scale:1b},Tags:[\"ik_foe\",\"ik_room_" + room.id + "\"" + string4 + "],Health:" + n2 + "f,Attributes:[{Name:\"minecraft:generic.max_health\",Base:" + n2 + ".0d},{Name:\"minecraft:generic.follow_range\",Base:36.0d},{Name:\"minecraft:generic.armor\",Base:" + n3 + ".0d},{Name:\"minecraft:generic.attack_damage\",Base:" + n4 + ".0d}]";
        if (bl || bl2) {
            string5 = string5 + ",CustomNameVisible:1b,Glowing:1b,CustomName:'{\"text\":\"" + (bl ? Rift.title(stage) : Spire.ELITE[room.spire.elite]) + "\",\"color\":\"" + (bl ? "gold" : "aqua") + "\"}'";
        }
        if (!string.isEmpty()) {
            string5 = string5 + ",HandItems:[{id:\"minecraft:" + string + "\",Count:1b},{}],HandDropChances:[0f,0f]";
        }
        if (Expedition.summon(serverLevel, room, "summon minecraft:" + string2 + " ~" + X[n] + " ~ ~" + Z[n] + " " + string5 + "}", bl, n) <= 0) {
            return false;
        }
        if (bl) {
            if (room.chief == null) {
                return false;
            }
            Titan.bind(room);
        }
        ++room.expected;
        return true;
    }

    static void pulse(ServerLevel serverLevel, Isekai.Room room, List<ServerPlayer> list) {
        Titan.tick(serverLevel, room, list);
    }
}

