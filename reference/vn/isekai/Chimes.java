/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$RightClickBlock
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Archipelago;
import vn.isekai.Carnival;
import vn.isekai.CloudDay;
import vn.isekai.Coast;
import vn.isekai.Cycle;
import vn.isekai.Fairground;
import vn.isekai.HarborFix;
import vn.isekai.Isekai;
import vn.isekai.MoonBuild;
import vn.isekai.MoonFair;
import vn.isekai.Port;
import vn.isekai.Realm;
import vn.isekai.Saga;
import vn.isekai.VillageHours;

@Mod.EventBusSubscriber(modid="isekai")
public final class Chimes {
    static final int[][] pts = new int[][]{{33, -30}, {40, -41}, {47, -30}, {40, -34}, {45, -14}};
    static final String[] names = new String[]{"\u00a7d\u0110\u00e0o", "\u00a7bBi\u1ec3n", "\u00a7eN\u1eafng"};
    static final String[] gems = new String[]{"pink_stained_glass", "cyan_stained_glass", "yellow_stained_glass", "amethyst_block", "sea_lantern"};
    static final String post = "stripped_dark_oak_log";
    static final String light = "pearlescent_froglight";
    static final String jade = "dark_prismarine";
    static final String gold = "gold_block";
    static final String rail = "dark_oak_fence";

