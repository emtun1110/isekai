/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 */
package vn.isekai;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.Isekai;
import vn.isekai.MoonFair;
import vn.isekai.Retreat;

final class CloudCast {
    static final String[] NAME = new String[]{"Yui", "Ren", "Hana", "Sora", "An", "Mi\u00ean", "T\u00fa", "Tr\u00e0", "M\u1ed9c", "Lam Phong"};
    static final String[] ROLE = new String[]{"Ch\u1ee7 qu\u00e1n", "Ng\u01b0 ph\u1ee7", "Ch\u1ee7 v\u01b0\u1eddn", "B\u01b0u t\u00e1", "Gi\u1eef chu\u00f4ng", "Gi\u1eef h\u1ed3", "\u0110\u1ecdc sao", "Tr\u00e0 s\u01b0", "Ng\u01b0\u1eddi \u01b0\u01a1m m\u1ea7m", "Hoa ti\u00eau"};
    static final String[] COLOR = new String[]{"gold", "aqua", "green", "yellow", "gold", "aqua", "light_purple", "red", "green", "blue"};
    static final String[] TAG = new String[]{"ik_bep", "ik_ca", "ik_vuon", "ik_thu", "ik_moon0", "ik_moon1", "ik_moon2", "ik_moon3", "md_moc", "md_lam"};
    static final int[][] POS = new int[][]{{0, -11}, {-6, 2}, {6, 2}, {-2, 7}, {-43, 5}, {42, 7}, {-3, -29}, {-4, 37}, {-29, 40}, {29, 40}};
    static final long[] next = new long[10];

    CloudCast() {
    }

    static int index(Set<String> set) {
        if (!set.contains("md_cast")) {
            return -1;
        }
        for (int i = 0; i < 10; ++i) {
            if (!set.contains("md_id" + i)) continue;
            return i;
        }
        return -1;
    }

    static boolean near(ServerPlayer serverPlayer, int n) {
        return MoonFair.close(serverPlayer, POS[n][0], POS[n][1], 5.0);
    }

    static String hit(int n) {
        return "minecraft:interaction ~ ~ ~ {width:0.94f,height:1.95f,response:1b,Invulnerable:1b,Tags:[\"md_cast\",\"md_id" + n + "\",\"" + TAG[n] + "\",\"" + (n < 4 ? "ik_host" : (n < 8 ? "ik_moon" : "md_new")) + "\"]}";
    }

    static String model(int n) {
        return "minecraft:item_display ~ ~0.875 ~ {Tags:[\"md_vis" + n + "\"],Invulnerable:1b,billboard:\"vertical\",view_range:0.85f,item_display:\"none\",shadow_radius:0.38f,shadow_strength:0.65f,item:{id:\"minecraft:knowledge_book\",Count:1b,tag:{CustomModelData:" + (602001 + n) + "}}}";
    }

    static String plate(int n) {
        return "minecraft:text_display ~ ~2.18 ~ {Tags:[\"md_name" + n + "\"],Invulnerable:1b,billboard:\"center\",alignment:\"center\",view_range:0.32f,shadow:1b,background:1074672681,text:'[{\"text\":\"" + NAME[n] + "\",\"color\":\"" + COLOR[n] + "\",\"bold\":true},{\"text\":\"  \u00b7  " + ROLE[n] + "\",\"color\":\"white\"}]'}";
    }

    static void ensure(ServerPlayer serverPlayer, long l) {
        for (int i = 0; i < 10; ++i) {
            ServerLevel serverLevel;
            int n = POS[i][0];
            int n2 = POS[i][1];
            if (l < next[i] || Math.hypot(serverPlayer.m_20185_() - (double)n, serverPlayer.m_20189_() - (double)n2) > 30.0 || !(serverLevel = serverPlayer.m_284548_()).m_46749_(new BlockPos(n, 286, n2))) continue;
            String string = "execute positioned " + ((double)n + 0.5) + " 286 " + ((double)n2 + 0.5) + " ";
            String string2 = "@e[type=minecraft:interaction,tag=md_id" + i + ",distance=..5,limit=1]";
            if (!Retreat.safe(serverLevel, n, 286, n2) && i >= 4) {
                CloudCast.next[i] = l + 40L;
                continue;
            }
            Isekai.cmd(serverPlayer, string + "unless entity " + string2 + " run summon " + CloudCast.hit(i));
            String string3 = string + "if entity " + string2 + " ";
            if (Isekai.cmd(serverPlayer, string3 + "unless entity @e[tag=md_vis" + i + ",distance=..5] run summon " + CloudCast.model(i)) > 0) {
                MoonFair.spark(serverPlayer, ParticleTypes.f_123810_, (double)n + 0.5, 287.0, (double)n2 + 0.5, 9, 0.35);
            }
            Isekai.cmd(serverPlayer, string3 + "unless entity @e[tag=md_name" + i + ",distance=..5] run summon " + CloudCast.plate(i));
            if (i < 8) {
                Isekai.cmd(serverPlayer, string3 + "if entity @e[tag=md_vis" + i + ",distance=..5] run kill @e[type=minecraft:villager,tag=" + (i < 4 ? "ik_host" : "ik_moon") + ",tag=" + TAG[i] + ",distance=..1,limit=1]");
            }
            CloudCast.next[i] = l + 240L;
        }
    }
}

