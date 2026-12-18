/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.StringTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  top.theillusivec4.curios.api.CuriosApi
 *  top.theillusivec4.curios.api.type.capability.ICuriosItemHandler
 *  top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler
 *  top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler
 */
package vn.isekai;

import java.util.Objects;
import java.util.StringJoiner;
import java.util.random.RandomGenerator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import vn.isekai.Economy;
import vn.isekai.Isekai;
import vn.isekai.Journey;
import vn.isekai.NoticeWire;
import vn.isekai.Parcel;
import vn.isekai.Rarity;
import vn.isekai.Relics;
import vn.isekai.Stage;

final class TowerKit {
    static final String BAG = "vtCycle340";
    static final String[] GROUP = new String[]{"Ki\u1ebfm", "V\u0169 kh\u00ed kh\u00e1c", "Cung", "Tr\u01b0\u1ee3ng", "Nh\u1eabn", "D\u00e2y chuy\u1ec1n", "Khi\u00ean", "C\u00e1nh"};
    static final Piece[] ITEMS = new Piece[]{null, new Piece(0, "Tr\u01b0\u1eddng ki\u1ebfm B\u00ecnh Minh", "simplyswords:%s_longsword"), new Piece(0, "Ki\u1ebfm V\u0169 Nguy\u1ec7t", "simplyswords:%s_katana"), new Piece(0, "Ki\u1ebfm L\u01b0u Quang", "simplyswords:%s_rapier"), new Piece(1, "B\u00faa Thi\u00ean Th\u1ea1ch", "simplyswords:%s_greathammer"), new Piece(1, "Th\u01b0\u01a1ng V\u00e2n H\u1ea3i", "simplyswords:%s_spear"), new Piece(1, "L\u01b0\u1ee1i h\u00e1i D\u1ea1 Kh\u00fac", "simplyswords:%s_scythe"), new Piece(2, "Cung Sao B\u0103ng", "minecraft:bow"), new Piece(3, "Tr\u01b0\u1ee3ng S\u01b0\u01a1ng Lam", "irons_spellbooks:ice_staff"), new Piece(3, "Tr\u01b0\u1ee3ng H\u1ed3ng Nguy\u1ec7t", "irons_spellbooks:blood_staff"), new Piece(4, "Nh\u1eabn M\u1ea1ch Sao", "irons_spellbooks:mana_ring"), new Piece(4, "Nh\u1eabn Th\u1eddi V\u0169", "irons_spellbooks:cooldown_ring"), new Piece(5, "D\u00e2y chuy\u1ec1n T\u0129nh T\u00e2m", "irons_spellbooks:concentration_amulet"), new Piece(5, "D\u00e2y chuy\u1ec1n Thi\u00ean S\u01a1n", "irons_spellbooks:heavy_chain_necklace"), new Piece(6, "Khi\u00ean Nh\u1eadt Th\u1ef1c", "minecraft:shield"), new Piece(7, "C\u00e1nh Ng\u00e2n H\u00e0", "minecraft:elytra")};
    static final int[][] POOLS = new int[][]{{1, 2, 3}, {4, 5, 6}, {7}, {8, 9}, {10, 11}, {12, 13}, {14}, {15}};
    static final int ALL = (1 << GROUP.length) - 1;
    static final int[] ATK = new int[]{0, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12};
    static final int[] DEF = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
    static final int[] JEWEL = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
    static final String[] USE = new String[]{"Tay ch\u00ednh", "Tay ch\u00ednh", "Tay ch\u00ednh", "Tay ch\u00ednh", "\u00d4 nh\u1eabn Curios", "\u00d4 d\u00e2y chuy\u1ec1n Curios", "C\u1ea7m tr\u00ean tay", "\u00d4 \u00e1o gi\u00e1p"};
    static final String[] COLOR = new String[]{"#e1e9f5", "#77eba4", "#6cb6ff", "#ce99ff", "#ffac4c", "#ff6979", "#ffe982", "#64f4eb", "#c0acff", "#ffdb99"};
    static final ResourceLocation[][] KEYS = new ResourceLocation[ITEMS.length][3];
    static final EquipmentSlot[] ARMOR;

