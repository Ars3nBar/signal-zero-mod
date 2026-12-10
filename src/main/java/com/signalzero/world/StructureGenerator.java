package com.signalzero.world;

import com.signalzero.block.ModBlocks;
import com.signalzero.entity.ModEntities;
import com.signalzero.entity.SignalVehicleEntity;
import com.signalzero.item.ModItems;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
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

public class StructureGenerator {

    public static int getSafeSurfaceY(ServerWorld world, int x, int z) {
        world.getChunk(x >> 4, z >> 4); // Принудительно прогружаем чанк, чтобы не вернуло Y = -64
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (y < 60) {
            y = world.getSeaLevel() + 1;
        }
        return y;
    }

    public static BlockPos buildMainBase(ServerWorld world, BlockPos spawn) {
        BlockPos base = spawn.add(14, 0, 14);
        int y = getSafeSurfaceY(world, base.getX(), base.getZ());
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

        // Крыша с ограждением и радиовышкой
        for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
                world.setBlockState(base.add(x, 6, z), Blocks.SMOOTH_STONE_SLAB.getDefaultState());
                if (Math.abs(x) == 7 || Math.abs(z) == 7) {
                    world.setBlockState(base.add(x, 7, z), Blocks.IRON_BARS.getDefaultState());
                }
            }
        }
        for (int dy = 6; dy <= 22; dy++) world.setBlockState(base.add(6, dy, 6), Blocks.IRON_BARS.getDefaultState());
        world.setBlockState(base.add(6, 23, 6), Blocks.REDSTONE_BLOCK.getDefaultState());

        // Вход и наружные фонари
        world.setBlockState(base.add(0, 1, -7), Blocks.AIR.getDefaultState());
        world.setBlockState(base.add(0, 2, -7), Blocks.AIR.getDefaultState());
        world.setBlockState(base.add(-2, 3, -8), Blocks.LANTERN.getDefaultState());
        world.setBlockState(base.add(2, 3, -8), Blocks.LANTERN.getDefaultState());

        // Потолочные лампы
        world.setBlockState(base.add(-4, 5, -4), Blocks.REDSTONE_LAMP.getDefaultState());
        world.setBlockState(base.add(-4, 6, -4), Blocks.REDSTONE_BLOCK.getDefaultState());
        world.setBlockState(base.add(4, 5, 4), Blocks.REDSTONE_LAMP.getDefaultState());
        world.setBlockState(base.add(4, 6, 4), Blocks.REDSTONE_BLOCK.getDefaultState());
        world.setBlockState(base.add(0, 5, 0), Blocks.SEA_LANTERN.getDefaultState());

        // Живой интерьер: ковёр, картографический стол, бочки и стеллажи
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                world.setBlockState(base.add(x, 1, z), Blocks.GRAY_CARPET.getDefaultState());
            }
        }
        world.setBlockState(base.add(0, 1, 0), Blocks.CARTOGRAPHY_TABLE.getDefaultState());
        world.setBlockState(base.add(-6, 1, -2), Blocks.BARREL.getDefaultState());
        world.setBlockState(base.add(-6, 2, -2), Blocks.BARREL.getDefaultState());
        world.setBlockState(base.add(-6, 1, 0), Blocks.BOOKSHELF.getDefaultState());
        world.setBlockState(base.add(-6, 2, 0), Blocks.BOOKSHELF.getDefaultState());
        world.setBlockState(base.add(-6, 1, 2), Blocks.SMITHING_TABLE.getDefaultState());

        // Оборудование станции + таблички
        BlockPos genPos = base.add(-4, 1, 5);
        world.setBlockState(genPos, ModBlocks.BASE_GENERATOR.getDefaultState());
        world.setBlockState(genPos.up(), Blocks.IRON_BARS.getDefaultState());
        placeSign(world, genPos.south(), "ДИЗЕЛЬ-ГЕНЕРАТОР", "ПКМ: ВКЛ / ВЫКЛ", "Канистра: Залить");

        BlockPos boilerPos = base.add(-2, 1, 5);
        world.setBlockState(boilerPos, ModBlocks.CRACKING_BOILER.getDefaultState());
        world.setBlockState(boilerPos.up(), Blocks.LIGHTNING_ROD.getDefaultState());
        placeSign(world, boilerPos.south(), "КРЕКИНГ-КОТЁЛ", "Уголь + Металл", "+ Пустая канистра");

        BlockPos serverPos = base.add(0, 1, 5);
        world.setBlockState(serverPos, ModBlocks.MAIN_SERVER.getDefaultState());
        world.setBlockState(serverPos.up(), Blocks.BEACON.getDefaultState());
        placeSign(world, serverPos.south(), "ГЛАВНЫЙ СЕРВЕР", "Статус 10 тарелок", "и Инвертор Частот");

        // Жилой уголок для компании
        world.setBlockState(base.add(5, 1, -5), Blocks.RED_BED.getDefaultState());
        world.setBlockState(base.add(5, 1, -3), Blocks.BLUE_BED.getDefaultState());
        world.setBlockState(base.add(5, 1, 5), Blocks.CRAFTING_TABLE.getDefaultState());
        world.setBlockState(base.add(4, 1, 5), Blocks.FURNACE.getDefaultState());
        world.setBlockState(base.add(6, 1, 2), Blocks.CAULDRON.getDefaultState());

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

        // Разведывательный мотоцикл на площадке перед входом
        SignalVehicleEntity moto = ModEntities.MOTORCYCLE.create(world);
        if (moto != null) {
            moto.refreshPositionAndAngles(base.getX() - 4.0, base.getY() + 1.0, base.getZ() - 10.0, 0, 0);
            moto.setFuel(8);
            world.spawnEntity(moto);
        }

        return serverPos;
    }

    private static void placeSign(ServerWorld world, BlockPos pos, String l1, String l2, String l3) {
        world.setBlockState(pos, Blocks.OAK_SIGN.getDefaultState());
        if (world.getBlockEntity(pos) instanceof SignBlockEntity sign) {
            SignText text = new SignText()
                    .withMessage(0, Text.literal(l1))
                    .withMessage(1, Text.literal(l2))
                    .withMessage(2, Text.literal(l3));
            sign.setText(text, true);
        }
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
