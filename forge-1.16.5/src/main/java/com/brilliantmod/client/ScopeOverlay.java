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

/** Round spyglass frame, purple for the Brilliant one. */
@Mod.EventBusSubscriber(modid = BrilliantMod.ID, value = Dist.CLIENT)
public final class ScopeOverlay {
    private static final ResourceLocation SCOPE = new ResourceLocation(BrilliantMod.ID, "textures/misc/brilliant_scope.png");

    private static final ResourceLocation PLAIN = new ResourceLocation(BrilliantMod.ID, "textures/misc/scope.png");

    @SubscribeEvent
    public static void draw(RenderGameOverlayEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        ClientPlayerEntity p = mc.player;
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || p == null || !mc.options.getCameraType().isFirstPerson() || !p.isUsingItem()
                || p.getUseItem().getItem() != Extras.SPYGLASS.get() && p.getUseItem().getItem() != Extras.PLAIN_SPYGLASS.get()) {
            return;
        }
        MatrixStack m = event.getMatrixStack();
        int w = event.getWindow().getGuiScaledWidth();
        int h = event.getWindow().getGuiScaledHeight();
        int s = Math.min(w, h);
        int x = (w - s) / 2;
        int y = (h - s) / 2;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        mc.getTextureManager().bind(p.getUseItem().getItem() == Extras.SPYGLASS.get() ? SCOPE : PLAIN);
        AbstractGui.blit(m, x, y, s, s, 0, 0, 256, 256, 256, 256);
        mc.getTextureManager().bind(AbstractGui.GUI_ICONS_LOCATION); // the rest of the HUD expects it
        AbstractGui.fill(m, 0, 0, w, y, 0xFF000000);
        AbstractGui.fill(m, 0, y + s, w, h, 0xFF000000);
        AbstractGui.fill(m, 0, y, x, y + s, 0xFF000000);
        AbstractGui.fill(m, x + s, y, w, y + s, 0xFF000000);
    }
}