    TowerKit() {
    }

    static int remaining(CompoundTag compoundTag) {
        int n = compoundTag.m_128451_(BAG) & ALL;
        return n == 0 ? ALL : n;
    }

    static int draw(CompoundTag compoundTag, RandomGenerator randomGenerator) {
        int n;
        int n2;
        int n3 = n2 = TowerKit.remaining(compoundTag);
        for (n = randomGenerator.nextInt(Integer.bitCount(n2)); n > 0; --n) {
            n3 &= n3 - 1;
        }
        n = Integer.numberOfTrailingZeros(n3);
        compoundTag.m_128405_(BAG, n2 & ~(1 << n));
        int[] nArray = POOLS[n];
        return nArray[randomGenerator.nextInt(nArray.length)];
    }

    static boolean valid(int n, int n2) {
        return n > 0 && n < ITEMS.length && n2 >= 1 && n2 <= 10;
    }

    static ResourceLocation key(int n, int n2) {
        return KEYS[n][n2 <= 2 ? 0 : (n2 <= 5 ? 1 : 2)];
    }

    static String json(String string, String string2) {
        return "{\"text\":\"" + string + "\",\"color\":\"" + string2 + "\",\"italic\":false}";
    }

    static void lore(ListTag listTag, String string, String string2) {
        listTag.add((Object)StringTag.m_129297_((String)TowerKit.json(string, string2)));
    }

    static String stat(int n, int n2) {
        return switch (n) {
            case 4 -> "C\u00f4ng +" + JEWEL[n2] + "%";
            case 5 -> "Th\u1ee7 +" + JEWEL[n2] + "%";
            case 6 -> "Th\u1ee7 +" + DEF[n2] + "%";
            case 7 -> "C\u00f4ng +" + JEWEL[n2] + "%  \u00b7  Thay \u00e1o trong b\u1ed9";
            default -> "C\u00f4ng +" + ATK[n2] + "%";
        };
    }

    static ItemStack make(Stage stage, int n, int n2) {
        if (!TowerKit.valid(n, n2)) {
            return ItemStack.f_41583_;
        }
        ResourceLocation resourceLocation = TowerKit.key(n, n2);
        Item item = (Item)BuiltInRegistries.f_257033_.m_7745_(resourceLocation);
        ItemStack itemStack = new ItemStack((ItemLike)item, 1);
        if (itemStack.m_41619_()) {
            return ItemStack.f_41583_;
        }
        CompoundTag compoundTag = itemStack.m_41784_();
        compoundTag.m_128405_("vtGear", n);
        compoundTag.m_128405_("vtGrade", n2);
        String string = Journey.fmt(stage.depth);
        compoundTag.m_128359_("vtFloor", stage.depth.toString());
        if (n2 >= 7 && itemStack.m_41763_()) {
            compoundTag.m_128379_("Unbreakable", true);
        }
        CompoundTag compoundTag2 = itemStack.m_41698_("display");
        Piece piece = ITEMS[n];
        String string2 = COLOR[n2 - 1];
        compoundTag2.m_128359_("Name", TowerKit.json(piece.name, string2));
        ListTag listTag = new ListTag();
        TowerKit.lore(listTag, "\u2726 " + Rarity.NAME[n2 - 1] + "  \u00b7  B\u1eadc " + n2 + "/10", string2);
        TowerKit.lore(listTag, "V\u1ecdng Tinh  /  T\u1ea7ng " + string, "#8facca");
        TowerKit.lore(listTag, USE[piece.group] + "  \u00b7  " + GROUP[piece.group], "#c4d6e8");
        TowerKit.lore(listTag, "Trong th\u00e1p   " + TowerKit.stat(piece.group, n2), "#77e7c9");
        if (piece.group == 6) {
            TowerKit.lore(listTag, "T\u1ea1m ng\u1eebng khi tay ph\u1ee5 b\u1ecb \u1ea9n", "#a6b9cf");
        }
        if (piece.group == 4) {
            TowerKit.lore(listTag, "Ch\u1ec9 t\u00ednh nh\u1eabn th\u00e1p b\u1eadc cao nh\u1ea5t", "#a6b9cf");
        }
        if (piece.group == 7) {
            TowerKit.lore(listTag, "C\u1ea7n c\u00e1nh c\u00f2n bay \u0111\u01b0\u1ee3c \u0111\u1ec3 c\u1ed9ng h\u01b0\u1edfng", "#a6b9cf");
        }
        TowerKit.lore(listTag, "Alt + V  /  Trang b\u1ecb", "#f5cc89");
        compoundTag2.m_128365_("Lore", (Tag)listTag);
        return itemStack;
    }