    static void expand(Archipelago archipelago) {
        int n;
        int n2;
        int n3;
        int n42;
        int n52;
        int n6;
        int n7;
        int n8;
        Fairground.add(archipelago);
        Coast.draw(archipelago);
        Random random = new Random(106L);
        for (n8 = 29; n8 <= 51; ++n8) {
            for (n7 = -45; n7 <= -23; ++n7) {
                n6 = n8 - 40;
                n52 = n7 + 34;
                double d = Math.hypot(n6, n52);
                if (d > 10.5 + random.nextDouble() * 0.95) continue;
                n42 = 2 + (int)((11.0 - d) * 0.82) + random.nextInt(3);
                archipelago.col(n8, n7, -n42, -2, random.nextInt(3) == 0 ? "tuff" : "andesite");
                archipelago.at(n8, -1, n7, "dirt");
                int n9 = n3 = Math.abs(n6) <= 1 || Math.abs(n52) <= 1 || Math.abs(d - 7.0) < 1.35 || n8 >= 43 && n8 <= 47 && n7 >= -29 || d <= 3.0 ? 1 : 0;
                archipelago.at(n8, 0, n7, n3 != 0 ? (d < 2.8 ? jade : (Math.round(d) == 7L ? "cherry_planks" : "birch_planks")) : "moss_block");
                if (d > 9.45 && (n8 < 43 || n8 > 47 || n7 <= -28)) {
                    archipelago.at(n8, 1, n7, rail);
                } else if (n3 == 0 && random.nextInt(5) == 0) {
                    archipelago.at(n8, 1, n7, "flowering_azalea");
                }
                if (!(d > 9.0) || random.nextInt(9) != 0) continue;
                archipelago.at(n8, -n42 - 1, n7, "amethyst_block");
            }
        }
        for (n8 = -8; n8 >= -26; --n8) {
            for (n7 = 43; n7 <= 47; ++n7) {
                int n10 = n6 = n7 == 43 || n7 == 47 ? 1 : 0;
                if (!archipelago.blocks.containsKey(new Archipelago.P(n7, 0, n8))) {
                    archipelago.at(n7, 0, n8, n6 != 0 ? post : (n7 == 45 && n8 % 4 == 0 ? light : "cherry_planks"));
                }
                if (n6 == 0 || n8 > -9 || n7 == 43 && n8 == -9) continue;
                archipelago.at(n7, 1, n8, rail);
                if (n8 % 5 != 0) continue;
                archipelago.col(n7, n8, 1, 2, post);
                archipelago.at(n7, 3, n8, light);
                archipelago.at(n7, 4, n8, "dark_prismarine_slab");
            }
        }
        for (int n52 : new int[]{-1, 1}) {
            int[] nArray = new int[]{-1, 1};
            n2 = nArray.length;
            for (n42 = 0; n42 < n2; ++n42) {
                n3 = nArray[n42];
                n = 40 + n52 * 3;
                int n11 = -34 + n3 * 3;
                archipelago.col(n, n11, 1, 5, post);
                archipelago.at(n, 1, n11, jade);
                archipelago.at(n, 5, n11, gold);
                archipelago.at(n - n52, 4, n11 - n3, light);
                for (int i = 0; i < 2; ++i) {
                    for (int j = -3; j <= 3; ++j) {
                        archipelago.at(i == 0 ? n : 40 + j, 5, i == 0 ? -34 + j : n11, post);
                    }
                }
            }
        }
        for (int i = 0; i < 5; ++i) {
            n7 = 5 - i;
            for (n6 = -n7; n6 <= n7; ++n6) {
                for (n52 = -n7; n52 <= n7; ++n52) {
                    int n12 = Math.max(Math.abs(n6), Math.abs(n52));
                    if (Math.abs(n6) == n7 && Math.abs(n52) == n7) {
                        archipelago.at(40 + n6, 6 + i, -34 + n52, jade);
                    }
                    if (n12 != n7 && n12 != n7 - 1) continue;
                    archipelago.at(40 + n6, 6 + i + (Math.abs(n6) == n7 && Math.abs(n52) == n7 ? 1 : 0), -34 + n52, n12 == n7 ? "dark_prismarine_slab" : (i == 3 ? gold : jade));
                }
            }
        }
        archipelago.col(40, -34, 6, 9, "chain");
        archipelago.at(40, 5, -34, light);
        archipelago.at(40, 4, -34, "amethyst_block");
        archipelago.col(40, -34, 10, 13, "amethyst_block");
        archipelago.at(40, 14, -34, light);
        for (int n52 : new int[]{-1, 1}) {
            int n13 = 40 + n52 * 7;
            n2 = -38;
            archipelago.col(n13, n2, 1, 5, "cherry_log");
            for (n42 = -3; n42 <= 3; ++n42) {
                for (n3 = -3; n3 <= 3; ++n3) {
                    for (n = 4; n <= 7; ++n) {
                        if (n42 * n42 + n3 * n3 + 2 * (n - 5) * (n - 5) >= 10 + random.nextInt(4)) continue;
                        archipelago.at(n13 + n42, n, n2 + n3, "cherry_leaves");
                    }
                }
            }
            archipelago.at(n13, 3, n2 + 2, light);
        }
        for (int i = 0; i < pts.length; ++i) {
            n7 = pts[i][0];
            n6 = pts[i][1];
            archipelago.at(n7, 1, n6, i == 3 ? gold : light);
            archipelago.at(n7, 2, n6, gems[i]);
            if (i >= 3) continue;
            archipelago.at(n7, 0, n6, jade);
            for (int n42 : new int[]{-1, 1}) {
                archipelago.at(n7 + n42, 1, n6, "dark_prismarine_slab");
            }
        }
    }

    static boolean match(ServerPlayer serverPlayer, BlockPos blockPos, String string) {
        return serverPlayer.m_284548_().m_8055_(blockPos).m_60713_(MoonBuild.state(string).m_60734_());
    }

