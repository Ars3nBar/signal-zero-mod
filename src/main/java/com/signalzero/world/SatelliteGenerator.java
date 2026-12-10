package com.signalzero.world;

import com.signalzero.block.ModBlocks;
import com.signalzero.item.ModItems;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.Random;

public class SatelliteGenerator {

    public static BlockPos buildSatellitePlatform(ServerWorld world, BlockPos center, int index, Random rnd) {
        int y = StructureGenerator.getSafeSurfaceY(world, center.getX(), center.getZ());
        BlockPos p = new BlockPos(center.getX(), y, center.getZ());

        // Полуразрушенная малая база-платформа 11x11 строго на поверхности земли
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                for (int dy = -2; dy < 0; dy++) world.setBlockState(p.add(x, dy, z), Blocks.COBBLESTONE.getDefaultState());
                world.setBlockState(p.add(x, 0, z), Blocks.STONE_BRICKS.getDefaultState());
                for (int dy = 1; dy <= 5; dy++) world.setBlockState(p.add(x, dy, z), Blocks.AIR.getDefaultState());

                if (Math.abs(x) == 5 || Math.abs(z) == 5) {
                    for (int dy = 1; dy <= 4; dy++) {
                        if ((x + z + dy + index) % 4 != 0) {
                            world.setBlockState(p.add(x, dy, z), Blocks.CRACKED_STONE_BRICKS.getDefaultState());
                        }
                    }
                }
                if ((x + z + index) % 3 != 0) {
                    world.setBlockState(p.add(x, 5, z), Blocks.SMOOTH_STONE_SLAB.getDefaultState());
                }
            }
        }
        world.setBlockState(p.add(0, 1, -5), Blocks.AIR.getDefaultState());
        world.setBlockState(p.add(0, 2, -5), Blocks.AIR.getDefaultState());

        // Опора и чаша спутниковой тарелки на крыше
        for (int dy = 6; dy <= 10; dy++) world.setBlockState(p.add(0, dy, 0), Blocks.IRON_BLOCK.getDefaultState());
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int rim = (Math.abs(dx) == 2 || Math.abs(dz) == 2) ? 12 : 11;
                world.setBlockState(p.add(dx, rim, dz), Blocks.LIGHT_GRAY_CONCRETE.getDefaultState());
            }
        }
        world.setBlockState(p.add(0, 13, 0), Blocks.LIGHTNING_ROD.getDefaultState());

        // Пульт запуска внутри платформы + красный индикатор сверху
        BlockPos terminalPos = p.add(0, 1, 3);
        world.setBlockState(terminalPos, ModBlocks.DISH_TERMINAL.getDefaultState());
        world.setBlockState(terminalPos.up(), Blocks.REDSTONE_BLOCK.getDefaultState());

        // Прячем 4 силовых предохранителя по ящикам внутри руин этой платформы
        BlockPos[] lootSpots = {p.add(-3, 1, -3), p.add(3, 1, -3), p.add(-3, 1, 3), p.add(3, 1, 3)};
        for (int i = 0; i < 4; i++) {
            world.setBlockState(lootSpots[i], Blocks.CHEST.getDefaultState());
            if (world.getBlockEntity(lootSpots[i]) instanceof ChestBlockEntity chest) {
                chest.setStack(0, new ItemStack(ModItems.FUSE, 1));
                if (i == 0 && rnd.nextBoolean()) chest.setStack(1, new ItemStack(ModItems.FUEL_CANISTER));
                if (i == 1) chest.setStack(1, new ItemStack(Items.BREAD, 6));
            }
        }

        return terminalPos;
    }
}
