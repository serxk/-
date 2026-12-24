package com.brilliantmod;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityClassification;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

/** Spyglass and armor stand registration. */
public final class Extras {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, BrilliantMod.ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITIES, BrilliantMod.ID);

    public static final RegistryObject<EntityType<BrilliantStand>> STAND = ENTITIES.register("brilliant_armor_stand",
            () -> EntityType.Builder.<BrilliantStand>of(BrilliantStand::new, EntityClassification.MISC)
                    .sized(0.5F, 1.975F).clientTrackingRange(10).build("brilliant_armor_stand"));
    public static final RegistryObject<Item> STAND_ITEM = ITEMS.register("brilliant_armor_stand",
            () -> new BrilliantStandItem(new Item.Properties().stacksTo(16).tab(ItemGroup.TAB_TOOLS)));
    public static final RegistryObject<Item> SPYGLASS = ITEMS.register("brilliant_spyglass",
            () -> new BrilliantSpyglassItem(new Item.Properties().stacksTo(1).tab(ItemGroup.TAB_TOOLS)));

    // 1.16.5 has no vanilla spyglass, so the mod provides a plain one.
    public static final RegistryObject<Item> PLAIN_SPYGLASS = ITEMS.register("spyglass",
            () -> new BrilliantSpyglassItem(new Item.Properties().stacksTo(1).tab(ItemGroup.TAB_TOOLS)));

    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, BrilliantMod.ID);
    public static final RegistryObject<SoundEvent> SPYGLASS_USE = sound("spyglass_use");
    public static final RegistryObject<SoundEvent> SPYGLASS_STOP = sound("spyglass_stop");

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> new SoundEvent(new ResourceLocation(BrilliantMod.ID, name)));
    }

    static void register(IEventBus bus) {
        ITEMS.register(bus);
        SOUNDS.register(bus);
        ENTITIES.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(STAND.get(), LivingEntity.createLivingAttributes().build()));
        MinecraftForge.EVENT_BUS.addListener(BrilliantStand::onDrop);
        MinecraftForge.EVENT_BUS.addListener(Loot::onLoad);
    }
}
