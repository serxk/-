package com.brilliantmod.client;

import com.brilliantmod.BrilliantMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.ArmorStandArmorModel;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.item.ArmorStandEntity;

/** Vanilla armor stand model and texture plus a glowing crack overlay. */
public class StandRenderer extends ArmorStandRenderer {
    private static final ResourceLocation CRACKS = new ResourceLocation(BrilliantMod.ID, "textures/entity/stand_cracks.png");

    public StandRenderer(EntityRendererManager manager) {
        super(manager);
        addLayer(new LayerRenderer<ArmorStandEntity, ArmorStandArmorModel>(this) {
            @Override
            public void render(MatrixStack pose, IRenderTypeBuffer buffers, int light, ArmorStandEntity stand, float limbSwing,
                    float limbAmount, float partialTick, float age, float headYaw, float headPitch) {
                if (!stand.isInvisible()) {
                    IVertexBuilder out = buffers.getBuffer(RenderType.eyes(CRACKS));
                    getParentModel().renderToBuffer(pose, out, 15728640, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
                }
            }
        });
    }
}
