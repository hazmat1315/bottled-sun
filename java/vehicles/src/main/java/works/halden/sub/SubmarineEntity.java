package works.halden.sub;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;

/** A small submarine for a driver and a passenger. Past its rated depth the sea starts to win. */
public class SubmarineEntity extends HaldenCraft {
    private static final EntityDataAccessor<Integer> DATA_HULL = SynchedEntityData.defineId(SubmarineEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_SEA_LEVEL = SynchedEntityData.defineId(SubmarineEntity.class, EntityDataSerializers.INT);

    public static final int SLOTS = 27;
    /** How much of the hull sits in the water when it floats, in blocks. */
    public static final double WATERLINE = 1.0;

    private static final double DRAG = 0.92;
    private static final double DRAG_SIDE = 0.80;
    private static final double DRAG_VERTICAL = 0.86;
    private static final int LAMP_TICKS = 260;

    private int risingInAir;
    private int creakCooldown;

    public float propeller, propellerO;

    public SubmarineEntity(EntityType<? extends SubmarineEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_HULL, 0);
        builder.define(DATA_SEA_LEVEL, 63);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Hull", getHull());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setHull(tag.getInt("Hull"));
    }

    public int getHull() {
        return entityData.get(DATA_HULL);
    }

    public void setHull(int hull) {
        entityData.set(DATA_HULL, Mth.clamp(hull, 0, HullType.values().length - 1));
    }

    public HullType hullType() {
        return HullType.byId(getHull());
    }

    public int getRatedDepth() {
        return hullType().ratedDepth;
    }

    /** Blocks below this level's sea level while in water, otherwise 0. */
    public double getDepth() {
        return isInWater() ? Math.max(0.0, entityData.get(DATA_SEA_LEVEL) - getY()) : 0.0;
    }

    /** How many blocks deeper than the hull was built for. */
    public double getOverDepth() {
        return Math.max(0.0, getDepth() - getRatedDepth());
    }

    public boolean isLeaking() {
        return getIntegrity() < LEAKING;
    }

    @Override
    protected Item craftItem() {
        return HaldenSub.itemFor(hullType());
    }

    @Override
    public int seats() {
        return 2;
    }

    @Override
    protected Vec3 seatFeet(int seat) {
        return turned(0.0, -0.2, seat == 0 ? 0.35 : -0.65);
    }

    @Override
    public int getContainerSize() {
        return SLOTS;
    }

