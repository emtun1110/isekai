package vn.isekai;

import java.util.ArrayList;
import net.minecraft.server.level.ServerPlayer;

final class Capacity {
    // Same slot policy as Shop14.trade, including both portal extras.
    static boolean fits(Catalog.Goods goods, int lots, int free) {
        if (free <= 0) return false;
        var stacks = new ArrayList<net.minecraft.world.item.ItemStack>();
        if (!Shop14.store(stacks, goods.key(), goods.count() * lots)) return false;
        if (goods.id() == 5 &&
            (!Shop14.store(stacks, "dimdungeons:block_gilded_portal", 2 * lots) ||
             !Shop14.store(stacks, "minecraft:stone_bricks", 9 * lots))) return false;
        return stacks.size() <= free;
    }

    static void buttons(ServerPlayer player, String[] pairs, Catalog.Goods goods) {
        int free = Isekai.freeSlots(player);
        var allowed = new ArrayList<String>();
        for (int i = 0; i < pairs.length; i += 2) {
            String action = pairs[i+1];
            int lots = Integer.parseInt(action.substring(action.lastIndexOf('_') + 1));
            if (fits(goods, lots, free)) {
                allowed.add(pairs[i]);
                allowed.add(action);
            }
        }
        if (allowed.isEmpty()) {
            Realm.msg(player, "Không đủ chỗ hoặc thiếu vật phẩm. Túi chính còn " + free + " ô trống.");
        } else {
            Isekai.btn(player, allowed.toArray(new String[0]));
        }
    }
}
