package com.brilliantmod;

import net.minecraft.entity.merchant.villager.AbstractVillagerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MerchantOffer;

/** Toolsmith exchange: 1 emerald <-> 2 Brilliants. The price never moves, or discounts would print money. */
final class ExchangeOffer extends MerchantOffer {
    private final AbstractVillagerEntity merchant;

    ExchangeOffer(ItemStack cost, ItemStack result, int uses, AbstractVillagerEntity merchant) {
        super(cost, ItemStack.EMPTY, result, uses, 12, 0, 0.0F);
        this.merchant = merchant;
    }

    static ExchangeOffer create(boolean toBrilliants, AbstractVillagerEntity merchant) {
        ItemStack emerald = new ItemStack(Items.EMERALD);
        ItemStack two = new ItemStack(BrilliantMod.BRILLIANT.get(), 2);
        return new ExchangeOffer(toBrilliants ? emerald : two, toBrilliants ? two : emerald, 0, merchant);
    }

    /** Recognises an exchange trade, including a plain copy reloaded from the save. */
    static boolean matches(MerchantOffer o, boolean toBrilliants) {
        ItemStack cost = o.getBaseCostA();
        ItemStack result = o.getResult();
        ItemStack emerald = toBrilliants ? cost : result;
        ItemStack brilliant = toBrilliants ? result : cost;
        return o.getCostB().isEmpty() && emerald.getItem() == Items.EMERALD && emerald.getCount() == 1
                && brilliant.getItem() == BrilliantMod.BRILLIANT.get() && brilliant.getCount() == 2;
    }

    @Override public ItemStack getCostA() { return getBaseCostA().copy(); }
    @Override public void updateDemand() { }
    @Override public void setSpecialPriceDiff(int diff) { }
    @Override public void addToSpecialPriceDiff(int diff) { }
    @Override public boolean shouldRewardExp() { return false; }

    @Override
    public boolean take(ItemStack a, ItemStack b) {
        boolean done = super.take(a, b);
        if (done && merchant.getTradingPlayer() instanceof ServerPlayerEntity) {
            LinkedOffer.award((ServerPlayerEntity) merchant.getTradingPlayer(), "other_trade", "exchanged");
        }
        return done;
    }
}
