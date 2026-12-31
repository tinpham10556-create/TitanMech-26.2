package com.titanmech;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public class TitanCoreItem extends Item {
    public TitanCoreItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel() instanceof ServerLevel level) {
            BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
            MechEntity mech = TitanMech.MECH.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
            if (mech == null) return InteractionResult.FAIL;
            float yaw = context.getPlayer() == null ? 0 : context.getPlayer().getYRot() + 180;
            double x = pos.getX() + 0.5, z = pos.getZ() + 0.5;
            int height = 0;
            while (height < 20) {
                mech.snapTo(x, pos.getY() + height + 1, z, yaw, 0);
                if (!level.noCollision(mech)) break;
                height++;
            }
            mech.snapTo(x, pos.getY() + height, z, yaw, 0);
            mech.startDrop();
            mech.setYBodyRot(yaw);
            mech.setYHeadRot(yaw);
            level.addFreshEntity(mech);
            context.getItemInHand().consume(1, context.getPlayer());
        }
        return InteractionResult.SUCCESS;
    }
}
