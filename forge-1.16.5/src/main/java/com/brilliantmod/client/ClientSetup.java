package com.brilliantmod.client;

import com.brilliantmod.BrilliantMod;
import com.brilliantmod.Extras;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BrilliantMod.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    @SubscribeEvent
    public static void renderers(FMLClientSetupEvent event) {
        RenderingRegistry.registerEntityRenderingHandler(Extras.STAND.get(), StandRenderer::new);
    }
}
