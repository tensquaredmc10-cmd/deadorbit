package com.deadorbit.item;

import com.deadorbit.entity.HoverBike;
import com.deadorbit.registry.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public class HoverBikeItem extends Item {
    public HoverBikeItem(Properties p) { super(p); }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (ctx.getLevel() instanceof ServerLevel sl) {
            HoverBike bike = ModEntities.HOVER_BIKE.get().spawn(sl, ctx.getClickedPos().relative(ctx.getClickedFace()), MobSpawnType.SPAWN_EGG);
            if (bike != null) {
                if (ctx.getPlayer() != null) bike.setYRot(ctx.getPlayer().getYRot());
                ctx.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(ctx.getLevel().isClientSide);
    }
}
