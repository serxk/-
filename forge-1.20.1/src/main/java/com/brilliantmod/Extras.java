package com.brilliantmod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Spyglass and armor stand registration. */
public final class Extras {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, BrilliantMod.ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BrilliantMod.ID);

    public static final RegistryObject<EntityType<BrilliantStand>> STAND = ENTITIES.register("brilliant_armor_stand",
            () -> EntityType.Builder.<BrilliantStand>of(BrilliantStand::new, MobCategory.MISC)
                    .sized(0.5F, 1.975F).clientTrackingRange(10).build("brilliant_armor_stand"));
    public static final RegistryObject<Item> STAND_ITEM = ITEMS.register("brilliant_armor_stand",
            () -> new BrilliantStandItem(new Item.Properties().stacksTo(16)) {
                @Override
                public boolean isFoil(ItemStack stack) {
                    return true;
                }
            });
    public static final RegistryObject<Item> SPYGLASS = ITEMS.register("brilliant_spyglass",
            () -> new BrilliantSpyglassItem(new Item.Properties().stacksTo(1)));

    static void register(IEventBus bus) {
        ITEMS.register(bus);
        ENTITIES.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(STAND.get(), LivingEntity.createLivingAttributes().build()));
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                e.accept(SPYGLASS);
                e.accept(STAND_ITEM);
            }
        });
        MinecraftForge.EVENT_BUS.addListener(BrilliantStand::onDrop);
    }
}
