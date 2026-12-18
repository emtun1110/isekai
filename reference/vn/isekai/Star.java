/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.arguments.StringArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.Commands
 *  net.minecraft.core.BlockPos
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.MobType
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.monster.Monster
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.CropBlock
 *  net.minecraftforge.common.Tags$Blocks
 *  net.minecraftforge.event.RegisterCommandsEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$ServerTickEvent
 *  net.minecraftforge.event.entity.EntityJoinLevelEvent
 *  net.minecraftforge.event.entity.living.LivingDamageEvent
 *  net.minecraftforge.event.entity.living.LivingDeathEvent
 *  net.minecraftforge.event.entity.living.LivingHurtEvent
 *  net.minecraftforge.event.entity.player.ItemFishedEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerLoggedInEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerLoggedOutEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerRespawnEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$TabListNameFormat
 *  net.minecraftforge.event.level.BlockEvent$BreakEvent
 *  net.minecraftforge.event.server.ServerStoppedEvent
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.registries.ForgeRegistries
 */
package vn.isekai;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import vn.isekai.Eternal;
import vn.isekai.Isekai;
import vn.isekai.Menagerie;
import vn.isekai.Realm;
import vn.isekai.Retreat;

@Mod.EventBusSubscriber(modid="isekai")
public final class Star {
    static final String[] events = new String[]{"Huy\u1ebft Nguy\u1ec7t", "M\u01b0a thi\u00ean th\u1ea1ch", "Long V\u01b0\u01a1ng th\u1ee9c t\u1ec9nh", "Th\u01b0\u01a1ng nh\u00e2n b\u00ed \u1ea9n", "V\u1ebft n\u1ee9t kh\u00f4ng gian", "M\u01b0a hoa \u0111\u00e0o", "H\u1ea3i t\u1eb7c x\u00e2m l\u01b0\u1ee3c", "\u0110\u00eam b\u00e1ch qu\u1ef7"};
    static final String[] notes = new String[]{"H\u1ea1 qu\u00e1i nh\u1eadn th\u00eam Sao. S\u00e1t th\u01b0\u01a1ng t\u1eeb qu\u00e1i t\u0103ng 15% khi tham gia.", "\u0110\u00e0o qu\u1eb7ng \u0111\u1ec3 t\u00ecm m\u1ea3nh thi\u00ean th\u1ea1ch.", "M\u1edf S\u0103n tr\u00f9m \u0111\u1ec3 g\u1ecdi Ignaros mi\u1ec5n ph\u00ed h\u1ed3i chi\u00eau chung.", "Mua m\u1ed9t m\u00f3n \u0111\u01b0\u1ee3c ch\u1ecdn v\u1edbi 5 Sao.", "Th\u1eafng Raid nh\u1eadn g\u1ea5p \u0111\u00f4i Sao.", "Thu ho\u1ea1ch ho\u1eb7c c\u00e2u c\u00e1 \u0111\u1ec3 nh\u1eadn Sao.", "G\u1ecdi \u0110\u00f4 \u0111\u1ed1c t\u1ea1i S\u0103n tr\u00f9m. Th\u01b0\u1edfng th\u00eam 6 Sao.", "S\u0103n x\u00e1c s\u1ed1ng. M\u1ed7i l\u1ea7n h\u1ea1 \u0111\u01b0\u1ee3c 2 Sao."};
    static final String[] bosses = new String[]{"Ignaros \u2022 H\u1ecfa Long", "Morgana \u2022 Huy\u1ebft H\u1eadu", "Boreas \u2022 B\u0103ng V\u01b0\u01a1ng", "Rook \u2022 \u0110\u00f4 \u0111\u1ed1c", "Umbra \u2022 Vua B\u00f3ng"};
    static final String[] species = new String[]{"blaze", "wither_skeleton", "stray", "vindicator", "spider"};
    static final String[] raids = new String[]{"Ph\u1ebf t\u00edch L\u00f4i Th\u1ea7n", "L\u00e2u \u0111\u00e0i Huy\u1ebft Nguy\u1ec7t", "Hang H\u1ecfa Long"};
    static final String[] pets = new String[]{"Tr\u1ee9ng sao", "\u1ea4u linh", "Linh th\u00fa", "H\u1ed9 th\u1ea7n", "Thi\u00ean linh"};
    static final String[] gear = new String[]{"Ki\u1ebfm Huy\u1ebft Nguy\u1ec7t", "R\u00ecu Ph\u00e1 Th\u00e0nh", "Th\u01b0\u01a1ng B\u0103ng Gi\u00e1", "\u0110o\u1ea3n \u0110ao \u0110\u1ed9c", "Ki\u1ebfm L\u1eeda", "Ch\u00f9y S\u1ea5m", "Cung Thi\u00ean Tinh", "Dao H\u1ed3i M\u1ec7nh", "R\u00ecu Khai Chi\u1ebfn", "Ki\u1ebfm K\u1ebft Li\u1ec5u", "Khi\u00ean Th\u1eddi Gian", "M\u1eaft \u0110\u00eam", "Ng\u1ecdc \u0110\u1ea1i D\u01b0\u01a1ng", "B\u00f9a Dung Nham", "L\u00f4ng V\u0169", "La B\u00e0n Gi\u00f3", "\u1ea4n Th\u1ee3 M\u1ecf", "H\u1ea1t Ph\u01b0\u1ee3ng Ho\u00e0ng", "\u0110\u00e1 H\u1ed9 M\u1ec7nh", "Tim R\u1eebng"};
    static final String[] bases = new String[]{"diamond_sword", "diamond_axe", "trident", "iron_sword", "golden_sword", "iron_axe", "bow", "stone_sword", "netherite_axe", "netherite_sword", "shield", "ender_eye", "heart_of_the_sea", "magma_cream", "feather", "compass", "amethyst_shard", "blaze_powder", "prismarine_crystals", "glow_berries"};
    static final String[] powers = new String[]{"H\u00fat 2 m\u00e1u m\u1ed7i 4 gi\u00e2y", "T\u0103ng 18% s\u00e1t th\u01b0\u01a1ng", "L\u00e0m ch\u1eadm 3 gi\u00e2y", "G\u00e2y \u0111\u1ed9c 3 gi\u00e2y", "Thi\u00eau \u0111\u1ed1t 4 gi\u00e2y", "G\u00e2y suy y\u1ebfu 4 gi\u00e2y", "\u0110\u1ea1n b\u1eafn t\u0103ng 25% l\u1ef1c", "H\u1ed3i 4 m\u00e1u khi h\u1ea1 qu\u00e1i", "T\u0103ng 35% khi \u0111\u1ecbch \u0111\u1ea7y m\u00e1u", "T\u0103ng 40% khi \u0111\u1ecbch d\u01b0\u1edbi 25% m\u00e1u", "Gi\u1ea3m 12% s\u00e1t th\u01b0\u01a1ng", "Nh\u00ecn trong t\u1ed1i", "Th\u1edf d\u01b0\u1edbi n\u01b0\u1edbc", "Kh\u00e1ng l\u1eeda", "R\u01a1i ch\u1eadm", "T\u0103ng t\u1ed1c", "\u0110\u00e0o nhanh", "Tho\u00e1t ch\u1ebft tr\u01b0\u1edbc qu\u00e1i m\u1ed7i 15 ph\u00fat", "Gi\u1ea3m 20% s\u00e1t th\u01b0\u01a1ng khi d\u01b0\u1edbi n\u1eeda m\u00e1u", "H\u1ed3i ph\u1ee5c khi y\u1ebfu m\u00e1u"};
    static final String[] buffs = new String[]{"", "night_vision", "water_breathing", "fire_resistance", "slow_falling", "speed", "haste", "", "", "regeneration"};
    static final String[] keys = new String[]{"mob", "boss", "raid", "save", "trade", "step", "chest", "fest", "own", "secret"};
    static final String[] labels = new String[]{"H\u1ea1 qu\u00e1i", "Tr\u00f9m", "Raid", "C\u1ee9u b\u1ea1n", "Trao \u0111\u1ed5i", "Ti\u1ebfn h\u00f3a", "Kho b\u00e1u", "M\u1ed1c s\u1ef1 ki\u1ec7n", "S\u01b0u t\u1ea7m", "B\u00ed m\u1eadt"};
    static final int[][] goal = new int[][]{{10, 100, 500}, {1, 5, 20}, {1, 5, 15}, {1, 3, 10}, {1, 5, 20}, {1, 2, 4}, {1, 5, 20}, {1, 10, 50}, {1, 10, 20}, {1, 2, 3}};
    static final String[] names = new String[]{"T\u00e2n Binh", "Th\u1ee3 S\u0103n", "\u0110\u1ed3 Ma", "K\u1ebb Th\u00e1ch Th\u1ee9c", "Di\u1ec7t V\u01b0\u01a1ng", "Th\u1ea7n Chi\u1ebfn", "M\u1edf L\u1ed1i", "Ti\u00ean Phong", "Chinh Ph\u1ea1t", "C\u1ee9u Tinh", "Y S\u0129", "Thi\u00ean S\u1ee9", "B\u1ea1n H\u00e0ng", "L\u00e1i Bu\u00f4n", "\u0110\u1ea1i Th\u01b0\u01a1ng Gia", "Linh H\u1eefu", "Thu\u1ea7n Th\u00fa", "Tinh Ch\u1ee7", "T\u1ea7m B\u1ea3o", "Truy D\u1ea5u", "Vua Kho B\u00e1u", "Kh\u00e1ch H\u1ed9i", "S\u1ee9 Gi\u1ea3", "Tr\u1ee5 C\u1ed9t", "S\u01b0u T\u1ea7m", "Gi\u00e1m \u0110\u1ecbnh", "B\u1ea3o Ch\u1ee7", "T\u00f2 M\u00f2", "Gi\u1ea3i M\u00e3", "Th\u00f4ng Th\u00e1i"};
    static int sec;
    static int tick;
    static int kind;
    static int left;
    static int next;
    static int huntCd;
    static int selection;
    static int serial;
    static final Map<UUID, Deal> deals;
    static final Map<UUID, Integer> down;
    static final Map<UUID, Mob> enemies;
    static final Set<UUID> joined;
    static final Set<UUID> hitters;
    static final boolean[] built;
    static Mob wild;
    static int wildType;
    static int wildUntil;
    static Raid raid;
    static MinecraftServer srv;
    static int serialEvent;

