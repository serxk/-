package com.brilliantmod;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;

/**
 * Brilliant view of an emerald offer. Stock, demand, discounts and XP live only in the original,
 * so both currencies share one limit.
 */
final class LinkedOffer extends MerchantOffer {
    final MerchantOffer original;

    LinkedOffer(MerchantOffer original, Deal deal) {
        super(deal.costA, deal.costB, deal.result, original.getMaxUses(), original.getXp(), 0.0F);
        this.original = original;
    }

    // Vanilla writes these to NBT from private fields; they hold Brilliants, so Trades can drop stale copies.
    private Deal deal() {
        Deal d = Deal.of(original);
        return d != null ? d : new Deal(super.getBaseCostA(), super.getCostB(), super.getResult());
    }

    @Override public ItemStack getCostA() { return deal().costA; }
    // The client recalculates price from base + demand + discount, so base is the final price here.
    @Override public ItemStack getBaseCostA() { return deal().costA; }
    @Override public ItemStack getCostB() { return deal().costB; }
    @Override public ItemStack getResult() { return deal().result; }
    @Override public ItemStack assemble() { return deal().result.copy(); }

    @Override public int getUses() { return original.getUses(); }
    @Override public int getMaxUses() { return original.getMaxUses(); }
    @Override public void increaseUses() { original.increaseUses(); }
    @Override public void resetUses() { original.resetUses(); }
    @Override public boolean isOutOfStock() { return original.isOutOfStock() || Deal.of(original) == null; }
    @Override public void setToOutOfStock() { original.setToOutOfStock(); }
    @Override public boolean needsRestock() { return original.needsRestock(); }
    @Override public int getXp() { return original.getXp(); }
    @Override public boolean shouldRewardExp() { return original.shouldRewardExp(); }

    @Override public void updateDemand() { }
    @Override public int getDemand() { return 0; }
    @Override public int getSpecialPriceDiff() { return 0; }
    @Override public void setSpecialPriceDiff(int diff) { }
    @Override public void addToSpecialPriceDiff(int diff) { }
    @Override public void resetSpecialPriceDiff() { }
    @Override public float getPriceMultiplier() { return 0.0F; }

    // Vanilla may read the costB field directly, so both checks go through the current deal.
    @Override
    public boolean satisfiedBy(ItemStack a, ItemStack b) {
        Deal d = deal();
        return new MerchantOffer(d.costA, d.costB, d.result, 1, 0, 0.0F).satisfiedBy(a, b);
    }

    @Override
    public boolean take(ItemStack a, ItemStack b) {
        if (!satisfiedBy(a, b)) {
            return false;
        }
        Deal d = deal();
        a.shrink(d.costA.getCount());
        b.shrink(d.costB.getCount());
        return true;
    }
}
