package com.signalzero.world;

import com.signalzero.block.ModBlocks;
import com.signalzero.entity.ModEntities;
import com.signalzero.entity.SignalVehicleEntity;
import com.signalzero.item.ModItems;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.WrittenBookContentComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.RawFilteredPair;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

import java.util.List;
import java.util.Random;

public class StructureGenerator {

    public static BlockPos buildMainBase(ServerWorld world, BlockPos spawn) {
        BlockPos base = spawn.add(14, 0, 14);
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, base.getX(), base.getZ());
        base = new BlockPos(base.getX(), y, base.getZ());

        // Фундамент 17x17 и очистка площадки
        for (int x = -8; x <= 8; x++) {
            for (int z = -8; z <= 8; z++) {
                for (int dy = -3; dy < 0; dy++) world.setBlockState(base.add(x, dy, z), Blocks.STONE_BRICKS.getDefaultState());
                for (int dy = 0; dy <= 10; dy++) world.setBlockState(base.add(x, dy, z), Blocks.AIR.getDefaultState());
                world.setBlockState(base.add(x, 0, z), Blocks.POLISHED_ANDESITE.getDefaultState());
            }
        }

        // Стены станции «Маяк-12» (15x15, высота 5)
        for (int dy = 1; dy <= 5; dy++) {
            for (int x = -7; x <= 7; x++) {
                for (int z = -7; z <= 7; z++) {
                    if (Math.abs(x) == 7 || Math.abs(z) == 7) {
                        if (dy == 3 && (x % 3 == 0 || z % 3 == 0)) {
                            world.setBlockState(base.add(x, dy, z), Blocks.TINTED_GLASS.getDefaultState());
                        } else {
                            world.setBlockState(base.add(x, dy, z), Blocks.GRAY_CONCRETE.getDefaultState());
                        }
                    }
                }
            }
        }

        // Крыша и мачта связи
        for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) world.setBlockState(base.add(x, 6, z), Blocks.SMOOTH_STONE_SLAB.getDefaultState());
        }
        for (int dy = 6; dy <= 20; dy++) world.setBlockState(base.add(6, dy, 6), Blocks.IRON_BARS.getDefaultState());
        world.setBlockState(base.add(6, 21, 6), Blocks.REDSTONE_BLOCK.getDefaultState());

        // Вход и лампы
        world.setBlockState(base.add(0, 1, -7), Blocks.AIR.getDefaultState());
        world.setBlockState(base.add(0, 2, -7), Blocks.AIR.getDefaultState());
        world.setBlockState(base.add(-4, 5, -4), Blocks.REDSTONE_LAMP.getDefaultState());
        world.setBlockState(base.add(-4, 6, -4), Blocks.REDSTONE_BLOCK.getDefaultState());
        world.setBlockState(base.add(4, 5, 4), Blocks.REDSTONE_LAMP.getDefaultState());
        world.setBlockState(base.add(4, 6, 4), Blocks.REDSTONE_BLOCK.getDefaultState());

        // Оборудование станции: Дизель-Генератор, Крекинг-Котёл и Главный Сервер
        world.setBlockState(base.add(-4, 1, 5), ModBlocks.BASE_GENERATOR.getDefaultState());
        world.setBlockState(base.add(-2, 1, 5), ModBlocks.CRACKING_BOILER.getDefaultState());
        BlockPos serverPos = base.add(0, 1, 5);
        world.setBlockState(serverPos, ModBlocks.MAIN_SERVER.getDefaultState());

        // Жилой уголок
        world.setBlockState(base.add(5, 1, -5), Blocks.RED_BED.getDefaultState());
        world.setBlockState(base.add(5, 1, 5), Blocks.CRAFTING_TABLE.getDefaultState());
        world.setBlockState(base.add(4, 1, 5), Blocks.FURNACE.getDefaultState());

        // Стартовый сундук (Журнал, Навигатор, 2 канистры = 10 л топлива + 10 л в баке = 20 л)
        BlockPos chestPos = base.add(2, 1, 5);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState());
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setStack(0, createStartJournal());
            chest.setStack(1, new ItemStack(ModItems.NAVIGATOR));
            chest.setStack(2, new ItemStack(ModItems.FUEL_CANISTER));
            chest.setStack(3, new ItemStack(ModItems.FUEL_CANISTER));
            chest.setStack(4, new ItemStack(Items.COOKED_BEEF, 24));
            chest.setStack(5, new ItemStack(Items.IRON_SWORD));
            chest.setStack(6, new ItemStack(Items.TORCH, 32));
        }

        // Разведывательный мотоцикл у входа на базу
        SignalVehicleEntity moto = ModEntities.MOTORCYCLE.create(world);
        if (moto != null) {
            moto.refreshPositionAndAngles(base.getX() - 4.0, base.getY() + 1.0, base.getZ() - 10.0, 0, 0);
            moto.setFuel(6);
            world.spawnEntity(moto);
        }

        return serverPos;
    }

    public static BlockPos buildSatellitePlatform(ServerWorld world, BlockPos center, int index, Random rnd) {
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, center.getX(), center.getZ());
        BlockPos p = new BlockPos(center.getX(), y, center.getZ());

        // Полуразрушенная малая база-платформа 11x11 (у каждой разный стиль разрушений)
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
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

    private static ItemStack createStartJournal() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        WrittenBookContentComponent content = new WrittenBookContentComponent(
                RawFilteredPair.of("Журнал смотрителя"),
                "Оператор-0",
                0,
                List.of(
                        RawFilteredPair.of(Text.literal("Связи нет 14 дней. Чтобы вызвать эвакуацию, запустите 10 спутниковых тарелок по периметру (координаты в Навигаторе).")),
                        RawFilteredPair.of(Text.literal("ВНИМАНИЕ:\nГенератор жрёт 5 л топлива в день! Днём его можно заглушить ПКМ, но ночью он ДОЛЖЕН работать, иначе начнётся рейд монстров.")),
                        RawFilteredPair.of(Text.literal("Топливо варится в Крекинг-Котле: Уголь + Медь/Железо + Канистра (крафтится из 2 палок и 2 меди).\n\nНе верьте тем, кто носит лица ваших друзей..."))
                ),
                true
        );
        book.set(DataComponentTypes.WRITTEN_BOOK_CONTENT, content);
        return book;
    }
}
