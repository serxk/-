package com.brilliantmod;

import net.minecraft.loot.ConstantRange;
import net.minecraft.loot.ItemLootEntry;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.RandomValueRange;
import net.minecraft.loot.conditions.RandomChance;
import net.minecraft.loot.functions.SetCount;
import net.minecraftforge.event.LootTableLoadEvent;

/** Adds a separate Brilliant pool to vanilla chests, leaving their own loot as it is. 1.16.5 has no Ancient City. */
final class Loot {
    static void onLoad(LootTableLoadEvent event) {
        switch (event.getName().toString()) {
            case "minecraft:chests/simple_dungeon":
                add(event, 0.07F, 1, 2);
                break;
            case "minecraft:chests/village/village_weaponsmith":
                add(event, 0.10F, 2, 3);
                break;
            default:
                break;
        }
    }

    private static void add(LootTableLoadEvent event, float chance, int min, int max) {
        event.getTable().addPool(LootPool.lootPool()
                .name("brilliantmod")
                .setRolls(ConstantRange.exactly(1))
                .when(RandomChance.randomChance(chance))
                .add(ItemLootEntry.lootTableItem(BrilliantMod.BRILLIANT.get())
                        .apply(SetCount.setCount(RandomValueRange.between(min, max))))
                .build());
    }
}
