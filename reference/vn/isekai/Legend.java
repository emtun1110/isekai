/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.Isekai;
import vn.isekai.Stage;

final class Legend {
    static final String[] NAME = new String[]{"T\u1ec3 t\u01b0\u1edbng tro", "G\u00f3a ph\u1ee5 tuy\u1ebft", "M\u1ee5c \u0111\u1ed3ng s\u1ea5m", "Vua kh\u00f4ng m\u1eb7t", "Ch\u00faa \u0111\u1ea7m \u0111en", "K\u1ef5 s\u0129 pha l\u00ea", "Linh m\u1ee5c t\u00e0 d\u01b0\u01a1ng", "K\u1ebb nu\u1ed1t tr\u0103ng", "B\u1ea1o ch\u00faa c\u00e1t", "V\u1ec7 binh h\u01b0 v\u00f4", "K\u1ebb \u0111\u00e1nh c\u1eafp gi\u1edd", "Long h\u1ed3n than \u0111\u1ecf"};
    static final String[] BODY = new String[]{"wither_skeleton", "stray", "ravager", "vindicator", "husk", "skeleton", "evoker", "ravager", "husk", "wither_skeleton", "pillager", "blaze"};
    static final String[] CALL = new String[]{"Tro t\u00e0n \u2022 B\u1eaft \u0111\u1ea7u t\u0103ng t\u1ed1c", "S\u01b0\u01a1ng l\u1ea1nh \u2022 Ch\u00e2n n\u1eb7ng trong 2s", "S\u1ea5m v\u1ecdng \u2022 Th\u1ee7 l\u0129nh m\u1ea1nh h\u01a1n", "M\u1eb7t n\u1ea1 \u2022 Th\u1ee7 l\u0129nh d\u1ef1ng gi\u00e1p", "B\u00f9n l\u1ea7y \u2022 \u0110\u00e0o ch\u1eadm trong 4s", "Pha l\u00ea \u2022 Th\u1ee7 l\u0129nh h\u1ed3i m\u00e1u", "Ho\u00e0ng h\u00f4n \u2022 T\u1ed1i tr\u1eddi trong 2s", "Tr\u0103ng khuy\u1ebft \u2022 Cu\u1ed3ng n\u1ed9", "B\u00e3o c\u00e1t \u2022 B\u1ecb \u0111\u00f3i trong 4s", "H\u01b0 v\u00f4 \u2022 Gi\u00e1p v\u00e0 t\u1ed1c \u0111\u1ed9", "\u0110\u1ee9ng gi\u1edd \u2022 Ch\u1eadm II trong 2s", "Long h\u1ed3n \u2022 T\u00e1i t\u1ea1o v\u00e0 t\u0103ng t\u1ed1c"};

    Legend() {
    }

    static int form(Stage stage, int n) {
        return Math.floorMod((stage.local / 5 - 1) * 5 + stage.cycle.mod(BigInteger.valueOf(12L)).intValue() * 7 + n - stage.waves, 12);
    }

    static int shield(Stage stage) {
        return stage.late ? Math.min(8, 1 + stage.pressure / 3) : 0;
    }

    static int fury(Stage stage) {
        return stage.late ? Math.min(7, 1 + stage.pressure / 3) : 0;
    }

    static void pulse(ServerLevel serverLevel, Isekai.Room room, List<ServerPlayer> list) {
        if (!room.plan.late || room.chief == null || !room.chief.m_6084_()) {
            return;
        }
        if (++room.clock % 14 != 4) {
            return;
        }
        int n = Legend.form(room.plan, room.phase);
        for (ServerPlayer object : list) {
            Isekai.say(object, "\u00a7d\u2726 " + CALL[n]);
        }
        String string = "@e[tag=ik_chief,tag=ik_room_" + room.id + ",distance=..30]";
        switch (n) {
            case 1: 
            case 4: 
            case 6: 
            case 8: 
            case 10: {
                for (ServerPlayer serverPlayer : list) {
                    Isekai.fx(serverPlayer, n == 4 ? "mining_fatigue" : (n == 6 ? "darkness" : (n == 8 ? "hunger" : "slowness")), n == 4 || n == 8 ? 4 : 2, n == 10 ? 1 : 0);
                }
                break;
            }
            case 3: 
            case 9: {
                Isekai.at(serverLevel, room, "effect give " + (String)string + " resistance 5 0 true");
                break;
            }
            case 2: 
            case 7: {
                Isekai.at(serverLevel, room, "effect give " + (String)string + " strength 5 0 true");
                break;
            }
            case 5: 
            case 11: {
                room.chief.m_21153_(Math.min(room.chief.m_21233_(), room.chief.m_21223_() + 6.0f));
            }
        }
        if (n == 0 || n == 7 || n == 9 || n == 11) {
            Isekai.at(serverLevel, room, "effect give " + (String)string + " speed 5 0 true");
        }
    }
}

