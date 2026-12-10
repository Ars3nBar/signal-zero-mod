package com.signalzero;

import com.signalzero.block.ModBlocks;
import com.signalzero.command.SignalCommand;
import com.signalzero.entity.ModEntities;
import com.signalzero.item.ModItems;
import com.signalzero.world.SignalWorldHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SignalZeroMod implements ModInitializer {
    public static final String MOD_ID = "signalzero";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Инициализация Сигнал-0: Протокол Затмения...");
        ModItems.registerModItems();
        ModBlocks.registerModBlocks();
        ModEntities.registerModEntities();
        SignalWorldHandler.register();

        ServerTickEvents.END_SERVER_TICK.register(SignalWorldHandler::onServerTick);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            SignalCommand.register(dispatcher);
        });
    }
}