    static {
        kind = -1;
        next = 180;
        serial = Star.rand(500000000);
        deals = new HashMap<UUID, Deal>();
        down = new HashMap<UUID, Integer>();
        enemies = new HashMap<UUID, Mob>();
        joined = new HashSet<UUID>();
        hitters = new HashSet<UUID>();
        built = new boolean[3];
    }

    static int rand(int n) {
        return ThreadLocalRandom.current().nextInt(n);
    }

    static UUID id(Entity entity) {
        return entity.m_20148_();
    }

    static CompoundTag data(ServerPlayer serverPlayer) {
        return Realm.child(Isekai.data((Player)serverPlayer), "awake5");
    }

    static int get(ServerPlayer serverPlayer, String string) {
        return Star.data(serverPlayer).m_128451_(string);
    }

    static void put(ServerPlayer serverPlayer, String string, int n) {
        Star.data(serverPlayer).m_128405_(string, n);
    }

    static int add(ServerPlayer serverPlayer, String string, int n) {
        int n2 = (int)Math.min(Integer.MAX_VALUE, (long)Star.get(serverPlayer, string) + (long)n);
        Star.put(serverPlayer, string, n2);
        return n2;
    }

    static void say(ServerPlayer serverPlayer, String string) {
        serverPlayer.m_213846_((Component)Component.m_237113_((String)("\u00a7b\u2726 \u00a7r" + string)));
    }

    static List<ServerPlayer> all() {
        return srv.m_6846_().m_11314_();
    }

    static ServerPlayer find(UUID uUID) {
        return srv.m_6846_().m_11259_(uUID);
    }

    static void announce(String string) {
        for (ServerPlayer serverPlayer : Star.all()) {
            Star.say(serverPlayer, string);
        }
    }

    static boolean free(ServerPlayer serverPlayer) {
        return serverPlayer != null && serverPlayer.m_6084_() && Retreat.player(serverPlayer) && !down.containsKey(Star.id((Entity)serverPlayer));
    }

    static boolean open(ServerPlayer serverPlayer) {
        return Star.free(serverPlayer) && serverPlayer.m_284548_() == serverPlayer.m_20194_().m_129783_() && Isekai.val((Player)serverPlayer, "inside") == 0 && Star.get(serverPlayer, "return") == 0;
    }

    static boolean near(ServerPlayer serverPlayer, Entity entity, int n) {
        return serverPlayer != null && serverPlayer.m_284548_() == entity.m_9236_() && serverPlayer.m_20280_(entity) <= (double)(n * n);
    }

    static void fx(ServerPlayer serverPlayer, String string, int n) {
        Isekai.fx(serverPlayer, string, n, 0);
    }

    static void prize(ServerPlayer serverPlayer, int n, String string) {
        int n2 = Star.add(serverPlayer, "star", n);
        Star.say(serverPlayer, "\u00a76" + string + "  +" + n + " \u2605  \u00a77V\u00ed " + n2);
    }

    static boolean spend(ServerPlayer serverPlayer, int n) {
        if (Star.get(serverPlayer, "star") < n) {
            Star.say(serverPlayer, "C\u1ea7n " + n + " \u2605. H\u1ea1 qu\u00e1i \u1edf th\u1ebf gi\u1edbi ch\u00ednh ho\u1eb7c t\u00ecm kho b\u00e1u.");
            return false;
        }
        Star.add(serverPlayer, "star", -n);
        return true;
    }

    static boolean event(ServerPlayer serverPlayer, int n) {
        return kind == n && joined.contains(Star.id((Entity)serverPlayer));
    }

    static void row(ServerPlayer serverPlayer, String ... stringArray) {
        StringJoiner stringJoiner = new StringJoiner(",", "tellraw @s [\"\"", "]");
        int n = 0;
        while (n < stringArray.length) {
            stringJoiner.add("{\"text\":\"  \u276f " + stringArray[n] + "  \",\"color\":\"aqua\",\"clickEvent\":{\"action\":\"run_command\",\"value\":\"/sao " + stringArray[n + 1] + "\"}}");
            n += 2;
        }
        Isekai.cmd(serverPlayer, stringJoiner.toString());
    }

