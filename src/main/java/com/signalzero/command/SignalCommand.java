package com.signalzero.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.signalzero.entity.ModEntities;
import com.signalzero.world.SignalState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public class SignalCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("signal")
                .then(CommandManager.literal("base")
                        .requires(src -> src.hasPermissionLevel(2))
                        .executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            BlockPos bp = SignalState.getServerState(p.getServerWorld()).basePos;
                            p.teleport(p.getServerWorld(), bp.getX() + 0.5, bp.getY() + 1.0, bp.getZ() - 2.0, 0, 0);
                            p.sendMessage(Text.literal("§a[СИГНАЛ-0] Телепортация на станцию «Маяк-12»."), false);
                            return 1;
                        }))
                .then(CommandManager.literal("bunker")
                        .requires(src -> src.hasPermissionLevel(2))
                        .executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            BlockPos sp = SignalState.getServerState(p.getServerWorld()).secretBunkerPos;
                            p.teleport(p.getServerWorld(), sp.getX() + 0.5, sp.getY() + 1.0, sp.getZ() + 0.5, 0, 0);
                            p.sendMessage(Text.literal("§6[СИГНАЛ-0] Телепортация в секретный бункер «Ковчег-0»."), false);
                            return 1;
                        }))
                .then(CommandManager.literal("autodelete")
                        .requires(src -> src.hasPermissionLevel(2))
                        .then(CommandManager.argument("enabled", BoolArgumentType.bool())
                                .executes(ctx -> {
                                    boolean val = BoolArgumentType.getBool(ctx, "enabled");
                                    ServerWorld w = ctx.getSource().getWorld();
                                    SignalState s = SignalState.getServerState(w);
                                    s.autoDeleteWorld = val;
                                    s.markDirty();
                                    ctx.getSource().sendMessage(Text.literal("§e[СИГНАЛ-0] Автоудаление/блокировка мира после концовки: " + (val ? "§cВКЛЮЧЕНО" : "§aВЫКЛЮЧЕНО")));
                                    return 1;
                                })))
                .then(CommandManager.literal("spawn")
                        .requires(src -> src.hasPermissionLevel(2))
                        .then(CommandManager.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    String name = StringArgumentType.getString(ctx, "name").toLowerCase();
                                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                                    ServerWorld w = p.getServerWorld();
                                    EntityType<?> type = switch (name) {
                                        case "moto" -> ModEntities.MOTORCYCLE;
                                        case "hummer" -> ModEntities.HUMMER;
                                        case "kamaz" -> ModEntities.KAMAZ;
                                        case "btr" -> ModEntities.BTR;
                                        case "stalker" -> ModEntities.FREQ_STALKER;
                                        case "shadow" -> ModEntities.PERIMETER_SHADOW;
                                        case "mimic" -> ModEntities.MIMIC;
                                        case "boss" -> ModEntities.FINAL_ENTITY;
                                        default -> null;
                                    };
                                    if (type != null) {
                                        Entity e = type.create(w);
                                        if (e != null) {
                                            e.refreshPositionAndAngles(p.getX() + 4, p.getY(), p.getZ() + 4, p.getYaw(), 0);
                                            w.spawnEntity(e);
                                            p.sendMessage(Text.literal("§a[СИГНАЛ-0] Заспавнен объект: " + name), false);
                                        }
                                    } else {
                                        p.sendMessage(Text.literal("§cДоступно: moto, hummer, kamaz, btr, stalker, shadow, mimic, boss"), false);
                                    }
                                    return 1;
                                })))
                .then(CommandManager.literal("secret_ending")
                        .executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            SignalState.getServerState(p.getServerWorld()).triggerEnding(p.getServerWorld(), 2);
                            return 1;
                        }))
                .then(CommandManager.literal("ignore_order")
                        .executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            p.sendMessage(Text.literal("§7Вы закрыли папку. Путь назад к тарелкам открыт..."), true);
                            return 1;
                        })));
    }
}
