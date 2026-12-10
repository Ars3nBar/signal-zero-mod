package com.signalzero.block;

import com.signalzero.entity.ModEntities;
import com.signalzero.item.ModItems;
import com.signalzero.world.SignalState;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DishTerminalBlock extends Block {
    public DishTerminalBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            SignalState s = SignalState.getServerState(serverWorld);

            if (!s.dishPositions.contains(pos)) {
                player.sendMessage(Text.literal("§a[ПУЛЬТ] Этот ретранслятор уже активен и наведён на базу."), true);
                return ActionResult.SUCCESS;
            }

            int totalFuses = 0;
            for (int i = 0; i < player.getInventory().size(); i++) {
                ItemStack st = player.getInventory().getStack(i);
                if (st.isOf(ModItems.FUSE)) totalFuses += st.getCount();
            }

            if (totalFuses < 4) {
                world.playSound(null, pos, SoundEvents.BLOCK_IRON_DOOR_CLOSE, SoundCategory.BLOCKS, 1.0f, 0.6f);
                player.sendMessage(Text.literal("§c[СБОЙ ПИТАНИЯ] Нужно 4 силовых предохранителя (у вас: " + totalFuses + "/4). Ищите их в руинах этой платформы!"), true);
                return ActionResult.SUCCESS;
            }

            int need = 4;
            for (int i = 0; i < player.getInventory().size() && need > 0; i++) {
                ItemStack st = player.getInventory().getStack(i);
                if (st.isOf(ModItems.FUSE)) {
                    int take = Math.min(st.getCount(), need);
                    st.decrement(take);
                    need -= take;
                }
            }

            s.dishPositions.remove(pos);
            s.activeDishes++;
            s.markDirty();

            // Меняем красный маяк над пультом на зелёный изумрудный индикатор и разворачиваем тарелку на 180° на базу
            world.setBlockState(pos.up(), Blocks.EMERALD_BLOCK.getDefaultState());
            world.playSound(null, pos, SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.BLOCKS, 1.5f, 0.7f);

            for (int k = 0; k < 2; k++) {
                MobEntity stalker = ModEntities.FREQ_STALKER.create(serverWorld);
                if (stalker != null) {
                    stalker.refreshPositionAndAngles(pos.getX() + (k == 0 ? 14 : -14), pos.getY(), pos.getZ() + 10, 0, 0);
                    serverWorld.spawnEntity(stalker);
                }
            }

            player.sendMessage(Text.literal("§8=========================================="), false);
            player.sendMessage(Text.literal("§a§l[РЕТРАНСЛЯТОР АКТИВИРОВАН: " + s.activeDishes + "/10]"), false);
            player.sendMessage(Text.literal("§eТарелка на крыше со скрежетом повернулась на 180° и нацелилась строго в сторону вашей базы!"), false);
            if (s.activeDishes >= 10) {
                player.sendMessage(Text.literal("§c§lВСЕ 10 АНТЕНН НАВЕДЕНЫ! СРОЧНО ВЕРНИТЕСЬ НА БАЗУ «МАЯК-12»!"), false);
            }
            player.sendMessage(Text.literal("§8=========================================="), false);
        }
        return ActionResult.SUCCESS;
    }
}
