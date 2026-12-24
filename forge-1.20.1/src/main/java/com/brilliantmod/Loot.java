package com.brilliantmod;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraftforge.event.LootTableLoadEvent;

/** Adds a separate Brilliant pool to vanilla chests, leaving their own loot as it is. */
final class Loot {
    static void onLoad(LootTableLoadEvent event) {
        switch (event.getName().toString()) {
            case "minecraft:chests/ancient_city":
                add(event, 0.12F, 2, 5);
                break;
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
                .setRolls(ConstantValue.exactly(1))
                .when(LootItemRandomChanceCondition.randomChance(chance))
                .add(LootItem.lootTableItem(BrilliantMod.BRILLIANT.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max))))
                .build());
    }
}
