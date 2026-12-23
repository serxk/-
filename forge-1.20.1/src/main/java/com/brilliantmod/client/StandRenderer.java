package com.brilliantmod.client;

import com.brilliantmod.BrilliantMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.ArmorStandArmorModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.decoration.ArmorStand;

/** Vanilla armor stand model and texture plus a glowing crack overlay. */
public class StandRenderer extends ArmorStandRenderer {
    private static final ResourceLocation CRACKS = new ResourceLocation(BrilliantMod.ID, "textures/entity/stand_cracks.png");

    public StandRenderer(EntityRendererProvider.Context context) {
        super(context);
        addLayer(new RenderLayer<ArmorStand, ArmorStandArmorModel>(this) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buffers, int light, ArmorStand stand, float limbSwing,
                    float limbAmount, float partialTick, float age, float headYaw, float headPitch) {
                if (!stand.isInvisible()) {
                    VertexConsumer out = buffers.getBuffer(RenderType.eyes(CRACKS));
                    getParentModel().renderToBuffer(pose, out, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
                }
            }
        });
    }
}
