/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.arguments.StringArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  com.rpgleveling.network.NetworkHandler
 *  com.rpgleveling.player.PlayerLevelProvider
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.Commands
 *  net.minecraft.core.BlockPos
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.server.players.PlayerList
 *  net.minecraft.world.Difficulty
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.item.ItemEntity
 *  net.minecraft.world.entity.monster.Monster
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.Items
 *  net.minecraft.world.level.GameType
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.event.RegisterCommandsEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$ServerTickEvent
 *  net.minecraftforge.event.entity.EntityJoinLevelEvent
 *  net.minecraftforge.event.entity.living.LivingDamageEvent
 *  net.minecraftforge.event.entity.living.LivingDeathEvent
 *  net.minecraftforge.event.entity.living.LivingFallEvent
 *  net.minecraftforge.event.entity.living.LivingHurtEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerLoggedInEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerLoggedOutEvent
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$RightClickItem
 *  net.minecraftforge.event.server.ServerStoppedEvent
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod
 */
package vn.isekai;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.rpgleveling.network.NetworkHandler;
import com.rpgleveling.player.PlayerLevelProvider;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.ArenaCache;
import vn.isekai.Ascension;
import vn.isekai.Atlas;
import vn.isekai.BenchLog;
import vn.isekai.BoardCache;
import vn.isekai.Chapter;
import vn.isekai.Combat;
import vn.isekai.Cycle;
import vn.isekai.Dawn;
import vn.isekai.Eclipse;
import vn.isekai.Eternal;
import vn.isekai.Fast;
import vn.isekai.Festival;
import vn.isekai.Guardian;
import vn.isekai.Guild;
import vn.isekai.Harbour;
import vn.isekai.HudLink;
import vn.isekai.Journey;
import vn.isekai.Letters;
import vn.isekai.Life;
import vn.isekai.NoticeWire;
import vn.isekai.Parcel;
import vn.isekai.Rally;
import vn.isekai.Rarity;
import vn.isekai.Relics;
import vn.isekai.Retreat;
import vn.isekai.Rift;
import vn.isekai.Routes;
import vn.isekai.RpgCap;
import vn.isekai.Rules;
import vn.isekai.Spire;
import vn.isekai.SpiritEvents;
import vn.isekai.Spirits;
import vn.isekai.Squad;
import vn.isekai.Stage;
import vn.isekai.TickMeter;
import vn.isekai.Titan;
import vn.isekai.TowerKit;
import vn.isekai.Voyage;
import vn.isekai.Zones;

@Mod(value="isekai")
public final class Isekai {
    final TickMeter meter = new TickMeter();
    final Squad queue = new Squad();
    final Squad duo = new Squad(2);
    final Squad trio = new Squad(3);
    final Squad four = new Squad(4);
    final Squad[] lines = new Squad[]{this.duo, this.trio, this.four, this.queue};
    final Rally rally = new Rally();
    final ArenaCache arenas = new ArenaCache();
    final Map<Integer, Room> rooms = new HashMap<Integer, Room>();
    final Set<UUID> retreat = new HashSet<UUID>();
    long ticks;
    static final int[] PRICE = new int[]{0, 5, 8, 14, 22, 40, 55, 90};
    static final String[] PRODUCT = new String[]{"", "Th\u1ea1ch anh t\u00edm", "32 m\u0169i t\u00ean", "T\u00e1o v\u00e0ng", "Ch\u00eca kh\u00f3a tr\u1eafng", "B\u00e0n kh\u1eafc ch\u00eca", "B\u1ed9 c\u1ed5ng c\u01a1 b\u1ea3n", "S\u00e1ch ph\u00e9p s\u1eaft"};
    static final String[] GOODS = new String[]{"", "amethyst_shard", "arrow 32", "golden_apple", "dimdungeons:item_portal_key", "dimdungeons:block_key_charger", "dimdungeons:block_portal_keyhole", "irons_spellbooks:iron_spell_book"};
    static final int[] GOALS = new int[]{1, 3, 5, 10, 15, 20, 25, 30, 40, 45, 50, 60, 70, 80, 90, 100};
    static final String[] FLOOR = new String[]{"mossy_stone_bricks", "cut_sandstone", "packed_ice", "dark_oak_planks", "deepslate_tiles", "polished_blackstone_bricks", "prismarine_bricks", "quartz_bricks", "purpur_block", "polished_blackstone"};
    static final String[] WALL = new String[]{"stone_bricks", "smooth_sandstone", "blue_ice", "bookshelf", "chiseled_deepslate", "red_nether_bricks", "dark_prismarine", "calcite", "end_stone_bricks", "crying_obsidian"};
    static final String[] STORY = new String[]{"M\u01b0a v\u1eeba d\u1ee9t. Tr\u00ean phi\u1ebfn \u0111\u00e1 r\u00eau, ai \u0111\u00f3 kh\u1eafc t\u00ean b\u1ea1n t\u1eeb m\u1ed9t tr\u0103m n\u0103m tr\u01b0\u1edbc.", "Nh\u1eefng ng\u01b0\u1eddi th\u1ee3 bi\u1ebfn m\u1ea5t khi \u0111\u00e0o tr\u00fang m\u1ed9t ng\u00f4i sao. \u0110\u00e8n c\u1ee7a h\u1ecd v\u1eabn s\u00e1ng.", "D\u01b0\u1edbi m\u1eb7t b\u0103ng c\u00f3 b\u00f3ng m\u1ed9t th\u00e0nh ph\u1ed1. Chu\u00f4ng \u0111i\u1ec3m m\u01b0\u1eddi ba ti\u1ebfng.", "Trang s\u00e1ch cu\u1ed1i k\u1ec3 v\u1ec1 m\u1ed9t ng\u01b0\u1eddi \u0111\u00e3 ch\u1ebft \u1edf th\u1ebf gi\u1edbi kh\u00e1c v\u00e0 t\u1ec9nh d\u1eady t\u1ea1i \u0111\u00e2y.", "M\u1ed9t gi\u00e1o \u0111\u01b0\u1eddng ch\u00ecm trong b\u00f3ng t\u1ed1i. Tr\u00ean b\u00e0n th\u1edd l\u00e0 m\u1ea3nh th\u1ea1ch anh t\u00edm gi\u1ed1ng h\u1ec7t c\u1ee7a b\u1ea1n.", "L\u00f2 r\u00e8n x\u01b0a b\u1eebng s\u00e1ng. Gi\u1eefa t\u00e0n l\u1eeda, m\u1ed9t l\u1eddi h\u1ee9a vang l\u00ean.", "Bi\u1ec3n \u0111\u00e3 r\u00fat t\u1eeb l\u00e2u. L\u1eddi th\u1ec1 c\u1ee7a \u0111o\u00e0n th\u00e1m hi\u1ec3m \u0111\u1ea7u ti\u00ean v\u1eabn vang gi\u1eefa nh\u1eefng v\u00f2m san h\u00f4.", "K\u1ef5 s\u0129 cu\u1ed1i c\u00f9ng \u0111\u00e3 canh ng\u1ecdn th\u00e1p su\u1ed1t tr\u0103m n\u0103m, \u0111\u1ee3i ng\u01b0\u1eddi k\u1ebf nhi\u1ec7m.", "T\u1eebng v\u00ec sao v\u1ee5t t\u1eaft. Ch\u1ec9 c\u00f2n d\u1ea5u ch\u00e2n b\u1ea1n d\u1eabn t\u1edbi ngai v\u00e0ng.", "Ma V\u01b0\u01a1ng m\u1edf m\u1eaft. Tr\u00ean ng\u1ef1c h\u1eafn l\u00e0 huy hi\u1ec7u c\u1ed5 c\u1ee7a H\u1ed9i V\u1ecdng Tinh."};
    static final String[] ENEMY = new String[]{"zombie", "husk", "stray", "vindicator", "skeleton", "wither_skeleton", "drowned", "pillager", "vindicator", "wither_skeleton"};
    static final String[] CHIEF = new String[]{"husk", "vindicator", "stray", "evoker", "wither_skeleton", "blaze", "vindicator", "ravager", "evoker", "ravager"};
    static final String[] QUALITY = new String[]{"Th\u01b0\u1eddng", "T\u1ed1t", "Hi\u1ebfm", "S\u1eed thi", "Huy\u1ec1n tho\u1ea1i", "Th\u1ea7n tho\u1ea1i", "Th\u1ea7n kh\u00ed", "V\u0129nh h\u1eb1ng"};
    static final String[] COLOR = new String[]{"white", "green", "aqua", "light_purple", "gold", "red", "yellow", "dark_purple"};
    static final String[] ASPECT = new String[]{"", "H\u1ecfa", "Th\u1ea1ch", "Kim"};

    public Isekai() {
        HudLink.init();
        MinecraftForge.EVENT_BUS.register((Object)new Guild());
        MinecraftForge.EVENT_BUS.register((Object)new SpiritEvents());
        MinecraftForge.EVENT_BUS.register((Object)new Retreat());
        MinecraftForge.EVENT_BUS.register((Object)this);
    }

    Squad queued(UUID uUID) {
        for (Squad squad : this.lines) {
            if (!squad.contains(uUID)) continue;
            return squad;
        }
        return null;
    }

    boolean cancel(UUID uUID) {
        boolean bl = this.rally.drop(uUID) != null;
        for (Squad squad : this.lines) {
            bl |= squad.remove(uUID);
        }
        return bl;
    }

    static Journey book(Player player) {
        return new Journey(Isekai.data(player));
    }

    static UUID id(Entity entity) {
        return entity.m_20148_();
    }

    static String dim(ServerLevel serverLevel) {
        return serverLevel.m_46472_().m_135782_().toString();
    }

    static ServerLevel tower(MinecraftServer minecraftServer) {
        for (ServerLevel serverLevel : minecraftServer.m_129785_()) {
            if (!Isekai.dim(serverLevel).equals("isekai:tower")) continue;
            return serverLevel;
        }
        return null;
    }

    static CompoundTag child(CompoundTag compoundTag, String string) {
        if (!compoundTag.m_128441_(string)) {
            compoundTag.m_128365_(string, (Tag)new CompoundTag());
        }
        return compoundTag.m_128469_(string);
    }

    static CompoundTag data(Player player) {
        return Isekai.child(Isekai.child(player.getPersistentData(), "PlayerPersisted"), "isekai");
    }

    static int val(Player player, String string) {
        return Isekai.data(player).m_128451_(string);
    }

    static void set(Player player, String string, int n) {
        Isekai.data(player).m_128405_(string, n);
    }

    static void add(Player player, String string, int n) {
        Isekai.set(player, string, Isekai.val(player, string) + n);
    }

    static int cmd(ServerPlayer serverPlayer, String string) {
        return serverPlayer.m_20194_().m_129892_().m_230957_(serverPlayer.m_20203_().m_81325_(2).m_81324_(), string);
    }

    static int at(ServerLevel serverLevel, Room room, String string) {
        MinecraftServer minecraftServer = serverLevel.m_7654_();
        return minecraftServer.m_129892_().m_230957_(minecraftServer.m_129893_().m_81327_(serverLevel).m_81348_(new Vec3((double)room.x + 0.5, 80.0, 0.5)).m_81324_(), string);
    }

    static void say(ServerPlayer serverPlayer, String string) {
        NoticeWire.say(serverPlayer, string);
    }

    static void bar(ServerPlayer serverPlayer, String string) {
        serverPlayer.m_5661_((Component)Component.m_237113_((String)string), true);
    }

    static void btn(ServerPlayer serverPlayer, String ... stringArray) {
        NoticeWire.buttons(serverPlayer, stringArray);
    }

    static int freeSlots(ServerPlayer serverPlayer) {
        int n = 0;
        for (ItemStack itemStack : serverPlayer.m_150109_().f_35974_) {
            if (!itemStack.m_41619_()) continue;
            ++n;
        }
        return n;
    }

    static void give(ServerPlayer serverPlayer, String string) {
        Isekai.cmd(serverPlayer, "give @s " + string);
    }

    static void fx(ServerPlayer serverPlayer, String string, int n, int n2) {
        Isekai.cmd(serverPlayer, "effect give @s minecraft:" + string + " " + n + " " + n2 + " true");
    }

    static void xp(ServerPlayer serverPlayer, int n) {
        serverPlayer.getCapability(PlayerLevelProvider.PLAYER_LEVEL).ifPresent(playerLevelData -> {
            Journey journey = Isekai.book((Player)serverPlayer);
            if (playerLevelData.getLevel() < 500) {
                playerLevelData.addXp((double)n);
                NetworkHandler.sync((ServerPlayer)serverPlayer);
                if (playerLevelData.getLevel() >= 500) {
                    Ascension.start(journey, playerLevelData.getXp());
                }
            } else {
                Ascension.start(journey, playerLevelData.getXp());
                BigInteger bigInteger = Ascension.give(journey, BigInteger.valueOf(n));
                if (bigInteger.signum() > 0) {
                    Isekai.say(serverPlayer, "\u00a7b\u2726 C\u1ea5p " + Ascension.level(journey) + " \u2022 +" + Journey.fmt(bigInteger.multiply(BigInteger.valueOf(25L))) + " \u00e1nh sao");
                }
            }
        });
    }

    static void title(ServerPlayer serverPlayer, String string) {
        Isekai.cmd(serverPlayer, "title @s title {\"text\":\"" + string + "\",\"color\":\"gold\"}");
        Isekai.cmd(serverPlayer, "playsound minecraft:entity.player.levelup player @s ~ ~ ~ 0.6 1.15");
    }

