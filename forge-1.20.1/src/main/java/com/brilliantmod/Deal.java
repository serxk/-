package com.brilliantmod;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;

/** Converts an emerald offer to Brilliants; null when there is nothing to convert or it does not fit the slots. */
final class Deal {
    final ItemStack costA;
    final ItemStack costB;
    final ItemStack result;

    Deal(ItemStack costA, ItemStack costB, ItemStack result) {
        this.costA = costA;
        this.costB = costB;
        this.result = result;
    }

    static Deal of(MerchantOffer offer) {
        ItemStack a = offer.getCostA();
        ItemStack b = offer.getCostB();
        ItemStack result = offer.getResult();
        boolean aEmerald = a.getItem() == Items.EMERALD;
        boolean bEmerald = b.getItem() == Items.EMERALD;
        int emeralds = (aEmerald ? a.getCount() : 0) + (bEmerald ? b.getCount() : 0);
        int rate = Config.RATE.get();
        int max = Config.maxStack();

        if (result.getItem() == Items.EMERALD) {
            // Diamonds are never paid for in Brilliants: the stonecutter would turn 1 sold diamond into 2.
            if (a.getItem() == Items.DIAMOND || b.getItem() == Items.DIAMOND) {
                return null;
            }
            int pay = result.getCount() * rate;
            return emeralds == 0 && pay <= max ? new Deal(a.copy(), b.copy(), brilliants(pay)) : null;
        }
        if (emeralds == 0) {
            return null;
        }
        int price = emeralds * rate;
        ItemStack other = !aEmerald ? a : !bEmerald ? b : ItemStack.EMPTY;
        if (other.isEmpty()) {
            if (price <= max) {
                return new Deal(brilliants(price), ItemStack.EMPTY, result.copy());
            }
            // Too big for one stack: pay with both input slots.
            return price <= max * 2 ? new Deal(brilliants(max), brilliants(price - max), result.copy()) : null;
        }
        if (price > max) {
            return null;
        }
        return aEmerald ? new Deal(brilliants(price), other.copy(), result.copy())
                : new Deal(other.copy(), brilliants(price), result.copy());
    }

    private static ItemStack brilliants(int count) {
        return new ItemStack(BrilliantMod.BRILLIANT.get(), count);
    }
}
