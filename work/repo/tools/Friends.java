package vn.isekai;

import java.net.*;
import java.nio.file.*;
import java.util.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerNegotiationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.commands.Commands;

@Mod.EventBusSubscriber(modid="isekai")
public final class Friends {
    static String wallet(ServerPlayer p) {
        var data=Isekai.data(p);
        var port=data.m_128469_("maydao100");
        var bag=data.m_128469_("vanbao14");
        return "§6Ví tài sản §7• §f"+Isekai.book(p).coin()+" xu hội\n§bTân Cảng §f"+Realm.get(port,"coin")+" xu • "+Realm.get(port,"petal")+" cánh đào\n§aVé thường §f"+Realm.get(bag,"ticket")+"   §eVé cao cấp §f"+Realm.get(bag,"gold")+"\n§7Xu hội và xu Tân Cảng dùng riêng.";
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.m_82127_("vi").executes(ctx->{
            var source=ctx.getSource();
            source.m_81375_().m_213846_(Component.m_237113_(wallet(source.m_81375_())));
            return 1;
        }));
    }
    static boolean allowed(String user,SocketAddress addr,Path file) {
        if(!(addr instanceof InetSocketAddress socket) || socket.getAddress()==null)return false;
        try {
            Properties p=new Properties();
            try(var in=Files.newInputStream(file)){p.load(in);}
            return user!=null && user.matches("[a-zA-Z0-9_]{1,16}") && socket.getAddress().getHostAddress().equals(p.getProperty(user));
        }catch(Exception ex){return false;}
    }
    @SubscribeEvent public static void negotiate(PlayerNegotiationEvent event) {
        if(!Boolean.getBoolean("isekai.team") && !Files.exists(Path.of("friends.properties")))return;
        var conn=event.getConnection();
        if(event.getProfile()==null || !allowed(event.getProfile().getName(),conn.m_129523_(),Path.of("friends.properties")))
            conn.m_129507_(Component.m_237113_("Tên hoặc máy chưa có trong danh sách nhóm."));
    }
}
