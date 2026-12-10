package com.signalzero.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.world.World;

import java.util.List;

public class SignalMonsterEntity extends HostileEntity {
    public final int monsterType; // 1-Страж Частот, 2-Тень Периметра, 3-Двойник
    private boolean disguised = false;

    public SignalMonsterEntity(EntityType<? extends HostileEntity> type, World world, int monsterType) {
        super(type, world);
        this.monsterType = monsterType;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 24.0f));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient && monsterType == 3 && !disguised && this.getWorld() instanceof ServerWorld sw) {
            disguised = true;
            List<ServerPlayerEntity> players = sw.getPlayers();
            if (!players.isEmpty()) {
                ServerPlayerEntity victim = players.get(this.random.nextInt(players.size()));
                this.setCustomName(Text.literal(victim.getName().getString()));
                this.setCustomNameVisible(true);
            }
        }
    }
}