    /** The shulker box menu: same 27 slots, and it already refuses boxes inside boxes. */
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new ShulkerBoxMenu(id, inventory, this);
    }

    // ------------------------------------------------------------------ moving

    @Override
    protected void drive() {
        HullType hull = hullType();
        Vec3 v = getDeltaMovement();
        double wet = getFluidTypeHeight(NeoForgeMod.WATER_TYPE.value());
        boolean afloat = wet > 0.05;
        // thrust needs a wet propeller; on land it can only shuffle
        double grip = afloat ? Mth.clamp(wet / 0.8, 0.15, 1.0) : onGround() ? 0.06 : 0.0;

        float turn = (inRight ? 1F : 0F) - (inLeft ? 1F : 0F);
        turnSpeed = (turnSpeed + turn * 0.85F * (float) grip) * 0.8F;
        if (Math.abs(turnSpeed) < 0.01F) turnSpeed = 0F;
        setYRot(getYRot() + turnSpeed);

        double sin = -Mth.sin(getYRot() * Mth.DEG_TO_RAD);
        double cos = Mth.cos(getYRot() * Mth.DEG_TO_RAD);
        double ahead = v.x * sin + v.z * cos;
        double sideX = v.x - ahead * sin;
        double sideZ = v.z - ahead * cos;
        double push = ((inForward ? 1.0 : 0.0) - (inBack ? 0.45 : 0.0)) * hull.cruise * (1 - DRAG) / DRAG * grip;

        double vy = v.y;
        if (afloat) {
            ahead = (ahead + push) * DRAG;
            sideX *= DRAG_SIDE;
            sideZ *= DRAG_SIDE;
            double lift = hull.climb * (1 - DRAG_VERTICAL) / DRAG_VERTICAL;
            if (inUp) vy += lift * Mth.clamp((wet - WATERLINE) / 0.4, 0.0, 1.0);
            if (inDown) vy -= lift;
            if (wet < WATERLINE) {
                vy -= 0.04 * (1.0 - wet / WATERLINE);
            } else if (wet < 1.9 && !inDown) {
                vy += 0.014 * (wet - WATERLINE);
            }
            vy *= DRAG_VERTICAL;
        } else {
            double drag = onGround() ? 0.5 : 0.97;
            ahead = (ahead + push) * drag;
            sideX *= drag;
            sideZ *= drag;
            vy = (vy - 0.04) * 0.98;
        }
        if (Math.abs(vy) < 0.0008) vy = 0;
        setDeltaMovement(ahead * sin + sideX, vy, ahead * cos + sideZ);
        setXRot(0F);
    }

    @Override
    protected double speedLimit() {
        return hullType().cruise * 2.5;
    }

    @Override
    protected boolean strictHeight() {
        return true;
    }

    @Override
    protected boolean impossible(Vec3 step) {
        boolean supported = isInWater() || onGround();
        risingInAir = supported || step.y < -0.01 ? 0 : step.y > 0.01 ? risingInAir + 1 : risingInAir;
        if (risingInAir <= 30) return false;
        risingInAir = 0;
        return true;
    }

    // ------------------------------------------------------------------ server: pressure

    @Override
    protected void craftServerTick(ServerLevel level) {
        if (tickCount % 40 == 1) {
            entityData.set(DATA_SEA_LEVEL, level.getChunkSource().getGenerator().getSeaLevel());
            for (Entity rider : getPassengers()) if (rider instanceof Player player) lampsOn(player);
        }
        if (tickCount % 10 == 0) pressure();
    }

    private void pressure() {
        if (creakCooldown > 0) creakCooldown -= 10;
        double over = getOverDepth();
        if (over > 0) {
            if (creakCooldown <= 0) {
                creakCooldown = (int) Mth.clamp(70 - over, 20, 70) + random.nextInt(20);
                playSound(HaldenSub.S_CREAK.get(), (float) Math.min(1.4, 0.6 + over * 0.015), 0.6F + random.nextFloat() * 0.35F);
            }
            // half a second's worth: about 80 s of hull at 10 blocks too deep, 22 s at 50, 11 s at 110
            hurtTo(integrity - (float) (0.5 + over * 0.08) * 0.5F, null);
            if (gone) return;
        }
        if (integrity < LEAKING && isInWater() && getDepth() > 3) {
            if (random.nextInt(4) == 0) playSound(HaldenSub.S_LEAK.get(), 0.7F, 0.8F + random.nextFloat() * 0.4F);
            // leaks alone never finish the job
            if (over <= 0 && integrity > WRECK) setIntegrity(Math.max(WRECK, integrity - 0.05F));
        }
    }

    private static void lampsOn(Player player) {
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, LAMP_TICKS, 0, true, false, false));
    }

    private static void lampsOff(LivingEntity rider) {
        MobEffectInstance effect = rider.getEffect(MobEffects.NIGHT_VISION);
        if (effect != null && effect.isAmbient() && !effect.isVisible() && !effect.showIcon() && effect.endsWithin(LAMP_TICKS)) {
            rider.removeEffect(MobEffects.NIGHT_VISION);
        }
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (!level().isClientSide && passenger instanceof Player player) lampsOn(player);
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!level().isClientSide && passenger instanceof LivingEntity living) lampsOff(living);
    }

    @Override
    protected ParticleOptions wreckParticle() {
        return isInWater() ? ParticleTypes.BUBBLE_COLUMN_UP : ParticleTypes.POOF;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(1.2, 0.5, 1.2);
    }

    // ------------------------------------------------------------------ client looks

    @Override
    protected void craftClientTick() {
        double dx = getX() - xo, dy = getY() - yo, dz = getZ() - zo;
        double ahead = -dx * Mth.sin(getYRot() * Mth.DEG_TO_RAD) + dz * Mth.cos(getYRot() * Mth.DEG_TO_RAD);
        propellerO = propeller;
        propeller += (float) (ahead * 3.2) + (isVehicle() ? 0.05F : 0F);
        if (propeller > 1000F || propeller < -1000F) {
            float turns = Mth.TWO_PI * (int) (propeller / Mth.TWO_PI);
            propeller -= turns;
            propellerO -= turns;
        }
        tiltO = tilt;
        tilt += ((float) Mth.clamp(dy * 55.0, -11.0, 11.0) - tilt) * 0.12F;
        leanO = lean;
        lean += (Mth.clamp(Mth.wrapDegrees(getYRot() - yRotO) * 2.2F, -9F, 9F) - lean) * 0.15F;

        if (!isInWater()) return;
        if (Math.abs(ahead) > 0.06 && random.nextFloat() < 0.35F + Math.abs(ahead)) {
            Vec3 tail = turned((random.nextDouble() - 0.5) * 0.9, 1.05 + (random.nextDouble() - 0.5) * 0.9, -2.1);
            level().addParticle(ParticleTypes.BUBBLE, getX() + tail.x, getY() + tail.y, getZ() + tail.z, -dx, 0.02, -dz);
        }
        double over = getOverDepth();
        if (over > 0 && random.nextInt(3) == 0) {
            level().addParticle(ParticleTypes.BUBBLE_COLUMN_UP, getRandomX(0.6), getRandomY(), getRandomZ(0.6), 0, 0.05, 0);
        }
        if (isLeaking() && random.nextInt(Math.max(2, getIntegrity() / 4)) == 0) {
            Vec3 drip = turned((random.nextDouble() - 0.5) * 1.2, 1.7, random.nextDouble() * 1.6 - 0.9);
            level().addParticle(ParticleTypes.FALLING_WATER, getX() + drip.x, getY() + drip.y, getZ() + drip.z, 0, 0, 0);
        }
    }
}
