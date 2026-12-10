package com.signalzero.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.world.World;

public class FinalBossEntity extends HostileEntity {
    public FinalBossEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.ignoreCameraFrustum = true;
    }

    @Override
    public boolean shouldRender(double distance) { return true; }

    @Override
    public boolean damage(DamageSource source, float amount) { return false; }
}
