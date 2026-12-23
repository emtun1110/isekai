package net.minecraft.client;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
/** Isolated command/connection fixture for client shop lifecycle. */
public final class Minecraft {
 private static final Minecraft INSTANCE=new Minecraft();
 public Screen f_91080_;
 public Font f_91062_;
 public ClientPacketListener connection=new ClientPacketListener();
 public static Minecraft m_91087_(){return INSTANCE;}
 public ClientPacketListener m_91403_(){return connection;}
 public void m_91152_(Screen s){f_91080_=s;}
}
