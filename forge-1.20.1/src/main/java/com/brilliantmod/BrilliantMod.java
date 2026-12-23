package com.brilliantmod;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(BrilliantMod.ID)
public class BrilliantMod {
    public static final String ID = "brilliantmod";

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);

    public static final RegistryObject<Item> BRILLIANT = ITEMS.register("brilliant",
            () -> new Item(new Item.Properties()) {
                @Override
                public int getMaxStackSize(ItemStack stack) {
                    return Config.maxStack();
                }
            });
    public static final RegistryObject<Item> HALF = ITEMS.register("brilliant_half",
            () -> new Item(new Item.Properties()));

    public BrilliantMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        Extras.register(bus);
        bus.addListener(this::fillTab);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        MinecraftForge.EVENT_BUS.register(new Trades());
    }

    private void fillTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(BRILLIANT);
            event.accept(HALF);
        }
    }
}
