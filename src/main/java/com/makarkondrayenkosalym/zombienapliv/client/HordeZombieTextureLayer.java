package com.makarkondrayenkosalym.zombienapliv.client;

import com.makarkondrayenkosalym.zombienapliv.ZombieNapliv;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.InputStream;
import java.util.Locale;
import java.util.Optional;

/**
 * Small, vanilla-faithful color variants for selected horde zombies.
 *
 * The original 1.20.1 zombie texture is copied at runtime and only green skin
 * pixels are recolored. Clothes, face layout, UVs and the vanilla model remain
 * unchanged. This avoids shipping a hand-redrawn or mismatched skin atlas.
 */
@Mod.EventBusSubscriber(
        modid = ZombieNapliv.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class HordeZombieTextureLayer extends RenderLayer<Zombie, ZombieModel<Zombie>> {
    private static final ResourceLocation VANILLA_ZOMBIE =
            new ResourceLocation("minecraft", "textures/entity/zombie/zombie.png");
    private static final ResourceLocation CADAVER_TEXTURE =
            new ResourceLocation(ZombieNapliv.MOD_ID, "entity/zombie/cadaver");
    private static final ResourceLocation FROST_TEXTURE =
            new ResourceLocation(ZombieNapliv.MOD_ID, "entity/zombie/frost");
    private static final ResourceLocation BERSERKER_TEXTURE =
            new ResourceLocation(ZombieNapliv.MOD_ID, "entity/zombie/berserker");
    private static final ResourceLocation SHADOW_TEXTURE =
            new ResourceLocation(ZombieNapliv.MOD_ID, "entity/zombie/shadow");
    private static final ResourceLocation PLAGUE_TEXTURE =
            new ResourceLocation(ZombieNapliv.MOD_ID, "entity/zombie/plague");
    private static final org.slf4j.Logger LOGGER =
            org.slf4j.LoggerFactory.getLogger("Zombie Napliv texture variants");
    private static boolean texturesReady;

    private HordeZombieTextureLayer(RenderLayerParent<Zombie, ZombieModel<Zombie>> parent) {
        super(parent);
    }

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public static void addLayer(EntityRenderersEvent.AddLayers event) {
        Object candidate = event.getRenderer(EntityType.ZOMBIE);
        if (!(candidate instanceof LivingEntityRenderer<?, ?> rawRenderer)) {
            return;
        }

        LivingEntityRenderer<Zombie, ZombieModel<Zombie>> renderer =
                (LivingEntityRenderer<Zombie, ZombieModel<Zombie>>) rawRenderer;
        renderer.addLayer(new HordeZombieTextureLayer(renderer));
        if (!texturesReady) {
            texturesReady = registerTextures();
        }
    }

    private static boolean registerTextures() {
        Minecraft minecraft = Minecraft.getInstance();
        Optional<Resource> resource = minecraft.getResourceManager().getResource(VANILLA_ZOMBIE);
        if (resource.isEmpty()) {
            return false;
        }

        try (InputStream input = resource.get().open();
             NativeImage original = NativeImage.read(input)) {
            minecraft.getTextureManager().register(CADAVER_TEXTURE,
                    new DynamicTexture(recolorSkin(original, 0.88F, 0.94F, 0.78F, true)));
            minecraft.getTextureManager().register(FROST_TEXTURE,
                    new DynamicTexture(recolorSkin(original, 0.78F, 1.04F, 1.20F, false)));
            minecraft.getTextureManager().register(BERSERKER_TEXTURE,
                    new DynamicTexture(recolorSkin(original, 1.12F, 0.82F, 0.78F, true)));
            minecraft.getTextureManager().register(SHADOW_TEXTURE,
                    new DynamicTexture(recolorSkin(original, 0.72F, 0.78F, 0.72F, false)));
            minecraft.getTextureManager().register(PLAGUE_TEXTURE,
                    new DynamicTexture(recolorSkin(original, 1.12F, 1.08F, 0.62F, true)));
            return true;
        } catch (Exception exception) {
            LOGGER.error("Could not prepare Zombie Napliv variant textures", exception);
            return false;
        }
    }

    private static NativeImage recolorSkin(NativeImage source, float redMul, float greenMul,
                                             float blueMul, boolean addMottling) {
        NativeImage result = new NativeImage(source.getWidth(), source.getHeight(), false);
        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                int color = source.getPixelRGBA(x, y);
                int red = color & 0xFF;
                int green = (color >>> 8) & 0xFF;
                int blue = (color >>> 16) & 0xFF;
                int alpha = color & 0xFF000000;

                // Vanilla zombie skin is the green range. Blue shirt and purple
                // trousers deliberately remain untouched.
                boolean skin = green > red + 8 && green > blue + 5
                        && green >= 38 && green <= 178;
                if (skin) {
                    float mottling = addMottling && ((x * 13 + y * 7) % 29 == 0) ? 0.82F : 1.0F;
                    red = clamp((int) (red * redMul * mottling));
                    green = clamp((int) (green * greenMul * mottling));
                    blue = clamp((int) (blue * blueMul * mottling));
                    color = alpha | (blue << 16) | (green << 8) | red;
                }
                result.setPixelRGBA(x, y, color);
            }
        }
        return result;
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private static ResourceLocation textureFor(Zombie zombie) {
        if (!zombie.hasCustomName()) {
            return null;
        }
        String name = zombie.getCustomName().getString().toLowerCase(Locale.ROOT);
        if (name.contains("кадавр")) return CADAVER_TEXTURE;
        if (name.contains("морозник")) return FROST_TEXTURE;
        if (name.contains("берсерк")) return BERSERKER_TEXTURE;
        if (name.contains("теневой")) return SHADOW_TEXTURE;
        if (name.contains("чумной")) return PLAGUE_TEXTURE;
        return null;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       Zombie zombie, float limbSwing, float limbSwingAmount, float partialTick,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        ResourceLocation texture = textureFor(zombie);
        if (texture == null || !texturesReady) {
            return;
        }
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        getParentModel().renderToBuffer(poseStack, consumer, packedLight,
                OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
