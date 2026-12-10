package com.signalzero.world;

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

public class DisasterGenerator {

    // 1. Разбитый транспортный самолёт «Борт-404» + Внедорожник Hummer H1
    public static void buildCrashedPlane(ServerWorld world, BlockPos center) {
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, center.getX(), center.getZ());
        BlockPos p = new BlockPos(center.getX(), y, center.getZ());

        for (int z = -18; z <= 18; z++) {
            int r = (Math.abs(z) > 13) ? 2 : 3;
            for (int dx = -r; dx <= r; dx++) {
                for (int dy = 0; dy <= r * 2; dy++) {
                    if (Math.abs(dx) == r || dy == 0 || dy == r * 2) {
                        world.setBlockState(p.add(dx, dy, z), Blocks.LIGHT_GRAY_CONCRETE.getDefaultState());
                    } else {
                        world.setBlockState(p.add(dx, dy, z), Blocks.AIR.getDefaultState());
                    }
                }
            }
        }
        world.setBlockState(p.add(8, 2, -2), Blocks.CAMPFIRE.getDefaultState());

        BlockPos chestPos = p.add(0, 1, 14);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState());
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setStack(0, new ItemStack(ModItems.FUEL_CANISTER, 2));
            chest.setStack(1, new ItemStack(ModItems.BTR_AMMO, 12));
            chest.setStack(2, makeNote("Чёрный ящик 404", "КВС Волков", "Приборы сошли с ума. Нас притянуло вниз магнитным лучом от тарелок..."));
        }

        SignalVehicleEntity hummer = ModEntities.HUMMER.create(world);
        if (hummer != null) {
            hummer.refreshPositionAndAngles(p.getX() + 12, p.getY() + 1, p.getZ() + 6, 45, 0);
            hummer.setFuel(10);
            world.spawnEntity(hummer);
        }
    }

    // 2. Заброшенная заправка «Горизонт» + Бронегрузовик КамАЗ Тайфун-К
    public static void buildGasStation(ServerWorld world, BlockPos center) {
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, center.getX(), center.getZ());
        BlockPos g = new BlockPos(center.getX(), y, center.getZ());

        for (int x = -8; x <= 8; x++) {
            for (int z = -6; z <= 6; z++) {
                world.setBlockState(g.add(x, 0, z), Blocks.GRAY_CONCRETE.getDefaultState());
                if (x >= 2 && (Math.abs(x) == 2 || x == 8 || Math.abs(z) == 6)) {
                    for (int dy = 1; dy <= 4; dy++) world.setBlockState(g.add(x, dy, z), Blocks.BRICKS.getDefaultState());
                }
                world.setBlockState(g.add(x, 5, z), Blocks.RED_CONCRETE.getDefaultState());
            }
        }
        world.setBlockState(g.add(2, 1, 0), Blocks.AIR.getDefaultState());
        world.setBlockState(g.add(2, 2, 0), Blocks.AIR.getDefaultState());

        BlockPos chestPos = g.add(6, 1, 4);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState());
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setStack(0, new ItemStack(ModItems.FUEL_CANISTER, 4));
            chest.setStack(1, new ItemStack(ModItems.EMPTY_CANISTER, 4));
            chest.setStack(2, new ItemStack(Items.COPPER_INGOT, 16));
        }

        SignalVehicleEntity kamaz = ModEntities.KAMAZ.create(world);
        if (kamaz != null) {
            kamaz.refreshPositionAndAngles(g.getX() - 4, g.getY() + 1, g.getZ(), 0, 0);
            kamaz.setFuel(18);
            world.spawnEntity(kamaz);
        }
    }

    // 3. Подземный командный бункер «Альфа» + БТР-82А со стрельбой
    public static void buildAlphaBunker(ServerWorld world, BlockPos center) {
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, center.getX(), center.getZ());
        BlockPos b = new BlockPos(center.getX(), y, center.getZ());

        for (int x = -10; x <= 10; x++) {
            for (int z = -10; z <= 10; z++) {
                world.setBlockState(b.add(x, 0, z), Blocks.POLISHED_DEEPSLATE.getDefaultState());
                for (int dy = 1; dy <= 5; dy++) {
                    if (Math.abs(x) == 10 || Math.abs(z) == 10 || dy == 5) {
                        world.setBlockState(b.add(x, dy, z), Blocks.IRON_BLOCK.getDefaultState());
                    } else {
                        world.setBlockState(b.add(x, dy, z), Blocks.AIR.getDefaultState());
                    }
                }
            }
        }
        for (int z = -10; z <= -7; z++) {
            for (int dx = -2; dx <= 2; dx++)
                for (int dy = 1; dy <= 3; dy++) world.setBlockState(b.add(dx, dy, z), Blocks.AIR.getDefaultState());
        }

        BlockPos chestPos = b.add(7, 1, 7);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState());
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setStack(0, new ItemStack(ModItems.BTR_AMMO, 32));
            chest.setStack(1, new ItemStack(ModItems.FUEL_CANISTER, 3));
            chest.setStack(2, makeNote("Отчёт «Затмение»", "Д-р Кравцов", "Тарелки не передают сигнал — они наводят орбитальный удар! Спастись можно только установив Инвертор Частот в сервер базы при 20 л топлива!"));
        }

        SignalVehicleEntity btr = ModEntities.BTR.create(world);
        if (btr != null) {
            btr.refreshPositionAndAngles(b.getX(), b.getY() + 1, b.getZ(), 180, 0);
            btr.setFuel(25);
            world.spawnEntity(btr);
        }
    }

    // 4. Единственный Огромный Секретный Бункер «Ковчег-0» (Секретная концовка №2)
    public static BlockPos buildSecretArkBunker(ServerWorld world, BlockPos center) {
        BlockPos ark = new BlockPos(center.getX(), 25, center.getZ());

        for (int x = -16; x <= 16; x++) {
            for (int z = -16; z <= 16; z++) {
                for (int dy = 0; dy <= 8; dy++) {
                    if (Math.abs(x) == 16 || Math.abs(z) == 16 || dy == 0 || dy == 8) {
                        world.setBlockState(ark.add(x, dy, z), Blocks.REINFORCED_DEEPSLATE.getDefaultState());
                    } else {
                        world.setBlockState(ark.add(x, dy, z), Blocks.AIR.getDefaultState());
                    }
                }
            }
        }
        // Освещение и жилые блоки внутри огромного бункера
        for (int x = -12; x <= 12; x += 6) {
            for (int z = -12; z <= 12; z += 6) {
                world.setBlockState(ark.add(x, 7, z), Blocks.SEA_LANTERN.getDefaultState());
            }
        }
        world.setBlockState(ark.add(-12, 1, 0), Blocks.RED_BED.getDefaultState());
        world.setBlockState(ark.add(-12, 1, 2), Blocks.RED_BED.getDefaultState());
        world.setBlockState(ark.add(-12, 1, -2), Blocks.RED_BED.getDefaultState());

        // Сундук с припасами и Засекреченным Приказом №0
        BlockPos mainChest = ark.add(0, 1, 0);
        world.setBlockState(mainChest, Blocks.CHEST.getDefaultState());
        if (world.getBlockEntity(mainChest) instanceof ChestBlockEntity chest) {
            chest.setStack(0, new ItemStack(ModItems.SECRET_ORDER));
            chest.setStack(1, new ItemStack(Items.GOLDEN_APPLE, 32));
            chest.setStack(2, new ItemStack(Items.COOKED_BEEF, 64));
            chest.setStack(3, new ItemStack(Items.DIAMOND_BLOCK, 8));
        }

        // Шахта-лестница с поверхности до бункера
        int topY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ark.getX(), ark.getZ() - 15);
        for (int y = ark.getY() + 1; y <= topY; y++) {
            world.setBlockState(new BlockPos(ark.getX(), y, ark.getZ() - 15), Blocks.LADDER.getDefaultState());
        }

        return ark.add(0, 1, -4);
    }

    private static ItemStack makeNote(String title, String author, String text) {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        WrittenBookContentComponent content = new WrittenBookContentComponent(
                RawFilteredPair.of(title), author, 0, List.of(RawFilteredPair.of(Text.literal(text))), true
        );
        book.set(DataComponentTypes.WRITTEN_BOOK_CONTENT, content);
        return book;
    }
}
