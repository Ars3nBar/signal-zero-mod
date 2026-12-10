package com.signalzero.block;

import com.signalzero.world.SignalState;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class GeneratorBlock extends Block {
    public GeneratorBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            SignalState s = SignalState.getServerState(serverWorld);

            if (s.generatorFuel <= 0 && !s.generatorOn) {
                world.playSound(null, pos, SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), SoundCategory.BLOCKS, 1.0f, 0.5f);
                player.sendMessage(Text.literal("§c[ГЕНЕРАТОР] Бак пуст (0/20 л)! Залейте топливо из канистры."), true);
                return ActionResult.SUCCESS;
            }

            s.generatorOn = !s.generatorOn;
            s.markDirty();

            if (s.generatorOn) {
                world.playSound(null, pos, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.BLOCKS, 1.0f, 0.8f);
                int minsLeft = s.generatorFuel * 4;
                player.sendMessage(Text.literal("§a[ГЕНЕРАТОР ЗАПУЩЕН] §fТопливо: §e" + s.generatorFuel + "/20 л §7(хватит на ~" + minsLeft + " мин)"), false);
            } else {
                world.playSound(null, pos, SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.BLOCKS, 1.0f, 0.7f);
                player.sendMessage(Text.literal("§6[ГЕНЕРАТОР ЗАГЛУШЕН] §fРасход остановлен. §cВнимание: включите до наступления ночи!"), false);
            }
        }
        return ActionResult.SUCCESS;
    }
}
