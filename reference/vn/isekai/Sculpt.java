/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.model.geom.ModelPart$Cube
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.core.Direction
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.Entity
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.EntityRenderersEvent$RegisterRenderers
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  org.joml.Quaternionf
 */
package vn.isekai;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import vn.isekai.Menagerie;

@Mod.EventBusSubscriber(modid="isekai", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.MOD)
public final class Sculpt {
    static final int[] dyes = new int[]{6534248, 15505027, 5025500, 13713960, 5850738, 16757794, 5426837, 4490608, 12505050, 10060249, 11297330, 16758328, 7629795, 14341631};
    static final int[] body = new int[]{9185582, 13102330, 14587940, 6834352, 2126952, 3556708};
    static final int[] gem = new int[]{16755762, 4910335, 0xFFF899, 15904511, 10287705, 5504986};
    static final int INK = 1646650;
    static final int MILK = 0xFFF1CC;
    static final int GOLD = 15246905;
    static final int COAL = 3420491;
    static final int[] sides = new int[]{-1, 1};
    static final ResourceLocation cloth = new ResourceLocation("isekai", "textures/entity/brocade.png");

    @SubscribeEvent
    public static void models(EntityRenderersEvent.RegisterRenderers registerRenderers) {
        Menagerie.pets.forEach(entityType -> registerRenderers.registerEntityRenderer(entityType, Shape::new));
        Menagerie.mounts.forEach(entityType -> registerRenderers.registerEntityRenderer(entityType, Shape::new));
        Menagerie.chiefs.forEach(entityType -> registerRenderers.registerEntityRenderer(entityType, Shape::new));
    }

