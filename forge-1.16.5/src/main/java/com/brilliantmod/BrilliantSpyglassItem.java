package com.brilliantmod;

import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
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
        player.playSound(Extras.SPYGLASS_USE.get(), 1.0F, 1.0F);
        player.startUsingItem(hand);
        return ActionResult.consume(player.getItemInHand(hand));
    }

    @Override
    public void releaseUsing(ItemStack stack, World world, LivingEntity user, int timeLeft) {
        user.playSound(Extras.SPYGLASS_STOP.get(), 1.0F, 1.0F);
    }

    // Purple shimmer for the Brilliant spyglass only.
    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.getItem() == Extras.SPYGLASS.get() || super.isFoil(stack);
    }

    @Override public int getUseDuration(ItemStack stack) { return 72000; }
    @Override public UseAction getUseAnimation(ItemStack stack) { return UseAction.NONE; }
}
