package com.brilliantmod;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ActionResultType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemUseContext;
import net.minecraft.world.World;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;

public class BrilliantStandItem extends Item {
    public BrilliantStandItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResultType useOn(ItemUseContext context) {
        if (context.getClickedFace() == Direction.DOWN) {
            return ActionResultType.FAIL;
        }
        World level = context.getLevel();
        BlockPos pos = new BlockItemUseContext(context).getClickedPos();
        Vector3d at = Vector3d.atBottomCenterOf(pos);
        AxisAlignedBB box = Extras.STAND.get().getDimensions().makeBoundingBox(at.x, at.y, at.z);
        if (!level.noCollision(box) || !level.getEntities(null, box).isEmpty()) {
            return ActionResultType.FAIL;
        }
        ItemStack stack = context.getItemInHand();
        if (level instanceof ServerWorld) {
            BrilliantStand stand = Extras.STAND.get().create((ServerWorld) level);
            float yaw = MathHelper.floor((MathHelper.wrapDegrees(context.getRotation() - 180.0F) + 22.5F) / 45.0F) * 45.0F;
            stand.moveTo(at.x, at.y, at.z, yaw, 0.0F);
            if (stack.hasCustomHoverName()) {
                stand.setCustomName(stack.getHoverName());
            }
            level.addFreshEntity(stand);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.ARMOR_STAND_PLACE, SoundCategory.BLOCKS, 0.75F, 0.8F);
        }
        stack.shrink(1);
        return ActionResultType.sidedSuccess(level.isClientSide);
    }
}