    static void repair(ServerPlayer serverPlayer) {
        Realm realm = Realm.of(serverPlayer);
        CompoundTag compoundTag = Realm.child(realm.root, "chimeFix106");
        if (Realm.get(compoundTag, "done") > 0) {
            return;
        }
        ServerLevel serverLevel = serverPlayer.m_284548_();
        boolean bl = true;
        int[] nArray = new int[]{-36, -27, 27, 36};
        int n = nArray.length;
        for (int i = 0; i < n; ++i) {
            int n2;
            int n3 = Math.abs(n2 = nArray[i]) == 27 ? 28 : 20;
            String string = "c" + (n2 >> 4) + "_" + (n3 >> 4);
            if (Realm.get(compoundTag, string) > 0) continue;
            BlockPos blockPos = new BlockPos(n2, 286, n3);
            if (!serverLevel.m_46749_(blockPos)) {
                bl = false;
                continue;
            }
            if ((Realm.get(realm.root.m_128469_("mdGrove100"), string) > 0 || Realm.get(realm.root.m_128469_("moonFair12"), string) > 0 || Realm.get(realm.root.m_128469_("mdGrove105"), string) > 0) && Chimes.match(serverPlayer, blockPos, rail) && Chimes.match(serverPlayer, new BlockPos(n2, 285, n3), "stripped_mangrove_log") && Chimes.match(serverPlayer, new BlockPos(n2, 284, n3), post)) {
                serverLevel.m_7731_(blockPos, Blocks.f_50016_.m_49966_(), 3);
            }
            Realm.put(compoundTag, string, 1);
            realm.m_77762_();
        }
        if (bl) {
            Realm.put(compoundTag, "done", 1);
            realm.m_77762_();
        }
    }

    static int note(int n, int n2) {
        return Math.floorMod(n + (Math.floorMod(n, 6) < 3 ? n2 : -n2), 3);
    }

    static String seq(int n) {
        return names[Chimes.note(n, 0)] + " \u00a7f\u2192 " + names[Chimes.note(n, 1)] + " \u00a7f\u2192 " + names[Chimes.note(n, 2)];
    }

    static int step(CompoundTag compoundTag) {
        return Realm.get(compoundTag, "windDay") == Cycle.day() ? Realm.get(compoundTag, "windStep") : 0;
    }

    static void invite(ServerPlayer serverPlayer) {
        Isekai.btn(serverPlayer, "T\u00e2n C\u1ea3ng \u2022 B\u1ea3n \u0111\u1ed3", "mdport");
        Isekai.btn(serverPlayer, "H\u1ed9i Gi\u00f3 \u2022 V\u00e0o ch\u01a1i", "mdfun");
        Isekai.btn(serverPlayer, "\u0110\u1ea3o Chu\u00f4ng \u2022 " + (Chimes.step(CloudDay.dataMD(serverPlayer)) == 5 ? "\u0110\u00e3 th\u1eafp" : "T\u00ecm \u0111\u01b0\u1eddng"), "mdwind");
    }

