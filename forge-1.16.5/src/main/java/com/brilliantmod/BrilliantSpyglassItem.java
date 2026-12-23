package com.brilliantmod;

import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.world.World;

public class BrilliantSpyglassItem extends Item {
    public BrilliantSpyglassItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        player.startUsingItem(hand);
        return ActionResult.consume(player.getItemInHand(hand));
    }

    @Override public int getUseDuration(ItemStack stack) { return 72000; }
    @Override public UseAction getUseAnimation(ItemStack stack) { return UseAction.NONE; }
}
