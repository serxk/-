package com.brilliantmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;

/** Toolsmith exchange: 1 emerald <-> 2 Brilliants. The price never moves, or discounts would print money. */
final class ExchangeOffer extends MerchantOffer {
    private final AbstractVillager merchant;

    ExchangeOffer(ItemStack cost, ItemStack result, int uses, AbstractVillager merchant) {
        super(cost, ItemStack.EMPTY, result, uses, 12, 0, 0.0F);
        this.merchant = merchant;
    }

    static ExchangeOffer create(boolean toBrilliants, AbstractVillager merchant) {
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
        if (done && merchant.getTradingPlayer() instanceof ServerPlayer) {
            LinkedOffer.award((ServerPlayer) merchant.getTradingPlayer(), "other_trade", "exchanged");
        }
        return done;
    }
}