    static boolean handle(ServerPlayer serverPlayer, String string, CompoundTag compoundTag) {
        if (HarborFix.menu(serverPlayer, string, compoundTag)) {
            return true;
        }
        if (Carnival.menu(serverPlayer, string, compoundTag)) {
            return true;
        }
        if (!string.equals("mdwind")) {
            return VillageHours.handle(serverPlayer, string, compoundTag);
        }
        int n = Chimes.step(compoundTag);
        Realm.msg(serverPlayer, "\u00a76\u0110\u1ea3o Chu\u00f4ng \u2022 " + Realm.get(compoundTag, "windWins") + " l\u1ea7n th\u1eafp \u0111\u00e8n");
        Realm.msg(serverPlayer, "T\u1eeb B\u1ebfn \u0111\u00f4ng, v\u00f2ng b\u00ean ph\u1ea3i th\u00e1c t\u1edbi c\u1ea7u g\u1ed7 h\u1ed3ng \u1edf X 45, Z -8.");
        if (n == 0) {
            Realm.msg(serverPlayer, "Nh\u1ea5p ph\u1ea3i \u0111\u00e8n bi\u1ec3n gi\u1eefa c\u1ea7u (45, -14) \u0111\u1ec3 nghe l\u1eddi nh\u1eafn.");
        } else if (n < 4) {
            Realm.msg(serverPlayer, Chimes.seq(Cycle.day()));
            Realm.msg(serverPlayer, "\u0110\u00e0o (33, -30) \u2022 Bi\u1ec3n (40, -41) \u2022 N\u1eafng (47, -30)");
            Realm.msg(serverPlayer, "Ti\u1ebfp theo \u2022 " + names[Chimes.note(Cycle.day(), n - 1)]);
        } else if (n == 4) {
            Realm.msg(serverPlayer, "Ch\u1ea1m th\u1ea1ch anh t\u00edm trong l\u1ea7u (40, -34).");
        } else {
            Realm.msg(serverPlayer, "\u0110\u00e8n \u0111\u00e3 s\u00e1ng. Ng\u00e0y mai gi\u00f3 s\u1ebd \u0111\u1ed5i \u0111i\u1ec7u.");
        }
        Isekai.btn(serverPlayer, "Nh\u1eadt tr\u00ecnh", "md", "Qu\u00e0 \u0111\u1ea3o", "mdshop");
        return true;
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void touch(PlayerInteractEvent.RightClickBlock rightClickBlock) {
        ServerPlayer serverPlayer;
        Player player = rightClickBlock.getEntity();
        if (!(player instanceof ServerPlayer) || !MoonFair.here(serverPlayer = (ServerPlayer)player)) {
            return;
        }
        player = rightClickBlock.getPos();
        int n = player.m_123341_();
        int n2 = player.m_123342_();
        int n3 = player.m_123343_();
        if (n2 != 286 && n2 != 287) {
            return;
        }
        for (int i = 0; i < 5; ++i) {
            if (n != pts[i][0] || n3 != pts[i][1]) continue;
            if (!Chimes.match(serverPlayer, new BlockPos(n, 287, n3), gems[i])) {
                return;
            }
            rightClickBlock.setCanceled(true);
            rightClickBlock.setCancellationResult(InteractionResult.SUCCESS);
            if (rightClickBlock.getHand() != InteractionHand.MAIN_HAND || !MoonFair.close(serverPlayer, n, n3, 5.0)) {
                return;
            }
            if (!CloudDay.active(serverPlayer)) {
                MoonFair.tell(serverPlayer, "\u00a7eXu\u1ed1ng th\u00fa v\u00e0 chuy\u1ec3n sang sinh t\u1ed3n \u0111\u1ec3 ch\u01a1i.");
                return;
            }
            CompoundTag compoundTag = CloudDay.dataMD(serverPlayer);
            int n4 = Chimes.step(compoundTag);
            int n5 = Cycle.day();
            if (n4 == 5) {
                MoonFair.tell(serverPlayer, "\u00a7dH\u00f4m nay b\u1ea1n \u0111\u00e3 th\u1eafp \u0111\u00e8n r\u1ed3i.");
                return;
            }
            if (i == 4) {
                if (n4 == 0) {
                    Realm.put(compoundTag, "windDay", n5);
                    Realm.put(compoundTag, "windStep", 1);
                    n4 = 1;
                    Realm.msg(serverPlayer, "\u00a7bNg\u01b0\u1eddi gi\u1eef \u0111\u00e8n \u2022 \u0110\u00eam b\u00e3o, ba ti\u1ebfng chu\u00f4ng \u0111\u00e3 l\u1ea1c nhau. H\u00e3y g\u1ecdi ch\u00fang v\u1ec1.");
                }
                Chimes.handle(serverPlayer, "mdwind", compoundTag);
                MoonFair.tell(serverPlayer, n4 == 4 ? "\u00a7dV\u1ec1 l\u1ea7u th\u1eafp \u0111\u00e8n" : Chimes.seq(n5));
                MoonFair.sound(serverPlayer, "block.amethyst_block.chime", 1.0f);
                return;
            }
            if (n4 == 0) {
                MoonFair.tell(serverPlayer, "\u00a7eH\u00e3y ch\u1ea1m \u0111\u00e8n gi\u1eefa c\u1ea7u tr\u01b0\u1edbc (45, -14).");
                return;
            }
            if (n4 == 4 && i == 3) {
                Realm.put(compoundTag, "windStep", 5);
                Saga.inc(compoundTag, "windWins", 1);
                Saga.inc(compoundTag, "petal", 3);
                Realm.msg(serverPlayer, "\u00a76Ng\u1ecdn \u0111\u00e8n \u0111\u00e3 d\u1eabn thuy\u1ec1n v\u1ec1 b\u1ebfn. B\u1ea1n nh\u1eadn 3 c\u00e1nh \u0111\u00e0o.");
                MoonFair.tell(serverPlayer, "\u00a7d\u0110\u1ea3o Chu\u00f4ng \u2022 +3 c\u00e1nh \u0111\u00e0o");
                MoonFair.sound(serverPlayer, "entity.player.levelup", 1.2f);
                for (int j = 0; j < 24; ++j) {
                    MoonFair.spark(serverPlayer, ParticleTypes.f_276452_, 40.5 + 2.0 * Math.sin((double)j * 0.262), 287.0 + (double)j * 0.13, -33.5 + 2.0 * Math.cos((double)j * 0.262), 5, 0.14);
                }
                return;
            }
            if (n4 == 4) {
                MoonFair.tell(serverPlayer, "\u00a7dCh\u1ea1m th\u1ea1ch anh t\u00edm trong l\u1ea7u (40, -34).");
                return;
            }
            if (i == 3) {
                MoonFair.tell(serverPlayer, Chimes.seq(n5));
                return;
            }
            MoonFair.sound(serverPlayer, "block.note_block.chime", 0.7f + 0.3f * (float)i);
            if (i != Chimes.note(n5, n4 - 1)) {
                Realm.put(compoundTag, "windStep", 1);
                MoonFair.tell(serverPlayer, "\u00a7cL\u1ea1c nh\u1ecbp! \u00a7f" + Chimes.seq(n5));
                return;
            }
            Realm.put(compoundTag, "windStep", n4 + 1);
            MoonFair.spark(serverPlayer, ParticleTypes.f_123810_, (double)n + 0.5, 288.0, (double)n3 + 0.5, 20, 0.35);
            MoonFair.tell(serverPlayer, (String)(n4 == 3 ? "\u00a7d\u0110\u1ee7 3 ti\u1ebfng \u2022 Ch\u1ea1m th\u1ea1ch anh t\u00edm (40, -34)" : "\u00a7a" + n4 + "/3 \u2022 Ti\u1ebfp theo " + names[Chimes.note(n5, n4)]));
            return;
        }
    }

    static void tick(ServerPlayer serverPlayer, long l) {
        Carnival.pulse(serverPlayer, l);
        Port.pulse(serverPlayer, l);
        if (l % 20L == 0L) {
            Chimes.repair(serverPlayer);
        }
        if (l % 10L != 0L || serverPlayer.m_20185_() < 26.0 || serverPlayer.m_20189_() > 0.0) {
            return;
        }
        int n = Chimes.step(CloudDay.dataMD(serverPlayer));
        if (n == 5) {
            if (MoonFair.close(serverPlayer, 40, -34, 12.0)) {
                MoonFair.spark(serverPlayer, ParticleTypes.f_276452_, 40.5, 289.0, -33.5, 5, 1.1);
            }
            return;
        }
        int[] nArray = pts[n == 0 ? 4 : (n == 4 ? 3 : Chimes.note(Cycle.day(), n - 1))];
        MoonFair.spark(serverPlayer, ParticleTypes.f_123810_, (double)nArray[0] + 0.5, 288.6, (double)nArray[1] + 0.5, 6, 0.22);
        if (l % 40L == 0L && MoonFair.close(serverPlayer, nArray[0], nArray[1], 4.0)) {
            MoonFair.tell(serverPlayer, (String)(n == 0 ? "\u00a7bNh\u1ea5p ph\u1ea3i \u0111\u00e8n bi\u1ec3n \u2022 \u0110\u1ea3o Chu\u00f4ng" : (n == 4 ? "\u00a7dNh\u1ea5p ph\u1ea3i th\u1ea1ch anh t\u00edm" : names[Chimes.note(Cycle.day(), n - 1)] + " \u00a7f\u2022 Nh\u1ea5p ph\u1ea3i")));
        }
    }
}

