/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.Commands
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.Connection
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.event.RegisterCommandsEvent
 *  net.minecraftforge.event.entity.player.PlayerNegotiationEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerNegotiationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Isekai;
import vn.isekai.Realm;

@Mod.EventBusSubscriber(modid="isekai")
public final class Friends {
    static String wallet(ServerPlayer serverPlayer) {
        CompoundTag compoundTag = Isekai.data((Player)serverPlayer);
        CompoundTag compoundTag2 = compoundTag.m_128469_("maydao100");
        CompoundTag compoundTag3 = compoundTag.m_128469_("vanbao14");
        return "\u00a76V\u00ed t\u00e0i s\u1ea3n \u00a77\u2022 \u00a7f" + String.valueOf(Isekai.book((Player)serverPlayer).coin()) + " xu h\u1ed9i\n\u00a7bT\u00e2n C\u1ea3ng \u00a7f" + Realm.get(compoundTag2, "coin") + " xu \u2022 " + Realm.get(compoundTag2, "petal") + " c\u00e1nh \u0111\u00e0o\n\u00a7aV\u00e9 th\u01b0\u1eddng \u00a7f" + Realm.get(compoundTag3, "ticket") + "   \u00a7eV\u00e9 cao c\u1ea5p \u00a7f" + Realm.get(compoundTag3, "gold") + "\n\u00a77Xu h\u1ed9i v\u00e0 xu T\u00e2n C\u1ea3ng d\u00f9ng ri\u00eang.";
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent registerCommandsEvent) {
        registerCommandsEvent.getDispatcher().register((LiteralArgumentBuilder)Commands.m_82127_((String)"vi").executes(commandContext -> {
            CommandSourceStack commandSourceStack = (CommandSourceStack)commandContext.getSource();
            commandSourceStack.m_81375_().m_213846_((Component)Component.m_237113_((String)Friends.wallet(commandSourceStack.m_81375_())));
            return 1;
        }));
    }

    static boolean allowed(String string, SocketAddress socketAddress, Path path) {
        InetSocketAddress inetSocketAddress;
        if (!(socketAddress instanceof InetSocketAddress) || (inetSocketAddress = (InetSocketAddress)socketAddress).getAddress() == null) {
            return false;
        }
        try {
            Properties properties = new Properties();
            Throwable throwable = null;
            Object var6_7 = null;
            try (InputStream inputStream = Files.newInputStream(path, new OpenOption[0]);){
                properties.load(inputStream);
            }
            catch (Throwable throwable2) {
                if (throwable == null) {
                    throwable = throwable2;
                } else if (throwable != throwable2) {
                    throwable.addSuppressed(throwable2);
                }
                throw throwable;
            }
            return string != null && string.matches("[a-zA-Z0-9_]{1,16}") && inetSocketAddress.getAddress().getHostAddress().equals(properties.getProperty(string));
        }
        catch (Exception exception) {
            return false;
        }
    }

    @SubscribeEvent
    public static void negotiate(PlayerNegotiationEvent playerNegotiationEvent) {
        if (!Boolean.getBoolean("isekai.team") && !Files.exists(Path.of("friends.properties", new String[0]), new LinkOption[0])) {
            return;
        }
        Connection connection = playerNegotiationEvent.getConnection();
        if (playerNegotiationEvent.getProfile() == null || !Friends.allowed(playerNegotiationEvent.getProfile().getName(), connection.m_129523_(), Path.of("friends.properties", new String[0]))) {
            connection.m_129507_((Component)Component.m_237113_((String)"T\u00ean ho\u1eb7c m\u00e1y ch\u01b0a c\u00f3 trong danh s\u00e1ch nh\u00f3m."));
        }
    }
}