    static void menu(ServerPlayer serverPlayer) {
        Journey journey = Isekai.book((Player)serverPlayer);
        int n = Isekai.val((Player)serverPlayer, "floor");
        int n2 = Isekai.val((Player)serverPlayer, "job");
        int n3 = Isekai.val((Player)serverPlayer, "race");
        Isekai.say(serverPlayer, "\u00a76\u00a7l\u2726 V\u1eccNG TINH   \u00a7fH\u1ea1ng " + Rules.RANK[Rules.rank(n)] + "  \u00a77\u2022  \u00a7b" + Journey.fmt(journey.coin()) + " xu");
        Isekai.say(serverPlayer, "\u00a7f" + Rules.RACE[n3] + "  \u00a77/  \u00a7e" + Rules.JOB[n2][Rules.tier(n)] + "  \u00a77\u2022  T\u1ea7ng \u00a7f" + Journey.fmt(journey.depth()) + " \u00a77\u2022 K\u1ef7 l\u1ee5c \u00a76" + Journey.fmt(journey.best()));
        if (Isekai.val((Player)serverPlayer, "inside") == 0) {
            Isekai.btn(serverPlayer, "\u0110\u1ea3o M\u00e2y \u0110\u00e0o", "dao", "\u0110\u01a1n h\u00e0ng", "song", "Th\u01b0 nh\u00e0", "thuque", "D\u00e3 ngo\u1ea1i", "tui");
        }
        if (Parcel.waiting(Isekai.data((Player)serverPlayer)) && Isekai.val((Player)serverPlayer, "inside") == 0) {
            Isekai.btn(serverPlayer, "Nh\u1eadn \u0111\u1ed3 th\u00e1p \u0111ang gi\u1eef", "qua");
        }
        Isekai.btn(serverPlayer, "Th\u01b0 h\u1ed9i", "thuhoi", "Truy\u1ec7n", "truyen", "Ng\u00e0y", "ngay", "Tu\u1ea7n", "tuan", "Th\u00e1ng", "thang", "C\u1ea5p", "cap");
        if (n3 == 0 || n2 == 0) {
            Isekai.btn(serverPlayer, "Nhi\u1ec7m v\u1ee5", "hd");
            if (n3 == 0) {
                Isekai.btn(serverPlayer, "Ch\u1ecdn t\u1ed9c", "toc", "T\u1ed9c ng\u1eabu nhi\u00ean", "random");
            } else {
                Isekai.btn(serverPlayer, "Ch\u1ecdn ngh\u1ec1", "nghe");
            }
            return;
        }
        if (Isekai.val((Player)serverPlayer, "inside") == 1) {
            Isekai.btn(serverPlayer, "S\u1eb5n s\u00e0ng", "san", "K\u1ef9 n\u0103ng", "skill", "R\u00fat lui", "ve");
            return;
        }
        Isekai.say(serverPlayer, "\u00a7b\u2726 Tinh T\u00fa " + Journey.fmt(journey.level()) + "   \u00a7f" + Journey.fmt(journey.free()) + " \u0111i\u1ec3m tr\u1ed1ng  \u00a77\u2022  " + Journey.CONTRACT[journey.contract()] + " " + journey.progress() + "/" + Journey.NEED[journey.contract()]);
        if (n < 3) {
            Isekai.say(serverPlayer, "\u00a77Alt + G ho\u1eb7c nh\u1ea5p ph\u1ea3i v\u1edbi m\u1ea3nh th\u1ea1ch anh t\u00edm \u0111\u1ec3 d\u00f9ng \u00a7b" + Rules.SKILL[n2] + "\u00a77. Nh\u1ea5n K \u0111\u1ec3 c\u1ed9ng ch\u1ec9 s\u1ed1.");
        }
        Stage stage = new Stage(journey.next(), false, false);
        if (stage.late) {
            Isekai.say(serverPlayer, "\u00a7d" + Rules.REGION[stage.zone] + " \u2022 " + Stage.LAYOUT[stage.layout] + " \u2022 " + Stage.CONDITIONS[stage.condition] + " \u00a77| " + Stage.HINT[stage.condition]);
        }
        Isekai.btn(serverPlayer, "V\u00e0o t\u1ea7ng " + Journey.fmt(journey.next()), "vao", "Solo nhanh", "nhanh", "Gh\u00e9p \u0111\u1ed9i", "doi");
        Isekai.btn(serverPlayer, "\u0110\u1ed9i 2", "hai", "\u0110\u1ed9i 3", "ba", "\u0110\u1ed9i 4", "bon", "\u0110\u1ed9i 5", "nam", "H\u1ee7y ch\u1edd", "huy");
        Isekai.btn(serverPlayer, "Tinh \u0111\u1ed3", "thap", "B\u1ebfn Sao", "ben", "Nh\u00e0 c\u1ee7a t\u00f4i", "nhacua", "Nh\u1eadt k\u00fd m\u00f9a", "hanhtrinh");
        Isekai.btn(serverPlayer, "Tinh T\u00fa", "sao", "Nhi\u1ec7m v\u1ee5", "hd", "\u1ee6y th\u00e1c", "nv", "C\u1eeda h\u00e0ng", "shop");
        Isekai.btn(serverPlayer, "X\u1ebfp h\u1ea1ng", "top", "H\u01b0\u1edbng d\u1eabn", "help", "Hi\u1ec7u n\u0103ng", "may");
        if (n >= 5) {
            Isekai.btn(serverPlayer, "Luy\u1ec7n boss " + Journey.fmt(journey.depth().divide(BigInteger.valueOf(5L)).multiply(BigInteger.valueOf(5L))), "luyen");
        }
        if (n >= 500) {
            Isekai.btn(serverPlayer, "Li\u1ec1u l\u0129nh \u2022 \u00d72 \u00e1nh sao", "thu");
        }
        if (Isekai.val((Player)serverPlayer, "gate") > 0) {
            Isekai.say(serverPlayer, "\u00a7cC\u1ed5ng \u0111\u1ecf c\u00f2n " + Isekai.val((Player)serverPlayer, "gate") + " gi\u00e2y.");
        }
        if (Isekai.val((Player)serverPlayer, "secret") > 0) {
            Isekai.btn(serverPlayer, n2 == 8 ? "Ngh\u1ec1 tr\u01b0\u1edbc" : "M\u1edf ngh\u1ec1 \u1ea9n", "an");
        }
    }

    static void stars(ServerPlayer serverPlayer) {
        Journey journey = Isekai.book((Player)serverPlayer);
        BigInteger bigInteger = journey.level();
        Isekai.say(serverPlayer, "\u00a7b\u2726 Tinh T\u00fa " + Journey.fmt(bigInteger) + " \u2022 " + Journey.fmt(journey.free()) + " \u0111i\u1ec3m ch\u01b0a ph\u00e2n b\u1ed5");
        Isekai.say(serverPlayer, "\u00a7fC\u00f2n " + Journey.fmt(Journey.threshold(bigInteger.add(BigInteger.ONE)).subtract(journey.stars())) + " \u00e1nh sao \u0111\u1ec3 l\u00ean b\u1eadc. Hi\u1ec7u l\u1ef1c trong th\u00e1p, gi\u1eef su\u1ed1t h\u00e0nh tr\u00ecnh.");
        for (int i = 0; i < 4; ++i) {
            String string = i == 3 ? "-" + journey.cooldown() + " gi\u00e2y" : String.format(Locale.ROOT, "%.1f%%", 100.0 * (i == 0 ? journey.attack() : (i == 1 ? journey.defence() : journey.income())));
            Isekai.say(serverPlayer, "\u00a7e" + Journey.PATH[i] + "  \u00a7f" + Journey.fmt(journey.path(i)) + " \u00a77(" + string + ")");
            if (journey.free().signum() <= 0) continue;
            Isekai.btn(serverPlayer, "+1 " + Journey.PATH[i].split(" ")[0], "diem" + (i + 1), "+10", "muoi" + (i + 1));
        }
        Isekai.btn(serverPlayer, "\u0110\u1eb7t l\u1ea1i \u0111i\u1ec3m \u2022 250 xu", "reset", "S\u1ed5 h\u1ed9i", "menu");
    }

    static void contract(ServerPlayer serverPlayer) {
        Journey journey = Isekai.book((Player)serverPlayer);
        int n = journey.contract();
        Isekai.say(serverPlayer, "\u00a76\u2726 NHI\u1ec6M V\u1ee4   \u00a7f" + Journey.CONTRACT[n] + " \u00a7b" + journey.progress() + "/" + Journey.NEED[n]);
        Isekai.say(serverPlayer, "\u00a77T\u1ef1 nh\u1eadn \u00a76" + 2 * Journey.PAY[n] + " xu \u00a77v\u00e0 \u00a7b" + Journey.PAY[n] + " \u00e1nh sao\u00a77. \u0110\u1ed5i m\u1ee5c v\u1eabn gi\u1eef ti\u1ebfn \u0111\u1ed9.");
        Isekai.say(serverPlayer, "\u00a77Ch\u1ecdn m\u1ed9t m\u1ee5c. D\u1ea5u \u2605 l\u00e0 lo\u1ea1i \u0111\u00e3 ho\u00e0n th\u00e0nh trong b\u1ed9 hi\u1ec7n t\u1ea1i.");
        for (int i = 0; i < 4; ++i) {
            Isekai.btn(serverPlayer, Isekai.taskLabel(journey, i), "hd" + (i + 1), Isekai.taskLabel(journey, i + 4), "hd" + (i + 5));
        }
        Isekai.say(serverPlayer, "\u00a7dD\u1ea5u Sao " + Integer.bitCount(journey.seals()) + "/8  \u00a77\u2022  \u0110\u1ee7 b\u1ed9 +5 H\u1ea1t sao  \u2022  \u0110\u00e3 \u0111\u1ee7 " + Journey.fmt(journey.read("albums")) + " b\u1ed9");
        Isekai.say(serverPlayer, "\u00a7eQu\u00e0 m\u1ed1c " + journey.stride() + "/5  \u00a7f" + Journey.BOON[journey.boon()] + "  \u00a77\u2022 Ch\u1ecdn tr\u01b0\u1edbc khi \u0111\u1ee7 5");
        Isekai.btn(serverPlayer, "\u00c1nh sao", "qua1", "Xu", "qua2", "H\u1ea1t sao", "qua3", "S\u1ed5 h\u1ed9i", "menu");
    }

    static String taskLabel(Journey journey, int n) {
        return (journey.contract() == n ? "> " : "") + Journey.SHORT[n] + " " + journey.progress(n) + "/" + Journey.NEED[n] + ((journey.seals() & 1 << n) != 0 ? " \u2605" : "");
    }

    static void paid(ServerPlayer serverPlayer, Journey journey, int n) {
        if (n <= 0) {
            return;
        }
        Isekai.say(serverPlayer, "\u00a7b\u2726 " + Journey.SHORT[journey.contract()] + " ho\u00e0n t\u1ea5t! \u00a76+" + n * 2 + " xu \u00a7b+" + n + " \u00e1nh sao");
        if (journey.stride() == 0) {
            Isekai.say(serverPlayer, "\u00a7dQu\u00e0 m\u1ed1c 5 nhi\u1ec7m v\u1ee5 \u2022 " + Journey.BOON[journey.boon()]);
        }
        if (journey.seals() == 0) {
            Isekai.say(serverPlayer, "\u00a7d\u2605 Tr\u1ecdn b\u1ed9 D\u1ea5u Sao l\u1ea7n " + Journey.fmt(journey.read("albums")) + " \u2022 +5 H\u1ea1t sao");
        }
        Isekai.btn(serverPlayer, "\u0110\u1ed5i nhi\u1ec7m v\u1ee5", "hd");
    }

    static void activity(ServerPlayer serverPlayer, int n) {
        Journey journey = Isekai.book((Player)serverPlayer);
        Isekai.paid(serverPlayer, journey, journey.activity(n));
    }

