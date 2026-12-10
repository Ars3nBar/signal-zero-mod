package com.signalzero.item;

import com.signalzero.world.SignalState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class NavigatorItem extends Item {
    public NavigatorItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            SignalState state = SignalState.getServerState(serverWorld);

            if (state.activeDishes >= 10) {
                BlockPos bp = state.basePos;
                int dist = (int) Math.sqrt(user.getBlockPos().getSquaredDistance(bp));
                user.sendMessage(Text.literal("§a[НАВИГАТОР] Все 10 тарелок активны! Возвращайтесь на базу: §fX=" + bp.getX() + " Z=" + bp.getZ() + " §7(" + dist + " м)"), true);
            } else if (!state.dishPositions.isEmpty()) {
                BlockPos nearest = null;
                double bestDist = Double.MAX_VALUE;
                for (BlockPos pos : state.dishPositions) {
                    double d = user.getBlockPos().getSquaredDistance(pos);
                    if (d < bestDist) {
                        bestDist = d;
                        nearest = pos;
                    }
                }
                if (nearest != null) {
                    user.sendMessage(Text.literal("§e[НАВИГАТОР] Цель (" + (state.activeDishes + 1) + "/10): §fX=" + nearest.getX() + " Y=" + nearest.getY() + " Z=" + nearest.getZ() + " §7(" + (int) Math.sqrt(bestDist) + " м)"), true);
                }
            }
            user.getItemCooldownManager().set(this, 20);
        }
        return TypedActionResult.success(stack, world.isClient());
    }
}