    static void menu(ServerPlayer serverPlayer) {
        int n = Star.get(serverPlayer, "title");
        Star.say(serverPlayer, "\u00a73\u2501\u2501 \u00a7fTH\u1ebe GI\u1edaI TH\u1ee8C T\u1ec8NH \u00a73\u2501\u2501 \u00a76" + Star.get(serverPlayer, "star") + " \u2605" + (String)(n > 0 && n <= 30 ? " \u00a7d" + names[n - 1] : ""));
        Star.say(serverPlayer, kind < 0 ? "\u00a77H\u1ed9i m\u1edbi trong " + next + " gi\u00e2y" : "\u00a7e" + events[kind] + " \u00b7 " + left + " gi\u00e2y");
        Star.row(serverPlayer, "L\u1ec5 h\u1ed9i", "hoi", "S\u0103n tr\u00f9m", "boss", "Raid", "raid");
        Star.row(serverPlayer, "Di v\u1eadt", "do 1", "Kho b\u00e1u", "kho", "B\u00ed m\u1eadt", "an");
        Star.row(serverPlayer, "Linh th\u00fa", "pet", "Danh hi\u1ec7u", "ten 1", "Giao d\u1ecbch", "doi");
        Star.row(serverPlayer, "C\u1ee9u g\u1ea7n nh\u1ea5t", "cuu", "C\u1ee9u h\u1ed9 " + (Star.get(serverPlayer, "rescue") == 1 ? "B\u1eacT" : "T\u1eaeT"), "bat", "R\u1eddi Raid", "roi");
        Star.say(serverPlayer, "\u00a77/hoi \u00b7 Menu c\u0169   /vi \u00b7 V\u00ed c\u0169   /sao \u00b7 M\u1edf l\u1ea1i");
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent registerCommandsEvent) {
        registerCommandsEvent.getDispatcher().register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_((String)"sao").executes(commandContext -> Star.act(((CommandSourceStack)commandContext.getSource()).m_81375_(), "menu"))).then(Commands.m_82129_((String)"lua", (ArgumentType)StringArgumentType.greedyString()).executes(commandContext -> Star.act(((CommandSourceStack)commandContext.getSource()).m_81375_(), StringArgumentType.getString((CommandContext)commandContext, (String)"lua")))));
    }

    static int act(ServerPlayer serverPlayer, String string) {
        int n;
        srv = serverPlayer.m_20194_();
        if (string.length() > 64 || !serverPlayer.m_6084_()) {
            return 0;
        }
        String[] stringArray = string.trim().split(" +");
        int n2 = n = stringArray.length > 1 && stringArray[1].matches("[0-9]{1,9}") ? Integer.parseInt(stringArray[1]) : -1;
        if (down.containsKey(Star.id((Entity)serverPlayer))) {
            Star.say(serverPlayer, "\u0110ang ch\u1edd c\u1ee9u, b\u1ea1n \u1edf g\u1ea7n d\u00f9ng /sao cuu.");
            return 0;
        }
        if (!Retreat.player(serverPlayer)) {
            Star.say(serverPlayer, "H\u00e3y d\u00f9ng ch\u1ebf \u0111\u1ed9 sinh t\u1ed3n.");
            return 0;
        }
        switch (stringArray[0]) {
            case "tat": {
                joined.remove(Star.id((Entity)serverPlayer));
                Star.say(serverPlayer, "\u0110\u00e3 r\u1eddi s\u1ef1 ki\u1ec7n.");
                break;
            }
            case "hoi": {
                if (kind < 0) {
                    Star.say(serverPlayer, "H\u1ed9i m\u1edbi sau " + next + " gi\u00e2y.");
                    break;
                }
                joined.add(Star.id((Entity)serverPlayer));
                Star.say(serverPlayer, "\u00a7e" + events[kind] + " \u00a7f" + notes[kind] + " C\u00f2n " + left + " gi\u00e2y.");
                Star.row(serverPlayer, "R\u1eddi s\u1ef1 ki\u1ec7n", "tat");
                if (kind == 3) {
                    Star.row(serverPlayer, "Mua " + gear[selection] + " \u00b7 5 \u2605", "mua " + (selection + 1));
                }
                if (kind != 2 && kind != 6) break;
                Star.row(serverPlayer, "G\u1ecdi tr\u00f9m", "goi " + (kind == 2 ? 1 : 4));
                break;
            }
            case "boss": {
                if (wild != null) {
                    Star.say(serverPlayer, "\u00a7c" + bosses[wildType] + " t\u1ea1i " + wild.m_146903_() + " " + wild.m_146904_() + " " + wild.m_146907_());
                    break;
                }
                Star.say(serverPlayer, "\u0110\u1ee9ng n\u01a1i tr\u1ed1ng, c\u00e1ch nh\u00e0. H\u1ed3i chung " + huntCd + "s. \u0110\u00e1nh tr\u00fang v\u00e0 \u1edf g\u1ea7n \u0111\u1ec3 nh\u1eadn th\u01b0\u1edfng.");
                int n3 = 0;
                while (n3 < 5) {
                    Star.row(serverPlayer, bosses[n3], "goi " + (n3 + 1));
                    ++n3;
                }
                break;
            }
            case "goi": {
                if (n <= 0 || n > 5) break;
                Star.hunt(serverPlayer, n - 1);
                break;
            }
            case "raid": {
                if (raid == null) {
                    Star.say(serverPlayer, "\u00a7e1\u20135 ng\u01b0\u1eddi \u00b7 30s t\u1eadp h\u1ee3p \u00b7 10 ph\u00fat \u00b7 Th\u01b0\u1edfng ri\u00eang");
                    int n4 = 0;
                    while (n4 < 3) {
                        Star.row(serverPlayer, raids[n4], "mo " + (n4 + 1));
                        ++n4;
                    }
                    break;
                }
                Star.say(serverPlayer, raids[Star.raid.type] + " \u00b7 " + Star.raid.team.size() + "/5 \u00b7 " + Math.max(0, Star.raid.start - sec) + "s ch\u1edd");
                Star.row(serverPlayer, "Gia nh\u1eadp", "vao", "R\u00fat lui", "roi");
                break;
            }
            case "mo": {
                if (n < 1 || n > 3 || raid != null) break;
                Star.enter(serverPlayer, n - 1);
                break;
            }
            case "vao": {
                if (raid == null) break;
                Star.enter(serverPlayer, Star.raid.type);
                break;
            }
            case "roi": {
                if (Star.get(serverPlayer, "return") != 1) break;
                Star.leave(serverPlayer);
                Star.home(serverPlayer);
                break;
            }
            case "do": {
                int n5 = n == 2 ? 10 : 0;
                Star.say(serverPlayer, n5 == 0 ? "\u00a76V\u0169 kh\u00ed \u00b7 C\u1ea7m tay ch\u00ednh khi \u0111\u00e1nh" : "\u00a76B\u00f9a \u00b7 C\u1ea7m tay ph\u1ee5");
                int n6 = n5;
                while (n6 < n5 + 10) {
                    Star.row(serverPlayer, gear[n6] + " \u00b7 " + powers[n6] + " \u00b7 " + Star.price(serverPlayer, n6) + "\u2605", "mua " + (n6 + 1));
                    ++n6;
                }
                Star.row(serverPlayer, "V\u0169 kh\u00ed", "do 1", "B\u00f9a", "do 2");
                break;
            }
            case "mua": {
                if (n < 1 || n > 20) break;
                Star.buy(serverPlayer, n - 1);
                break;
            }
            case "pet": {
                Star.pet(serverPlayer, n == 1);
                break;
            }
            case "kho": {
                Star.treasure(serverPlayer);
                break;
            }
            case "an": {
                Star.secrets(serverPlayer);
                break;
            }
            case "ten": {
                int n7 = Math.max(1, Math.min(3, n));
                int n8 = (n7 - 1) * 10;
                while (n8 < n7 * 10) {
                    int n9 = Star.get(serverPlayer, keys[n8 / 3]);
                    int n10 = goal[n8 / 3][n8 % 3];
                    Star.row(serverPlayer, (n9 >= n10 ? "\u2726 " : "") + names[n8] + " \u00b7 " + labels[n8 / 3] + " " + n9 + "/" + n10, "chon " + (n8 + 1));
                    ++n8;
                }
                Star.row(serverPlayer, "I", "ten 1", "II", "ten 2", "III", "ten 3", "Th\u00e1o", "chon 0");
                break;
            }
            case "chon": {
                if (n == 0 || n >= 1 && n <= 30 && Star.get(serverPlayer, keys[(n - 1) / 3]) >= goal[(n - 1) / 3][(n - 1) % 3]) {
                    Star.put(serverPlayer, "title", n);
                    Star.say(serverPlayer, (String)(n == 0 ? "\u0110\u00e3 th\u00e1o danh hi\u1ec7u." : "\u00a7d" + names[n - 1] + " \u00b7 Tab c\u1eadp nh\u1eadt khi v\u00e0o l\u1ea1i"));
                    break;
                }
                Star.say(serverPlayer, "Ch\u01b0a \u0111\u1ee7 th\u00e0nh t\u00edch.");
                break;
            }
            case "bat": {
                Star.put(serverPlayer, "rescue", 1 - Star.get(serverPlayer, "rescue"));
                Star.say(serverPlayer, "C\u1ee9u h\u1ed9 " + (Star.get(serverPlayer, "rescue") == 1 ? "b\u1eadt" : "t\u1eaft") + " \u00b7 Khi b\u1ecb qu\u00e1i h\u1ea1 g\u1ea7n b\u1ea1n, c\u00f3 15 gi\u00e2y \u0111\u1ec3 \u0111\u01b0\u1ee3c c\u1ee9u. H\u1ed3i 5 ph\u00fat.");
                break;
            }
            case "cuu": {
                Star.rescue(serverPlayer);
                break;
            }
            case "doi": {
                Star.trade(serverPlayer, stringArray.length == 2 ? stringArray[1] : "");
                break;
            }
            case "ok": {
                Star.confirm(serverPlayer, n);
                break;
            }
            case "huy": {
                Star.cancel(Star.id((Entity)serverPlayer));
                break;
            }
            default: {
                Star.menu(serverPlayer);
            }
        }
        return 1;
    }

    static int price(ServerPlayer serverPlayer, int n) {
        return Star.event(serverPlayer, 3) && selection == n ? 5 : 12 + n % 5 * 2;
    }

    static void buy(ServerPlayer serverPlayer, int n) {
        if (!Star.open(serverPlayer) || Isekai.freeSlots(serverPlayer) == 0) {
            Star.say(serverPlayer, "Mua \u1edf th\u1ebf gi\u1edbi ch\u00ednh, c\u1ea7n m\u1ed9t \u00f4 tr\u1ed1ng.");
            return;
        }
        int n2 = Star.price(serverPlayer, n);
        if (!Star.spend(serverPlayer, n2)) {
            return;
        }
        ItemStack itemStack = new ItemStack((ItemLike)ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft", bases[n])));
        itemStack.m_41784_().m_128405_("awakeGear", n + 1);
        itemStack.m_41698_("display").m_128359_("Name", "{\"text\":\"\u2726 " + gear[n] + "\",\"color\":\"gold\",\"italic\":false}");
        if (!serverPlayer.m_150109_().m_36054_(itemStack)) {
            Star.add(serverPlayer, "star", n2);
            return;
        }
        Star.put(serverPlayer, "mask", Star.get(serverPlayer, "mask") | 1 << n);
        Star.put(serverPlayer, "own", Integer.bitCount(Star.get(serverPlayer, "mask")));
        if (n2 == 5) {
            Star.add(serverPlayer, "fest", 1);
        }
        Star.say(serverPlayer, gear[n] + " \u00b7 " + powers[n]);
    }

    static int relic(ItemStack itemStack) {
        CompoundTag compoundTag = itemStack.m_41783_();
        return compoundTag == null ? 0 : compoundTag.m_128451_("awakeGear");
    }

    static void pet(ServerPlayer serverPlayer, boolean bl) {
        int n = Star.get(serverPlayer, "step");
        int n2 = Star.get(serverPlayer, "bond");
        int n3 = 10 * (n + 1);
        if (bl && n < 4 && n2 >= n3 && Star.spend(serverPlayer, n + 2)) {
            Star.add(serverPlayer, "bond", -n3);
            n = Star.add(serverPlayer, "step", 1);
            n2 -= n3;
            n3 = 10 * (n + 1);
        }
        Star.say(serverPlayer, "\u00a7d" + pets[n] + " \u00b7 " + (String)(n == 4 ? "T\u1ed1i \u0111a" : n2 + "/" + n3 + " g\u1eafn b\u00f3 \u00b7 " + (n + 2) + " \u2605"));
        Star.say(serverPlayer, "Ch\u1ecdn ngh\u1ec1, b\u1eadt tinh linh v\u00e0 s\u0103n qu\u00e1i. M\u1ed7i b\u1eadc th\u00eam 2% s\u00e1t th\u01b0\u01a1ng l\u00ean qu\u00e1i. B\u1eadc 3 h\u1ed3i m\u00e1u, b\u1eadc 4 th\u00eam Sao.");
        if (n < 4) {
            Star.row(serverPlayer, "Ti\u1ebfn h\u00f3a", "pet 1");
        }
    }

    static void treasure(ServerPlayer serverPlayer) {
        if (!Star.open(serverPlayer)) {
            return;
        }
        if (Star.waiting(serverPlayer, "hunt")) {
            return;
        }
        if (Star.get(serverPlayer, "map") == 0) {
            Star.put(serverPlayer, "tx", serverPlayer.m_146903_() + Star.rand(101) - 50);
            Star.put(serverPlayer, "tz", serverPlayer.m_146907_() + (Star.rand(2) == 0 ? 1 : -1) * (32 + Star.rand(49)));
            Star.put(serverPlayer, "map", 1);
        }
        int n = Star.get(serverPlayer, "tx");
        int n2 = Star.get(serverPlayer, "tz");
        if (Math.abs(n - serverPlayer.m_146903_()) <= 5 && Math.abs(n2 - serverPlayer.m_146907_()) <= 5) {
            Star.put(serverPlayer, "map", 0);
            Star.add(serverPlayer, "chest", 1);
            Star.prize(serverPlayer, 4 + Star.rand(5), "Kho b\u00e1u");
            Star.delay(serverPlayer, "hunt", 180);
            Isekai.cmd(serverPlayer, "give @s minecraft:" + (Star.rand(5) == 0 ? "diamond" : "emerald") + " 1");
        } else {
            Star.say(serverPlayer, "\u00a76R\u01b0\u01a1ng v\u00f4 h\u00ecnh \u00b7 X " + n + " Z " + n2 + " \u00b7 \u0110\u1ebfn g\u1ea7n trong 5 \u00f4 r\u1ed3i ch\u1ecdn Kho b\u00e1u l\u1ea7n n\u1eefa.");
        }
    }

    static void secrets(ServerPlayer serverPlayer) {
        if (!Star.open(serverPlayer)) {
            return;
        }
        long l = serverPlayer.m_284548_().m_46468_() % 24000L;
        boolean[] blArray = new boolean[]{serverPlayer.m_146904_() >= 140 && l < 3000L, serverPlayer.m_146904_() < -25 && serverPlayer.m_6144_(), serverPlayer.m_20069_() && l >= 13000L && l < 23000L};
        String[] stringArray = new String[]{"\u0110\u00f3n b\u00ecnh minh tr\u00ean \u0111\u1ec9nh cao Y \u2265 140", "C\u00fai m\u00ecnh d\u01b0\u1edbi \u0111\u00e1y s\u00e2u Y < \u221225", "Ch\u1ea1m n\u01b0\u1edbc khi tr\u1eddi \u0111\u00eam"};
        int n = 0;
        while (n < 3) {
            if (blArray[n] && Star.get(serverPlayer, "m" + n) == 0) {
                Star.put(serverPlayer, "m" + n, 1);
                Star.add(serverPlayer, "secret", 1);
                Star.prize(serverPlayer, 10, "M\u1eadt th\u01b0 " + (n + 1));
            }
            Star.say(serverPlayer, (Star.get(serverPlayer, "m" + n) == 1 ? "\u00a7a\u2713 " : "\u00a77? ") + stringArray[n]);
            ++n;
        }
    }

    static int now() {
        return (int)(System.currentTimeMillis() / 1000L);
    }

    static void delay(ServerPlayer serverPlayer, String string, int n) {
        Star.put(serverPlayer, "cd" + string, Star.now() + n);
    }

    static boolean cool(ServerPlayer serverPlayer, String string) {
        return Star.get(serverPlayer, "cd" + string) > Star.now();
    }

    static boolean waiting(ServerPlayer serverPlayer, String string) {
        if (!Star.cool(serverPlayer, string)) {
            return false;
        }
        Star.say(serverPlayer, "Ch\u1edd " + (Star.get(serverPlayer, "cd" + string) - Star.now()) + " gi\u00e2y.");
        return true;
    }

    static void cancel(UUID uUID) {
        Deal deal = deals.remove(uUID);
        if (deal == null) {
            return;
        }
        deals.remove(deal.a);
        deals.remove(deal.b);
    }

    static void trade(ServerPlayer serverPlayer, String string) {
        if (!Star.open(serverPlayer)) {
            return;
        }
        if (string.isEmpty()) {
            Star.say(serverPlayer, "Hai ng\u01b0\u1eddi c\u1ea7m m\u00f3n mu\u1ed1n \u0111\u1ed5i, \u0111\u1ee9ng c\u00e1ch \u2264 5 \u00f4. Ch\u1ecdn ng\u01b0\u1eddi r\u1ed3i c\u1ea3 hai x\u00e1c nh\u1eadn trong 45s.");
            for (ServerPlayer serverPlayer2 : Star.all()) {
                if (serverPlayer == serverPlayer2 || !Star.near(serverPlayer, (Entity)serverPlayer2, 5) || !Star.open(serverPlayer2) || !serverPlayer2.m_36316_().getName().matches("[a-zA-Z0-9_]{1,16}")) continue;
                Star.row(serverPlayer, serverPlayer2.m_36316_().getName(), "doi " + serverPlayer2.m_36316_().getName());
            }
            Star.row(serverPlayer, "H\u1ee7y giao d\u1ecbch", "huy");
            return;
        }
        for (ServerPlayer serverPlayer3 : Star.all()) {
            if (serverPlayer3 == serverPlayer || !Star.open(serverPlayer3) || !Star.near(serverPlayer, (Entity)serverPlayer3, 5) || !string.equals(serverPlayer3.m_36316_().getName())) continue;
            if (deals.containsKey(Star.id((Entity)serverPlayer)) || deals.containsKey(Star.id((Entity)serverPlayer3)) || serverPlayer.m_21205_().m_41619_() || serverPlayer3.m_21205_().m_41619_()) {
                Star.say(serverPlayer, "\u0110ang b\u1eadn ho\u1eb7c m\u1ed9t tay tr\u1ed1ng.");
                return;
            }
            Deal deal = new Deal(serverPlayer, serverPlayer3);
            deals.put(deal.a, deal);
            deals.put(deal.b, deal);
            for (ServerPlayer serverPlayer4 : List.of(serverPlayer, serverPlayer3)) {
                Star.say(serverPlayer4, serverPlayer.m_36316_().getName() + " \u0111\u01b0a " + deal.x.m_41613_() + " \u00d7 " + deal.x.m_41786_().getString() + " \u21c4 " + string + " \u0111\u01b0a " + deal.y.m_41613_() + " \u00d7 " + deal.y.m_41786_().getString());
                serverPlayer4.m_213846_((Component)deal.x.m_41611_().m_6881_().m_130946_(" \u21c4 ").m_7220_(deal.y.m_41611_()));
                Star.row(serverPlayer4, "\u0110\u1ed5i c\u1ea3 hai ch\u1ed3ng", "ok " + deal.nonce, "H\u1ee7y", "huy");
            }
            return;
        }
    }

    static void confirm(ServerPlayer serverPlayer, int n) {
        Deal deal = deals.get(Star.id((Entity)serverPlayer));
        if (deal == null || deal.nonce != n) {
            return;
        }
        ServerPlayer serverPlayer2 = Star.find(deal.a);
        ServerPlayer serverPlayer3 = Star.find(deal.b);
        if (!(sec < deal.until && Star.open(serverPlayer2) && Star.open(serverPlayer3) && Star.near(serverPlayer2, (Entity)serverPlayer3, 5) && ItemStack.m_41728_((ItemStack)serverPlayer2.m_21205_(), (ItemStack)deal.x) && ItemStack.m_41728_((ItemStack)serverPlayer3.m_21205_(), (ItemStack)deal.y))) {
            Star.cancel(Star.id((Entity)serverPlayer));
            Star.say(serverPlayer, "Giao d\u1ecbch \u0111\u00e3 thay \u0111\u1ed5i ho\u1eb7c h\u1ebft h\u1ea1n.");
            return;
        }
        deal.yes = deal.yes | (Star.id((Entity)serverPlayer).equals(deal.a) ? 1 : 2);
        if (deal.yes != 3) {
            Star.say(serverPlayer, "\u0110\u00e3 x\u00e1c nh\u1eadn, ch\u1edd \u0111\u1ed1i ph\u01b0\u01a1ng.");
            return;
        }
        Star.cancel(deal.a);
        ItemStack itemStack = serverPlayer2.m_21205_();
        ItemStack itemStack2 = serverPlayer3.m_21205_();
        serverPlayer2.m_150109_().f_35974_.set(serverPlayer2.m_150109_().f_35977_, (Object)itemStack2);
        serverPlayer3.m_150109_().f_35974_.set(serverPlayer3.m_150109_().f_35977_, (Object)itemStack);
        for (ServerPlayer serverPlayer4 : List.of(serverPlayer2, serverPlayer3)) {
            serverPlayer4.m_150109_().m_6596_();
            Star.add(serverPlayer4, "trade", 1);
            Star.say(serverPlayer4, "\u00a7a\u0110\u00e3 \u0111\u1ed5i th\u00e0nh c\u00f4ng.");
        }
    }

    static Mob spawn(ServerLevel serverLevel, int n, int n2, int n3, String string, String string2, int n4, ServerPlayer serverPlayer) {
        Entity entity;
        EntityType entityType = (EntityType)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft", string));
        if (entityType == null || !((entity = entityType.m_20615_((Level)serverLevel)) instanceof Mob)) {
            return null;
        }
        Mob mob = (Mob)entity;
        mob.m_6034_((double)n + 0.5, (double)n2, (double)n3 + 0.5);
        if (!serverLevel.m_45786_((Entity)mob)) {
            return null;
        }
        mob.m_19880_().add("awake5");
        mob.m_6593_((Component)Component.m_237113_((String)("\u00a76" + string2)));
        mob.m_20340_(true);
        mob.m_21051_(Attributes.f_22276_).m_22100_((double)n4);
        mob.m_21153_((float)n4);
        mob.m_6710_((LivingEntity)serverPlayer);
        if (!serverLevel.m_7967_((Entity)mob)) {
            return null;
        }
        enemies.put(Star.id((Entity)mob), mob);
        return mob;
    }

    static void hunt(ServerPlayer serverPlayer, int n) {
        boolean bl;
        if (Star.waiting(serverPlayer, "boss")) {
            return;
        }
        if (!Star.open(serverPlayer) || wild != null) {
            Star.say(serverPlayer, "C\u1ea7n \u0111\u1ee9ng \u1edf th\u1ebf gi\u1edbi ch\u00ednh v\u00e0 ch\u01b0a c\u00f3 tr\u00f9m.");
            return;
        }
        boolean bl2 = bl = (n == 0 && Star.event(serverPlayer, 2) || n == 3 && Star.event(serverPlayer, 6)) && Star.get(serverPlayer, "call") != serialEvent;
        if (huntCd > 0 && !bl) {
            Star.say(serverPlayer, "Tr\u00f9m \u0111ang h\u1ed3i " + huntCd + "s.");
            return;
        }
        ServerLevel serverLevel = serverPlayer.m_284548_();
        int n2 = 0;
        for (Object object : Star.all()) {
            if (!Star.near(object, (Entity)serverPlayer, 24)) continue;
            ++n2;
        }
        int[][] nArrayArray = new int[4][];
        int[] nArray = new int[2];
        nArray[0] = 7;
        nArrayArray[0] = nArray;
        int[] nArray2 = new int[2];
        nArray2[0] = -7;
        nArrayArray[1] = nArray2;
        int[] nArray3 = new int[2];
        nArray3[1] = 7;
        nArrayArray[2] = nArray3;
        int[] nArray4 = new int[2];
        nArray4[1] = -7;
        nArrayArray[3] = nArray4;
        int[][] nArrayArray2 = nArrayArray;
        int n3 = nArrayArray.length;
        int n4 = 0;
        while (n4 < n3) {
            Object object;
            object = nArrayArray2[n4];
            int n5 = serverPlayer.m_146903_() + object[0];
            int n6 = serverPlayer.m_146907_() + object[1];
            int[] nArray5 = new int[5];
            nArray5[1] = 1;
            nArray5[2] = -1;
            nArray5[3] = 2;
            nArray5[4] = -2;
            int[] nArray6 = nArray5;
            int n7 = nArray5.length;
            int n8 = 0;
            while (n8 < n7) {
                int n9 = nArray6[n8];
                int n10 = serverPlayer.m_146904_() + n9;
                if (serverLevel.m_46749_(new BlockPos(n5, n10, n6)) && Retreat.safe(serverLevel, n5, n10, n6) && (wild = Star.spawn(serverLevel, n5, n10, n6, species[n], bosses[n], 160 + Math.min(6, n2) * 55, serverPlayer)) != null) {
                    wildType = n;
                    wildUntil = sec + 300;
                    hitters.clear();
                    Star.delay(serverPlayer, "boss", 120);
                    if (bl) {
                        Star.put(serverPlayer, "call", serialEvent);
                    }
                    Star.announce("\u00a7c" + bosses[n] + " xu\u1ea5t hi\u1ec7n t\u1ea1i " + n5 + " " + n10 + " " + n6 + " \u00b7 5 ph\u00fat");
                    return;
                }
                ++n8;
            }
            ++n4;
        }
        Star.say(serverPlayer, "Kh\u00f4ng t\u00ecm \u0111\u01b0\u1ee3c ch\u1ed7 tr\u1ed1ng an to\u00e0n. H\u00e3y ra \u0111\u1ed3ng.");
    }

    static void skill(Mob mob, int n) {
        if (!mob.m_6084_()) {
            return;
        }
        boolean bl = mob.m_21223_() < mob.m_21233_() / 2.0f;
        if (sec % (bl ? 6 : 9) != 0) {
            return;
        }
        for (ServerPlayer serverPlayer : Star.all()) {
            if (!Star.near(serverPlayer, (Entity)mob, 12) || !Star.free(serverPlayer)) continue;
            switch (n) {
                case 0: {
                    if (Star.near(serverPlayer, (Entity)mob, 5)) {
                        serverPlayer.m_20254_(3);
                        break;
                    }
                    Star.fx(serverPlayer, "glowing", 4);
                    break;
                }
                case 1: {
                    if (!Star.near(serverPlayer, (Entity)mob, 6)) break;
                    mob.m_5634_(3.0f);
                    Star.fx(serverPlayer, "weakness", 3);
                    break;
                }
                case 2: {
                    Star.fx(serverPlayer, "slowness", 3);
                    break;
                }
                case 3: {
                    if (!Star.near(serverPlayer, (Entity)mob, 6)) break;
                    serverPlayer.m_147240_(0.7, mob.m_20185_() - serverPlayer.m_20185_(), mob.m_20189_() - serverPlayer.m_20189_());
                    break;
                }
                case 4: {
                    Star.fx(serverPlayer, "darkness", 3);
                }
            }
            Isekai.bar(serverPlayer, "\u00a7c" + bosses[n] + " \u00b7 " + (int)mob.m_21223_() + " \u2665" + (bl ? " \u00b7 Cu\u1ed3ng n\u1ed9" : ""));
        }
    }

    static void remove(Mob mob) {
        if (mob != null) {
            enemies.remove(Star.id((Entity)mob));
            mob.m_146870_();
        }
    }

    static void fill(ServerPlayer serverPlayer, int n, int n2, int n3, int n4, int n5, int n6, String string) {
        srv.m_129892_().m_230957_(srv.m_129893_().m_81327_(Isekai.tower(srv)).m_81324_(), "fill " + n + " " + n2 + " " + n3 + " " + n4 + " " + n5 + " " + n6 + " minecraft:" + string + " keep");
    }

    static boolean room(ServerPlayer serverPlayer, Raid raid, ServerLevel serverLevel) {
        int n = raid.x;
        serverLevel.m_6325_(n >> 4, 0);
        if (!built[raid.type]) {
            int n2;
            String string = (new String[]{"chiseled_stone_bricks", "polished_blackstone_bricks", "red_nether_bricks"})[raid.type];
            String string2 = (new String[]{"mossy_stone_bricks", "deepslate_tiles", "basalt"})[raid.type];
            Star.fill(serverPlayer, n - 7, 149, 1, n + 7, 149, 15, string2);
            int[] nArray = new int[]{-7, 7};
            int n3 = nArray.length;
            int n4 = 0;
            while (n4 < n3) {
                n2 = nArray[n4];
                Star.fill(serverPlayer, n + n2, 150, 1, n + n2, 155, 15, string);
                Star.fill(serverPlayer, n - 7, 150, 8 + n2, n + 7, 155, 8 + n2, string);
                ++n4;
            }
            Star.fill(serverPlayer, n - 7, 156, 1, n + 7, 156, 15, "tinted_glass");
            nArray = new int[]{-4, 4};
            n3 = nArray.length;
            n4 = 0;
            while (n4 < n3) {
                n2 = nArray[n4];
                int[] nArray2 = new int[]{4, 12};
                int n5 = nArray2.length;
                int n6 = 0;
                while (n6 < n5) {
                    int n7 = nArray2[n6];
                    Star.fill(serverPlayer, n + n2, 150, n7, n + n2, raid.type == 1 ? 154 : 151, n7, string);
                    Star.fill(serverPlayer, n + n2, 155, n7, n + n2, 155, n7, raid.type == 2 ? "shroomlight" : "sea_lantern");
                    ++n6;
                }
                ++n4;
            }
            Star.built[raid.type] = true;
        }
        return Retreat.safe(serverLevel, n, 150, 12);
    }

    static void enter(ServerPlayer serverPlayer, int n) {
        Raid raid;
        if (!Star.open(serverPlayer) || serverPlayer.m_20160_() || serverPlayer.m_20159_() || !serverPlayer.m_20096_() || Star.cool(serverPlayer, "raid")) {
            Star.say(serverPlayer, "\u0110\u1ee9ng tr\u00ean \u0111\u1ea5t \u1edf th\u1ebf gi\u1edbi ch\u00ednh, r\u1eddi ph\u01b0\u01a1ng ti\u1ec7n v\u00e0 \u0111\u1ee3i h\u1ebft h\u1ed3i Raid.");
            return;
        }
        if (Star.raid != null && (Star.raid.team.size() >= 5 || sec >= Star.raid.start)) {
            Star.say(serverPlayer, "Raid \u0111\u1ea7y ho\u1eb7c \u0111ang \u0111\u00e1nh.");
            return;
        }
        ServerLevel serverLevel = Isekai.tower(srv);
        if (serverLevel == null) {
            return;
        }
        Raid raid2 = raid = Star.raid == null ? new Raid(n) : Star.raid;
        if (!Star.room(serverPlayer, raid, serverLevel)) {
            Star.say(serverPlayer, "Kh\u00f4ng t\u00ecm \u0111\u01b0\u1ee3c l\u1ed1i v\u00e0o an to\u00e0n.");
            return;
        }
        Star.cancel(Star.id((Entity)serverPlayer));
        Star.put(serverPlayer, "rx", serverPlayer.m_146903_());
        Star.put(serverPlayer, "ry", serverPlayer.m_146904_());
        Star.put(serverPlayer, "rz", serverPlayer.m_146907_());
        Star.put(serverPlayer, "return", 1);
        serverPlayer.m_8999_(serverLevel, (double)raid.x + 0.5, 150.0, 12.5, 180.0f, 0.0f);
        if (serverPlayer.m_284548_() != serverLevel) {
            Star.put(serverPlayer, "return", 0);
            return;
        }
        raid.team.add(Star.id((Entity)serverPlayer));
        if (Star.raid == null) {
            Star.raid = raid;
            Star.announce("\u00a76" + raids[n] + " m\u1edf 30s \u00b7 /sao vao");
        }
        Star.say(serverPlayer, "\u00a7b" + raids[n] + " \u00b7 3 \u0111\u1ee3t \u00b7 /sao roi \u0111\u1ec3 r\u1eddi. " + (new String[]{"Tr\u00e1nh t\u00e2m s\u00e9t.", "\u0110\u1ee9ng xa tr\u00f9m h\u00fat m\u00e1u.", "R\u1eddi r\u00eca l\u1eeda."})[n]);
    }

    static void home(ServerPlayer serverPlayer) {
        if (Star.get(serverPlayer, "return") == 0 || !serverPlayer.m_6084_()) {
            return;
        }
        if (serverPlayer.m_284548_() == Isekai.tower(srv)) {
            ServerLevel serverLevel = srv.m_129783_();
            BlockPos blockPos = Retreat.returnPoint(serverLevel, Star.get(serverPlayer, "rx"), Star.get(serverPlayer, "ry"), Star.get(serverPlayer, "rz"));
            if (blockPos == null) {
                Star.say(serverPlayer, "Kh\u00f4ng t\u00ecm \u0111\u01b0\u1ee3c n\u01a1i \u0111\u00e1p. H\u00e3y th\u1eed l\u1ea1i /sao roi.");
                return;
            }
            serverPlayer.m_8999_(serverLevel, (double)blockPos.m_123341_() + 0.5, (double)blockPos.m_123342_(), (double)blockPos.m_123343_() + 0.5, 0.0f, 0.0f);
            if (serverPlayer.m_284548_() != serverLevel) {
                Star.say(serverPlayer, "D\u00f9ng /sao roi \u0111\u1ec3 th\u1eed l\u1ea1i.");
                return;
            }
            serverPlayer.f_19789_ = 0.0f;
        }
        Star.put(serverPlayer, "return", 0);
    }

    static void leave(ServerPlayer serverPlayer) {
        if (raid != null) {
            Star.raid.team.remove(Star.id((Entity)serverPlayer));
        }
    }

    static void finish(boolean bl) {
        Raid raid = Star.raid;
        Star.raid = null;
        for (Mob object : raid.foes) {
            Star.remove(object);
        }
        for (UUID uUID : raid.team) {
            ServerPlayer serverPlayer = Star.find(uUID);
            if (serverPlayer == null) continue;
            if (bl && Star.free(serverPlayer)) {
                if (Star.event(serverPlayer, 4)) {
                    Star.add(serverPlayer, "fest", 1);
                }
                Star.add(serverPlayer, "raid", 1);
                Star.prize(serverPlayer, Star.event(serverPlayer, 4) ? 24 : 12, raids[raid.type]);
                Star.delay(serverPlayer, "raid", 120);
            } else {
                Star.say(serverPlayer, "Raid k\u1ebft th\u00fac.");
            }
            down.remove(uUID);
            Star.put(serverPlayer, "fallen", 0);
            Star.home(serverPlayer);
        }
    }

    static void runRaid() {
        Raid raid = Star.raid;
        ServerLevel serverLevel = Isekai.tower(srv);
        ServerPlayer serverPlayer = null;
        for (UUID uUID : new ArrayList<UUID>(raid.team)) {
            ServerPlayer serverPlayer2 = Star.find(uUID);
            if (serverPlayer2 == null || !serverPlayer2.m_6084_() || serverPlayer2.m_284548_() != serverLevel || serverPlayer2.m_20275_((double)raid.x, 150.0, 8.0) > 225.0) {
                raid.team.remove(uUID);
                if (serverPlayer2 == null) continue;
                Star.home(serverPlayer2);
                continue;
            }
            if (Star.free(serverPlayer2)) {
                serverPlayer = serverPlayer2;
            }
            if (sec < raid.start && sec % 5 == 0) {
                Isekai.bar(serverPlayer2, "\u00a7eC\u00f2n " + (raid.start - sec) + "s \u00b7 " + raid.team.size() + "/5");
            }
            if (sec < raid.start || sec % 8 != 0) continue;
            double d = serverPlayer2.m_20275_((double)raid.x + 0.5, 150.0, 8.5);
            if (raid.type == 0 && d < 12.0) {
                Star.fx(serverPlayer2, "slowness", 4);
            }
            if (raid.type == 1 && raid.wave > 0) {
                Star.fx(serverPlayer2, "darkness", 2);
            }
            if (raid.type != 2 || !(d > 25.0)) continue;
            serverPlayer2.m_20254_(2);
        }
        if (raid.team.isEmpty() || sec >= raid.deadline) {
            Star.finish(false);
            return;
        }
        if (serverPlayer == null || sec < raid.nextWave) {
            return;
        }
        if (!raid.foes.isEmpty()) {
            if (raid.wave == 3) {
                int[] nArray = new int[3];
                nArray[0] = 2;
                nArray[1] = 1;
                Star.skill(raid.foes.get(0), nArray[raid.type]);
            }
            if (raid.foes.stream().anyMatch(mob -> !mob.m_6084_())) {
                Star.finish(false);
            }
            return;
        }
        if (raid.wave == 3) {
            Star.finish(true);
            return;
        }
        ++raid.wave;
        int n = raid.wave == 3 ? 1 : Math.min(6, raid.team.size() + raid.wave + 1);
        int[] nArray = new int[3];
        nArray[0] = 2;
        nArray[1] = 1;
        int n2 = nArray[raid.type];
        int n3 = 0;
        while (n3 < n) {
            boolean bl = raid.wave == 3;
            String string = bl ? species[n2] : (new String[][]{{"husk", "skeleton"}, {"spider", "wither_skeleton"}, {"wither_skeleton", "husk"}})[raid.type][raid.wave - 1];
            Mob mob2 = Star.spawn(serverLevel, raid.x - 5 + n3 * 2, 150, 5, string, (String)(bl ? bosses[n2] : "V\u1ec7 binh " + raid.wave), bl ? 150 + 60 * raid.team.size() : 25 + 5 * raid.wave, serverPlayer);
            if (mob2 == null) {
                int n4 = 0;
                while (n4 < 6 && mob2 == null) {
                    mob2 = Star.spawn(serverLevel, raid.x - 5 + n4 * 2, 150, 9, string, (String)(bl ? bosses[n2] : "V\u1ec7 binh " + raid.wave), bl ? 150 + 60 * raid.team.size() : 25 + 5 * raid.wave, serverPlayer);
                    ++n4;
                }
            }
            if (mob2 == null) {
                Star.finish(false);
                return;
            }
            raid.foes.add(mob2);
            ++n3;
        }
        for (UUID uUID : raid.team) {
            Star.say(Star.find(uUID), "\u00a76\u0110\u1ee3t " + raid.wave + "/3 \u00b7 " + n + " \u0111\u1ed1i th\u1ee7");
        }
    }

    static boolean zone(ServerPlayer serverPlayer) {
        return serverPlayer.m_284548_() == serverPlayer.m_20194_().m_129783_() || raid != null && Star.raid.team.contains(Star.id((Entity)serverPlayer));
    }

    static void rescue(ServerPlayer serverPlayer) {
        ServerPlayer serverPlayer2 = null;
        for (UUID uUID : down.keySet()) {
            ServerPlayer serverPlayer3 = Star.find(uUID);
            if (serverPlayer3 == null || !Star.near(serverPlayer, (Entity)serverPlayer3, 4) || serverPlayer2 != null && !(serverPlayer.m_20280_((Entity)serverPlayer3) < serverPlayer.m_20280_((Entity)serverPlayer2))) continue;
            serverPlayer2 = serverPlayer3;
        }
        if (serverPlayer2 == null) {
            Star.say(serverPlayer, "\u0110\u1ebfn c\u00e1ch \u0111\u1ed3ng \u0111\u1ed9i b\u1ecb h\u1ea1 t\u1ed1i \u0111a 4 \u00f4.");
            return;
        }
        down.remove(Star.id(serverPlayer2));
        Star.put(serverPlayer2, "fallen", 0);
        serverPlayer2.m_21153_(serverPlayer2.m_21233_() * 0.4f);
        Star.fx(serverPlayer2, "resistance", 6);
        Star.add(serverPlayer, "save", 1);
        Star.say(serverPlayer, "\u0110\u00e3 c\u1ee9u \u0111\u1ed3ng \u0111\u1ed9i.");
        Star.say(serverPlayer2, "\u00a7aB\u1ea1n \u0111\u01b0\u1ee3c c\u1ee9u!");
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void damage(LivingDamageEvent livingDamageEvent) {
        LivingEntity livingEntity = livingDamageEvent.getEntity();
        if (livingEntity instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)livingEntity;
            if (livingDamageEvent.getSource().m_7639_() instanceof Mob && Star.zone(serverPlayer) && Retreat.player(serverPlayer)) {
                if (down.containsKey(Star.id((Entity)serverPlayer))) {
                    livingDamageEvent.setCanceled(true);
                    return;
                }
                if (livingDamageEvent.getAmount() < serverPlayer.m_21223_()) {
                    return;
                }
                if (Star.relic(serverPlayer.m_21206_()) == 18 && !Star.cool(serverPlayer, "phoenix")) {
                    Star.delay(serverPlayer, "phoenix", 900);
                    livingDamageEvent.setCanceled(true);
                    serverPlayer.m_21153_(5.0f);
                    Star.fx(serverPlayer, "resistance", 5);
                    Star.say(serverPlayer, "\u00a76Ph\u01b0\u1ee3ng Ho\u00e0ng h\u1ed3i sinh!");
                    return;
                }
                if (Star.get(serverPlayer, "rescue") != 1 || Star.cool(serverPlayer, "rescue") || serverPlayer.m_21205_().m_41720_() == ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft:totem_of_undying")) || serverPlayer.m_21206_().m_41720_() == ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft:totem_of_undying"))) {
                    return;
                }
                for (ServerPlayer serverPlayer2 : serverPlayer.m_20194_().m_6846_().m_11314_()) {
                    if (serverPlayer2 == serverPlayer || !Star.near(serverPlayer2, (Entity)serverPlayer, 20) || !Star.free(serverPlayer2)) continue;
                    livingDamageEvent.setCanceled(true);
                    serverPlayer.m_21153_(1.0f);
                    Star.cancel(Star.id((Entity)serverPlayer));
                    Star.delay(serverPlayer, "rescue", 300);
                    down.put(Star.id((Entity)serverPlayer), sec + 15);
                    Star.put(serverPlayer, "fallen", 1);
                    for (ServerPlayer serverPlayer3 : serverPlayer.m_20194_().m_6846_().m_11314_()) {
                        if (!Star.near(serverPlayer3, (Entity)serverPlayer, 20)) continue;
                        Star.say(serverPlayer3, "\u00a7c" + serverPlayer.m_36316_().getName() + " g\u1ee5c! \u0110\u1ebfn trong 4 \u00f4, c\u00f2n 15s.");
                        Star.row(serverPlayer3, "C\u1ee9u ngay", "cuu");
                    }
                    return;
                }
            }
        }
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent livingHurtEvent) {
        ServerPlayer serverPlayer;
        LivingEntity livingEntity = livingHurtEvent.getEntity();
        Entity entity = livingHurtEvent.getSource().m_7639_();
        if (entity instanceof ServerPlayer && down.containsKey(Star.id((Entity)(serverPlayer = (ServerPlayer)entity)))) {
            livingHurtEvent.setCanceled(true);
            return;
        }
        if (entity instanceof ServerPlayer) {
            ServerPlayer serverPlayer2 = (ServerPlayer)entity;
            if (livingEntity instanceof Monster && Star.zone(serverPlayer2)) {
                if (livingEntity == wild) {
                    hitters.add(Star.id((Entity)serverPlayer2));
                }
                float f = livingHurtEvent.getAmount();
                if (Menagerie.followers.containsKey(Star.id((Entity)serverPlayer2))) {
                    f *= 1.0f + 0.02f * (float)Star.get(serverPlayer2, "step");
                }
                switch (Star.relic(serverPlayer2.m_21205_())) {
                    case 1: {
                        if (Star.cool(serverPlayer2, "leech")) break;
                        serverPlayer2.m_5634_(2.0f);
                        Star.delay(serverPlayer2, "leech", 4);
                        break;
                    }
                    case 2: {
                        f *= 1.18f;
                        break;
                    }
                    case 3: {
                        livingEntity.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 60));
                        break;
                    }
                    case 4: {
                        livingEntity.m_7292_(new MobEffectInstance(MobEffects.f_19614_, 60));
                        break;
                    }
                    case 5: {
                        livingEntity.m_20254_(4);
                        break;
                    }
                    case 6: {
                        livingEntity.m_7292_(new MobEffectInstance(MobEffects.f_19613_, 80));
                        break;
                    }
                    case 7: {
                        if (livingHurtEvent.getSource().m_7640_() == serverPlayer2) break;
                        f *= 1.25f;
                        break;
                    }
                    case 9: {
                        if (!(livingEntity.m_21223_() >= livingEntity.m_21233_())) break;
                        f *= 1.35f;
                        break;
                    }
                    case 10: {
                        if (!((double)livingEntity.m_21223_() < (double)livingEntity.m_21233_() * 0.25)) break;
                        f *= 1.4f;
                    }
                }
                livingHurtEvent.setAmount(f);
            }
        }
        if (livingEntity instanceof ServerPlayer) {
            ServerPlayer serverPlayer3 = (ServerPlayer)livingEntity;
            if (entity instanceof Mob && Star.zone(serverPlayer3)) {
                int n = Star.relic(serverPlayer3.m_21206_());
                if (n == 11) {
                    livingHurtEvent.setAmount(livingHurtEvent.getAmount() * 0.88f);
                }
                if (n == 19 && serverPlayer3.m_21223_() < serverPlayer3.m_21233_() / 2.0f) {
                    livingHurtEvent.setAmount(livingHurtEvent.getAmount() * 0.8f);
                }
                if (Star.event(serverPlayer3, 0) && Star.open(serverPlayer3)) {
                    livingHurtEvent.setAmount(livingHurtEvent.getAmount() * 1.15f);
                }
            }
        }
    }

    static void mark(ServerPlayer serverPlayer, int n) {
        Star.add(serverPlayer, "fest", 1);
        Star.prize(serverPlayer, n, events[kind]);
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void death(LivingDeathEvent livingDeathEvent) {
        ServerPlayer serverPlayer;
        LivingEntity livingEntity = livingDeathEvent.getEntity();
        Entity entity = livingDeathEvent.getSource().m_7639_();
        if (livingEntity instanceof ServerPlayer) {
            ServerPlayer serverPlayer2 = (ServerPlayer)livingEntity;
            Star.leave(serverPlayer2);
            Star.cancel(Star.id((Entity)serverPlayer2));
            down.remove(Star.id((Entity)serverPlayer2));
            Star.put(serverPlayer2, "fallen", 0);
            return;
        }
        if (!(livingEntity instanceof Monster)) {
            return;
        }
        if (entity instanceof ServerPlayer && Star.free(serverPlayer = (ServerPlayer)entity) && Star.zone(serverPlayer)) {
            int n = Star.add(serverPlayer, "mob", 1);
            if (n % 5 == 0) {
                Star.prize(serverPlayer, 1, "S\u0103n qu\u00e1i");
            }
            if (Star.relic(serverPlayer.m_21205_()) == 8) {
                serverPlayer.m_5634_(4.0f);
            }
            if (Menagerie.followers.containsKey(Star.id((Entity)serverPlayer))) {
                Star.add(serverPlayer, "bond", 1);
                if (Star.get(serverPlayer, "step") >= 3) {
                    serverPlayer.m_5634_(1.0f);
                }
                if (Star.get(serverPlayer, "step") == 4 && n % 5 == 0) {
                    Star.prize(serverPlayer, 1, "Thi\u00ean linh");
                }
            }
            if (Star.event(serverPlayer, 0) && Star.open(serverPlayer)) {
                Star.mark(serverPlayer, 1);
            }
            if (Star.event(serverPlayer, 7) && livingEntity.m_6336_() == MobType.f_21641_ && Star.open(serverPlayer)) {
                Star.mark(serverPlayer, 2);
            }
        }
        if (raid != null && Star.raid.foes.remove(livingEntity) && Star.raid.foes.isEmpty()) {
            Star.raid.nextWave = sec + 4;
        }
        enemies.remove(Star.id((Entity)livingEntity));
        if (livingEntity == wild) {
            if (entity instanceof ServerPlayer) {
                ServerPlayer serverPlayer3 = (ServerPlayer)entity;
                hitters.add(Star.id((Entity)serverPlayer3));
            }
            for (UUID uUID : hitters) {
                ServerPlayer serverPlayer4 = Star.find(uUID);
                if (serverPlayer4 == null || !Star.near(serverPlayer4, (Entity)wild, 40) || !Star.free(serverPlayer4)) continue;
                Star.prize(serverPlayer4, 8, bosses[wildType]);
                Star.add(serverPlayer4, "boss", 1);
                if (Star.event(serverPlayer4, 6) && wildType == 3) {
                    Star.mark(serverPlayer4, 6);
                }
                if (!Star.event(serverPlayer4, 2) || wildType != 0) continue;
                Star.mark(serverPlayer4, 4);
            }
            wild = null;
            huntCd = 180;
            hitters.clear();
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void mine(BlockEvent.BreakEvent breakEvent) {
        CropBlock cropBlock;
        Block block;
        ServerPlayer serverPlayer;
        Player player;
        if (kind != 1 && kind != 5 || !((player = breakEvent.getPlayer()) instanceof ServerPlayer) || !joined.contains(Star.id((Entity)(serverPlayer = (ServerPlayer)player))) || !Star.open(serverPlayer)) {
            return;
        }
        if (kind == 1 && breakEvent.getState().m_204336_(Tags.Blocks.ORES) && !Star.cool(serverPlayer, "ore")) {
            Star.delay(serverPlayer, "ore", 20);
            Star.mark(serverPlayer, 2);
        }
        if (kind == 5 && (block = breakEvent.getState().m_60734_()) instanceof CropBlock && (cropBlock = (CropBlock)block).m_52307_(breakEvent.getState()) && !Star.cool(serverPlayer, "farm")) {
            Star.delay(serverPlayer, "farm", 15);
            Star.mark(serverPlayer, 1);
        }
    }

    @SubscribeEvent
    public static void fish(ItemFishedEvent itemFishedEvent) {
        ServerPlayer serverPlayer;
        Player player = itemFishedEvent.getEntity();
        if (player instanceof ServerPlayer && Star.open(serverPlayer = (ServerPlayer)player) && Star.event(serverPlayer, 5)) {
            Star.mark(serverPlayer, 2);
        }
    }

    @SubscribeEvent
    public static void title(PlayerEvent.TabListNameFormat tabListNameFormat) {
        ServerPlayer serverPlayer;
        int n;
        Player player = tabListNameFormat.getEntity();
        if (player instanceof ServerPlayer && (n = Star.get(serverPlayer = (ServerPlayer)player, "title")) > 0 && n <= 30) {
            tabListNameFormat.setDisplayName((Component)Component.m_237113_((String)("\u00a76[" + names[n - 1] + "] \u00a7r")).m_7220_(tabListNameFormat.getDisplayName() == null ? serverPlayer.m_7755_() : tabListNameFormat.getDisplayName()));
        }
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent playerLoggedInEvent) {
        Player player = playerLoggedInEvent.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            srv = serverPlayer.m_20194_();
            Star.home(serverPlayer);
            if (Star.get(serverPlayer, "fallen") == 1) {
                down.put(Star.id((Entity)serverPlayer), sec + 15);
                serverPlayer.m_21153_(1.0f);
            }
            Star.say(serverPlayer, "\u00a76TH\u1ebe GI\u1edaI TH\u1ee8C T\u1ec8NH  \u00a77\u00b7 /sao");
            Star.row(serverPlayer, "M\u1edf s\u1ed5 phi\u00eau l\u01b0u", "menu");
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent playerLoggedOutEvent) {
        Player player = playerLoggedOutEvent.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            Star.cancel(Star.id((Entity)serverPlayer));
            Star.leave(serverPlayer);
            down.remove(Star.id((Entity)serverPlayer));
            joined.remove(Star.id((Entity)serverPlayer));
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent playerRespawnEvent) {
        Player player = playerRespawnEvent.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            Star.put(serverPlayer, "return", 0);
            Star.put(serverPlayer, "fallen", 0);
        }
    }

    @SubscribeEvent
    public static void loaded(EntityJoinLevelEvent entityJoinLevelEvent) {
        Mob mob;
        Entity entity;
        if (entityJoinLevelEvent.loadedFromDisk() && (entity = entityJoinLevelEvent.getEntity()) instanceof Mob && (mob = (Mob)entity).m_19880_().contains("awake5") && !enemies.containsKey(Star.id((Entity)mob))) {
            entityJoinLevelEvent.setCanceled(true);
        }
    }

    static void festival() {
        if (kind >= 0) {
            if (--left <= 0) {
                Star.announce("H\u1ed9i " + events[kind] + " \u0111\u00e3 kh\u00e9p l\u1ea1i.");
                joined.clear();
                kind = -1;
                next = 1800 + Star.rand(1801);
            }
        } else if (--next <= 0) {
            kind = Star.rand(8);
            left = 900;
            serialEvent = Star.now();
            selection = Star.rand(20);
            for (ServerPlayer serverPlayer : Star.all()) {
                Star.say(serverPlayer, "\u00a76" + events[kind] + " \u00b7 15 ph\u00fat \u00b7 " + notes[kind]);
                Star.row(serverPlayer, "Tham gia", "hoi");
            }
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent serverTickEvent) {
        if (serverTickEvent.phase != TickEvent.Phase.END || ++tick % 20 != 0) {
            return;
        }
        srv = serverTickEvent.getServer();
        ++sec;
        if (huntCd > 0) {
            --huntCd;
        }
        for (Deal deal : new HashSet<Deal>(deals.values())) {
            if (sec < deal.until) continue;
            Star.cancel(deal.a);
        }
        if (wild != null) {
            if (!wild.m_6084_() || sec >= wildUntil || Star.all().isEmpty()) {
                Star.remove(wild);
                wild = null;
                huntCd = 60;
            } else {
                Star.skill(wild, wildType);
            }
        }
        if (raid != null) {
            Star.runRaid();
        }
        if (Star.all().isEmpty()) {
            return;
        }
        Star.festival();
        for (ServerPlayer serverPlayer : Star.all()) {
            MutableComponent mutableComponent;
            Menagerie.Wisp wisp;
            int n;
            if (down.containsKey(Star.id((Entity)serverPlayer))) {
                n = down.get(Star.id((Entity)serverPlayer)) - sec;
                if (n <= 0) {
                    down.remove(Star.id((Entity)serverPlayer));
                    Star.put(serverPlayer, "fallen", 0);
                    serverPlayer.m_6074_();
                    continue;
                }
                Isekai.bar(serverPlayer, "\u00a7cCh\u1edd c\u1ee9u " + n + "s");
                Isekai.cmd(serverPlayer, "effect give @s slowness 2 8 true");
                continue;
            }
            if (!Star.zone(serverPlayer) || !Star.free(serverPlayer)) continue;
            n = Star.relic(serverPlayer.m_21206_());
            if (sec % 3 == 0 && n >= 12 && n <= 20 && !buffs[n - 11].isEmpty() && (n != 20 || serverPlayer.m_21223_() < serverPlayer.m_21233_() / 2.0f)) {
                Star.fx(serverPlayer, buffs[n - 11], n == 12 ? 16 : 4);
            }
            if (sec % 5 != 0 || Star.get(serverPlayer, "step") <= 0 || (wisp = Menagerie.followers.get(Star.id((Entity)serverPlayer))) == null || (mutableComponent = Component.m_237113_((String)("\u00a7d" + pets[Star.get(serverPlayer, "step")] + " \u00b7 " + Menagerie.PET[Eternal.pet(serverPlayer)]))).equals((Object)wisp.m_7770_())) continue;
            wisp.m_6593_((Component)mutableComponent);
        }
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent serverStoppedEvent) {
        raid = null;
        wild = null;
        enemies.clear();
        down.clear();
        joined.clear();
        hitters.clear();
        deals.clear();
        srv = null;
        Arrays.fill(built, false);
        next = 180;
        kind = -1;
        huntCd = 0;
        sec = 0;
        tick = 0;
    }

    static class Deal {
        UUID a;
        UUID b;
        int nonce = ++serial;
        int until = sec + 45;
        ItemStack x;
        ItemStack y;
        int yes;

        Deal(ServerPlayer serverPlayer, ServerPlayer serverPlayer2) {
            this.a = Star.id((Entity)serverPlayer);
            this.b = Star.id((Entity)serverPlayer2);
            this.x = serverPlayer.m_21205_().m_41777_();
            this.y = serverPlayer2.m_21205_().m_41777_();
        }
    }

    static class Raid {
        int type;
        int x;
        int start;
        int wave;
        int deadline;
        int nextWave;
        Set<UUID> team = new LinkedHashSet<UUID>();
        List<Mob> foes = new ArrayList<Mob>();

        Raid(int n) {
            this.type = n;
            this.x = 1544 + n * 32;
            this.start = sec + 30;
            this.deadline = this.start + 600;
            this.nextWave = this.start;
        }
    }
}

