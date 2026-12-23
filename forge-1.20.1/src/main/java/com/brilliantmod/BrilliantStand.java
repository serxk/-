package com.brilliantmod;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import org.joml.Vector3f;

/** A vanilla armor stand that drops its own item and sheds purple sparks. */
public class BrilliantStand extends ArmorStand {
    private static boolean breaking;

    public BrilliantStand(EntityType<? extends BrilliantStand> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        // Client only, so no packets. About 2 small particles a second.
        if (level().isClientSide && !isInvisible() && random.nextInt(10) == 0) {
            level().addParticle(new DustParticleOptions(new Vector3f(0.7F, 0.2F, 1.0F), 0.3F + random.nextFloat() * 0.3F),
                    getX() + (random.nextDouble() - 0.5) * 0.5,
                    getY() + 0.2 + random.nextDouble() * (isSmall() ? 0.7 : 1.5),
                    getZ() + (random.nextDouble() - 0.5) * 0.5,
                    0.0, 0.01, 0.0);
        }
    }

    // Vanilla drops minecraft:armor_stand from a private method, so the first such drop is swapped.
    @Override
    public boolean hurt(DamageSource source, float amount) {
        breaking = !level().isClientSide;
        try {
            return super.hurt(source, amount);
        } finally {
            breaking = false;
        }
    }

    static void onDrop(EntityJoinLevelEvent event) {
        if (breaking && event.getEntity() instanceof ItemEntity) {
            ItemEntity drop = (ItemEntity) event.getEntity();
            if (drop.getItem().getItem() == Items.ARMOR_STAND) {
                ItemStack ours = new ItemStack(Extras.STAND_ITEM.get());
                ours.setTag(drop.getItem().getTag());
                drop.setItem(ours);
                breaking = false;
            }
        }
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(Extras.STAND_ITEM.get());
    }
}
