package com.signalzero.block;

import com.signalzero.entity.ModEntities;
import com.signalzero.item.ModItems;
import com.signalzero.world.SignalState;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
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

public class MainServerBlock extends Block {
    public MainServerBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            SignalState s = SignalState.getServerState(serverWorld);
            ItemStack handStack = player.getMainHandStack();

            if (handStack.isOf(ModItems.FREQUENCY_INVERTER) && !s.inverterInstalled) {
                handStack.decrement(1);
                s.inverterInstalled = true;
                s.markDirty();
                world.playSound(null, pos, SoundEvents.BLOCK_END_PORTAL_FRAME_FILL, SoundCategory.BLOCKS, 1.0f, 1.2f);
                player.sendMessage(Text.literal("§b[ГЛАВНЫЙ СЕРВЕР] Инвертор Частот установлен! Для отражения удара при запуске 10 тарелок потребуется полный бак топлива (20 л)."), false);
                return ActionResult.SUCCESS;
            }

            if (s.activeDishes >= 10) {
                Entity boss = ModEntities.FINAL_ENTITY.create(serverWorld);
                if (boss != null) {
                    boss.refreshPositionAndAngles(pos.getX(), pos.getY() + 140, pos.getZ(), 0, 0);
                    serverWorld.spawnEntity(boss);
                }

                world.createExplosion(null, pos.getX(), pos.getY() + 2, pos.getZ(), 6.0f, true, World.ExplosionSourceType.TNT);

                if (s.inverterInstalled && s.generatorFuel >= 20 && s.generatorOn) {
                    s.generatorFuel = 0;
                    s.triggerEnding(serverWorld, 3);
                } else {
                    s.triggerEnding(serverWorld, 1);
                }
                return ActionResult.SUCCESS;
            }

            player.sendMessage(Text.literal("§6[СЕРВЕР «МАЯК-12»] §fАктивно тарелок: §a" + s.activeDishes + "/10 §f| Инвертор: " + (s.inverterInstalled ? "§bУСТАНОВЛЕН" : "§7Нет")), true);
        }
        return ActionResult.SUCCESS;
    }
}
