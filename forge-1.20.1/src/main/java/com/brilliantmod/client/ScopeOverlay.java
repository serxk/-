package com.brilliantmod.client;

import com.brilliantmod.BrilliantMod;
import com.brilliantmod.Extras;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Vanilla-like square frame, purple pixels on the sides for the Brilliant one. */
@Mod.EventBusSubscriber(modid = BrilliantMod.ID, value = Dist.CLIENT)
public final class ScopeOverlay {
    private static final ResourceLocation SCOPE = new ResourceLocation("textures/misc/spyglass_scope.png");
    private static final ResourceLocation SPARKS = new ResourceLocation(BrilliantMod.ID, "textures/misc/scope_sparks.png");
    private static float scale = 0.5F;

    @SubscribeEvent
    public static void draw(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || !mc.options.getCameraType().isFirstPerson() || !p.isUsingItem()
                || p.getUseItem().getItem() != Extras.SPYGLASS.get()) {
            scale = 0.5F;
            return;
        }
        GuiGraphics g = event.getGuiGraphics();
        int w = event.getWindow().getGuiScaledWidth();
        int h = event.getWindow().getGuiScaledHeight();
        scale += (1.125F - scale) * Math.min(1.0F, 0.5F * mc.getDeltaFrameTime());
        int s = (int) (Math.min(w, h) * scale);
        int x = (w - s) / 2;
        int y = (h - s) / 2;
        RenderSystem.enableBlend();
        g.blit(SCOPE, x, y, s, s, 0, 0, 256, 256, 256, 256);
        g.blit(SPARKS, x, y, s, s, 0, 0, 64, 64, 64, 64);
        g.fill(0, 0, w, y, 0xFF000000);
        g.fill(0, y + s, w, h, 0xFF000000);
        g.fill(0, y, x, y + s, 0xFF000000);
        g.fill(x + s, y, w, y + s, 0xFF000000);
    }
}
