/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Properties;
import vn.isekai.ClientHud;
import vn.isekai.HudLink;

final class HudPrefs {
    static int size = 1;

    HudPrefs() {
    }

    static boolean islandCaption(HudLink.Frame frame) {
        return frame.island() && frame.goal() < 4;
    }

    static Path file() {
        return Path.of("config", "isekai-hud.properties");
    }

    static int value(Properties properties, String string, int n) {
        try {
            int n2 = Integer.parseInt(properties.getProperty(string));
            return n2 >= 0 && n2 <= 2 ? n2 : n;
        }
        catch (NumberFormatException numberFormatException) {
            return n;
        }
    }

    static void load() {
        Properties properties = new Properties();
        try (InputStream inputStream = Files.newInputStream(HudPrefs.file(), new OpenOption[0]);){
            properties.load(inputStream);
        }
        catch (IOException | RuntimeException exception) {
            properties.clear();
        }
        ClientHud.right = !"left".equals(properties.getProperty("side"));
        ClientHud.mode = HudPrefs.value(properties, "mode", 0);
        ClientHud.story = "true".equals(properties.getProperty("story"));
        size = HudPrefs.value(properties, "size", 1);
    }

    static String cycle() {
        size = (size + 1) % 3;
        if (ClientHud.mode == 2) {
            ClientHud.mode = 1;
        }
        return (new String[]{"HUD nh\u1ecf", "HUD v\u1eeba", "HUD l\u1edbn"})[size];
    }

    static String save(String string) {
        Path path = null;
        try {
            Path path2 = HudPrefs.file();
            Files.createDirectories(path2.getParent(), new FileAttribute[0]);
            path = Files.createTempFile(path2.getParent(), "isekai-hud-", ".tmp", new FileAttribute[0]);
            Properties properties = new Properties();
            properties.setProperty("side", ClientHud.right ? "right" : "left");
            properties.setProperty("mode", Integer.toString(ClientHud.mode));
            properties.setProperty("size", Integer.toString(size));
            properties.setProperty("story", Boolean.toString(ClientHud.story));
            try (OutputStream outputStream = Files.newOutputStream(path, new OpenOption[0]);){
                properties.store(outputStream, "ISEKAI HUD | Alt+H, Alt+K, Alt+J, Alt+L");
            }
            try {
                Files.move(path, path2, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
                Files.move(path, path2, StandardCopyOption.REPLACE_EXISTING);
            }
            return string;
        }
        catch (IOException | RuntimeException exception) {
            if (path != null) {
                try {
                    Files.deleteIfExists(path);
                }
                catch (IOException | RuntimeException exception2) {
                    // empty catch block
                }
            }
            return string + " (ch\u01b0a l\u01b0u)";
        }
    }
}

