package com.signalzero.entity;

import com.signalzero.item.FuelCanisterItem;
import com.signalzero.item.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class SignalVehicleEntity extends Entity {
    private static final TrackedData<Integer> FUEL = DataTracker.registerData(SignalVehicleEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Float> TURRET_YAW = DataTracker.registerData(SignalVehicleEntity.class, TrackedDataHandlerRegistry.FLOAT);

    public final float maxSpeed;
    public final int maxFuel;
    public final int maxSeats;
    public final int vehicleType;
    private int fuelBurnTimer = 0;
    private int shootCooldown = 0;
    private float currentSpeed = 0.0f;

    public SignalVehicleEntity(EntityType<?> type, World world, float maxSpeed, int maxFuel, int maxSeats, int vehicleType) {
        super(type, world);
        this.maxSpeed = maxSpeed;
        this.maxFuel = maxFuel;
        this.maxSeats = maxSeats;
        this.vehicleType = vehicleType;
    }

    @Override
    public float getStepHeight() {
        return 1.25f;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(FUEL, 6);
        builder.add(TURRET_YAW, 0.0f);
    }

    public int getFuel() { return this.dataTracker.get(FUEL); }
    public void setFuel(int f) { this.dataTracker.set(FUEL, Math.max(0, Math.min(maxFuel, f))); }
    public float getTurretYaw() { return this.dataTracker.get(TURRET_YAW); }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (!this.getWorld().isClient) {
            if (stack.isOf(ModItems.FUEL_CANISTER)) {
                int liters = 5 - stack.getDamage();
                int space = maxFuel - getFuel();
                if (space <= 0) {
                    player.sendMessage(Text.literal("§e[ТРАНСПОРТ] Бак уже полон (" + getFuel() + "/" + maxFuel + " л)!"), true);
                    return ActionResult.SUCCESS;
                }
                int poured = Math.min(liters, space);
                setFuel(getFuel() + poured);
                FuelCanisterItem.consumeLiters(player, stack, poured);
                this.getWorld().playSound(null, this.getBlockPos(), SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.NEUTRAL, 1.0f, 0.9f);
                player.sendMessage(Text.literal("§a[ЗАПРАВКА] Залито " + poured + " л. В баке: §f" + getFuel() + "/" + maxFuel + " л"), true);
                return ActionResult.SUCCESS;
            }

            if (this.vehicleType == 4 && this.hasPassenger(player) && stack.isOf(ModItems.BTR_AMMO)) {
                fireBtrCannon(player, stack);
                return ActionResult.SUCCESS;
            }

            if (getFuel() <= 0 && !this.hasPassengers()) {
                player.sendMessage(Text.literal("§c[БАК ПУСТ] Заправьте транспорт канистрой с топливом! (0/" + maxFuel + " л)"), true);
                return ActionResult.SUCCESS;
            }

            if (this.getPassengerList().size() < maxSeats) {
                player.startRiding(this);
                player.sendMessage(Text.literal("§6[ТРАНСПОРТ] Топливо: §a" + getFuel() + "/" + maxFuel + " л §7(Управление: W/S + поворот мыши)"), true);
                return ActionResult.SUCCESS;
            }
        }
        return ActionResult.SUCCESS;
    }

    private void fireBtrCannon(PlayerEntity gunner, ItemStack ammoStack) {
        if (shootCooldown > 0) return;
        shootCooldown = 25;
        ammoStack.decrement(1);

        Vec3d look = gunner.getRotationVector();
        Vec3d spawnPos = this.getPos().add(0, 2.6, 0).add(look.multiply(2.2));
        SmallFireballEntity shell = new SmallFireballEntity(this.getWorld(), gunner, look.multiply(3.5));
        shell.setPosition(spawnPos);
        this.getWorld().spawnEntity(shell);

        this.getWorld().playSound(null, this.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.4f, 1.4f);
        if (this.getWorld() instanceof ServerWorld sw) {
            sw.createExplosion(gunner, spawnPos.x + look.x * 18, spawnPos.y + look.y * 18, spawnPos.z + look.z * 18, 2.2f, false, World.ExplosionSourceType.NONE);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (shootCooldown > 0) shootCooldown--;

        double velY = this.isOnGround() ? -0.05 : this.getVelocity().y - 0.08;

        Entity driver = this.getFirstPassenger();
        if (driver instanceof LivingEntity living) {
            // Плавный поворот корпуса в сторону взгляда водителя
            float yawDiff = living.getYaw() - this.getYaw();
            while (yawDiff > 180) yawDiff -= 360;
            while (yawDiff < -180) yawDiff += 360;
            this.setYaw(this.getYaw() + yawDiff * 0.25f);

            Entity gunner = this.getPassengerList().size() > 1 ? this.getPassengerList().get(1) : driver;
            if (!this.getWorld().isClient) {
                this.dataTracker.set(TURRET_YAW, gunner.getYaw());
            }

            float forward = living.forwardSpeed;
            if (forward > 0.05f && getFuel() > 0) {
                currentSpeed = Math.min(maxSpeed, currentSpeed + 0.04f);
            } else if (forward < -0.05f && getFuel() > 0) {
                currentSpeed = Math.max(-maxSpeed * 0.45f, currentSpeed - 0.04f);
            } else {
                currentSpeed *= 0.85f;
                if (Math.abs(currentSpeed) < 0.01f) currentSpeed = 0f;
            }

            if (Math.abs(currentSpeed) > 0.01f && !this.getWorld().isClient) {
                fuelBurnTimer++;
                int burnRate = (vehicleType == 1) ? 3600 : (vehicleType == 4 ? 1800 : 2400);
                if (fuelBurnTimer >= burnRate) {
                    fuelBurnTimer = 0;
                    setFuel(getFuel() - 1);
                    if (getFuel() <= 0 && driver instanceof PlayerEntity p) {
                        p.sendMessage(Text.literal("§c[ДВИГАТЕЛЬ ЗАГЛОХ] Закончилось топливо!"), true);
                    }
                }
            }
        } else {
            currentSpeed *= 0.75f;
        }

        Vec3d dir = Vec3d.fromPolar(0, this.getYaw()).multiply(currentSpeed);
        this.setVelocity(dir.x, velY, dir.z);
        this.move(MovementType.SELF, this.getVelocity());
    }

    @Override
    protected void updatePassengerPosition(Entity passenger, PositionUpdater positionUpdater) {
        int idx = this.getPassengerList().indexOf(passenger);
        double offsetX = (vehicleType == 1) ? 0.0 : ((idx % 2 == 0) ? -0.5 : 0.5);
        double offsetY = (vehicleType == 1) ? 0.75 : 1.05;
        double offsetZ = (vehicleType == 1) ? -0.1 : ((idx / 2) * -1.1 + 0.5);
        Vec3d rotated = new Vec3d(offsetX, offsetY, offsetZ).rotateY((float) Math.toRadians(-this.getYaw()));
        positionUpdater.accept(passenger, this.getX() + rotated.x, this.getY() + rotated.y, this.getZ() + rotated.z);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) { return this.getPassengerList().size() < maxSeats; }

    @Override
    public boolean canHit() { return true; }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) { setFuel(nbt.getInt("Fuel")); }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) { nbt.putInt("Fuel", getFuel()); }
}
