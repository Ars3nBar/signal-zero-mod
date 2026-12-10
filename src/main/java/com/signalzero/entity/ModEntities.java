package com.signalzero.entity;

import com.signalzero.SignalZeroMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<SignalVehicleEntity> MOTORCYCLE = registerVehicle("motorcycle", 1.2f, 1.3f, 0.48f, 10, 1, 1);
    public static final EntityType<SignalVehicleEntity> HUMMER = registerVehicle("hummer", 2.4f, 1.9f, 0.36f, 25, 4, 2);
    public static final EntityType<SignalVehicleEntity> KAMAZ = registerVehicle("kamaz", 2.8f, 2.8f, 0.30f, 40, 6, 3);
    public static final EntityType<SignalVehicleEntity> BTR = registerVehicle("btr", 3.0f, 2.5f, 0.28f, 60, 4, 4);

    public static final EntityType<SignalMonsterEntity> FREQ_STALKER = registerMonster("freq_stalker", 1.2f, 3.2f, 0.32, 60.0, 9.0, 1);
    public static final EntityType<SignalMonsterEntity> PERIMETER_SHADOW = registerMonster("perimeter_shadow", 0.9f, 4.2f, 0.36, 45.0, 7.0, 2);
    public static final EntityType<SignalMonsterEntity> MIMIC = registerMonster("mimic", 0.7f, 1.95f, 0.34, 40.0, 8.0, 3);

    public static final EntityType<FinalBossEntity> FINAL_ENTITY = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SignalZeroMod.MOD_ID, "final_entity"),
            EntityType.Builder.create(FinalBossEntity::new, SpawnGroup.MONSTER)
                    .dimensions(40.0f, 80.0f)
                    .maxTrackingRange(64)
                    .build()
    );

    private static EntityType<SignalVehicleEntity> registerVehicle(String name, float w, float h, float speed, int maxFuel, int seats, int typeId) {
        return Registry.register(
                Registries.ENTITY_TYPE,
                Identifier.of(SignalZeroMod.MOD_ID, name),
                EntityType.Builder.<SignalVehicleEntity>create((t, world) -> new SignalVehicleEntity(t, world, speed, maxFuel, seats, typeId), SpawnGroup.MISC)
                        .dimensions(w, h)
                        .maxTrackingRange(32)
                        .build()
        );
    }

    private static EntityType<SignalMonsterEntity> registerMonster(String name, float w, float h, double speed, double hp, double dmg, int typeId) {
        EntityType<SignalMonsterEntity> type = Registry.register(
                Registries.ENTITY_TYPE,
                Identifier.of(SignalZeroMod.MOD_ID, name),
                EntityType.Builder.<SignalMonsterEntity>create((t, world) -> new SignalMonsterEntity(t, world, typeId), SpawnGroup.MONSTER)
                        .dimensions(w, h)
                        .maxTrackingRange(32)
                        .build()
        );
        FabricDefaultAttributeRegistry.register(type, HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, hp)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, speed)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, dmg)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0));
        return type;
    }

    public static void registerModEntities() {
        FabricDefaultAttributeRegistry.register(FINAL_ENTITY, HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 5000.0));
        SignalZeroMod.LOGGER.info("Регистрация транспорта и сущностей Сигнал-0...");
    }
}
