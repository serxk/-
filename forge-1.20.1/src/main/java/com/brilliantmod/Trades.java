package com.brilliantmod;

import net.minecraft.world.entity.npc.VillagerProfession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

public class Trades {
    private final Map<AbstractVillager, Integer> sent = new WeakHashMap<>();

    // Runs before the vanilla window opens, so the player sees the full list at once.
    @SubscribeEvent
    public void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer) || !(event.getTarget() instanceof AbstractVillager)) {
            return;
        }
        AbstractVillager merchant = (AbstractVillager) event.getTarget();
        if (merchant.isAlive() && !merchant.isBaby() && !merchant.isSleeping() && merchant.getTradingPlayer() == null) {
            refresh(merchant);
        }
    }

    // While trading: keep the list complete and grey out both currencies when the shared stock ends.
    @SubscribeEvent
    public void onTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof AbstractVillager)) {
            return;
        }
        AbstractVillager merchant = (AbstractVillager) event.getEntity();
        if (!(merchant.getTradingPlayer() instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player = (ServerPlayer) merchant.getTradingPlayer();
        if (!(player.containerMenu instanceof MerchantMenu)) {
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
            int level = merchant instanceof Villager ? ((Villager) merchant).getVillagerData().getLevel() : 1;
            player.sendMerchantOffers(player.containerMenu.containerId, offers, level,
                    merchant.getVillagerXp(), merchant.showProgressBar(), merchant.canRestock());
        }
    }

    /** Puts a Brilliant offer after every convertible emerald offer. Safe to call repeatedly. */
    static void refresh(AbstractVillager merchant) {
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
        boolean toolsmith = enabled && Config.maxStack() >= 2 && merchant instanceof Villager
                && ((Villager) merchant).getVillagerData().getProfession() == VillagerProfession.TOOLSMITH;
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

    private static boolean enabled(AbstractVillager merchant) {
        if (!Config.TRADING.get()) {
            return false;
        }
        if (merchant instanceof WanderingTrader) {
            return Config.WANDERING.get();
        }
        if (merchant instanceof Villager) {
            Object id = ForgeRegistries.VILLAGER_PROFESSIONS.getKey(((Villager) merchant).getVillagerData().getProfession());
            return !Config.DISABLED.get().contains(String.valueOf(id));
        }
        return true;
    }
}
