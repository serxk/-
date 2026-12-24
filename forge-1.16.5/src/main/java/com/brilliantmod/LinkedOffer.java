package com.brilliantmod;

import net.minecraft.advancements.Advancement;
import net.minecraft.entity.merchant.villager.AbstractVillagerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MerchantOffer;

/**
 * Brilliant view of an emerald offer. Stock, demand, discounts and XP live only in the original,
 * so both currencies share one limit.
 */
final class LinkedOffer extends MerchantOffer {
    final MerchantOffer original;
    private final AbstractVillagerEntity merchant;

    LinkedOffer(MerchantOffer original, Deal deal, AbstractVillagerEntity merchant) {
        super(deal.costA, deal.costB, deal.result, original.getMaxUses(), original.getXp(), 0.0F);
        this.original = original;
        this.merchant = merchant;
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
        boolean bought = d.costA.getItem() == BrilliantMod.BRILLIANT.get() || d.costB.getItem() == BrilliantMod.BRILLIANT.get();
        if (bought && merchant.getTradingPlayer() instanceof ServerPlayerEntity) {
            award((ServerPlayerEntity) merchant.getTradingPlayer(), "new_currency", "bought");
        }
        return true;
    }

    // Vanilla triggers cannot see what was paid, so these advancements are granted from code.
    static void award(ServerPlayerEntity player, String name, String criterion) {
        Advancement advancement = player.server.getAdvancements().getAdvancement(new ResourceLocation(BrilliantMod.ID, name));
        if (advancement != null) {
            player.getAdvancements().award(advancement, criterion);
        }
    }
}
