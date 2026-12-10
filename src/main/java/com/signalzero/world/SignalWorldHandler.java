package com.signalzero.world;

import com.signalzero.entity.ModEntities;
import com.signalzero.entity.SignalMonsterEntity;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

public class SignalWorldHandler {
    private static final Random RANDOM = new Random();
    private static int raidTickTimer = 0;

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.player;
            ServerWorld world = player.getServerWorld();
            SignalState state = SignalState.getServerState(world);

            // Если сюжет закончен и включено автоудаление/блокировка мира — не пускаем обратно
            if (state.gameEnded && state.autoDeleteWorld) {
                player.networkHandler.disconnect(Text.literal("§c§l[СИГНАЛ ПОТЕРЯН]\n§7Сектор «Маяк-12» уничтожен или запечатан. Создайте новый мир."));
                return;
            }

            if (!state.worldInitialized) {
                state.worldInitialized = true;
                BlockPos pPos = player.getBlockPos();

                // 1. Строим главную базу «Маяк-12»
                BlockPos serverPos = StructureGenerator.buildMainBase(world, pPos);
                state.basePos = serverPos;

                // 2. Строим разрушенные локации и секретный огромный бункер «Ковчег-0»
                DisasterGenerator.buildCrashedPlane(world, pPos.add(420, 0, -350));
                DisasterGenerator.buildGasStation(world, pPos.add(-380, 0, -410));
                DisasterGenerator.buildAlphaBunker(world, pPos.add(520, 0, 480));
                state.secretBunkerPos = DisasterGenerator.buildSecretArkBunker(world, pPos.add(-850, 0, 790));

                // 3. Строим 10 малых баз со спутниковыми тарелками по периметру (от 600 до 2200 блоков)
                for (int i = 0; i < 10; i++) {
                    double angle = (2 * Math.PI / 10.0) * i;
                    double radius = 650.0 + (i * 165.0);
                    int dx = pPos.getX() + (int) (Math.cos(angle) * radius);
                    int dz = pPos.getZ() + (int) (Math.sin(angle) * radius);
                    BlockPos dishTerm = StructureGenerator.buildSatellitePlatform(world, new BlockPos(dx, 64, dz), i, RANDOM);
                    state.dishPositions.add(dishTerm);
                }
                state.markDirty();
            }

            BlockPos bp = state.basePos;
            player.sendMessage(Text.literal("§6[СТАНЦИЯ «МАЯК-12»] §fБаза рядом: §aX=" + bp.getX() + " Z=" + bp.getZ() + " §7(Возьмите Журнал и Навигатор в сундуке!)"), false);
        });
    }

    public static void onServerTick(MinecraftServer server) {
        ServerWorld world = server.getWorld(World.OVERWORLD);
        if (world == null || world.getPlayers().isEmpty()) return;

        SignalState state = SignalState.getServerState(world);
        if (state.gameEnded) return;

        // 1. Расход топлива генератора: 5 литров за 1 игровой день (24 000 тиков = 1 литр каждые 4800 тиков / 4 мин)
        if (state.generatorOn && state.generatorFuel > 0) {
            state.fuelTickCounter++;
            if (state.fuelTickCounter >= 4800) {
                state.fuelTickCounter = 0;
                state.generatorFuel--;
                state.markDirty();

                if (state.generatorFuel == 2) {
                    broadcast(world, "§e[ВНИМАНИЕ] В генераторе базы осталось всего 2 литра топлива!");
                } else if (state.generatorFuel <= 0) {
                    state.generatorOn = false;
                    broadcast(world, "§c§l[ТРЕВОГА] ТОПЛИВО В ГЕНЕРАТОРЕ ЗАКОНЧИЛОСЬ! БАЗА ОБЕСТОЧЕНА!");
                }
            }
        }

        // 2. Ночной рейд монстров, если наступила ночь, а генератор выключен или пуст
        long timeOfDay = world.getTimeOfDay() % 24000;
        boolean isNight = timeOfDay >= 13000 && timeOfDay <= 23000;

        if (isNight && (!state.generatorOn || state.generatorFuel <= 0)) {
            raidTickTimer++;
            if (raidTickTimer == 1) {
                broadcast(world, "§4§l[СИРЕНА РЕЙДА] НОЧЬ БЕЗ ГЕНЕРАТОРА! МОНСТРЫ ШТУРМУЮТ БАЗУ!");
            }
            if (raidTickTimer % 300 == 0) { // Каждые 15 секунд спавн волны рейдеров
                ServerPlayerEntity target = world.getPlayers().get(RANDOM.nextInt(world.getPlayers().size()));
                world.playSound(null, target.getBlockPos(), SoundEvents.EVENT_RAID_HORN.value(), SoundCategory.HOSTILE, 1.5f, 0.7f);

                int mobChoice = RANDOM.nextInt(3);
                SignalMonsterEntity mob = switch (mobChoice) {
                    case 0 -> ModEntities.PERIMETER_SHADOW.create(world);
                    case 1 -> ModEntities.MIMIC.create(world);
                    default -> ModEntities.FREQ_STALKER.create(world);
                };
                if (mob != null) {
                    double angle = RANDOM.nextDouble() * Math.PI * 2;
                    mob.refreshPositionAndAngles(target.getX() + Math.cos(angle) * 24, target.getY(), target.getZ() + Math.sin(angle) * 24, 0, 0);
                    world.spawnEntity(mob);
                }
            }
        } else {
            raidTickTimer = 0;
        }
    }

    private static void broadcast(ServerWorld world, String msg) {
        for (ServerPlayerEntity p : world.getPlayers()) {
            p.sendMessage(Text.literal(msg), false);
        }
    }
}
