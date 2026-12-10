package com.signalzero.world;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public class SignalState extends PersistentState {
    public boolean worldInitialized = false;
    public int generatorFuel = 10; // 10 л в баке + 10 л (2 канистры) в сундуке на старте
    public boolean generatorOn = true;
    public int fuelTickCounter = 0;

    public int activeDishes = 0;
    public boolean inverterInstalled = false;
    public boolean autoDeleteWorld = false;
    public boolean gameEnded = false;
    public int endingType = 0; // 1-Основная, 2-Секретная, 3-Добрая, 4-Плохая

    public BlockPos basePos = BlockPos.ORIGIN;
    public BlockPos secretBunkerPos = BlockPos.ORIGIN;
    public List<BlockPos> dishPositions = new ArrayList<>();

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        nbt.putBoolean("worldInitialized", worldInitialized);
        nbt.putInt("generatorFuel", generatorFuel);
        nbt.putBoolean("generatorOn", generatorOn);
        nbt.putInt("fuelTickCounter", fuelTickCounter);
        nbt.putInt("activeDishes", activeDishes);
        nbt.putBoolean("inverterInstalled", inverterInstalled);
        nbt.putBoolean("autoDeleteWorld", autoDeleteWorld);
        nbt.putBoolean("gameEnded", gameEnded);
        nbt.putInt("endingType", endingType);
        nbt.putLong("basePos", basePos.asLong());
        nbt.putLong("secretBunkerPos", secretBunkerPos.asLong());

        long[] dishes = new long[dishPositions.size()];
        for (int i = 0; i < dishPositions.size(); i++) {
            dishes[i] = dishPositions.get(i).asLong();
        }
        nbt.putLongArray("dishPositions", dishes);
        return nbt;
    }

    public static SignalState createFromNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        SignalState state = new SignalState();
        state.worldInitialized = tag.getBoolean("worldInitialized");
        state.generatorFuel = tag.getInt("generatorFuel");
        state.generatorOn = tag.getBoolean("generatorOn");
        state.fuelTickCounter = tag.getInt("fuelTickCounter");
        state.activeDishes = tag.getInt("activeDishes");
        state.inverterInstalled = tag.getBoolean("inverterInstalled");
        state.autoDeleteWorld = tag.getBoolean("autoDeleteWorld");
        state.gameEnded = tag.getBoolean("gameEnded");
        state.endingType = tag.getInt("endingType");
        state.basePos = BlockPos.fromLong(tag.getLong("basePos"));
        state.secretBunkerPos = BlockPos.fromLong(tag.getLong("secretBunkerPos"));

        for (long l : tag.getLongArray("dishPositions")) {
            state.dishPositions.add(BlockPos.fromLong(l));
        }
        return state;
    }

    private static final Type<SignalState> TYPE = new Type<>(SignalState::new, SignalState::createFromNbt, null);

    public static SignalState getServerState(ServerWorld world) {
        MinecraftServer server = world.getServer();
        ServerWorld overworld = server.getWorld(World.OVERWORLD);
        PersistentStateManager manager = overworld.getPersistentStateManager();
        SignalState state = manager.getOrCreate(TYPE, "signal_zero_state");
        state.markDirty();
        return state;
    }

    public void addFuel(int liters) {
        this.generatorFuel = Math.min(20, this.generatorFuel + liters);
        markDirty();
    }

    public void triggerEnding(ServerWorld world, int type) {
        if (gameEnded) return;
        this.endingType = type;
        if (type != 3) {
            this.gameEnded = true;
        }
        markDirty();

        String title;
        String[] epilogue;

        switch (type) {
            case 2 -> {
                title = "§a§lКОНЦОВКА №2: УБЕЖИЩЕ В ГЛУБИНЕ (СЕКРЕТНАЯ)";
                epilogue = new String[]{
                        "§fВы запечатали гермодвери бункера «Ковчег-0» изнутри.",
                        "§7Спустя месяц второй отряд нашёл станцию «Маяк-12» пустой.",
                        "§7В отчёте написали: «Отряд бесследно исчез». Но глубоко под землёй жизнь продолжалась..."
                };
            }
            case 3 -> {
                title = "§b§lКОНЦОВКА №3: ПЕРЕГРУЗКА КОНТУРА (ДОБРАЯ)";
                epilogue = new String[]{
                        "§fИнвертор отразил лазерный луч Сущности обратно в разлом!",
                        "§aНебо над сектором очистилось, связь с Центром восстановлена.",
                        "§eВы переиграли протокол и выжили. Мир открыт для свободной игры!"
                };
            }
            case 4 -> {
                title = "§4§lКОНЦОВКА №4: ПОГАСШИЙ ПЕРИМЕТР (ПЛОХАЯ)";
                epilogue = new String[]{
                        "§cГенератор замолчал. Ночной рейд прорвал оборону станции.",
                        "§7Следующая смена увидит в окнах тех, кто носит ваши лица и говорит вашими голосами..."
                };
            }
            default -> {
                title = "§c§lКОНЦОВКА №1: ПРОТОКОЛ ЗАТМЕНИЯ (ОСНОВНАЯ)";
                epilogue = new String[]{
                        "§fДесять лучей сошлись над базой, и Сущность испепелила станцию «Маяк-12».",
                        "§7Спустя три недели спасатели нашли лишь оплавленную стеклянную воронку.",
                        "§7Выживших не обнаружено. Протокол «Сигнал-0» закрыт."
                };
            }
        }

        for (ServerPlayerEntity player : world.getPlayers()) {
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.MASTER, 1.0f, 0.6f);
            player.sendMessage(Text.literal("§0=========================================="), false);
            player.sendMessage(Text.literal(title), false);
            for (String line : epilogue) {
                player.sendMessage(Text.literal(line), false);
            }
            player.sendMessage(Text.literal("§0=========================================="), false);

            if (type != 3) {
                player.networkHandler.disconnect(Text.literal(title + "\n\n" + String.join("\n", epilogue)));
            }
        }
    }
}
