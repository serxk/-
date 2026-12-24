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

/** Round spyglass frame with a purple glow. */
@Mod.EventBusSubscriber(modid = BrilliantMod.ID, value = Dist.CLIENT)
public final class ScopeOverlay {
    private static final ResourceLocation SCOPE = new ResourceLocation(BrilliantMod.ID, "textures/misc/brilliant_scope.png");

    @SubscribeEvent
    public static void draw(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || !mc.options.getCameraType().isFirstPerson() || !p.isUsingItem()
                || p.getUseItem().getItem() != Extras.SPYGLASS.get()) {
            return;
        }
        GuiGraphics g = event.getGuiGraphics();
        int w = event.getWindow().getGuiScaledWidth();
        int h = event.getWindow().getGuiScaledHeight();
        int s = Math.min(w, h);
        int x = (w - s) / 2;
        int y = (h - s) / 2;
        RenderSystem.enableBlend();
        g.blit(SCOPE, x, y, s, s, 0, 0, 256, 256, 256, 256);
        g.fill(0, 0, w, y, 0xFF000000);
        g.fill(0, y + s, w, h, 0xFF000000);
        g.fill(0, y, x, y + s, 0xFF000000);
        g.fill(x + s, y, w, y + s, 0xFF000000);
    }
}
