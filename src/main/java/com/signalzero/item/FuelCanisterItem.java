package com.signalzero.item;

import com.signalzero.block.ModBlocks;
import com.signalzero.world.SignalState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class FuelCanisterItem extends Item {
    public FuelCanisterItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        PlayerEntity player = context.getPlayer();
        ItemStack stack = context.getStack();

        if (!world.isClient && world instanceof ServerWorld serverWorld && player != null) {
            SignalState state = SignalState.getServerState(serverWorld);

            if (world.getBlockState(pos).isOf(ModBlocks.BASE_GENERATOR)) {
                int litersLeft = 5 - stack.getDamage();
                int space = 20 - state.generatorFuel;
                if (space <= 0) {
                    player.sendMessage(Text.literal("§e[ГЕНЕРАТОР] Бак уже полон (20/20 л)!"), true);
                    return ActionResult.SUCCESS;
                }
                int poured = Math.min(litersLeft, space);
                state.addFuel(poured);
                consumeLiters(player, stack, poured);
                world.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 1.0f, 0.8f);
                player.sendMessage(Text.literal("§a[ГЕНЕРАТОР] Залито " + poured + " л. В баке: §f" + state.generatorFuel + "/20 л"), true);
                return ActionResult.SUCCESS;
            }

            BlockPos puddlePos = pos.up();
            if (world.getBlockState(puddlePos).isAir() && world.getBlockState(pos).isSolidBlock(world, pos)) {
                world.setBlockState(puddlePos, ModBlocks.FUEL_PUDDLE.getDefaultState());
                consumeLiters(player, stack, 1);
                world.playSound(null, puddlePos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 0.8f, 1.2f);
                player.sendMessage(Text.literal("§6[ТОПЛИВО] Разлит 1 литр горючего (можно поджечь!)."), true);
                return ActionResult.SUCCESS;
            }
        }
        return ActionResult.PASS;
    }

    public static void consumeLiters(PlayerEntity player, ItemStack stack, int amount) {
        int newDamage = stack.getDamage() + amount;
        if (newDamage >= 5) {
            stack.decrement(1);
            ItemStack empty = new ItemStack(ModItems.EMPTY_CANISTER);
            if (!player.getInventory().insertStack(empty)) {
                player.dropItem(empty, false);
            }
        } else {
            stack.setDamage(newDamage);
        }
    }
}
