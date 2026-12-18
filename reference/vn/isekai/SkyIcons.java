/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.resources.ResourceLocation
 */
package vn.isekai;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

final class SkyIcons {
    static final ResourceLocation ART = ResourceLocation.m_135820_((String)"isekai:textures/gui/sky_icons.png");

    SkyIcons() {
    }

    static void draw(GuiGraphics guiGraphics, int n, int n2, int n3, int n4) {
        RenderSystem.enableBlend();
        guiGraphics.m_280411_(ART, n2, n3, n4, n4, (float)(n % 16) * 16.0f, (float)(n / 16) * 16.0f, 16, 16, 256, 32);
    }

    static int id(String string) {
        if (string.startsWith("ghim") || string.startsWith("xem")) {
            return 21;
        }
        if (string.startsWith("t") && string.matches("t[0-9]+")) {
            return 26;
        }
        if (string.startsWith("n") && string.matches("n[0-9]+")) {
            return 12;
        }
        return switch (string) {
            case "nhanh", "vao", "luyen", "thu", "thap" -> 3;
            case "trangbi" -> 5;
            case "vongthuong" -> 2;
            case "qua" -> 6;
            case "nv", "thuque", "!claim" -> 24;
            case "san", "tiep" -> 16;
            case "ve", "huy", "trove", "!close" -> 17;
            case "nhacua", "datnha", "!home" -> 19;
            case "phuc" -> 31;
            case "pet", "!pet" -> 10;
            case "skill" -> 9;
            case "doi", "hai", "ba", "bon", "nam", "!team" -> 14;
            case "thuhoi", "!letters" -> 18;
            case "shop", "ngoc" -> 7;
            case "sao", "!atlas", "anhtinh" -> 2;
            case "hd", "!tasks", "ngay", "tuan", "thang", "nhiemvu", "!guild" -> 4;
            case "dao", "rung", "song", "!port", "ben" -> 28;
            case "toc", "nghe", "random", "an" -> 12;
            case "menu" -> 19;
            case "!reply" -> 18;
            case "!log" -> 27;
            case "!journal", "hanhtrinh", "album", "truyen" -> 8;
            case "may" -> 29;
            case "top", "cap" -> 26;
            default -> 23;
        };
    }
}