    static final class Shape<T extends Entity>
    extends EntityRenderer<T> {
        static final Map<Integer, ModelPart.Cube> cubes = new HashMap<Integer, ModelPart.Cube>();
        PoseStack s;
        VertexConsumer sink;
        int light;

        Shape(EntityRendererProvider.Context context) {
            super(context);
            this.f_114477_ = 0.36f;
        }

        public ResourceLocation m_5478_(T t) {
            return cloth;
        }

        void box(int n, double d, double d2, double d3, int n2, int n3, int n4) {
            this.box(n, d, d2, d3, n2, n3, n4, 0.0, 0.0, 0.0);
        }

        void box(int n, double d, double d2, double d3, int n2, int n3, int n5, double d4, double d5, double d6) {
            ModelPart.Cube cube = cubes.computeIfAbsent(n2 << 16 | n3 << 8 | n5, n4 -> new ModelPart.Cube(0, 0, (float)(-n2) * 0.5f, (float)(-n3) * 0.5f, (float)(-n5) * 0.5f, (float)n2, (float)n3, (float)n5, 0.0f, 0.0f, 0.0f, false, 128.0f, 128.0f, EnumSet.allOf(Direction.class)));
            this.s.m_85836_();
            this.s.m_85837_(d / 16.0, d2 / 16.0, d3 / 16.0);
            if (d4 != 0.0 || d5 != 0.0 || d6 != 0.0) {
                this.s.m_252781_(new Quaternionf().rotationXYZ((float)d4, (float)d5, (float)d6));
            }
            cube.m_171332_(this.s.m_85850_(), this.sink, n < 0 ? 0xF000F0 : this.light, OverlayTexture.f_118083_, (float)(n >> 16 & 0xFF) / 255.0f, (float)(n >> 8 & 0xFF) / 255.0f, (float)(n & 0xFF) / 255.0f, 1.0f);
            this.s.m_85849_();
        }

        int glow(int n) {
            return n | 0xFF000000;
        }

        void wings(int n, double d, double d2, int n2, double d3) {
            for (int n3 : sides) {
                for (int i = 0; i < 3; ++i) {
                    double d4 = 0.45 + d3 - (double)i * 0.18;
                    this.box(i == 0 ? n : 0xFFF1CC, (double)n3 * (3.0 + Math.cos(d4) * (double)n2 * 0.46), d - (double)i * 1.5 + Math.sin(d4) * (double)n2 * 0.46, d2 - (double)(i * 2), n2 - i * 2, 2, 3, 0.0, 0.0, d4 * (double)n3);
                }
            }
        }

        void horns(int n, int n2, int n3, int n4) {
            for (int n5 : sides) {
                this.box(n, n4 * n5, n2, n3, 2, 7, 2, -0.16, 0.0, -0.38 * (double)n5);
                this.box(n, (n4 + 2) * n5, n2 + 4, n3 - 1, 2, 4, 2, 0.4, 0.0, 0.12 * (double)n5);
                this.box(n, (n4 + 3) * n5, n2 + 2, n3, 4, 1, 1, 0.0, 0.0, 0.3 * (double)n5);
            }
        }

        void familiar(int n, float f) {
            int n2;
            int n3 = dyes[n];
            double d = Math.sin((double)f * 0.25);
            int n4 = n == 6 ? 14613385 : (n2 = n == 11 ? 16767570 : 0xFFF1CC);
            if (n == 2) {
                this.box(n3, 0.0, 4.0, 0.0, 10, 7, 13);
                this.box(0xFFF1CC, 0.0, 1.5, 1.0, 9, 3, 11);
                this.box(n3, 0.0, 5.0 + d, -8.0, 4, 3, 5, 0.16 * d, 0.0, 0.0);
                for (int n5 : sides) {
                    this.box(n3, 4 * n5, 6.0 + d, -11.0, 6, 2, 3, 0.0, 0.3 * (double)n5, 0.22 * (double)n5);
                    this.box(n3, 6 * n5, 3.0, 0.0, 5, 1, 3, 0.0, 0.0, (double)n5 * 0.5 * d);
                    this.box(1646650, n5 * 4, 5.0, 6.6, 1, 2, 1);
                }
                this.box(this.glow(8912127), 0.0, 9.0, 0.0, 1, 4, 1);
                return;
            }
            if (n == 9 || n == 6 || n == 11) {
                this.box(n3, 0.0, 5.0, 0.0, 10, 8, 10);
                this.box(n == 6 ? 10091711 : n2, 0.0, 9.0, 0.0, 8, 2, 8);
                for (int n6 : sides) {
                    this.box(1646650, 2.5 * (double)n6, 5.0, 5.1, 1, 2, 1);
                    this.box(16746857, 3 * n6, 3.5, 5.1, 2, 1, 1);
                }
                if (n == 9) {
                    for (int i = -2; i < 3; ++i) {
                        this.box(i % 2 == 0 ? 14463999 : 8635898, i * 2, -1.0, 0.0, 1, 5 + (i & 1), 1, 0.6 * Math.sin((double)f * 0.11 + (double)i), 0.0, 0.0);
                    }
                }
                if (n == 11) {
                    for (int i = 0; i < 8; ++i) {
                        this.box(this.glow(16762182), Math.cos((double)i * 0.785) * 7.0, 5.0 + Math.sin((double)i * 0.785) * 7.0, 0.0, 3, 2, 3, 0.0, 0.0, (double)i * 0.785 + (double)f * 0.08);
                    }
                }
                if (n == 6) {
                    this.box(5858172, 1.0, 11.0, 0.0, 4, 2, 4);
                    this.box(0x799899, -2.0, 10.6, 1.0, 2, 2, 3);
                }
                return;
            }
            if (n == 5 || n == 7) {
                this.box(n3, 0.0, 4.0, -1.0, 7, 7, 10);
                for (int n7 : new int[]{-4, 0}) {
                    this.box(1646650, 0.0, 4.0, n7, 8, 8, 2);
                }
                if (n == 7) {
                    this.box(this.glow(14679875), 0.0, 4.0, -6.0, 6, 6, 5);
                }
                this.box(n3, 0.0, 4.0, 5.0, 7, 6, 4);
                for (int n7 : sides) {
                    this.box(1646650, 2 * n7, 4.0, 7.0, 2, 3, 1);
                    this.box(1646650, n7 * 2, 8.0, 5.0, 1, 4, 1, 0.0, 0.0, -0.4 * (double)n7);
                }
                this.wings(11267583, 8.0, -1.0, 8, 0.58 * Math.sin((double)f * 0.99));
                return;
            }
            this.box(n3, 0.0, 3.0, 0.0, 7, 6, 9);
            this.box(n2, 0.0, 2.0, 3.0, 6, 4, 5);
            this.box(n3, 0.0, 7.0, 4.0, 9, 8, 7);
            this.box(n2, 0.0, 5.5, 7.5, 5, 3, 2);
            int[] nArray = sides;
            int n8 = nArray.length;
            for (int i = 0; i < n8; ++i) {
                int n9 = nArray[i];
                this.box(1646650, 2.55 * (double)n9, 7.4, 7.6, n == 4 ? 3 : 1, n == 4 ? 4 : 2, 1);
                this.box(this.glow(n == 4 ? 16760154 : 0xFFFFFF), 2.55 * (double)n9, 8.3, 7.82, 1, 1, 1);
                if (n == 4) {
                    this.box(12352850, 4 * n9, 10.0, 4.0, 4, 2, 4, 0.0, 0.0, (double)n9 * 0.45);
                    continue;
                }
                int n10 = n == 0 ? 7 : 4;
                this.box(n3, 3 * n9, 10.0 + (double)n10 * 0.36, 4.0, 3, n10, 2, -0.1, 0.0, (double)(-n9) * (0.24 + 0.07 * d));
                this.box(16755865, 3 * n9, 10.0 + (double)n10 * 0.31, 4.9, 1, n10 - 1, 1, -0.1, 0.0, (double)(-n9) * 0.22);
                for (int n11 : sides) {
                    this.box(n2, n9 * 2, 0.0, (double)n11 * 2.7, 2, 3, 2, 0.2 * d * (double)n9 * (double)n11, 0.0, 0.0);
                }
            }
            this.box(n == 4 ? 15246905 : 1646650, 0.0, 6.0, 8.65, 2, 1, 1);
            if (n == 0) {
                this.box(13170022, 0.0, 12.0, 0.0, 5, 1, 3, 0.2, 0.0, 0.55);
            }
            if (n == 3 || n == 4 || n == 12) {
                this.wings(n == 3 ? 15028274 : n3, 5.0, -1.0, 10, 0.52 * d);
            }
            if (n == 10) {
                this.horns(15246905, 13, 4, 3);
            }
            if (n == 12) {
                this.box(this.glow(15246905), 0.0, 13.0, 6.0, 2, 7, 2, 0.32, 0.0, 0.0);
            }
            int n12 = n == 13 ? 5 : 1;
            for (n8 = 0; n8 < n12; ++n8) {
                double d2 = (double)n8 - (double)(n12 - 1) * 0.5;
                this.box(n3, d2 * 2.0, 5.0, -6.0, 3, 4, 9, 0.65 + 0.16 * d, d2 * 0.45, 0.0);
                this.box(n == 8 ? 3420491 : (n == 13 ? 10381534 : 0xFFF1CC), d2 * 3.7, 8.0 + d, -9.0, 3, 3, 3);
            }
            if (n == 8) {
                for (n8 = -1; n8 <= 1; ++n8) {
                    this.box(6977176, n8 * 2, 10.0, 7.0, 1, 2, 2);
                }
            }
            if (n == 1) {
                this.box(14495823, 0.0, 3.5, 5.0, 8, 2, 3);
            }
        }

        void ride(int n, float f, double d, boolean bl) {
            int n2 = body[n];
            int n3 = gem[n];
            double d2 = Math.sin((double)f * 0.17);
            int n4 = n == 4 ? 17 : (n == 1 ? 15 : 11);
            this.box(n2, 0.0, 12.0, 0.0, n4, 10, 21);
            this.box(3420491, 0.0, 10.0, 0.0, n4 + 1, 6, 9);
            this.box(6764097, 0.0, 17.0, 0.0, 12, 3, 10);
            this.box(15246905, 0.0, 18.0, -5.0, 13, 2, 2);
            this.box(n2, 0.0, n == 3 ? 19.0 : 16.0, 9.0, 8, n == 3 ? 15 : 10, 8, 0.32, 0.0, 0.0);
            int n5 = n == 3 ? 26 : (n == 4 ? 13 : 20);
            this.box(n2, 0.0, n5, 12.0, 10, 8, 9);
            this.box(n == 5 ? 9809614 : 0xFFF1CC, 0.0, n5 - 2, 17.0, 7, 4, 5);
            this.box(1646650, 0.0, n5 - 1, 19.5, 4, 2, 1);
            for (int n6 : sides) {
                this.box(1646650, 4 * n6, n5 + 1, 16.4, 2, 3, 2);
                this.box(this.glow(n3), 4 * n6, n5 + 1, 17.2, 1, 2, 1);
                this.box(15246905, (double)n6 * ((double)n4 * 0.5 + 0.5), 12.0, 0.0, 1, 6, 6);
                this.box(this.glow(n3), (double)n6 * ((double)n4 * 0.5 + 1.0), 12.0, 0.0, 1, 3, 3);
                if (n != 4) {
                    this.box(n2, 4 * n6, n5 + 5, 11.0, 3, n == 5 ? 6 : 3, 3, 0.0, 0.0, -0.3 * (double)n6);
                }
                for (int n7 : sides) {
                    double d3 = (double)(n6 * n7) * d;
                    this.box(n2, (double)(n6 * n4) * 0.37, 6.0, (double)(7 * n7) + 2.0 * d3, n == 1 ? 6 : 4, 10, 5, d3 * 0.55, 0.0, 0.0);
                    this.box(1646650, (double)(n6 * n4) * 0.37, 1.8 + Math.abs(d3), (double)(7 * n7) + 4.0 * d3, 4, 3, 5);
                }
                if (n == 0 || n == 5) {
                    this.box(n == 0 ? n3 : 0xFFF1CC, 5 * n6, n5 - 1, 16.0, 2, 7, 2, -0.35, 0.0, (double)n6 * 0.22);
                }
                if (n == 1) {
                    this.box(6657468, 6 * n6, 16.0, 8.0, 6, 5, 6);
                }
                if (n == 2) {
                    for (int i = 0; i < 4; ++i) {
                        this.box(1646650, 6 * n6, 14.0, 4 * i - 8, 2, 5, 2, 0.4, 0.0, 0.0);
                    }
                }
                if (n != 4) continue;
                this.box(4223029, 7 * n6, 15.0, 0.0, 6, 5, 18);
                this.box(n3, 8 * n6, 18.0, 0.0, 4, 2, 11);
            }
            if (n == 3 || n == 0) {
                this.horns(n == 3 ? 15246905 : 0xFFF1CC, n5 + 6, 10, 4);
            }
            if (n == 0 || n == 5) {
                this.wings(n2, 14.0, -6.0, 17, 0.24 * d2);
            }
            this.box(n2, 2.0 * d2, 11.0, -13.0, 4, 4, 10, -0.28, -d2 * 0.45, 0.0);
            if (bl) {
                this.box(this.glow(n3), 0.0, n5 + 5, 15.0, 4, 4, 2, 0.0, 0.0, 0.785);
                this.horns(15246905, 17, -8, 5);
            }
        }

        void boss(int n, float f, float f2, float f3) {
            int n2 = body[n];
            int n3 = gem[n];
            int n4 = this.glow(n3);
            double d = Math.sin((double)f * 0.16);
            int n5 = n == 1 || n == 4 ? 20 : 14;
            for (int n6 : sides) {
                if (n != 3) {
                    this.box(3420491, 5 * n6, 7.0, 2.0 * d * (double)n6, 6, 13, 7, d * (double)n6 * 0.28, 0.0, 0.0);
                    this.box(n2, 5 * n6, 3.0, 3.0 * d * (double)n6, 7, 5, 9);
                } else {
                    this.box(n2, 5 * n6, 9.0 + d, 0.0, 8, 13, 8, 0.1, 0.0, (double)n6 * 0.25);
                }
                this.box(15246905, 6 * n6, 15.0, 0.0, 7, 4, 11, 0.0, 0.0, 0.18 * (double)n6);
            }
            this.box(1646650, 0.0, 21.0, 0.0, 14, 14, 10);
            this.box(n2, 0.0, 26.0, 0.0, n5, 11, 12);
            for (int n6 : sides) {
                this.box(15246905, n6 * 4, 24.0, 6.2, 10, 2, 2, 0.0, 0.0, 0.45 * (double)n6);
                double d2 = (n6 < 0 ? (double)f3 * 1.3 : 0.0) + 0.12 * d;
                this.box(3420491, 12 * n6, 22.0, 2.0 + d2 * 6.0, 6, 16, 7, -d2, 0.0, 0.12 * (double)n6);
                this.box(n2, 12 * n6, 30.0, 0.0, n == 4 ? 13 : 10, n == 1 ? 11 : 7, 11, 0.0, 0.0, 0.16 * (double)n6);
                this.box(n4, 12 * n6, 30.0, 5.6, 6, 2, 1);
                this.box(n2, 13 * n6, 15.0 + d2 * 5.0, 3.0 + d2 * 11.0, 7, 7, 8, -d2, 0.0, 0.0);
                if (n == 0 || n == 2) {
                    this.box(n3, n6 * 14, 35.0, 1.0, 3, 10, 4, 0.13, 0.0, -0.38 * (double)n6);
                }
                if (n == 1) {
                    for (int i = 0; i < 3; ++i) {
                        this.box(i == 1 ? n3 : 0xFFF1CC, (10 + i * 3) * n6, 34 - i, 0.0, 3, 10 + i * 2, 3, 0.0, 0.0, (double)(-n6) * (0.12 + (double)i * 0.32));
                    }
                }
                if (n != 4) continue;
                this.box(7443524, n6 * 14, 35.0, 1.0, 8, 4, 7, 0.0, 0.0, (double)n6 * 0.54);
            }
            this.box(15246905, 0.0, 24.0, 6.7, 6, 6, 2, 0.0, 0.0, 0.785);
            this.box(n4, 0.0, 24.0, 8.0, 4, 4, 1, 0.0, 0.0, 0.785);
            this.box(3420491, 0.0, 35.0, 0.0, 11, 10, 10);
            this.box(n2, 0.0, 38.0, 0.0, 13, 5, 12);
            for (int n6 : sides) {
                this.box(n4, n6 * 3, 35.0, 5.3, 4, 1, 1, 0.0, 0.0, 0.17 * (double)n6);
                this.box(15246905, n6 * 5, 34.0, 5.0, 2, 8, 2);
            }
            if (n == 0 || n == 4) {
                this.horns(n3, 42, 0, 4);
            }
            if (n == 3 || n == 5) {
                this.wings(n == 5 ? 2731438 : 9796316, 27.0, -5.0, 23, 0.23 * d);
                for (int i = 0; i < 9; ++i) {
                    double d3 = (double)i * Math.PI * 2.0 / 9.0 + (double)f * 0.026;
                    this.box(i % 2 == 0 ? n4 : 15246905, Math.cos(d3) * 11.0, 36.0 + Math.sin(d3) * 11.0, -6.0, 3, 5, 2, 0.0, 0.0, d3);
                }
            }
            if (n == 0 || n == 2 || n == 5) {
                this.box(15246905, -14.0, 17.0f + f3 * 9.0f, 10.0, 10, 2, 3);
                this.box(n4, -14.0, 27.0f + f3 * 9.0f, 10.0, 4, 19, 2);
                this.box(0xFFF1CC, -14.0, 37.0f + f3 * 9.0f, 10.0, 2, 3, 2);
            }
            if (n == 2 || n == 5) {
                for (int i = -2; i <= 2; ++i) {
                    this.box(15246905, (double)i * 2.5, 41.0, 2.0, 2, 6 - Math.abs(i), 4);
                }
            }
            if ((double)f2 < 0.66) {
                for (int i = 0; i < ((double)f2 < 0.31 ? 8 : 4); ++i) {
                    double d4 = (double)f * 0.09 + (double)i * Math.PI / 4.0;
                    this.box(n4, 16.0 * Math.cos(d4), 20.0 + 6.0 * Math.sin(d4 * 2.0), 16.0 * Math.sin(d4), 2, 4, 2, d4, 0.0, d4);
                }
            }
        }

        public void m_7392_(T t, float f, float f2, PoseStack poseStack, MultiBufferSource multiBufferSource, int n) {
            this.s = poseStack;
            this.sink = multiBufferSource.m_6299_(RenderType.m_110458_((ResourceLocation)cloth));
            this.light = n;
            int n2 = Menagerie.kind(t);
            float f3 = (float)((Entity)t).f_19797_ + f2;
            this.s.m_85836_();
            this.s.m_252781_(new Quaternionf().rotationY((float)Math.toRadians(-f)));
            if (t instanceof Menagerie.Wisp) {
                this.s.m_85841_(0.78f, 0.78f, 0.78f);
                this.familiar(n2, f3);
            } else if (t instanceof Menagerie.Rider) {
                this.ride(n2, f3, Math.sin((double)f3 * 0.61) * Math.min(1.0, t.m_20184_().m_165924_() * 5.0), t.m_20151_());
            } else if (t instanceof Menagerie.Warden) {
                Menagerie.Warden warden = (Menagerie.Warden)((Object)t);
                this.boss(n2, f3, warden.m_21223_() / Math.max(1.0f, warden.m_21233_()), (float)Math.sin(Math.PI * (double)warden.m_21324_(f2)));
            }
            this.s.m_85849_();
            this.sink = null;
            this.s = null;
            super.m_7392_(t, f, f2, poseStack, multiBufferSource, n);
        }
    }
}