    static boolean grant(ServerPlayer serverPlayer, Stage stage, int n, int n2) {
        if (Isekai.freeSlots(serverPlayer) < 1) {
            return false;
        }
        ItemStack itemStack = TowerKit.make(stage, n, n2);
        if (itemStack.m_41619_() || !serverPlayer.m_150109_().m_36054_(itemStack)) {
            return false;
        }
        Isekai.say(serverPlayer, "\u00a7b\u2726 Trang b\u1ecb  \u00b7  " + TowerKit.ITEMS[n].name + "  \u00b7  " + Rarity.NAME[n2 - 1] + "  \u00b7  T\u1ea7ng " + Journey.fmt(stage.depth));
        return true;
    }

    static int tier(ItemStack itemStack, int n, int n2) {
        int n3;
        if (itemStack == null || itemStack.m_41619_()) {
            return 0;
        }
        CompoundTag compoundTag = itemStack.m_41783_();
        if (compoundTag == null) {
            return 0;
        }
        int n4 = compoundTag.m_128451_("vtGear");
        if (!TowerKit.valid(n4, n3 = compoundTag.m_128451_("vtGrade"))) {
            return 0;
        }
        int n5 = TowerKit.ITEMS[n4].group;
        if (n5 < n || n5 > n2) {
            return 0;
        }
        if (itemStack.m_41720_() != BuiltInRegistries.f_257033_.m_7745_(TowerKit.key(n4, n3))) {
            return 0;
        }
        if (n5 == 7 && itemStack.m_41773_() >= itemStack.m_41776_() - 1) {
            return 0;
        }
        return n3;
    }

    static int jewel(ServerPlayer serverPlayer, String string, int n) {
        ICuriosItemHandler iCuriosItemHandler = CuriosApi.getCuriosInventory((LivingEntity)serverPlayer).resolve().orElse(null);
        if (iCuriosItemHandler == null) {
            return 0;
        }
        ICurioStacksHandler iCurioStacksHandler = (ICurioStacksHandler)iCuriosItemHandler.getCurios().get(string);
        if (iCurioStacksHandler == null) {
            return 0;
        }
        IDynamicStackHandler iDynamicStackHandler = iCurioStacksHandler.getStacks();
        int n2 = 0;
        for (int i = 0; i < iDynamicStackHandler.getSlots(); ++i) {
            n2 = Math.max(n2, TowerKit.tier(iDynamicStackHandler.getStackInSlot(i), n, n));
        }
        return n2;
    }

    static int count(ServerPlayer serverPlayer, int n) {
        int n2 = 0;
        for (EquipmentSlot equipmentSlot : ARMOR) {
            if ((equipmentSlot != EquipmentSlot.CHEST || n <= 0) && Relics.tier(serverPlayer.m_6844_(equipmentSlot)) <= 0) continue;
            ++n2;
        }
        return n2;
    }

