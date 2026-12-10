package com.signalzero.block;

import com.signalzero.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CrackingBoilerBlock extends Block {
    public CrackingBoilerBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            int coalSlot = findItem(player, Items.COAL, Items.CHARCOAL);
            int metalSlot = findItem(player, Items.COPPER_INGOT, Items.IRON_INGOT);
            int canisterSlot = findItem(player, ModItems.EMPTY_CANISTER, null);

            if (coalSlot != -1 && metalSlot != -1 && canisterSlot != -1) {
                player.getInventory().getStack(coalSlot).decrement(1);
                player.getInventory().getStack(metalSlot).decrement(1);
                player.getInventory().getStack(canisterSlot).decrement(1);

                ItemStack fullFuel = new ItemStack(ModItems.FUEL_CANISTER);
                if (!player.getInventory().insertStack(fullFuel)) {
                    player.dropItem(fullFuel, false);
                }

                world.playSound(null, pos, SoundEvents.BLOCK_BLASTFURNACE_FIRE_CRACKLE, SoundCategory.BLOCKS, 1.0f, 0.9f);
                world.playSound(null, pos, SoundEvents.ITEM_BUCKET_FILL, SoundCategory.BLOCKS, 1.0f, 1.1f);
                player.sendMessage(Text.literal("§a[КРЕКИНГ-КОТЁЛ] Синтезировано 5 л топлива! (Уголь + Металл + Канистра)"), true);
            } else {
                player.sendMessage(Text.literal("§c[КРЕКИНГ-КОТЁЛ] Нужно в инвентаре: §f1 Уголь + 1 Медь/Железо + 1 Пустая канистра!"), true);
            }
        }
        return ActionResult.SUCCESS;
    }

    private int findItem(PlayerEntity player, Item primary, Item secondary) {
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack s = player.getInventory().getStack(i);
            if (s.isOf(primary) || (secondary != null && s.isOf(secondary))) {
                return i;
            }
        }
        return -1;
    }
}
