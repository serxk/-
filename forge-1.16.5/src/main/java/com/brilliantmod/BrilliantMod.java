package com.brilliantmod;

import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

@Mod(BrilliantMod.ID)
public class BrilliantMod {
    public static final String ID = "brilliantmod";

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);

    public static final RegistryObject<Item> BRILLIANT = ITEMS.register("brilliant",
            () -> new Item(new Item.Properties().tab(ItemGroup.TAB_MATERIALS)) {
                @Override
                public int getItemStackLimit(ItemStack stack) {
                    return Config.maxStack();
                }
            });
    public static final RegistryObject<Item> HALF = ITEMS.register("brilliant_half",
            () -> new Item(new Item.Properties().tab(ItemGroup.TAB_MATERIALS)));

    public BrilliantMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        Extras.register(bus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        MinecraftForge.EVENT_BUS.register(new Trades());
    }
}