    static int setAttack(int n) {
        return n >= 4 ? 8 : (n >= 2 ? 4 : 0);
    }

    static int setGuard(int n) {
        return n >= 4 ? 6 : 0;
    }

    static int wings(ServerPlayer serverPlayer) {
        return TowerKit.tier(serverPlayer.m_6844_(EquipmentSlot.CHEST), 7, 7);
    }

    static int shield(ServerPlayer serverPlayer) {
        return Math.max(TowerKit.tier(serverPlayer.m_21205_(), 6, 6), TowerKit.tier(serverPlayer.m_21206_(), 6, 6));
    }

    static int weapon(ServerPlayer serverPlayer) {
        return TowerKit.tier(serverPlayer.m_21205_(), 0, 3);
    }

    static double attack(ServerPlayer serverPlayer) {
        int n = TowerKit.wings(serverPlayer);
        return (double)(TowerKit.setAttack(TowerKit.count(serverPlayer, n)) + ATK[TowerKit.weapon(serverPlayer)] + JEWEL[TowerKit.jewel(serverPlayer, "ring", 4)] + JEWEL[n]) / 100.0 + Economy.offense(serverPlayer);
    }

    static double guard(ServerPlayer serverPlayer) {
        return (double)(TowerKit.setGuard(TowerKit.count(serverPlayer, TowerKit.wings(serverPlayer))) + DEF[TowerKit.shield(serverPlayer)] + JEWEL[TowerKit.jewel(serverPlayer, "necklace", 5)]) / 100.0 + Economy.ward(serverPlayer);
    }

    static int take(CompoundTag compoundTag, int n4, Parcel.Give give, ServerPlayer serverPlayer) {
        return Parcel.take(compoundTag, n4, (stage, n, n2, n3) -> n == 5 ? TowerKit.grant(serverPlayer, stage, n2, n3) : give.send(stage, n, n2, n3));
    }

    static void afterPractice(ServerPlayer serverPlayer, Isekai.Room room) {
        if (room.training && Parcel.waiting(Isekai.data((Player)serverPlayer))) {
            Isekai.claimTower(serverPlayer, true);
        }
    }

    static void page(ServerPlayer serverPlayer) {
        CompoundTag compoundTag = Isekai.data((Player)serverPlayer);
        int n = TowerKit.wings(serverPlayer);
        int n2 = TowerKit.count(serverPlayer, n);
        int n3 = TowerKit.weapon(serverPlayer);
        int n4 = TowerKit.shield(serverPlayer);
        int n5 = TowerKit.jewel(serverPlayer, "ring", 4);
        int n6 = TowerKit.jewel(serverPlayer, "necklace", 5);
        NoticeWire.say(serverPlayer, "B\u1ed9 V\u1ecdng Tinh   " + n2 + "/4  \u00b7  " + (n2 == 4 ? "C\u1ed9ng h\u01b0\u1edfng tr\u1ecdn b\u1ed9" : (n2 >= 2 ? "\u0110\u00e3 m\u1edf m\u1ed1c 2" : "Ch\u01b0a c\u1ed9ng h\u01b0\u1edfng")));
        NoticeWire.say(serverPlayer, "Trong th\u00e1p   \u00b7   C\u00f4ng +" + Math.round(TowerKit.attack(serverPlayer) * 100.0) + "%   \u00b7   Th\u1ee7 +" + Math.round(TowerKit.guard(serverPlayer) * 100.0) + "%");
        boolean bl = n4 == 0 && TowerKit.tier(serverPlayer.m_150109_().m_8020_(40), 6, 6) > 0;
        NoticeWire.say(serverPlayer, "V\u0169 kh\u00ed ch\u00ednh +" + ATK[n3] + "% c\u00f4ng   \u00b7   " + (String)(bl ? "Khi\u00ean t\u1ea1m \u1ea9n do b\u1eadn tay" : "Khi\u00ean +" + DEF[n4] + "% th\u1ee7"));
        NoticeWire.say(serverPlayer, "Nh\u1eabn +" + n5 + "% c\u00f4ng   \u00b7   D\u00e2y chuy\u1ec1n +" + n6 + "% th\u1ee7");
        NoticeWire.say(serverPlayer, "C\u00e1nh +" + n + "% c\u00f4ng   \u00b7   B\u1ed9 +" + TowerKit.setAttack(n2) + "% c\u00f4ng, +" + TowerKit.setGuard(n2) + "% th\u1ee7");
        if (Parcel.waiting(compoundTag)) {
            NoticeWire.buttons(serverPlayer, new String[]{"Nh\u1eadn \u0111\u1ed3 th\u00e1p \u0111ang gi\u1eef", "qua"});
        }
        NoticeWire.buttons(serverPlayer, new String[]{"Xem v\u00f2ng th\u01b0\u1edfng v\u00e0 c\u00e1ch gh\u00e9p b\u1ed9", "vongthuong"});
    }

