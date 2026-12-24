package com.brilliantmod.client;

import com.brilliantmod.BrilliantMod;
import com.brilliantmod.Extras;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Vanilla-like square frame, purple pixels on the sides for the Brilliant one. */
@Mod.EventBusSubscriber(modid = BrilliantMod.ID, value = Dist.CLIENT)
public final class ScopeOverlay {
    private static final ResourceLocation SCOPE = new ResourceLocation(BrilliantMod.ID, "textures/misc/scope.png");
    private static final ResourceLocation SPARKS = new ResourceLocation(BrilliantMod.ID, "textures/misc/scope_sparks.png");
    private static float scale = 0.5F;

    @SubscribeEvent
    public static void draw(RenderGameOverlayEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        ClientPlayerEntity p = mc.player;
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        if (p == null || !mc.options.getCameraType().isFirstPerson() || !p.isUsingItem()
                || p.getUseItem().getItem() != Extras.SPYGLASS.get() && p.getUseItem().getItem() != Extras.PLAIN_SPYGLASS.get()) {
            scale = 0.5F;
            return;
        }
        MatrixStack m = event.getMatrixStack();
        int w = event.getWindow().getGuiScaledWidth();
        int h = event.getWindow().getGuiScaledHeight();
        scale += (1.125F - scale) * Math.min(1.0F, 0.5F * mc.getDeltaFrameTime());
        int s = (int) (Math.min(w, h) * scale);
        int x = (w - s) / 2;
        int y = (h - s) / 2;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableAlphaTest();
        mc.getTextureManager().bind(SCOPE);
        AbstractGui.blit(m, x, y, s, s, 0, 0, 128, 128, 128, 128);
        if (p.getUseItem().getItem() == Extras.SPYGLASS.get()) {
            mc.getTextureManager().bind(SPARKS);
            AbstractGui.blit(m, x, y, s, s, 0, 0, 64, 64, 64, 64);
        }
        RenderSystem.enableAlphaTest();
        mc.getTextureManager().bind(AbstractGui.GUI_ICONS_LOCATION); // the rest of the HUD expects it
        AbstractGui.fill(m, 0, 0, w, y, 0xFF000000);
        AbstractGui.fill(m, 0, y + s, w, h, 0xFF000000);
        AbstractGui.fill(m, 0, y, x, y + s, 0xFF000000);
        AbstractGui.fill(m, x + s, y, w, y + s, 0xFF000000);
    }
}
