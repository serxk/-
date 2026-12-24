package com.brilliantmod;

import net.minecraft.entity.merchant.villager.VillagerProfession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.merchant.villager.AbstractVillagerEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.merchant.villager.WanderingTraderEntity;
import net.minecraft.inventory.container.MerchantContainer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MerchantOffer;
import net.minecraft.item.MerchantOffers;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class Trades {
    private final Map<AbstractVillagerEntity, Integer> sent = new WeakHashMap<>();

    // Runs before the vanilla window opens, so the player sees the full list at once.
    @SubscribeEvent
    public void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayerEntity) || !(event.getTarget() instanceof AbstractVillagerEntity)) {
            return;
        }
        AbstractVillagerEntity merchant = (AbstractVillagerEntity) event.getTarget();
        if (merchant.isAlive() && !merchant.isBaby() && !merchant.isSleeping() && merchant.getTradingPlayer() == null) {
            refresh(merchant);
        }
    }

    // While trading: keep the list complete and grey out both currencies when the shared stock ends.
    @SubscribeEvent
    public void onTick(LivingEvent.LivingUpdateEvent event) {
        if (!(event.getEntity() instanceof AbstractVillagerEntity)) {
            return;
        }
        AbstractVillagerEntity merchant = (AbstractVillagerEntity) event.getEntity();
        if (!(merchant.getTradingPlayer() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) merchant.getTradingPlayer();
        if (!(player.containerMenu instanceof MerchantContainer)) {
            return;
        }
        refresh(merchant);
        MerchantOffers offers = merchant.getOffers();
        int state = player.containerMenu.containerId;
        for (MerchantOffer o : offers) {
            state = 31 * state + o.getUses();
            state = 31 * state + o.getCostA().getCount();
            state = 31 * state + (o.isOutOfStock() ? 1 : 0);
        }
        Integer last = sent.put(merchant, state);
        if (last == null || last != state) {
            int level = merchant instanceof VillagerEntity ? ((VillagerEntity) merchant).getVillagerData().getLevel() : 1;
            player.sendMerchantOffers(player.containerMenu.containerId, offers, level,
                    merchant.getVillagerXp(), merchant.showProgressBar(), merchant.canRestock());
        }
    }

    /** Puts a Brilliant offer after every convertible emerald offer. Safe to call repeatedly. */
    static void refresh(AbstractVillagerEntity merchant) {
        MerchantOffers offers = merchant.getOffers();
        Map<MerchantOffer, LinkedOffer> linked = new HashMap<>();
        for (MerchantOffer o : offers) {
            if (o instanceof LinkedOffer) {
                linked.put(((LinkedOffer) o).original, (LinkedOffer) o);
            }
        }
        boolean enabled = enabled(merchant);
        List<MerchantOffer> wanted = new ArrayList<>();
        // The toolsmith's two exchange trades keep their stock and get no Brilliant copy.
        boolean toolsmith = enabled && Config.maxStack() >= 2 && merchant instanceof VillagerEntity
                && ((VillagerEntity) merchant).getVillagerData().getProfession() == VillagerProfession.TOOLSMITH;
        ExchangeOffer[] exchange = new ExchangeOffer[2];
        for (MerchantOffer o : offers) {
            boolean toBrilliants = ExchangeOffer.matches(o, true);
            if (toBrilliants || ExchangeOffer.matches(o, false)) {
                int i = toBrilliants ? 0 : 1;
                exchange[i] = o instanceof ExchangeOffer ? (ExchangeOffer) o
                        : new ExchangeOffer(o.getBaseCostA().copy(), o.getResult().copy(), o.getUses(), merchant);
                continue;
            }
            // Drops our old offers (also copies reloaded from the save) and any trade with Brilliants or halves.
            if (o instanceof LinkedOffer || isOurs(o.getBaseCostA()) || isOurs(o.getCostB()) || isOurs(o.getResult())) {
                continue;
            }
            wanted.add(o);
            Deal deal = enabled ? Deal.of(o) : null;
            if (deal != null) {
                LinkedOffer old = linked.get(o);
                wanted.add(old != null ? old : new LinkedOffer(o, deal, merchant));
            }
        }
        if (toolsmith) {
            for (int i = 0; i < 2; i++) {
                wanted.add(exchange[i] != null ? exchange[i] : ExchangeOffer.create(i == 0, merchant));
            }
        }
        if (!offers.equals(wanted)) {
            offers.clear();
            offers.addAll(wanted);
        }
    }

    private static boolean isOurs(ItemStack stack) {
        Item item = stack.getItem();
        return item == BrilliantMod.BRILLIANT.get() || item == BrilliantMod.HALF.get();
    }

    private static boolean enabled(AbstractVillagerEntity merchant) {
        if (!Config.TRADING.get()) {
            return false;
        }
        if (merchant instanceof WanderingTraderEntity) {
            return Config.WANDERING.get();
        }
        if (merchant instanceof VillagerEntity) {
            Object id = ((VillagerEntity) merchant).getVillagerData().getProfession().getRegistryName();
            return !Config.DISABLED.get().contains(String.valueOf(id));
        }
        return true;
    }
}