    static void guide(ServerPlayer serverPlayer) {
        int n = TowerKit.remaining(Isekai.data((Player)serverPlayer));
        StringJoiner stringJoiner = new StringJoiner(", ");
        for (int i = 0; i < GROUP.length; ++i) {
            if ((n & 1 << i) == 0) continue;
            stringJoiner.add(GROUP[i]);
        }
        NoticeWire.say(serverPlayer, "V\u00f2ng 8 l\u01b0\u1ee3t    \u00b7    C\u00f2n " + Integer.bitCount(n) + " nh\u00f3m");
        NoticeWire.say(serverPlayer, stringJoiner.toString());
        NoticeWire.say(serverPlayer, "Boss m\u1edbi v\u00e0 luy\u1ec7n boss cho gi\u00e1p v\u00e0 m\u1ed9t m\u00f3n ng\u1eabu nhi\u00ean. T\u1ea7ng cao t\u0103ng ph\u1ea9m ch\u1ea5t. Boss m\u1edbi c\u00f3 th\u1ec3 t\u1eb7ng th\u00eam m\u1ed9t g\u00f3i.");
        NoticeWire.say(serverPlayer, "M\u1eb7c 2 m\u00f3n gi\u00e1p th\u00e1p t\u0103ng 4% c\u00f4ng. \u0110\u1ee7 4 m\u00f3n \u0111\u01b0\u1ee3c t\u1ed5ng 8% c\u00f4ng v\u00e0 6% th\u1ee7.");
        NoticeWire.say(serverPlayer, "C\u00e1nh Ng\u00e2n H\u00e0 thay \u00f4 \u00e1o. Nh\u1eabn v\u00e0 d\u00e2y chuy\u1ec1n \u0111eo \u1edf Curios. M\u1ed7i \u00f4 t\u00ednh b\u1eadc cao nh\u1ea5t.");
        NoticeWire.say(serverPlayer, "Ch\u1ec9 s\u1ed1 \u1edf \u0111\u00e2y l\u00e0 ph\u1ea7n c\u1ed9ng th\u00eam trong th\u00e1p. Gi\u00e1p v\u00e0 hi\u1ec7u \u1ee9ng g\u1ed1c c\u1ee7a m\u00f3n \u0111\u1ed3 t\u00ednh ri\u00eang.");
        NoticeWire.buttons(serverPlayer, new String[]{"Trang b\u1ecb \u0111ang d\u00f9ng", "trangbi"});
    }

    static {
        String[] stringArray = new String[]{"iron", "diamond", "netherite"};
        for (int i = 1; i < ITEMS.length; ++i) {
            for (int j = 0; j < 3; ++j) {
                TowerKit.KEYS[i][j] = Objects.requireNonNull(ResourceLocation.m_135820_((String)TowerKit.ITEMS[i].id.replace("%s", stringArray[j])));
            }
        }
        ARMOR = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    }

    record Piece(int group, String name, String id) {
    }
}