    @SubscribeEvent
    public void commands(RegisterCommandsEvent registerCommandsEvent) {
        registerCommandsEvent.getDispatcher().register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_((String)"hoi").executes(commandContext -> {
            Isekai.menu(((CommandSourceStack)commandContext.getSource()).m_81375_());
            return 1;
        })).then(Commands.m_82129_((String)"chon", (ArgumentType)StringArgumentType.word()).executes(commandContext -> {
            NoticeWire.action(this, ((CommandSourceStack)commandContext.getSource()).m_81375_(), StringArgumentType.getString((CommandContext)commandContext, (String)"chon"));
            return 1;
        })));
    }

    @SubscribeEvent
    public void login(PlayerEvent.PlayerLoggedInEvent playerLoggedInEvent) {
        Player player = playerLoggedInEvent.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            if (Isekai.val((Player)serverPlayer, "inside") == 1) {
                this.retreat.add(Isekai.id((Entity)serverPlayer));
            }
            serverPlayer.getCapability(PlayerLevelProvider.PLAYER_LEVEL).ifPresent(playerLevelData -> RpgCap.login(serverPlayer, playerLevelData));
            Chapter.migrate(Isekai.data((Player)serverPlayer));
            Guild.resume(serverPlayer);
            Guardian.login(serverPlayer);
            if (Isekai.val((Player)serverPlayer, "start") == 0) {
                Isekai.set((Player)serverPlayer, "start", 1);
                Isekai.give(serverPlayer, "stone_sword");
                Isekai.give(serverPlayer, "bread 16");
                Isekai.give(serverPlayer, "torch 24");
                Isekai.give(serverPlayer, "amethyst_shard");
                Isekai.give(serverPlayer, "leather_chestplate");
                Isekai.say(serverPlayer, "\u00a7dB\u1ea1n t\u1ec9nh gi\u1ea5c \u1edf m\u1ed9t th\u1ebf gi\u1edbi l\u1ea1. M\u1ed9t m\u1ea3nh th\u1ea1ch anh t\u00edm \u0111ang ph\u00e1t s\u00e1ng\u2026");
            }
            Isekai.say(serverPlayer, "\u00a7dAlt + V \u2022 B\u1ebfn Sao & S\u1ed5 d\u1ecb gi\u1edbi    \u00a76Alt + N \u2022 Linh th\u00fa    \u00a7bAlt + B \u2022 Ch\u00fac ph\u00fac    \u00a7fAlt + G \u2022 K\u1ef9 n\u0103ng");
            Isekai.menu(serverPlayer);
        }
    }

    @SubscribeEvent
    public void joinMob(EntityJoinLevelEvent entityJoinLevelEvent) {
        LivingEntity livingEntity;
        Object object;
        if (entityJoinLevelEvent.getLevel() instanceof ServerLevel && (object = entityJoinLevelEvent.getEntity()) instanceof LivingEntity && (livingEntity = (LivingEntity)object).m_19880_().contains("ik_chief")) {
            for (Room room : this.rooms.values()) {
                if (!livingEntity.m_19880_().contains("ik_room_" + room.id)) continue;
                room.chief = livingEntity;
            }
        }
    }

    static HudLink.Frame status(ServerPlayer serverPlayer, Room room, String string) {
        return Isekai.status(serverPlayer, room, string, Squad.EMPTY);
    }

    static HudLink.Frame status(ServerPlayer serverPlayer, Room room, String string, Squad.View view) {
        CompoundTag compoundTag = Isekai.data((Player)serverPlayer);
        int n = compoundTag.m_128451_("job");
        Journey journey = Isekai.book((Player)serverPlayer);
        LivingEntity livingEntity = room == null ? null : room.chief;
        boolean bl = livingEntity != null && livingEntity.m_6084_() && !livingEntity.m_213877_();
        return new HudLink.Frame(Rules.rank(compoundTag.m_128451_("floor")), n, compoundTag.m_128451_("cd"), Math.max(1, compoundTag.m_128451_("skillTotal")), journey.contract(), journey.progress(), compoundTag.m_128451_("quest") >= GOALS.length ? 0 : GOALS[Math.max(0, compoundTag.m_128451_("quest"))], compoundTag.m_128451_("quest") >= GOALS.length ? journey.depth().mod(BigInteger.valueOf(25L)).intValue() : Math.min(100, compoundTag.m_128451_("floor")), room == null ? "" : room.name(), room == null ? 0 : room.phase, room == null ? 0 : room.plan.waves, room == null ? 0 : Math.max(0, room.expected - room.dead), room == null ? 0 : Math.max(0, (room.phase == 0 ? 30 : Titan.limit(room)) - room.seconds), bl ? Titan.name(livingEntity) : "", bl ? Titan.hp(livingEntity) : 0, bl ? Titan.max(livingEntity) : 0, Combat.wire(string, serverPlayer, room), Retreat.here(serverPlayer), Life.stage(journey), Life.progress(journey), Spirits.state(journey), view, Voyage.view(journey, room == null ? 0 : room.eclipse.hint(serverPlayer.m_146903_() - room.x, serverPlayer.m_146907_()), room == null ? 0 : room.eclipse.timer, room == null ? 0 : room.spire.hint(serverPlayer, room)), BoardCache.view(serverPlayer));
    }

    static Squad.View roster(MinecraftServer minecraftServer, Collection<UUID> collection, Set<UUID> set, int n) {
        ArrayList<Squad.Row> arrayList = new ArrayList<Squad.Row>(5);
        for (UUID uUID : collection) {
            ServerPlayer serverPlayer = minecraftServer.m_6846_().m_11259_(uUID);
            if (serverPlayer == null) continue;
            int n2 = Math.max(0, Math.min(100, (int)Math.ceil(100.0 * (double)serverPlayer.m_21223_() / (double)Math.max(1.0f, serverPlayer.m_21233_()))));
            arrayList.add(new Squad.Row(serverPlayer.m_36316_().getName(), n2, set.contains(uUID)));
        }
        return new Squad.View(arrayList, n);
    }

    void sync(MinecraftServer minecraftServer) {
        Fast.begin(1);
        IdentityHashMap<Object, Squad.View> identityHashMap = new IdentityHashMap<Object, Squad.View>();
        for (ServerPlayer serverPlayer : minecraftServer.m_6846_().m_11314_()) {
            Room object2 = null;
            if (!this.rooms.isEmpty()) {
                for (Room room : this.rooms.values()) {
                    if (!room.party.contains(Isekai.id((Entity)serverPlayer))) continue;
                    object2 = room;
                    break;
                }
            }
            if (object2 == null && this.ticks % 20L != 0L) continue;
            Object object4 = Squad.EMPTY;
            if (object2 != null && !object2.solo) {
                object4 = identityHashMap.computeIfAbsent(object2, object -> {
                    Room room = (Room)object;
                    return new Squad.View(Isekai.roster(minecraftServer, room.party, room.ready, 0).rows(), 0, room.locked ? room.required : 5, false);
                });
            } else if (object2 == null) {
                Squad squad = this.queued(Isekai.id((Entity)serverPlayer));
                Rally.Team team = this.rally.get(Isekai.id((Entity)serverPlayer), this.ticks);
                if (squad != null) {
                    object4 = identityHashMap.computeIfAbsent(squad, object -> new Squad.View(Isekai.roster(minecraftServer, squad.members(), Set.of(), 0).rows(), squad.seconds(this.ticks), squad.target, false));
                } else if (team != null) {
                    object4 = identityHashMap.computeIfAbsent(team, object -> new Squad.View(Isekai.roster(minecraftServer, team.roster, team.yes, 0).rows(), team.seconds(this.ticks), team.roster.size(), true));
                }
            }
            HudLink.send(serverPlayer, Isekai.status(serverPlayer, object2, "", (Squad.View)object4), this.ticks % 200L == 0L);
        }
        Fast.end(1);
    }

    boolean canWait(ServerPlayer serverPlayer) {
        return serverPlayer != null && serverPlayer.m_6084_() && Retreat.player(serverPlayer) && serverPlayer.m_284548_() == serverPlayer.m_20194_().m_129783_() && Isekai.val((Player)serverPlayer, "inside") == 0 && Isekai.val((Player)serverPlayer, "race") > 0 && Isekai.val((Player)serverPlayer, "job") > 0 && !serverPlayer.m_20159_() && !serverPlayer.m_20160_() && !serverPlayer.m_5803_();
    }

    void checkQueue(MinecraftServer minecraftServer, Squad squad) {
        boolean bl = squad.expired(this.ticks);
        for (UUID uUID : squad.members()) {
            ServerPlayer serverPlayer = minecraftServer.m_6846_().m_11259_(uUID);
            if (!bl && this.canWait(serverPlayer)) continue;
            squad.remove(uUID);
            if (serverPlayer == null) continue;
            Isekai.say(serverPlayer, bl ? "\u00a7eH\u1ebft 120 gi\u00e2y ch\u1edd. B\u1ea1n v\u1eabn \u1edf v\u1ecb tr\u00ed c\u0169." : "\u00a7eB\u1ea1n \u0111\u00e3 r\u1eddi h\u00e0ng ch\u1edd.");
        }
    }

    boolean eligible(ServerPlayer serverPlayer) {
        return this.canWait(serverPlayer) && Isekai.ready(serverPlayer) && Isekai.val((Player)serverPlayer, "battle") == 0 && Retreat.safe(serverPlayer.m_284548_(), serverPlayer.m_146903_(), serverPlayer.m_146904_(), serverPlayer.m_146907_());
    }

    void gather(ServerPlayer serverPlayer, Squad squad) {
        MinecraftServer minecraftServer = serverPlayer.m_20194_();
        this.checkQueue(minecraftServer, squad);
        if (this.queued(Isekai.id((Entity)serverPlayer)) != null) {
            Isekai.say(serverPlayer, "\u00a7e\u0110\u00e3 \u1edf h\u00e0ng ch\u1edd. D\u00f9ng Alt + V \u0111\u1ec3 h\u1ee7y tr\u01b0\u1edbc khi \u0111\u1ed5i \u0111\u1ed9i.");
            return;
        }
        if (!this.eligible(serverPlayer)) {
            Isekai.say(serverPlayer, "\u00a7eCh\u1ecdn t\u1ed9c, ngh\u1ec1, \u0111\u1ee9ng tr\u00ean n\u1ec1n \u0111\u1eb7c \u1edf th\u1ebf gi\u1edbi ch\u00ednh v\u00e0 ngh\u1ec9 giao tranh 10 gi\u00e2y.");
            return;
        }
        this.cancel(Isekai.id((Entity)serverPlayer));
        if (!squad.add(Isekai.id((Entity)serverPlayer), this.ticks)) {
            return;
        }
        ArrayList<ServerPlayer> arrayList = new ArrayList<ServerPlayer>();
        for (UUID uUID : squad.members()) {
            arrayList.add(minecraftServer.m_6846_().m_11259_(uUID));
        }
        if (!squad.full()) {
            for (ServerPlayer serverPlayer2 : arrayList) {
                Isekai.bar(serverPlayer2, "\u00a7bT\u1eadp h\u1ee3p " + arrayList.size() + "/" + squad.target + "  \u2022  " + squad.seconds(this.ticks) + "s  \u2022  Alt + V \u0111\u1ec3 h\u1ee7y");
            }
            return;
        }
        for (ServerPlayer serverPlayer3 : arrayList) {
            if (this.eligible(serverPlayer3)) continue;
            squad.remove(Isekai.id((Entity)serverPlayer3));
            Isekai.say(serverPlayer3, "\u00a7eH\u00e3y \u0111\u1ee9ng an to\u00e0n v\u00e0 b\u1ea5m t\u1eadp h\u1ee3p l\u1ea1i.");
        }
        if (!squad.full()) {
            for (ServerPlayer serverPlayer4 : arrayList) {
                if (!squad.contains(Isekai.id((Entity)serverPlayer4))) continue;
                Isekai.say(serverPlayer4, "\u00a7bC\u00f2n th\u00e0nh vi\u00ean ch\u01b0a s\u1eb5n s\u00e0ng. B\u1ea1n v\u1eabn \u1edf h\u00e0ng ch\u1edd.");
            }
            return;
        }
        squad.reset();
        this.depart(arrayList);
    }

    void vote(ServerPlayer serverPlayer) {
        Rally.Team team = this.rally.get(Isekai.id((Entity)serverPlayer), this.ticks);
        if (team == null) {
            Isekai.say(serverPlayer, "\u00a7eCh\u01b0a c\u00f3 l\u1eddi m\u1eddi ho\u1eb7c \u0111\u1ed9i \u0111\u00e3 gi\u1ea3i t\u00e1n. Alt + V \u0111\u1ec3 t\u00ecm \u0111\u1ed9i.");
            return;
        }
        if (!this.eligible(serverPlayer)) {
            Isekai.say(serverPlayer, "\u00a7e\u0110\u1ee9ng tr\u00ean n\u1ec1n an to\u00e0n \u1edf th\u1ebf gi\u1edbi ch\u00ednh v\u00e0 ngh\u1ec9 giao tranh 10 gi\u00e2y.");
            return;
        }
        if (!team.vote(Isekai.id((Entity)serverPlayer), this.ticks)) {
            Isekai.bar(serverPlayer, "\u00a7bB\u1ea1n \u0111\u00e3 \u0111\u1ed3ng \u00fd.");
            return;
        }
        ArrayList<ServerPlayer> arrayList = new ArrayList<ServerPlayer>();
        for (UUID uUID : team.roster) {
            ServerPlayer serverPlayer2 = serverPlayer.m_20194_().m_6846_().m_11259_(uUID);
            if (!this.canWait(serverPlayer2)) {
                this.rally.drop(Isekai.id((Entity)serverPlayer));
                Isekai.say(serverPlayer, "\u00a7e\u0110\u1ed9i c\u0169 \u0111\u00e3 r\u1eddi. H\u00e3y t\u00ecm \u0111\u1ed9i m\u1edbi.");
                return;
            }
            arrayList.add(serverPlayer2);
        }
        if (!team.ready()) {
            for (ServerPlayer serverPlayer3 : arrayList) {
                Isekai.bar(serverPlayer3, "\u00a7b\u0110i ti\u1ebfp \u2022 " + team.yes.size() + "/" + arrayList.size() + " \u0111\u1ed3ng \u00fd");
            }
            return;
        }
        for (ServerPlayer serverPlayer4 : arrayList) {
            if (this.eligible(serverPlayer4)) continue;
            team.yes.remove(Isekai.id((Entity)serverPlayer4));
            Isekai.say(serverPlayer4, "\u00a7eV\u1ecb tr\u00ed ch\u01b0a an to\u00e0n. H\u00e3y b\u1ea5m \u0110i ti\u1ebfp l\u1ea1i.");
        }
        if (!team.ready()) {
            return;
        }
        this.rally.drop(Isekai.id((Entity)serverPlayer));
        this.depart(arrayList);
    }

    void depart(List<ServerPlayer> list) {
        ServerPlayer serverPlayer2 = list.get(Squad.leader(list.stream().map(serverPlayer -> Isekai.book((Player)serverPlayer).depth()).toList()));
        Room room = this.create(serverPlayer2, false, false, false);
        if (room == null) {
            for (ServerPlayer serverPlayer3 : list) {
                Isekai.say(serverPlayer3, "\u00a7eKh\u00f4ng th\u1ec3 m\u1edf ph\u00f2ng. H\u00e3y t\u1eadp h\u1ee3p l\u1ea1i.");
            }
            return;
        }
        for (ServerPlayer serverPlayer4 : list) {
            if (serverPlayer4 == serverPlayer2) continue;
            this.join(serverPlayer4, room);
        }
        if (room.party.size() != list.size()) {
            for (ServerPlayer serverPlayer4 : list) {
                if (room.party.contains(Isekai.id((Entity)serverPlayer4))) {
                    this.leave(serverPlayer4);
                }
                Isekai.say(serverPlayer4, "\u00a7eThi\u1ebfu th\u00e0nh vi\u00ean khi d\u1ecbch chuy\u1ec3n. \u0110\u00e3 h\u1ee7y l\u01b0\u1ee3t.");
            }
            return;
        }
        room.locked = true;
        room.required = list.size();
        room.seconds = 22;
        for (ServerPlayer serverPlayer4 : list) {
            Isekai.say(serverPlayer4, "\u00a7b\u0110\u1ee7 " + room.required + " ng\u01b0\u1eddi \u2022 T\u1ea7ng " + room.name() + " b\u1eaft \u0111\u1ea7u trong 8 gi\u00e2y.");
        }
    }

    @SubscribeEvent
    public void logout(PlayerEvent.PlayerLoggedOutEvent playerLoggedOutEvent) {
        Guardian.leave(playerLoggedOutEvent);
        Player player = playerLoggedOutEvent.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            this.cancel(Isekai.id((Entity)serverPlayer));
            HudLink.sent.remove(Isekai.id((Entity)serverPlayer));
            for (Room room : this.rooms.values()) {
                room.drop(Isekai.id((Entity)serverPlayer));
            }
            this.retreat.remove(Isekai.id((Entity)serverPlayer));
        }
    }

    static boolean choose(String string, String string2, int n) {
        return string.length() == string2.length() + 1 && string.startsWith(string2) && string.charAt(string2.length()) >= '1' && string.charAt(string2.length()) <= 48 + n;
    }

    void report(ServerPlayer serverPlayer) {
        Isekai.say(serverPlayer, Fast.report());
        PlayerList playerList = serverPlayer.m_20194_().m_6846_();
        TickMeter.Sample sample = this.meter.snapshot();
        Isekai.say(serverPlayer, "\u00a76B\u1ebfn Sao \u2022 " + playerList.m_11309_() + "/" + playerList.m_11310_() + " ng\u01b0\u1eddi  \u00a7b\u2022  " + this.rooms.size() + " ph\u00f2ng  \u2022  " + (this.queue.members().size() + this.duo.members().size() + this.trio.members().size() + this.four.members().size()) + " ch\u1edd");
        Isekai.say(serverPlayer, "\u00a77T\u1ea7m nh\u00ecn " + playerList.m_11312_() + "  \u2022  M\u00f4 ph\u1ecfng " + playerList.m_184213_() + " chunk");
        Isekai.say(serverPlayer, "\u00a77Ph\u00f2ng \u0111\u00e3 d\u00f9ng l\u1ea1i " + this.arenas.hits + " \u2022 \u0110\u00e3 d\u1ef1ng " + this.arenas.builds);
        if (sample.count() < 20) {
            Isekai.say(serverPlayer, "\u00a77\u0110ang thu th\u1eadp m\u1eabu tick.");
            return;
        }
        Isekai.say(serverPlayer, String.format(Locale.ROOT, "\u00a7f%.1f TPS  \u00a77\u2022  \u00a7f%.1f ms/tick  \u00a77\u2022  P95 %.1f ms (%d tick)", sample.tps(), sample.mean(), sample.p95(), sample.count()));
        if (sample.tps() < 18.0 || sample.mean() >= 45.0) {
            Isekai.say(serverPlayer, "\u00a7eServer \u0111ang t\u1ea3i cao. H\u00e3y \u0111i c\u00f9ng h\u01b0\u1edbng v\u00e0 t\u1ea1m d\u1eebng m\u1edf v\u00f9ng m\u1edbi.");
        } else if (sample.p95() > 50.0) {
            Isekai.say(serverPlayer, "\u00a7eM\u1ed9t s\u1ed1 tick b\u1ecb ch\u1eadm. Ki\u1ec3m tra l\u1ea1i khi \u0111\u00e3 \u0111\u1ee9ng y\u00ean.");
        } else {
            Isekai.say(serverPlayer, "\u00a7aNh\u1ecbp m\u00e1y ch\u1ee7 \u1ed5n trong m\u1eabu n\u00e0y. N\u1ebfu h\u00ecnh b\u1ecb gi\u1eadt, xem FPS b\u1eb1ng F3.");
        }
    }

    void act(ServerPlayer serverPlayer3, String string) {
        Object object;
        Squad squad;
        if (!serverPlayer3.m_6084_()) {
            return;
        }
        int n = Isekai.val((Player)serverPlayer3, "race");
        int n2 = Isekai.val((Player)serverPlayer3, "job");
        int n3 = Isekai.val((Player)serverPlayer3, "floor");
        if (Guild.handle(serverPlayer3, string) || Chapter.handle(serverPlayer3, string)) {
            return;
        }
        if (Harbour.handle(serverPlayer3, string) || Spire.handle(serverPlayer3, string)) {
            return;
        }
        if (string.equals("hd") || string.equals("nhiemvu")) {
            Isekai.contract(serverPlayer3);
            return;
        }
        if (Isekai.choose(string, "hd", 8) || Isekai.choose(string, "qua", 3)) {
            if (Isekai.val((Player)serverPlayer3, "inside") != 0) {
                Isekai.say(serverPlayer3, "\u00a77H\u00e3y r\u1eddi th\u00e1p tr\u01b0\u1edbc khi \u0111\u1ed5i nhi\u1ec7m v\u1ee5 ho\u1eb7c qu\u00e0.");
                return;
            }
            if (string.startsWith("hd")) {
                Isekai.book((Player)serverPlayer3).select(string.charAt(2) - 49);
            } else {
                Isekai.book((Player)serverPlayer3).setBoon(string.charAt(3) - 49);
            }
            Isekai.contract(serverPlayer3);
            return;
        }
        if (string.equals("qua")) {
            Isekai.claimTower(serverPlayer3, true);
            return;
        }
        if (string.equals("may")) {
            this.report(serverPlayer3);
            return;
        }
        if (string.equals("huy")) {
            Isekai.say(serverPlayer3, this.cancel(Isekai.id((Entity)serverPlayer3)) ? "\u00a7e\u0110\u00e3 r\u1eddi h\u00e0ng ch\u1edd ho\u1eb7c h\u1ee7y l\u1eddi m\u1eddi c\u1ea3 \u0111\u1ed9i." : "\u00a77B\u1ea1n kh\u00f4ng \u1edf h\u00e0ng ch\u1edd.");
            return;
        }
        if (string.equals("hanhtrinh")) {
            Festival.show(serverPlayer3);
            return;
        }
        if (SpiritEvents.handle(serverPlayer3, string)) {
            return;
        }
        if (Retreat.handle(serverPlayer3, string)) {
            if (!this.canWait(serverPlayer3)) {
                this.cancel(Isekai.id((Entity)serverPlayer3));
            }
            return;
        }
        if (string.equals("ve")) {
            if (Isekai.val((Player)serverPlayer3, "inside") == 1) {
                this.leave(serverPlayer3);
            }
            return;
        }
        if (n == 0) {
            if (string.equals("random") || Isekai.choose(string, "t", 8)) {
                Isekai.set((Player)serverPlayer3, "race", string.equals("random") ? new Random().nextInt(8) + 1 : string.charAt(1) - 48);
                Isekai.say(serverPlayer3, "\u00a7aB\u1ea1n \u0111\u00e3 th\u1ee9c t\u1ec9nh th\u00e0nh " + Rules.RACE[Isekai.val((Player)serverPlayer3, "race")] + ".");
                Isekai.menu(serverPlayer3);
                return;
            }
            Isekai.say(serverPlayer3, "\u00a76Ch\u1ecdn t\u1ed9c \u1edf th\u1ebf gi\u1edbi m\u1edbi");
            for (int i = 1; i <= 8; ++i) {
                Isekai.btn(serverPlayer3, Rules.RACE[i] + " \u2022 " + Rules.TRAIT[i], "t" + i);
            }
            return;
        }
        if (n2 == 0) {
            if (Isekai.choose(string, "n", 7)) {
                int n4 = string.charAt(1) - 48;
                Isekai.set((Player)serverPlayer3, "job", n4);
                if (Isekai.val((Player)serverPlayer3, "kit") == 0) {
                    Isekai.set((Player)serverPlayer3, "kit", 1);
                    Isekai.give(serverPlayer3, (new String[]{"", "iron_sword", "irons_spellbooks:copper_spell_book", "iron_boots", "bow", "bone 8", "golden_apple 2", "shield"})[n4]);
                    if (n4 == 4) {
                        Isekai.give(serverPlayer3, "arrow 48");
                    }
                }
                Isekai.title(serverPlayer3, Rules.JOB[n4][0]);
                Isekai.menu(serverPlayer3);
                return;
            }
            Isekai.say(serverPlayer3, "\u00a76Ch\u1ecdn m\u1ed9t ngh\u1ec1. Chuy\u1ec3n ch\u1ee9c \u1edf t\u1ea7ng 15 v\u00e0 60.");
            for (int i = 1; i <= 7; ++i) {
                Isekai.btn(serverPlayer3, Rules.JOB[i][0] + " \u2022 " + Rules.SKILL[i], "n" + i);
            }
            return;
        }
        if (string.equals("skill")) {
            this.skill(serverPlayer3);
            return;
        }
        if (string.equals("san")) {
            for (Room room : this.rooms.values()) {
                if (room.phase != 0 || !room.party.contains(Isekai.id((Entity)serverPlayer3))) continue;
                room.ready.add(Isekai.id((Entity)serverPlayer3));
                if (room.ready.containsAll(room.party)) {
                    room.seconds = 29;
                    continue;
                }
                Isekai.say(serverPlayer3, "\u00a7a\u0110\u00e3 s\u1eb5n s\u00e0ng. \u0110ang ch\u1edd \u0111\u1ed3ng \u0111\u1ed9i.");
            }
            return;
        }
        if (Isekai.val((Player)serverPlayer3, "inside") == 1) {
            Isekai.menu(serverPlayer3);
            return;
        }
        switch (string) {
            case "hai": {
                Squad squad2 = this.duo;
                break;
            }
            case "ba": {
                Squad squad2 = this.trio;
                break;
            }
            case "bon": {
                Squad squad2 = this.four;
                break;
            }
            case "nam": {
                Squad squad2 = this.queue;
                break;
            }
            default: {
                Squad squad2 = squad = null;
            }
        }
        if (squad != null) {
            this.gather(serverPlayer3, squad);
            return;
        }
        if (string.equals("tiep")) {
            this.vote(serverPlayer3);
            return;
        }
        if (Isekai.choose(string, "g", 8)) {
            object = this.rooms.get(string.charAt(1) - 48);
            if (object == null || ((Room)object).solo || ((Room)object).party.isEmpty()) {
                Isekai.say(serverPlayer3, "\u00a7e\u0110\u1ed9i kh\u00f4ng c\u00f2n m\u1edf.");
                return;
            }
            this.join(serverPlayer3, (Room)object);
            return;
        }
        if (Isekai.choose(string, "m", 7)) {
            Isekai.buy(serverPlayer3, string.charAt(1) - 48);
            return;
        }
        object = Isekai.book((Player)serverPlayer3);
        if (Isekai.choose(string, "diem", 4) || Isekai.choose(string, "muoi", 4)) {
            int n5 = string.charAt(4) - 49;
            if (!((Journey)object).invest(n5, string.startsWith("muoi") ? 10 : 1)) {
                Isekai.say(serverPlayer3, "\u00a7eCh\u01b0a \u0111\u1ee7 \u0111i\u1ec3m.");
            }
            Isekai.stars(serverPlayer3);
            return;
        }
        switch (string) {
            case "vao": {
                this.open(serverPlayer3, false, false, false);
                break;
            }
            case "nhanh": {
                this.open(serverPlayer3, false, false, true);
                break;
            }
            case "thu": {
                this.open(serverPlayer3, true, false, false);
                break;
            }
            case "luyen": {
                this.open(serverPlayer3, false, true, false);
                break;
            }
            case "sao": {
                Isekai.stars(serverPlayer3);
                break;
            }
            case "reset": {
                Isekai.btn(serverPlayer3, "X\u00e1c nh\u1eadn d\u00f9ng 250 xu \u0111\u1ec3 l\u1ea5y l\u1ea1i \u0111i\u1ec3m Tinh T\u00fa", "xnreset");
                break;
            }
            case "xnreset": {
                Isekai.say(serverPlayer3, ((Journey)object).respec() ? "\u00a7a\u0110\u00e3 tr\u1ea3 l\u1ea1i to\u00e0n b\u1ed9 \u0111i\u1ec3m." : "\u00a7eC\u1ea7n 250 xu v\u00e0 \u00edt nh\u1ea5t m\u1ed9t \u0111i\u1ec3m \u0111\u00e3 c\u1ed9ng.");
                Isekai.stars(serverPlayer3);
                break;
            }
            case "doi": {
                Isekai.btn(serverPlayer3, "\u0110\u1ed9i 2", "hai", "\u0110\u1ed9i 3", "ba", "\u0110\u1ed9i 4", "bon", "\u0110\u1ed9i 5", "nam");
                Isekai.btn(serverPlayer3, "M\u1edf ph\u00f2ng 1\u20135", "vao", "\u0110i ti\u1ebfp", "tiep", "H\u1ee7y ch\u1edd", "huy");
                Isekai.say(serverPlayer3, "\u00a7e\u0110\u1ed9i \u0111ang t\u1eadp h\u1ee3p trong 30 gi\u00e2y \u0111\u1ea7u. C\u00f9ng ti\u1ebfn \u0111\u1ed9 s\u1ebd \u0111\u01b0\u1ee3c l\u00ean t\u1ea7ng.");
                boolean bl = false;
                for (Room room : this.rooms.values()) {
                    if (room.solo || !room.available() || room.party.isEmpty()) continue;
                    Isekai.btn(serverPlayer3, "\u0110\u1ed9i " + room.id + " \u2022 " + (room.training ? "Luy\u1ec7n " : (room.plan.risk ? "Li\u1ec1u l\u0129nh " : "T\u1ea7ng ")) + room.name() + " \u2022 " + room.party.size() + "/5", "g" + room.id);
                    bl = true;
                }
                if (bl) break;
                Isekai.say(serverPlayer3, "\u00a77Ch\u01b0a c\u00f3 \u0111\u1ed9i. M\u1ed9t ng\u01b0\u1eddi h\u00e3y ch\u1ecdn V\u00e0o t\u1ea7ng tr\u01b0\u1edbc.");
                break;
            }
            case "shop": {
                Isekai.say(serverPlayer3, "\u00a76Xu h\u1ed9i \u2022 " + Journey.fmt(Isekai.book((Player)serverPlayer3).coin()));
                for (int i = 1; i <= 7; ++i) {
                    Isekai.btn(serverPlayer3, PRODUCT[i] + " \u2022 " + PRICE[i] + " xu", "m" + i);
                }
                break;
            }
            case "nv": {
                Isekai.quest(serverPlayer3);
                break;
            }
            case "help": {
                Isekai.say(serverPlayer3, "\u00a7eV\u00e0o t\u1ea7ng khi \u0111\u1ee9ng tr\u00ean n\u1ec1n an to\u00e0n \u1edf th\u1ebf gi\u1edbi ch\u00ednh. Qu\u00e9t s\u1ea1ch c\u00e1c \u0111\u1ee3t \u0111\u1ecbch r\u1ed3i v\u1ec1 nh\u00e0. M\u1ed7i t\u1ea7ng th\u1ee9 5 c\u00f3 th\u1ee7 l\u0129nh. C\u1ed5ng \u0111\u1ecf c\u00f3 th\u00eam th\u1eed th\u00e1ch v\u00e0 g\u1ea5p \u0111\u00f4i xu.");
                Isekai.say(serverPlayer3, "\u00a7bH\u1ea1ng theo t\u1ea7ng \u0111\u00e3 v\u01b0\u1ee3t \u2022 E 10 \u00b7 D 30 \u00b7 C 60 \u00b7 B 100 \u00b7 A 150 \u00b7 S 200 \u00b7 SS 300 \u00b7 SSS 500.");
                Isekai.say(serverPlayer3, "\u00a7bMua b\u1ed9 c\u1ed5ng \u1edf c\u1eeda h\u00e0ng \u0111\u1ec3 \u0111i m\u00ea cung ngo\u00e0i th\u00e1p. Sau t\u1ea7ng 500, ch\u1ecdn V\u00e0o t\u1ea7ng \u0111\u1ec3 leo ti\u1ebfp. G\u00f5 /hoi sao \u0111\u1ec3 c\u1ed9ng \u0111i\u1ec3m, /hoi hd \u0111\u1ec3 ch\u1ecdn nhi\u1ec7m v\u1ee5.");
                break;
            }
            case "top": {
                Isekai.say(serverPlayer3, "\u00a76K\u1ef7 l\u1ee5c th\u00e1p \u2022 Ng\u01b0\u1eddi \u0111ang tr\u1ef1c tuy\u1ebfn");
                serverPlayer3.m_20194_().m_6846_().m_11314_().stream().sorted(Comparator.comparing(serverPlayer -> Isekai.book((Player)serverPlayer).best()).thenComparing(serverPlayer -> Isekai.book((Player)serverPlayer).stars()).reversed()).limit(10L).forEach(serverPlayer2 -> Isekai.say(serverPlayer3, "\u00a7f" + serverPlayer2.m_7755_().getString() + "  \u00a76T\u1ea7ng " + Journey.fmt(Isekai.book((Player)serverPlayer2).best()) + "  \u00a7bTinh T\u00fa " + Journey.fmt(Isekai.book((Player)serverPlayer2).level())));
                break;
            }
            case "an": {
                if (Isekai.val((Player)serverPlayer3, "secret") != 1) break;
                Isekai.btn(serverPlayer3, n2 == 8 ? "Tr\u1edf l\u1ea1i ngh\u1ec1 c\u0169" : "\u0110\u1ed5i sang K\u1ebb mang \u1ea5n \u2022 L\u01b0u ngh\u1ec1 c\u0169", "xnan");
                break;
            }
            case "xnan": {
                if (Isekai.val((Player)serverPlayer3, "secret") != 1) break;
                if (n2 == 8) {
                    Isekai.set((Player)serverPlayer3, "job", Math.max(1, Math.min(7, Isekai.val((Player)serverPlayer3, "oldJob"))));
                } else {
                    Isekai.set((Player)serverPlayer3, "oldJob", n2);
                    Isekai.set((Player)serverPlayer3, "job", 8);
                }
                Isekai.menu(serverPlayer3);
                break;
            }
            default: {
                Isekai.menu(serverPlayer3);
            }
        }
    }

    static void buy(ServerPlayer serverPlayer, int n) {
        if (Isekai.freeSlots(serverPlayer) < (n == 6 ? 3 : 1)) {
            Isekai.say(serverPlayer, "\u00a7eH\u00e3y ch\u1eeba \u00f4 t\u00fai cho v\u1eadt ph\u1ea9m. B\u1ed9 c\u1ed5ng c\u1ea7n 3 \u00f4.");
            return;
        }
        if (Isekai.book((Player)serverPlayer).coin().compareTo(BigInteger.valueOf(PRICE[n])) < 0) {
            Isekai.say(serverPlayer, "\u00a7cCh\u01b0a \u0111\u1ee7 xu.");
            return;
        }
        if (Isekai.cmd(serverPlayer, "give @s " + GOODS[n]) <= 0) {
            Isekai.say(serverPlayer, "\u00a7cKh\u00f4ng th\u1ec3 giao m\u00f3n n\u00e0y. B\u1ea1n v\u1eabn gi\u1eef xu.");
            return;
        }
        if (n == 6) {
            Isekai.give(serverPlayer, "dimdungeons:block_gilded_portal 2");
            Isekai.give(serverPlayer, "stone_bricks 9");
        }
        Isekai.book((Player)serverPlayer).spend(PRICE[n]);
        Isekai.say(serverPlayer, "\u00a7a\u0110\u00e3 nh\u1eadn " + PRODUCT[n] + ". C\u00f2n " + Journey.fmt(Isekai.book((Player)serverPlayer).coin()) + " xu.");
    }

    static void quest(ServerPlayer serverPlayer) {
        int n = Isekai.val((Player)serverPlayer, "quest");
        if (n >= GOALS.length) {
            Isekai.say(serverPlayer, "\u00a76\u1ee6y th\u00e1c ti\u1ebfp theo \u2022 T\u1ea7ng " + Journey.fmt(Letters.next(Isekai.book((Player)serverPlayer))) + " \u00a77\u2022 T\u1ef1 nh\u1eadn 95 xu, 40 \u00e1nh sao v\u00e0 2 H\u1ea1t sao.");
            Isekai.btn(serverPlayer, "Th\u01b0 h\u1ed9i", "thuhoi", "Tinh \u0111\u1ed3", "thap");
            return;
        }
        if (Isekai.val((Player)serverPlayer, "floor") < GOALS[n]) {
            Isekai.say(serverPlayer, "\u00a7b\u1ee6y th\u00e1c " + (n + 1) + " \u2022 V\u01b0\u1ee3t t\u1ea7ng " + GOALS[n] + " \u0111\u1ec3 nh\u1eadn " + (15 + n * 3) + " xu v\u00e0 EXP.");
            return;
        }
        Isekai.book((Player)serverPlayer).add("coin", 15 + n * 3);
        Isekai.add((Player)serverPlayer, "quest", 1);
        Isekai.xp(serverPlayer, 60 + n * 50);
        Isekai.say(serverPlayer, "\u00a7aHo\u00e0n th\u00e0nh \u1ee7y th\u00e1c " + (n + 1) + ". Nh\u1eadn " + (15 + n * 3) + " xu v\u00e0 " + (60 + n * 50) + " EXP.");
        if (n == 0) {
            Isekai.give(serverPlayer, "dimdungeons:item_portal_key");
        }
        if (n == 2) {
            Isekai.give(serverPlayer, "dimdungeons:block_portal_keyhole");
            Isekai.give(serverPlayer, "dimdungeons:block_gilded_portal 2");
            Isekai.give(serverPlayer, "stone_bricks 9");
            Isekai.give(serverPlayer, "dimdungeons:block_key_charger");
        }
        if (n + 1 < GOALS.length) {
            Isekai.btn(serverPlayer, "\u1ee6y th\u00e1c ti\u1ebfp theo", "nv");
        }
    }

    @SubscribeEvent
    public void use(PlayerInteractEvent.RightClickItem rightClickItem) {
        Player player = rightClickItem.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            if (rightClickItem.getItemStack().m_150930_(Items.f_151049_)) {
                this.skill(serverPlayer);
            }
        }
    }

    Room fighting(ServerPlayer serverPlayer) {
        for (Room room : this.rooms.values()) {
            if (room.phase <= 0 || !room.spire.runs.containsKey(Isekai.id((Entity)serverPlayer))) continue;
            return room;
        }
        return null;
    }

    void skill(ServerPlayer serverPlayer) {
        Room room;
        int n = Isekai.val((Player)serverPlayer, "job");
        int n2 = Rules.tier(Isekai.val((Player)serverPlayer, "floor"));
        if (n == 0) {
            Isekai.menu(serverPlayer);
            return;
        }
        if (Isekai.val((Player)serverPlayer, "cd") > 0) {
            Isekai.bar(serverPlayer, "\u00a77H\u1ed3i chi\u00eau " + Isekai.val((Player)serverPlayer, "cd") + " gi\u00e2y");
            return;
        }
        if ((n == 5 || n == 8) && Isekai.val((Player)serverPlayer, "inside") != 1) {
            Isekai.say(serverPlayer, "\u00a77K\u1ef9 n\u0103ng n\u00e0y ch\u1ec9 d\u00f9ng trong th\u00e1p.");
            return;
        }
        Isekai.set((Player)serverPlayer, "cd", 32 - 4 * n2 - (Isekai.val((Player)serverPlayer, "inside") == 1 ? Isekai.book((Player)serverPlayer).cooldown() : 0));
        if (Isekai.val((Player)serverPlayer, "inside") == 1 && Relics.load(serverPlayer).top() >= 8) {
            Isekai.set((Player)serverPlayer, "cd", Math.max(1, (int)Math.round((double)Isekai.val((Player)serverPlayer, "cd") * 0.85)));
        }
        if ((room = this.fighting(serverPlayer)) != null) {
            Atlas.Run run = room.spire.runs.get(Isekai.id((Entity)serverPlayer));
            run.skill();
            Guild.hit(serverPlayer, 67);
            if (run.has(5)) {
                Isekai.set((Player)serverPlayer, "cd", Math.max(1, Isekai.val((Player)serverPlayer, "cd") - 4));
            }
            if (run.has(7)) {
                serverPlayer.m_5634_(3.0f);
            }
        }
        Isekai.set((Player)serverPlayer, "skillTotal", Isekai.val((Player)serverPlayer, "cd"));
        Guild.hit(serverPlayer, 24);
        switch (n) {
            case 1: {
                Isekai.fx(serverPlayer, "strength", 9 + 2 * n2, n2);
                Isekai.fx(serverPlayer, "speed", 7, 0);
                break;
            }
            case 2: {
                Isekai.cmd(serverPlayer, "effect give @e[distance=..10,tag=ik_foe] slowness 8 4 true");
                Isekai.cmd(serverPlayer, "execute as @e[distance=..10,tag=ik_foe] run damage @s " + (8 + 6 * n2) + " minecraft:freeze");
                Isekai.fx(serverPlayer, "absorption", 14, 1 + n2);
                Isekai.fx(serverPlayer, "regeneration", 6, n2);
                break;
            }
            case 3: {
                Isekai.fx(serverPlayer, "speed", 10, 2 + n2);
                Isekai.fx(serverPlayer, "invisibility", 10, 0);
                Isekai.fx(serverPlayer, "strength", 7, 1 + n2);
                break;
            }
            case 4: {
                Isekai.give(serverPlayer, "arrow " + (6 + n2 * 4));
                Isekai.fx(serverPlayer, "speed", 15, 1);
                Isekai.fx(serverPlayer, "night_vision", 25, 0);
                break;
            }
            case 5: {
                Isekai.cmd(serverPlayer, "summon iron_golem ~ ~ ~ {PlayerCreated:1b,ForgeData:{rpgleveling_no_scale:1b},Tags:[\"ik_guard\"],Health:" + (22 + 12 * n2) + "f}");
                break;
            }
            case 6: {
                Isekai.cmd(serverPlayer, "effect give @a[distance=..12] regeneration 8 " + (1 + n2) + " true");
                Isekai.cmd(serverPlayer, "effect give @a[distance=..12] resistance 10 0 true");
                break;
            }
            case 7: {
                Isekai.fx(serverPlayer, "resistance", 9, 1 + n2);
                Isekai.fx(serverPlayer, "absorption", 14, 1 + n2);
                break;
            }
            case 8: {
                Isekai.fx(serverPlayer, "strength", 12, 2);
                Isekai.fx(serverPlayer, "regeneration", 8, 1);
                Isekai.cmd(serverPlayer, "effect give @e[tag=ik_foe,distance=..14] weakness 9 2 true");
            }
        }
        Isekai.cmd(serverPlayer, "particle minecraft:enchant ~ ~1 ~ 0.6 0.7 0.6 0.3 50");
        Isekai.bar(serverPlayer, "\u00a7b\u2726 " + Rules.SKILL[n]);
        Combat.skill(serverPlayer);
    }

    static int armor(ServerPlayer serverPlayer, int n) {
        int n2 = 0;
        for (ItemStack itemStack : serverPlayer.m_6168_()) {
            CompoundTag compoundTag = itemStack.m_41783_();
            if (compoundTag == null || compoundTag.m_128451_("ikAspect") != n) continue;
            n2 += Math.min(5, Math.max(0, compoundTag.m_128451_("ikPower")));
        }
        return Math.min(n2, 20);
    }

    @SubscribeEvent
    public void attack(LivingHurtEvent livingHurtEvent) {
        boolean bl;
        Object object;
        ServerPlayer serverPlayer;
        Object object2 = livingHurtEvent.getSource().m_7639_();
        if (object2 instanceof ServerPlayer) {
            serverPlayer = (ServerPlayer)object2;
            if (!(livingHurtEvent.getEntity() instanceof Player)) {
                double d = Rules.bonus(Isekai.val((Player)serverPlayer, "job"), Isekai.val((Player)serverPlayer, "race"), Isekai.val((Player)serverPlayer, "floor"), Cycle.strength((Player)serverPlayer), livingHurtEvent.getSource().m_7640_() != serverPlayer);
                if (Isekai.val((Player)serverPlayer, "inside") == 1 && Isekai.dim(serverPlayer.m_284548_()).equals("isekai:tower")) {
                    object = Isekai.book((Player)serverPlayer);
                    d += ((Journey)object).attack() + (double)Isekai.armor(serverPlayer, 1) * 0.01 + Voyage.boost((Journey)object, 0) + (Relics.load(serverPlayer).attack() + TowerKit.attack(serverPlayer)) + Ascension.bonus((Journey)object);
                }
                object = this.fighting(serverPlayer);
                LivingEntity livingEntity = livingHurtEvent.getEntity();
                if (object != null && livingEntity.m_19880_().contains("ik_room_" + ((Room)object).id) && livingEntity.m_19880_().contains("ik_foe") && livingHurtEvent.getAmount() > 0.0f) {
                    Atlas.Run run = ((Room)object).spire.runs.get(Isekai.id((Entity)serverPlayer));
                    boolean bl2 = livingEntity == ((Room)object).chief;
                    bl = Spire.inside(serverPlayer, (Room)object);
                    double d2 = serverPlayer.m_20280_((Entity)livingEntity);
                    d *= run.outgoing(bl2, bl, d2, livingEntity.m_21223_() / Math.max(1.0f, livingEntity.m_21233_()));
                    if (bl2) {
                        d *= ((Room)object).spire.multiplier(((Room)object).plan, ((Room)object).training);
                    }
                    if (livingEntity.m_19880_().contains("ik_elite")) {
                        d *= Spire.counter(((Room)object).spire.elite, d2, bl);
                    }
                }
                livingHurtEvent.setAmount(Combat.amplify((float)((double)livingHurtEvent.getAmount() * d), serverPlayer, (Room)object, livingEntity));
                if (Isekai.val((Player)serverPlayer, "race") == 6 && livingHurtEvent.getSource().m_7640_() == serverPlayer && livingHurtEvent.getEntity() instanceof Monster) {
                    serverPlayer.m_5634_(Math.min(2.0f, livingHurtEvent.getAmount() * 0.1f));
                }
            }
        }
        if ((object2 = livingHurtEvent.getEntity()) instanceof ServerPlayer && Isekai.val((Player)(serverPlayer = (ServerPlayer)object2), "inside") == 1 && Isekai.dim(serverPlayer.m_284548_()).equals("isekai:tower")) {
            object2 = Isekai.book((Player)serverPlayer);
            Relics.Load load = Relics.load(serverPlayer);
            Relics.ward(serverPlayer, load.top());
            object = this.fighting(serverPlayer);
            double d = 1.0;
            if (object != null) {
                Entity entity = livingHurtEvent.getSource().m_7639_();
                bl = entity != null && entity == ((Room)object).chief;
                d = ((Room)object).spire.runs.get(Isekai.id((Entity)serverPlayer)).guard(bl, entity != null && entity != livingHurtEvent.getSource().m_7640_());
                if (bl && ((Room)object).spire.enraged && ((Room)object).spire.fracture == 0) {
                    d *= ((Room)object).plan.late ? 1.2 : 1.1;
                }
            }
            livingHurtEvent.setAmount(Combat.guard((float)((double)livingHurtEvent.getAmount() * d * Math.max(0.2, 1.0 - ((Journey)object2).defence() - (double)Isekai.armor(serverPlayer, 2) * 0.01 - Voyage.boost((Journey)object2, 1) - (load.guard() + TowerKit.guard(serverPlayer)))), serverPlayer));
        }
    }

    @SubscribeEvent
    public void fall(LivingFallEvent livingFallEvent) {
        ServerPlayer serverPlayer;
        LivingEntity livingEntity = livingFallEvent.getEntity();
        if (livingEntity instanceof ServerPlayer && Isekai.val((Player)(serverPlayer = (ServerPlayer)livingEntity), "race") == 7) {
            livingFallEvent.setDamageMultiplier(livingFallEvent.getDamageMultiplier() * 0.25f);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void hurt(LivingDamageEvent livingDamageEvent) {
        ServerPlayer serverPlayer;
        Object object = livingDamageEvent.getEntity();
        if (object instanceof ServerPlayer) {
            serverPlayer = (ServerPlayer)object;
            if (livingDamageEvent.getAmount() > 0.0f && Isekai.val((Player)serverPlayer, "inside") == 1 && (object = this.fighting(serverPlayer)) != null) {
                ++((Room)object).spire.runs.get((Object)Isekai.id((Entity)serverPlayer)).hits;
            }
        }
        if ((object = livingDamageEvent.getEntity()) instanceof ServerPlayer && Isekai.val((Player)(serverPlayer = (ServerPlayer)object), "inside") == 1 && Isekai.dim(serverPlayer.m_284548_()).equals("isekai:tower") && (livingDamageEvent.getAmount() >= serverPlayer.m_21223_() || this.retreat.contains(Isekai.id((Entity)serverPlayer)))) {
            livingDamageEvent.setCanceled(true);
            if (!this.retreat.contains(Isekai.id((Entity)serverPlayer))) {
                for (Room room : this.rooms.values()) {
                    if (!room.party.contains(Isekai.id((Entity)serverPlayer)) || room.bond.used) continue;
                    for (UUID uUID : room.party) {
                        ServerPlayer serverPlayer2 = serverPlayer.m_20194_().m_6846_().m_11259_(uUID);
                        if (serverPlayer2 == serverPlayer || serverPlayer2 == null || !serverPlayer2.m_6084_() || serverPlayer2.m_284548_() != serverPlayer.m_284548_() || this.retreat.contains(uUID) || !room.bond.protect(room.phase, room.training, serverPlayer.m_20280_((Entity)serverPlayer2))) continue;
                        serverPlayer.m_21153_(Math.max(1.0f, serverPlayer.m_21233_() * 0.35f));
                        Isekai.fx(serverPlayer, "resistance", 4, 4);
                        Isekai.bar(serverPlayer, "\u00a7d\u2726 \u0110\u1ed3ng \u0111\u1ed9i \u0111\u00e3 c\u1ee9u b\u1ea1n!");
                        Isekai.bar(serverPlayer2, "\u00a7d\u2726 B\u1ea1n v\u1eeba c\u1ee9u \u0111\u1ed3ng \u0111\u1ed9i!");
                        return;
                    }
                }
            }
            this.retreat.add(Isekai.id((Entity)serverPlayer));
            serverPlayer.m_21153_(Math.max(1.0f, serverPlayer.m_21233_() * 0.35f));
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void death(LivingDeathEvent livingDeathEvent) {
        ServerPlayer serverPlayer;
        Object object = livingDeathEvent.getEntity();
        if (object instanceof ServerPlayer && Isekai.val((Player)(serverPlayer = (ServerPlayer)object), "inside") == 1) {
            this.retreat.add(Isekai.id((Entity)serverPlayer));
        }
        if (livingDeathEvent.getEntity().m_19880_().contains("ik_foe") && (object = livingDeathEvent.getEntity().m_9236_()) instanceof ServerLevel && Isekai.dim((ServerLevel)(serverPlayer = (ServerLevel)object)).equals("isekai:tower")) {
            for (Room room : this.rooms.values()) {
                if (!livingDeathEvent.getEntity().m_19880_().contains("ik_room_" + room.id)) continue;
                ++room.dead;
                room.spire.defeated(room, livingDeathEvent.getEntity().m_19880_());
            }
        }
    }

    static boolean ready(ServerPlayer serverPlayer) {
        if (serverPlayer.f_8941_.m_9290_() != GameType.SURVIVAL || serverPlayer.m_284548_() != serverPlayer.m_20194_().m_129783_() || serverPlayer.m_20159_() || !serverPlayer.m_20096_() || Isekai.val((Player)serverPlayer, "inside") == 1) {
            Isekai.say(serverPlayer, "\u00a7eH\u00e3y xu\u1ed1ng th\u00fa c\u01b0\u1ee1i v\u00e0 \u0111\u1ee9ng y\u00ean tr\u00ean m\u1eb7t \u0111\u1ea5t \u1edf Overworld, ch\u1ebf \u0111\u1ed9 sinh t\u1ed3n.");
            return false;
        }
        if (serverPlayer.m_284548_().m_46791_() == Difficulty.PEACEFUL) {
            Isekai.say(serverPlayer, "\u00a7eCh\u1ecdn \u0111\u1ed9 kh\u00f3 D\u1ec5 tr\u1edf l\u00ean \u0111\u1ec3 \u0111i th\u00e1p.");
            return false;
        }
        if (Isekai.tower(serverPlayer.m_20194_()) == null) {
            Isekai.say(serverPlayer, "\u00a7cCh\u01b0a c\u00f3 chi\u1ec1u kh\u00f4ng gian th\u00e1p. H\u00e3y t\u1ea1o th\u1ebf gi\u1edbi m\u1edbi v\u1edbi \u0111\u1ee7 mod.");
            return false;
        }
        return true;
    }

    void open(ServerPlayer serverPlayer, boolean bl, boolean bl2, boolean bl3) {
        this.create(serverPlayer, bl, bl2, bl3);
    }

    Room create(ServerPlayer serverPlayer, boolean bl, boolean bl2, boolean bl3) {
        if (!this.eligible(serverPlayer)) {
            Isekai.say(serverPlayer, "\u00a7eC\u1ea7n \u0111\u1ee9ng tr\u00ean kh\u1ed1i \u0111\u1eb7c c\u00f3 hai \u00f4 tr\u1ed1ng, ngh\u1ec9 10 gi\u00e2y sau giao tranh.");
            return null;
        }
        Journey journey = Isekai.book((Player)serverPlayer);
        if (bl && journey.depth().compareTo(Stage.END) < 0) {
            Isekai.say(serverPlayer, "\u00a7eV\u01b0\u1ee3t t\u1ea7ng 500 \u0111\u1ec3 m\u1edf Li\u1ec1u l\u0129nh.");
            return null;
        }
        if (bl2 && journey.depth().compareTo(BigInteger.valueOf(5L)) < 0) {
            Isekai.say(serverPlayer, "\u00a7eV\u01b0\u1ee3t t\u1ea7ng 5 \u0111\u1ec3 luy\u1ec7n th\u1ee7 l\u0129nh.");
            return null;
        }
        int n = 1;
        while (this.rooms.containsKey(n)) {
            ++n;
        }
        if (n > 8) {
            Isekai.say(serverPlayer, "\u00a7eC\u1ea3 8 ph\u00f2ng \u0111\u1ec1u \u0111ang c\u00f3 \u0111\u1ed9i. H\u00e3y th\u1eed l\u1ea1i sau.");
            return null;
        }
        BigInteger bigInteger = bl2 ? journey.depth().divide(BigInteger.valueOf(5L)).multiply(BigInteger.valueOf(5L)) : journey.next();
        boolean bl4 = !bl2 && bigInteger.compareTo(BigInteger.valueOf(15L)) >= 0 && (bigInteger.mod(BigInteger.TEN).intValue() == 7 || Isekai.val((Player)serverPlayer, "gate") > 0 || new Random().nextInt(8) == 0);
        Room room = new Room(n, new Stage(bigInteger, bl4, bl), bl2);
        ServerLevel serverLevel = Isekai.tower(serverPlayer.m_20194_());
        if (!this.arenas.prepare(serverLevel, room)) {
            Isekai.say(serverPlayer, "\u00a7cL\u1ed7i d\u1ef1ng ph\u00f2ng. B\u1ea1n v\u1eabn \u1edf th\u1ebf gi\u1edbi ch\u00ednh.");
            return null;
        }
        this.rooms.put(n, room);
        room.solo = bl3;
        this.join(serverPlayer, room);
        if (!room.party.contains(Isekai.id((Entity)serverPlayer))) {
            this.rooms.remove(n);
            return null;
        }
        return room;
    }

    void join(ServerPlayer serverPlayer, Room room) {
        if (room == null || !room.available() || room.party.contains(Isekai.id((Entity)serverPlayer)) || !Isekai.book((Player)serverPlayer).canJoin(room.plan.depth) || room.training && Isekai.book((Player)serverPlayer).depth().compareTo(room.plan.depth) < 0) {
            Isekai.say(serverPlayer, "\u00a7e\u0110\u1ed9i \u0111\u00e3 \u0111\u00f3ng, \u0111\u00e3 \u0111\u1ea7y ho\u1eb7c b\u1ea1n ch\u01b0a m\u1edf t\u1ea7ng n\u00e0y.");
            return;
        }
        if (!this.eligible(serverPlayer)) {
            Isekai.say(serverPlayer, "\u00a7eCh\u01b0a \u0111\u1ee7 \u0111i\u1ec1u ki\u1ec7n v\u00e0o ph\u00f2ng. Ki\u1ec3m tra v\u1ecb tr\u00ed v\u00e0 th\u1eddi gian giao tranh.");
            return;
        }
        ServerLevel serverLevel = Isekai.tower(serverPlayer.m_20194_());
        CompoundTag compoundTag = Isekai.data((Player)serverPlayer);
        compoundTag.m_128347_("x", serverPlayer.m_20185_());
        compoundTag.m_128347_("y", serverPlayer.m_20186_());
        compoundTag.m_128347_("z", serverPlayer.m_20189_());
        this.cancel(Isekai.id((Entity)serverPlayer));
        int n = Squad.seat(room.seats.values());
        room.seats.put(Isekai.id((Entity)serverPlayer), n);
        Isekai.set((Player)serverPlayer, "inside", 1);
        room.party.add(Isekai.id((Entity)serverPlayer));
        serverPlayer.m_8999_(serverLevel, (double)room.x + 0.5 + (double)n, 80.0, 7.5, 180.0f, 0.0f);
        if (serverPlayer.m_284548_() != serverLevel) {
            room.drop(Isekai.id((Entity)serverPlayer));
            Isekai.set((Player)serverPlayer, "inside", 0);
            Isekai.say(serverPlayer, "\u00a7cD\u1ecbch chuy\u1ec3n b\u1ecb t\u1eeb ch\u1ed1i.");
            return;
        }
        serverPlayer.m_143403_(GameType.ADVENTURE);
        if (serverPlayer.f_8941_.m_9290_() != GameType.ADVENTURE) {
            this.leave(serverPlayer);
            Isekai.say(serverPlayer, "\u00a7eKh\u00f4ng th\u1ec3 chuy\u1ec3n sang ch\u1ebf \u0111\u1ed9 th\u00e1p.");
            return;
        }
        room.spire.enter(room, serverPlayer);
        Isekai.fx(serverPlayer, "resistance", 6, 3);
        Isekai.title(serverPlayer, (room.training ? "LUY\u1ec6N \u2022 " : (room.plan.risk ? "LI\u1ec0U L\u0128NH \u2022 " : (room.plan.red ? "C\u1ed4NG \u0110\u1ece \u2022 " : ""))) + Rules.REGION[room.plan.zone]);
        if (room.plan.late) {
            Isekai.say(serverPlayer, "\u00a7d" + Stage.CONDITIONS[room.plan.condition] + " \u2022 " + Stage.HINT[room.plan.condition] + " \u2022 " + room.plan.waves + " \u0111\u1ee3t");
        }
        if (Eclipse.eligible(room.plan, room.training)) {
            Isekai.say(serverPlayer, "\u00a7dNh\u1eadt th\u1ef1c \u2022 Theo d\u1ea5u tr\u00ean HUD. V\u00e0o trong t\u00ednh c\u1ea3 vi\u1ec1n s\u00e1ng. \u0110\u00fang m\u1ed9t nh\u1ecbp r\u1ed3i th\u1eafng t\u1ea7ng m\u1edbi \u0111\u1ec3 nh\u1eadn th\u01b0\u1edfng.");
        }
        if (room.training) {
            Isekai.say(serverPlayer, "\u00a77Luy\u1ec7n t\u1eadp nh\u1eadn \u00bc xu v\u00e0 EXP, 2 \u00e1nh sao. Kh\u00f4ng l\u00ean t\u1ea7ng ho\u1eb7c nh\u1eadn \u0111\u1ed3 m\u1ed1c.");
        }
        if (!room.plan.late && room.plan.local % 10 == 1) {
            Isekai.say(serverPlayer, "\u00a7d" + STORY[room.plan.zone]);
        }
        if (room.solo) {
            room.seconds = 26;
            Isekai.say(serverPlayer, "\u00a7bSolo \u2022 T\u1ea7ng " + room.name() + " b\u1eaft \u0111\u1ea7u sau 4 gi\u00e2y.");
        } else {
            Isekai.say(serverPlayer, "\u00a7b\u0110\u1ed9i " + room.id + " \u2022 T\u1ea7ng " + room.name() + " \u2022 " + room.party.size() + "/5");
        }
        Isekai.btn(serverPlayer, "S\u1eb5n s\u00e0ng", "san", "K\u1ef9 n\u0103ng", "skill", "R\u00fat lui", "ve");
    }

    void leave(ServerPlayer serverPlayer) {
        Room room2;
        for (Room room2 : this.rooms.values()) {
            room2.drop(Isekai.id((Entity)serverPlayer));
        }
        if (Isekai.val((Player)serverPlayer, "inside") == 0) {
            return;
        }
        CompoundTag compoundTag = Isekai.data((Player)serverPlayer);
        room2 = serverPlayer.m_20194_().m_129783_();
        BlockPos blockPos = Retreat.returnPoint((ServerLevel)room2, (int)Math.floor(compoundTag.m_128459_("x")), (int)Math.floor(compoundTag.m_128459_("y")), (int)Math.floor(compoundTag.m_128459_("z")));
        if (blockPos == null) {
            this.retreat.add(Isekai.id((Entity)serverPlayer));
            Isekai.set((Player)serverPlayer, "returnWait", 5);
            Isekai.say(serverPlayer, "\u00a7eCh\u01b0a c\u00f3 ch\u1ed7 \u0111\u00e1p an to\u00e0n. \u0110ang th\u1eed l\u1ea1i.");
            return;
        }
        serverPlayer.m_8999_((ServerLevel)room2, (double)blockPos.m_123341_() + 0.5, (double)blockPos.m_123342_(), (double)blockPos.m_123343_() + 0.5, serverPlayer.m_146908_(), 0.0f);
        if (serverPlayer.m_284548_() != room2) {
            this.retreat.add(Isekai.id((Entity)serverPlayer));
            Isekai.set((Player)serverPlayer, "returnWait", 5);
            return;
        }
        serverPlayer.f_19789_ = 0.0f;
        serverPlayer.m_143403_(GameType.SURVIVAL);
        if (!Retreat.player(serverPlayer)) {
            this.retreat.add(Isekai.id((Entity)serverPlayer));
            Isekai.set((Player)serverPlayer, "returnWait", 5);
            return;
        }
        Isekai.set((Player)serverPlayer, "inside", 0);
        Isekai.set((Player)serverPlayer, "returnWait", 0);
        this.retreat.remove(Isekai.id((Entity)serverPlayer));
        Isekai.fx(serverPlayer, "resistance", 5, 4);
        Isekai.btn(serverPlayer, "S\u1ed5 h\u1ed9i", "menu", "\u1ee6y th\u00e1c", "nv", "Solo t\u1ea7ng " + Journey.fmt(Isekai.book((Player)serverPlayer).next()), "nhanh");
    }

    static void clean(ServerLevel serverLevel, Room room) {
        ArrayList<Entity> arrayList = new ArrayList<Entity>();
        for (Entity entity : serverLevel.m_45933_((Entity)null, new AABB((double)(room.x - 38), -64.0, -38.0, (double)(room.x + 38), 320.0, 38.0))) {
            if (entity instanceof Player || !(Math.abs(entity.m_20185_() - (double)room.x) < 38.0) || !(Math.abs(entity.m_20189_()) < 38.0) || !entity.m_19880_().contains("ik_foe") && !entity.m_19880_().contains("ik_guard") && !(entity instanceof Monster) && !(entity instanceof Projectile) && !(entity instanceof ItemEntity)) continue;
            arrayList.add(entity);
        }
        for (Entity entity : arrayList) {
            entity.m_146870_();
        }
    }

    static boolean build(ServerLevel serverLevel, Room room) {
        int n;
        for (n = -1; n <= 0; ++n) {
            for (int i = -1; i <= 0; ++i) {
                int cfr_ignored_0 = room.x / 16 + n;
            }
        }
        Isekai.clean(serverLevel, room);
        n = room.plan.zone;
        String string = WALL[n];
        String string2 = room.plan.red ? "shroomlight" : "sea_lantern";
        Isekai.at(serverLevel, room, "fill ~-13 79 ~-13 ~13 91 ~13 " + string + " hollow");
        Isekai.at(serverLevel, room, "fill ~-12 79 ~-12 ~12 79 ~12 " + FLOOR[n]);
        Isekai.at(serverLevel, room, "fill ~-8 91 ~-8 ~8 91 ~8 tinted_glass");
        Isekai.at(serverLevel, room, "fill ~-5 79 ~-5 ~5 79 ~5 " + string2 + " outline");
        Isekai.at(serverLevel, room, "fill ~-4 79 ~-4 ~4 79 ~4 " + FLOOR[n]);
        for (int n5 : new int[]{-9, 9}) {
            for (int n2 : new int[]{-9, 9}) {
                Isekai.at(serverLevel, room, "fill ~" + n5 + " 80 ~" + n2 + " ~" + n5 + " 90 ~" + n2 + " " + string);
                for (int n3 : new int[]{80, 84, 89}) {
                    Isekai.at(serverLevel, room, "setblock ~" + n5 + " " + n3 + " ~" + n2 + " " + string2);
                }
            }
        }
        for (int[] nArray : Isekai.layout(room.plan.layout)) {
            String string3 = "~" + nArray[0];
            String string4 = "~" + nArray[1];
            Isekai.at(serverLevel, room, "fill " + string3 + " 80 " + string4 + " " + string3 + " 82 " + string4 + " " + string);
            Isekai.at(serverLevel, room, "setblock " + string3 + " 83 " + string4 + " " + string2);
        }
        boolean bl = Isekai.at(serverLevel, room, "execute if block ~ 79 ~ " + FLOOR[n]) > 0;
        Rift.buildRoom(serverLevel, room);
        return bl;
    }

    static int[][] layout(int n) {
        Object object;
        switch (n) {
            case 1: {
                int[][] nArrayArray = new int[4][];
                nArrayArray[0] = new int[]{-3, 0};
                nArrayArray[1] = new int[]{3, 0};
                nArrayArray[2] = new int[]{-3, 1};
                object = nArrayArray;
                nArrayArray[3] = new int[]{3, 1};
                break;
            }
            case 2: {
                int[][] nArrayArray = new int[4][];
                nArrayArray[0] = new int[]{-5, -3};
                nArrayArray[1] = new int[]{-5, 3};
                nArrayArray[2] = new int[]{5, -3};
                object = nArrayArray;
                nArrayArray[3] = new int[]{5, 3};
                break;
            }
            case 3: {
                int[][] nArrayArray = new int[6][];
                nArrayArray[0] = new int[]{-2, -3};
                nArrayArray[1] = new int[]{-3, -3};
                nArrayArray[2] = new int[]{-4, -3};
                nArrayArray[3] = new int[]{2, 3};
                nArrayArray[4] = new int[]{3, 3};
                object = nArrayArray;
                nArrayArray[5] = new int[]{4, 3};
                break;
            }
            case 5: {
                int[][] nArrayArray = new int[6][];
                nArrayArray[0] = new int[]{-4, 2};
                nArrayArray[1] = new int[]{-5, 1};
                nArrayArray[2] = new int[]{-5, 0};
                nArrayArray[3] = new int[]{4, -2};
                nArrayArray[4] = new int[]{5, -1};
                object = nArrayArray;
                nArrayArray[5] = new int[]{5, 0};
                break;
            }
            case 6: {
                int[][] nArrayArray = new int[6][];
                nArrayArray[0] = new int[]{3, 3};
                nArrayArray[1] = new int[]{3, -3};
                nArrayArray[2] = new int[]{-3, 3};
                nArrayArray[3] = new int[]{-3, -3};
                nArrayArray[4] = new int[]{-7, 1};
                object = nArrayArray;
                nArrayArray[5] = new int[]{7, -1};
                break;
            }
            case 7: {
                int[][] nArrayArray = new int[6][];
                nArrayArray[0] = new int[]{-2, -2};
                nArrayArray[1] = new int[]{2, -2};
                nArrayArray[2] = new int[]{-2, 2};
                nArrayArray[3] = new int[]{2, 2};
                nArrayArray[4] = new int[]{-6, 4};
                object = nArrayArray;
                nArrayArray[5] = new int[]{6, 4};
                break;
            }
            case 8: {
                int[][] nArrayArray = new int[6][];
                nArrayArray[0] = new int[]{1, 3};
                nArrayArray[1] = new int[]{2, 2};
                nArrayArray[2] = new int[]{3, 1};
                nArrayArray[3] = new int[]{-1, 3};
                nArrayArray[4] = new int[]{-2, 2};
                object = nArrayArray;
                nArrayArray[5] = new int[]{-3, 1};
                break;
            }
            case 4: {
                int[][] nArrayArray = new int[7][];
                nArrayArray[0] = new int[]{0, 2};
                nArrayArray[1] = new int[]{-1, 2};
                nArrayArray[2] = new int[]{1, 2};
                nArrayArray[3] = new int[]{-2, 1};
                nArrayArray[4] = new int[]{2, 1};
                nArrayArray[5] = new int[]{-6, -2};
                object = nArrayArray;
                nArrayArray[6] = new int[]{6, -2};
                break;
            }
            default: {
                object = new int[0][0];
            }
        }
        return object;
    }

    static boolean spawn(ServerLevel serverLevel, Room room, boolean bl, int n) {
        return Zones.spawn(serverLevel, room, bl, n);
    }

    static boolean wave(ServerLevel serverLevel, Room room) {
        room.clock = 0;
        room.eclipse.stop();
        room.chief = null;
        ++room.phase;
        room.spire.begin(room);
        room.dead = 0;
        room.expected = 0;
        int n = room.plan.groupSize(room.party.size(), room.phase);
        boolean bl = room.plan.bossWave(room.phase);
        for (int i = 0; i < n; ++i) {
            if (Isekai.spawn(serverLevel, room, bl && i == 0, i)) continue;
            return false;
        }
        if (room.plan.condition == 1) {
            Isekai.at(serverLevel, room, "effect give @e[tag=ik_foe,distance=..30] speed 450 0 true");
        }
        Isekai.at(serverLevel, room, "playsound minecraft:block.respawn_anchor.charge hostile @a[distance=..25] ~ ~ ~ 1 0.7");
        return true;
    }

    static void pulse(ServerLevel serverLevel, Room room) {
        int n = room.seconds - 30;
        if (n <= 0) {
            return;
        }
        switch (room.plan.condition) {
            case 2: {
                if (n % 12 != 0) break;
                Isekai.at(serverLevel, room, "effect give @a[distance=..25] slowness 3 0 true");
                break;
            }
            case 3: {
                if (n % 14 != 0) break;
                Isekai.at(serverLevel, room, "effect give @a[distance=..25] darkness 3 0 true");
                break;
            }
            case 5: {
                if (n % 9 != 0) break;
                Isekai.at(serverLevel, room, "effect give @e[tag=ik_foe,distance=..30] regeneration 4 0 true");
                break;
            }
            case 6: {
                if (n % 15 != 0) break;
                Isekai.at(serverLevel, room, "effect give @e[tag=ik_foe,distance=..30] strength 5 0 true");
            }
        }
    }

    static boolean relic(ServerPlayer serverPlayer, Stage stage, int n, int n2) {
        if (n2 >= 101 && n2 <= 110) {
            boolean bl;
            int n3 = n2 - 100;
            boolean bl2 = bl = Isekai.cmd(serverPlayer, "give @s minecraft:" + Rarity.item(stage, n3)) > 0;
            if (bl) {
                HudLink.send(serverPlayer, Isekai.status(serverPlayer, null, "\u2726 " + Rarity.NAME[n3 - 1] + " \u2022 " + Rarity.MOTIF[n3 - 1]), true);
            }
            return bl;
        }
        int n4 = stage.local;
        int n5 = stage.late ? 7 : Rules.quality(n4);
        String[] stringArray = new String[]{"helmet", "chestplate", "leggings", "boots"};
        String string = (n5 < 2 ? "iron" : (n5 < 5 ? "diamond" : "netherite")) + "_" + stringArray[(n4 / 5 - 1) % 4];
        Object object = "";
        Object object2 = "";
        if (stage.late) {
            object2 = "ikAspect:" + n + ",ikPower:" + n2 + ",";
            object = " \u2022 " + ASPECT[n] + " +" + n2;
        }
        String string2 = "{\"text\":\"" + Rules.REGION[stage.zone] + " \u2022 " + QUALITY[n5] + " \u2022 " + Journey.fmt(stage.depth) + (String)object + "\",\"italic\":false,\"color\":\"" + COLOR[n5] + "\"}";
        int n6 = Isekai.cmd(serverPlayer, "give @s " + string + "{" + (String)object2 + "display:{Name:'" + string2 + "'},Enchantments:[{id:\"minecraft:protection\",lvl:" + (1 + n5 / 2) + "s},{id:\"minecraft:unbreaking\",lvl:" + (1 + n5 / 3) + "s}]" + (n5 >= 6 ? ",Unbreakable:1b" : "") + "}");
        if (n5 >= 2 && n6 > 0) {
            HudLink.send(serverPlayer, Isekai.status(serverPlayer, null, (new String[]{"M\u0169", "\u00c1o gi\u00e1p", "Qu\u1ea7n gi\u00e1p", "Gi\u00e0y"})[(n4 / 5 - 1) % 4] + " \u2022 " + QUALITY[n5] + (String)object), true);
        }
        return n6 > 0;
    }

    static void claimTower(ServerPlayer serverPlayer, boolean bl) {
        if (!Parcel.waiting(Isekai.data((Player)serverPlayer))) {
            if (bl) {
                Isekai.say(serverPlayer, "\u00a77B\u1ea1n \u0111\u00e3 nh\u1eadn h\u1ebft \u0111\u1ed3 th\u00e1p.");
            }
            return;
        }
        if (Isekai.val((Player)serverPlayer, "inside") != 0 || !Retreat.player(serverPlayer) || serverPlayer.m_284548_() != serverPlayer.m_20194_().m_129783_()) {
            if (bl) {
                Isekai.say(serverPlayer, "\u00a7e\u0110\u1ed3 th\u00e1p \u0111\u01b0\u1ee3c gi\u1eef \u0111\u1ebfn khi b\u1ea1n v\u1ec1 th\u1ebf gi\u1edbi ch\u00ednh \u1edf ch\u1ebf \u0111\u1ed9 Sinh t\u1ed3n.");
            }
            return;
        }
        int n4 = TowerKit.take(Isekai.data((Player)serverPlayer), Isekai.freeSlots(serverPlayer), (stage, n, n2, n3) -> switch (n) {
            case 0 -> Isekai.relic(serverPlayer, stage, n2, n3);
            case 1 -> {
                if (Isekai.cmd(serverPlayer, "give @s diamond " + (1 + stage.zone)) > 0) {
                    yield true;
                }
                yield false;
            }
            case 2 -> {
                if (Isekai.cmd(serverPlayer, "give @s golden_apple") > 0) {
                    yield true;
                }
                yield false;
            }
            case 3 -> {
                if (Isekai.cmd(serverPlayer, "give @s dimdungeons:item_portal_key") > 0) {
                    yield true;
                }
                yield false;
            }
            case 4 -> {
                if (Isekai.cmd(serverPlayer, "give @s netherite_scrap 2") > 0) {
                    yield true;
                }
                yield false;
            }
            default -> false;
        }, serverPlayer);
        if (n4 > 0) {
            Isekai.bar(serverPlayer, "\u00a76\u0110\u00e3 giao " + n4 + " ph\u1ea7n th\u01b0\u1edfng th\u00e1p.");
        }
        if (bl && Parcel.waiting(Isekai.data((Player)serverPlayer))) {
            Isekai.say(serverPlayer, "\u00a7e\u0110\u1ed3 c\u00f2n l\u1ea1i \u0111\u01b0\u1ee3c gi\u1eef. D\u1ecdn t\u00fai, b\u1ea5m Alt + V \u2192 Nh\u1eadn \u0111\u1ed3 th\u00e1p.");
        }
    }

    void win(ServerPlayer serverPlayer, Room room) {
        int n;
        if (!room.rewarded.add(Isekai.id((Entity)serverPlayer))) {
            return;
        }
        Stage stage = room.plan;
        Journey journey = Isekai.book((Player)serverPlayer);
        int n2 = Isekai.val((Player)serverPlayer, "floor");
        boolean bl = !room.training && journey.advance(stage.depth);
        int n3 = (int)Math.floor((double)stage.coins(Isekai.val((Player)serverPlayer, "race") == 1) * (1.0 + journey.income() + (double)Isekai.armor(serverPlayer, 3) * 0.02));
        int n4 = Relics.load(serverPlayer).top();
        if (n4 >= 2) {
            n3 += n3 / 50;
        }
        if (!bl) {
            n3 = Math.max(1, n3 / 4);
        }
        int n5 = bl ? stage.xp() : stage.xp() / 4;
        BigInteger bigInteger = journey.level();
        int n6 = n = bl ? journey.record(stage, Math.max(0, room.seconds - 30)) : 0;
        int n7 = (bl ? stage.light() + (n4 >= 5 ? 2 : 0) : 2) + n;
        journey.add("starlight", n7);
        Isekai.paid(serverPlayer, journey, n);
        if (bl && room.finishers >= 2 && journey.contract() == 6) {
            Isekai.paid(serverPlayer, journey, journey.activity(6));
        }
        journey.add("coin", n3);
        Isekai.xp(serverPlayer, n5);
        if (room.bonus && !room.training) {
            boolean bl2 = Squad.clear(journey);
            Isekai.say(serverPlayer, (String)(bl2 ? "\u00a76\u0110\u1ed3ng h\u00e0nh \u2022 +1 H\u1ea1t sao" : "\u00a7b\u0110\u1ed3ng h\u00e0nh \u2022 " + String.valueOf(journey.read("squadClears").mod(BigInteger.valueOf(3L))) + "/3 l\u01b0\u1ee3t \u0111\u1ee7 \u0111\u1ed9i"));
        }
        if (bl) {
            room.spire.award(serverPlayer, room, journey);
        }
        if (bl) {
            Harbour.gain(serverPlayer, stage.boss ? 3 : 2, room.finishers >= 2, stage.boss && room.eclipse.attuned.contains(Isekai.id((Entity)serverPlayer)));
        }
        if (Spire.variant(stage) > 0) {
            Guild.hit(serverPlayer, 65);
        }
        if (bl) {
            Guild.hit(serverPlayer, 20);
        }
        if (bl && room.seconds - 30 <= 90) {
            Guild.hit(serverPlayer, 43);
        }
        if (bl && stage.boss && room.eclipse.attuned.contains(Isekai.id((Entity)serverPlayer))) {
            Guild.hit(serverPlayer, 42);
        }
        if (bl && stage.red) {
            Guild.hit(serverPlayer, 23);
        }
        if (room.finishers >= 2) {
            Guild.hit(serverPlayer, 22);
        }
        if (stage.boss) {
            Guild.hit(serverPlayer, 21);
            if (bl) {
                Dawn.award(Isekai.data((Player)serverPlayer), stage, serverPlayer);
                Routes.finish(serverPlayer, room);
            } else if (room.training && stage.depth.equals(journey.depth().divide(BigInteger.valueOf(5L)).multiply(BigInteger.valueOf(5L)))) {
                Parcel.practice(Isekai.data((Player)serverPlayer), stage);
            }
        }
        this.leave(serverPlayer);
        TowerKit.afterPractice(serverPlayer, room);
        if (bl) {
            SpiritEvents.clear(serverPlayer, stage);
            Eternal.clear(serverPlayer, room);
            Isekai.set((Player)serverPlayer, "gate", 0);
            if (stage.boss) {
                Isekai.claimTower(serverPlayer, true);
            }
            if (stage.red && Isekai.val((Player)serverPlayer, "floor") >= 30 && Isekai.val((Player)serverPlayer, "secret") == 0) {
                Isekai.set((Player)serverPlayer, "secret", 1);
                Isekai.say(serverPlayer, "\u00a7d\u0110\u00e3 m\u1edf ngh\u1ec1 \u1ea9n K\u1ebb mang \u1ea5n. M\u1edf /hoi \u0111\u1ec3 \u0111\u1ed5i ngh\u1ec1.");
            }
            if (stage.local == 100) {
                Isekai.say(serverPlayer, "\u00a7d\u0110\u00e3 kh\u00e9p ch\u1eb7ng " + Journey.fmt(stage.cycle.add(BigInteger.ONE)) + ". T\u1ea7ng " + Journey.fmt(journey.next()) + " \u0111ang ch\u1edd b\u1ea1n. H\u00e0nh tr\u00ecnh ti\u1ebfp t\u1ee5c.");
            }
            if (Rules.tier(Isekai.val((Player)serverPlayer, "floor")) > Rules.tier(n2)) {
                Isekai.say(serverPlayer, "\u00a7bChuy\u1ec3n ch\u1ee9c \u2022 " + Rules.JOB[Isekai.val((Player)serverPlayer, "job")][Rules.tier(Isekai.val((Player)serverPlayer, "floor"))]);
            }
        }
        Isekai.title(serverPlayer, bl && Rules.rank(Isekai.val((Player)serverPlayer, "floor")) > Rules.rank(n2) ? "Th\u0103ng h\u1ea1ng " + Rules.RANK[Rules.rank(Isekai.val((Player)serverPlayer, "floor"))] : "V\u01b0\u1ee3t t\u1ea7ng " + room.name());
        Isekai.say(serverPlayer, "\u00a7a+" + n3 + " xu \u2022 +" + n5 + " EXP c\u01a1 b\u1ea3n \u2022 \u00a7b+" + n7 + " \u00e1nh sao" + (bl ? "" : " \u2022 Luy\u1ec7n t\u1eadp / h\u1ed7 tr\u1ee3"));
        if (journey.level().compareTo(bigInteger) > 0) {
            Isekai.btn(serverPlayer, "Tinh T\u00fa " + Journey.fmt(journey.level()) + " \u2022 C\u1ed9ng \u0111i\u1ec3m", "sao");
        }
        if (room.training) {
            Isekai.btn(serverPlayer, "Luy\u1ec7n l\u1ea1i", "luyen");
        } else if (stage.risk) {
            Isekai.btn(serverPlayer, "Ti\u1ebfp t\u1ee5c Li\u1ec1u l\u0129nh", "thu");
        } else if (room.solo && Isekai.val((Player)serverPlayer, "quest") < GOALS.length && Isekai.val((Player)serverPlayer, "floor") >= GOALS[Math.max(0, Isekai.val((Player)serverPlayer, "quest"))]) {
            Isekai.btn(serverPlayer, "Nh\u1eadn th\u01b0\u1edfng \u1ee7y th\u00e1c", "nv");
        }
        NoticeWire.victory(serverPlayer, room, bl);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent serverTickEvent) {
        if (serverTickEvent.phase == TickEvent.Phase.START) {
            long l = System.nanoTime();
            this.meter.begin(l);
            if (BenchLog.enabled()) {
                BenchLog.HOST.tickStart = l;
            }
            return;
        }
        try {
            ++this.ticks;
            for (Room serverLevel2 : this.rooms.values()) {
                for (Atlas.Run serverPlayer2 : serverLevel2.spire.runs.values()) {
                    if (serverPlayer2.burst <= 0) continue;
                    --serverPlayer2.burst;
                }
            }
            if (this.ticks % 10L == 0L && this.ticks % 20L != 0L && !this.rooms.isEmpty()) {
                this.sync(serverTickEvent.getServer());
            }
            if (this.ticks % 20L != 0L) {
                return;
            }
            MinecraftServer minecraftServer = serverTickEvent.getServer();
            if (minecraftServer.m_6846_().m_11309_() == 0 && this.rooms.isEmpty()) {
                this.rally.expire(this.ticks);
                return;
            }
            for (Object object : this.lines) {
                if (((Squad)object).empty()) continue;
                this.checkQueue(minecraftServer, (Squad)object);
            }
            this.rally.expire(this.ticks);
            ServerLevel serverLevel = this.rooms.isEmpty() ? null : Isekai.tower(minecraftServer);
            for (ServerPlayer serverPlayer2 : new ArrayList(minecraftServer.m_6846_().m_11314_())) {
                if (!serverPlayer2.m_6084_()) continue;
                if (this.ticks % 100L == 0L && Isekai.val((Player)serverPlayer2, "asc") == 0) {
                    serverPlayer2.getCapability(PlayerLevelProvider.PLAYER_LEVEL).ifPresent(playerLevelData -> {
                        if (playerLevelData.getLevel() >= 500) {
                            Ascension.start(Isekai.book((Player)serverPlayer2), playerLevelData.getXp());
                        }
                    });
                }
                Retreat.second(serverPlayer2, this.ticks);
                SpiritEvents.second(serverPlayer2);
                if (this.ticks % 100L == 0L && Isekai.val((Player)serverPlayer2, "inside") == 0 && Parcel.waiting(Isekai.data((Player)serverPlayer2))) {
                    Isekai.claimTower(serverPlayer2, false);
                }
                if (Isekai.val((Player)serverPlayer2, "emberCd") > 0) {
                    Isekai.add((Player)serverPlayer2, "emberCd", -1);
                }
                if (Isekai.val((Player)serverPlayer2, "novaCd") > 0) {
                    Isekai.add((Player)serverPlayer2, "novaCd", -1);
                }
                if (Isekai.val((Player)serverPlayer2, "cd") > 0) {
                    Isekai.add((Player)serverPlayer2, "cd", -1);
                }
                if (Isekai.val((Player)serverPlayer2, "gate") > 0) {
                    Isekai.add((Player)serverPlayer2, "gate", -1);
                }
                if (this.ticks % 1200L == 0L && Isekai.val((Player)serverPlayer2, "floor") >= 15 && serverPlayer2.m_284548_() == minecraftServer.m_129783_() && Isekai.val((Player)serverPlayer2, "gate") == 0 && new Random().nextInt(6) == 0) {
                    Isekai.set((Player)serverPlayer2, "gate", 90);
                    Isekai.say(serverPlayer2, "\u00a7c\u2726 C\u1ed5ng \u0111\u1ecf xu\u1ea5t hi\u1ec7n trong 90 gi\u00e2y. H\u00e3y m\u1edf t\u1ea7ng k\u1ebf ti\u1ebfp \u0111\u1ec3 nh\u1eadn g\u1ea5p \u0111\u00f4i xu.");
                    Isekai.btn(serverPlayer2, "V\u00e0o c\u1ed5ng \u0111\u1ecf", "vao");
                }
                if (Isekai.val((Player)serverPlayer2, "returnWait") > 0) {
                    Isekai.add((Player)serverPlayer2, "returnWait", -1);
                    continue;
                }
                if (Isekai.val((Player)serverPlayer2, "inside") == 1 && (this.retreat.contains(Isekai.id((Entity)serverPlayer2)) || serverPlayer2.m_284548_() != serverLevel || this.rooms.values().stream().noneMatch(room -> room.party.contains(Isekai.id((Entity)serverPlayer2))))) {
                    Isekai.say(serverPlayer2, "\u00a7e\u0110\u00e3 r\u1eddi th\u1eed th\u00e1ch. Ti\u1ebfn \u0111\u1ed9 tr\u01b0\u1edbc \u0111\u00f3 \u0111\u01b0\u1ee3c gi\u1eef.");
                    this.leave(serverPlayer2);
                    continue;
                }
                if (this.ticks % 100L != 0L) continue;
                switch (Isekai.val((Player)serverPlayer2, "race")) {
                    case 2: {
                        Isekai.fx(serverPlayer2, "speed", 7, 0);
                        break;
                    }
                    case 4: {
                        Isekai.fx(serverPlayer2, "fire_resistance", 7, 0);
                        break;
                    }
                    case 5: {
                        Isekai.fx(serverPlayer2, "jump_boost", 7, 0);
                        break;
                    }
                    case 8: {
                        Isekai.fx(serverPlayer2, "night_vision", 20, 0);
                    }
                }
            }
            if (serverLevel == null) {
                this.sync(minecraftServer);
                return;
            }
            for (Room room2 : new ArrayList<Room>(this.rooms.values())) {
                boolean bl;
                Iterator<UUID> iterator;
                ServerPlayer serverPlayer3;
                Object object;
                object = new ArrayList();
                for (UUID uUID : new ArrayList<UUID>(room2.party)) {
                    serverPlayer3 = minecraftServer.m_6846_().m_11259_(uUID);
                    if (serverPlayer3 == null || !serverPlayer3.m_6084_() || serverPlayer3.m_284548_() != serverLevel) {
                        room2.drop(uUID);
                        continue;
                    }
                    if (serverPlayer3.m_20275_((double)room2.x + 0.5, 80.0, 0.5) > 625.0) {
                        this.leave(serverPlayer3);
                        continue;
                    }
                    ((ArrayList)object).add(serverPlayer3);
                }
                if (((ArrayList)object).isEmpty()) {
                    Isekai.clean(serverLevel, room2);
                    this.rooms.remove(room2.id);
                    continue;
                }
                if (room2.locked && room2.phase == 0 && ((ArrayList)object).size() != room2.required) {
                    iterator = ((ArrayList)object).iterator();
                    while (iterator.hasNext()) {
                        ServerPlayer serverPlayer4 = (ServerPlayer)iterator.next();
                        Isekai.say(serverPlayer4, "\u00a7e\u0110\u1ed9i thi\u1ebfu ng\u01b0\u1eddi tr\u01b0\u1edbc gi\u1edd xu\u1ea5t ph\u00e1t. H\u00e3y t\u1eadp h\u1ee3p l\u1ea1i.");
                        this.leave(serverPlayer4);
                    }
                    continue;
                }
                ++room2.seconds;
                if (room2.seconds > Titan.limit(room2)) {
                    iterator = ((ArrayList)object).iterator();
                    while (iterator.hasNext()) {
                        ServerPlayer serverPlayer5 = (ServerPlayer)iterator.next();
                        Isekai.say(serverPlayer5, "\u00a7eH\u1ebft gi\u1edd.");
                        this.leave(serverPlayer5);
                    }
                    continue;
                }
                if (room2.phase == 0 && room2.seconds < 30) continue;
                boolean bl2 = bl = room2.phase == 0 || room2.dead >= room2.expected;
                if (room2.spire.fell) {
                    room2.spire.gift((List<ServerPlayer>)object);
                }
                if (bl) {
                    if (room2.phase >= room2.plan.waves) {
                        Object object2 = object;
                        Rift.capture(room2, (List<ServerPlayer>)object2);
                        room2.finishers = ((ArrayList)object2).size();
                        room2.bonus = !room2.training && ((ArrayList)object).size() == 5 && object.stream().anyMatch(serverPlayer -> Isekai.book((Player)serverPlayer).next().equals(room.plan.depth));
                        Iterator iterator2 = ((ArrayList)object).iterator();
                        while (iterator2.hasNext()) {
                            serverPlayer3 = (ServerPlayer)iterator2.next();
                            this.win(serverPlayer3, room2);
                        }
                        if (!room2.training && ((ArrayList)object).size() >= 2 && object.stream().allMatch(this::canWait)) {
                            this.rally.make(object.stream().map(Isekai::id).toList(), this.ticks);
                            Iterator iterator3 = ((ArrayList)object).iterator();
                            while (iterator3.hasNext()) {
                                serverPlayer3 = (ServerPlayer)iterator3.next();
                                Isekai.say(serverPlayer3, "\u00a7bH\u1eb9n \u01b0\u1edbc \u2022 C\u00f2n 60 gi\u00e2y \u0111\u1ec3 c\u1ea3 \u0111\u1ed9i ch\u1ecdn t\u1ea7ng th\u01b0\u1eddng k\u1ebf ti\u1ebfp.");
                                Isekai.btn(serverPlayer3, "\u0110i ti\u1ebfp c\u00f9ng \u0111\u1ed9i", "tiep", "Gi\u1ea3i t\u00e1n", "huy");
                            }
                        }
                        Isekai.clean(serverLevel, room2);
                        this.rooms.remove(room2.id);
                        continue;
                    }
                    if (!Isekai.wave(serverLevel, room2)) {
                        Iterator iterator4 = ((ArrayList)object).iterator();
                        while (iterator4.hasNext()) {
                            serverPlayer3 = (ServerPlayer)iterator4.next();
                            Isekai.say(serverPlayer3, "\u00a7eKh\u00f4ng t\u1ea1o \u0111\u01b0\u1ee3c \u0111\u1ee3t qu\u00e1i.");
                            this.leave(serverPlayer3);
                        }
                        continue;
                    }
                }
                room2.spire.tick(serverLevel, room2, (List<ServerPlayer>)object, bl);
                Harbour.tick(room2, (List<ServerPlayer>)object);
                Combat.tick(serverLevel, room2, (List<ServerPlayer>)object);
                Isekai.pulse(serverLevel, room2);
            }
            this.sync(minecraftServer);
        }
        finally {
            long l = System.nanoTime();
            this.meter.end(l);
            if (BenchLog.enabled() && serverTickEvent.getServer().m_6982_() && serverTickEvent.getServer().m_6846_() != null) {
                BenchLog.HOST.tick(l, serverTickEvent.getServer().m_6846_().m_11309_(), l - BenchLog.HOST.tickStart);
            }
        }
    }

    @SubscribeEvent
    public void stop(ServerStoppedEvent serverStoppedEvent) {
        Fast.reset();
        if (BenchLog.enabled()) {
            BenchLog.HOST.reset();
        }
        this.meter.reset();
        for (Squad squad : this.lines) {
            squad.reset();
        }
        this.rally.clear();
        this.arenas.reset();
        HudLink.sent.clear();
        this.rooms.clear();
        this.retreat.clear();
        this.ticks = 0L;
    }

    static {
        FLOOR = Zones.TILES;
        WALL = Zones.TRIM;
        STORY = Zones.extend(STORY);
    }

    static final class Room {
        final int id;
        final int x;
        final Eclipse eclipse = new Eclipse();
        final Stage plan;
        final Spire spire = new Spire();
        final boolean training;
        final Set<UUID> party = new LinkedHashSet<UUID>();
        final Set<UUID> ready = new HashSet<UUID>();
        final Set<UUID> rewarded = new HashSet<UUID>();
        final Map<UUID, Integer> seats = new HashMap<UUID, Integer>();
        int required;
        int finishers;
        final Rally.Bond bond = new Rally.Bond();
        boolean solo;
        boolean locked;
        boolean bonus;
        LivingEntity chief;
        int seconds;
        int phase;
        int expected;
        int dead;
        int clock;

        boolean available() {
            return Squad.open(this.party.size(), this.phase, this.solo, this.locked);
        }

        void drop(UUID uUID) {
            this.spire.runs.remove(uUID);
            this.party.remove(uUID);
            this.ready.remove(uUID);
            this.seats.remove(uUID);
        }

        Room(int n, Stage stage, boolean bl) {
            this.id = n;
            this.x = n * 128;
            this.plan = stage;
            this.training = bl;
        }

        String name() {
            return Journey.fmt(this.plan.depth);
        }
    }
}

