package works.halden.sub;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.Tags;

/**
 * The shuttle and the hauler. The nose follows the pilot's eyes, the keys push. Space gets the full engine; under the
 * weight of a proper planet the same engine only manages a low hover.
 */
public class ShipEntity extends HaldenCraft {
    private static final EntityDataAccessor<Integer> DATA_FUEL = SynchedEntityData.defineId(ShipEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_FLAGS = SynchedEntityData.defineId(ShipEntity.class, EntityDataSerializers.INT);

    public static final double LASER_RANGE = 24.0;
    /** Blocks the laser refuses, on top of unbreakable ones and anything with a block entity. */
    public static final TagKey<Block> LASER_PROOF = TagKey.create(Registries.BLOCK, HaldenSub.id("laser_proof"));

    /** What is left of the engine on an empty tank: enough to limp home. */
    private static final double RESERVE = 0.15;
    private static final double HOVER_TOP = 5.0;
    private static final double WEIGHT = 0.04;
    // fuel per tick
    private static final float BURN_THRUST = 0.10F, BURN_BOOST = 0.30F, BURN_NUDGE = 0.06F, BURN_IDLE = 0.015F, BURN_LASER = 0.20F;

    private final boolean space;
    private final double weight;

    private float fuel;
    private float laserPower = 1F;
    private boolean inBoost, inFire;
    private double hover;

    // the laser, server side
    private BlockPos cutting;
    private float cut;
    private int cutStage = -1;
    private int laserPause;
    private static ItemStack cutter;

    // looks, client only
    public float thrust, thrustO;
    public float gear = 1F, gearO = 1F;
    public Vec3 beamEnd;
    private boolean groundNear = true;

    public ShipEntity(EntityType<? extends ShipEntity> type, Level level) {
        super(type, level);
        this.space = isSpace(level);
        ResourceLocation id = level.dimension().location();
        // on Northstar's planets getGravity() is already scaled for us
        this.weight = !id.getNamespace().equals("bottledsun") ? 1.0 : id.getPath().equals("long_dark") ? 0.0 : id.getPath().equals("crater") ? 0.35 : 1.0;
    }

    /** Dimensions where the engine runs at full power. */
    public static boolean isSpace(Level level) {
        ResourceLocation id = level.dimension().location();
        return id.getNamespace().equals("northstar")
                || id.getNamespace().equals("bottledsun") && (id.getPath().equals("crater") || id.getPath().equals("long_dark"));
    }

    public ShipType shipType() {
        return getType() == HaldenSub.HAULER.get() ? ShipType.HAULER : ShipType.SHUTTLE;
    }

    // ------------------------------------------------------------------ data

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FUEL, 0);
        builder.define(DATA_FLAGS, 0);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Fuel", fuel);
        if (laserPower != 1F) tag.putFloat("LaserPower", laserPower);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setFuel(tag.getFloat("Fuel"));
        setLaserPower(tag.contains("LaserPower", Tag.TAG_ANY_NUMERIC) ? tag.getFloat("LaserPower") : 1F);
    }

    /** Fuel units left, rounded up, the same on both sides. */
    public int getFuel() {
        return entityData.get(DATA_FUEL);
    }

    public void setFuel(float value) {
        fuel = Float.isNaN(value) ? 0F : Mth.clamp(value, 0F, getMaxFuel());
        int shown = Mth.ceil(fuel);
        if (shown != getFuel()) entityData.set(DATA_FUEL, shown);
    }

    public int getMaxFuel() {
        return shipType().tank;
    }

    /** Multiplies laser damage and digging speed. For scripts that let the ships keep up with the story. */
    public float getLaserPower() {
        return laserPower;
    }

    public void setLaserPower(float value) {
        laserPower = Float.isNaN(value) ? 1F : Mth.clamp(value, 0F, 20F);
    }

    void setFlags(int flags) {
        entityData.set(DATA_FLAGS, flags);
    }

    private boolean flag(int bit) {
        return (entityData.get(DATA_FLAGS) & bit) != 0;
    }

    public boolean isFiring() {
        return flag(ShipControls.FIRE) && getFuel() > 0 && getControllingPassenger() != null;
    }

    /** Speed in blocks per second, from the last tick. */
    public double getSpeed() {
        return position().subtract(xo, yo, zo).length() * 20.0;
    }

    public boolean inSpace() {
        return space;
    }

    @Override
    protected void packExtra(ItemStack stack) {
        if (fuel >= 1F) stack.set(HaldenSub.FUEL.get(), (int) fuel);
    }

    @Override
    public void unpack(ItemStack stack) {
        super.unpack(stack);
        setFuel(stack.getOrDefault(HaldenSub.FUEL.get(), 0));
    }

    @Override
    public boolean tryFeed(Player player, ItemStack stack) {
        int value = ShuttleFuel.of(stack);
        int room = getMaxFuel() - getFuel();
        if (value <= 0 || room <= 0 || room * 2 < value && getFuel() > 0) return false; // do not waste a good canister on a sip
        if (!level().isClientSide) {
            setFuel(fuel + value);
            stack.consume(1, player);
            playSound(HaldenSub.S_REFUEL.get(), 0.8F, 0.9F + 0.4F * getFuel() / getMaxFuel());
            player.displayClientMessage(Component.translatable("entity.haldensub.fuelled", getFuel(), getMaxFuel()), true);
        }
        return true;
    }

    // ------------------------------------------------------------------ shape

    @Override
    protected Item craftItem() {
        return shipType() == ShipType.HAULER ? HaldenSub.HAULER_ITEM.get() : HaldenSub.SHUTTLE_ITEM.get();
    }

    @Override
    public int seats() {
        return shipType().eyes.length;
    }

    @Override
    public int getContainerSize() {
        return shipType().slots;
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return getContainerSize() == 27 ? new ShulkerBoxMenu(id, inventory, this) : new HoldMenu(id, inventory, this);
    }

    /** The eyes stay in the seat while the hull pitches; the feet hang below them. */
    @Override
    protected Vec3 seatFeet(int seat) {
        ShipType type = shipType();
        Vec3 eye = type.eyes[seat];
        Vec3 at = pitched(eye.x, eye.y - type.pivot, eye.z);
        return new Vec3(at.x, at.y + type.pivot - 1.62, at.z);
    }

    /** An offset from the pivot, pitched and turned with the hull. */
    private Vec3 pitched(double x, double y, double z) {
        double sin = Mth.sin(getXRot() * Mth.DEG_TO_RAD), cos = Mth.cos(getXRot() * Mth.DEG_TO_RAD);
        return turned(x, y * cos - z * sin, y * sin + z * cos);
    }

    @Override
    protected boolean turnsWithCraft(Entity passenger) {
        return passenger != getControllingPassenger();
    }

    @Override
    protected boolean topFirst() {
        return false;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return shipType() == ShipType.HAULER ? getBoundingBox().inflate(3.2, 1.2, 3.2) : getBoundingBox().inflate(1.8, 1.0, 1.8);
    }

    // ------------------------------------------------------------------ moving

    @Override
    protected double getDefaultGravity() {
        return WEIGHT;
    }

    /** A piloted ship is flying, not cheating: this is what the server's flight check looks at. */
    @Override
    public boolean isNoGravity() {
        return super.isNoGravity() || !level().isClientSide && getControllingPassenger() instanceof Player;
    }

    public void setTriggers(boolean boost, boolean fire) {
        inBoost = boost;
        inFire = fire;
    }

    /** The controls as the pilot's client holds them right now. */
    public int heldControls() {
        return (inForward ? ShipControls.FORWARD : 0) | (inBack ? ShipControls.BACK : 0) | (inLeft ? ShipControls.LEFT : 0) | (inRight ? ShipControls.RIGHT : 0)
                | (inUp ? ShipControls.UP : 0) | (inDown ? ShipControls.DOWN : 0) | (inBoost ? ShipControls.BOOST : 0) | (inFire ? ShipControls.FIRE : 0);
    }

    @Override
    protected void drive() {
        ShipType type = shipType();
        LivingEntity pilot = getControllingPassenger();
        boolean powered = getFuel() > 0;
        boolean steered = pilot != null && (!onGround() || inForward || inBack || inLeft || inRight || inUp);

        // the nose follows the pilot's eyes, with some weight behind it
        float yawGap = steered ? Mth.wrapDegrees(pilot.getYRot() - getYRot()) : 0F;
        turnSpeed += (Mth.clamp(yawGap * 0.16F, -type.turn, type.turn) - turnSpeed) * 0.3F;
        if (Math.abs(turnSpeed) < 0.01F) turnSpeed = 0F;
        setYRot(getYRot() + turnSpeed);
        float wantPitch = steered && space ? Mth.clamp(pilot.getXRot(), -type.dive, type.dive) : 0F;
        setXRot(getXRot() + Mth.clamp((wantPitch - getXRot()) * 0.12F, -type.turn * 0.8F, type.turn * 0.8F));

        double pull = getGravity() * weight;
        double high = pull > 1.0E-4 ? heightAboveGround() : 100.0;
        Vec3 v = pilot == null ? settle(getDeltaMovement(), pull, high)
                : space ? fly(type, getDeltaMovement(), powered, pull, high)
                : skim(type, getDeltaMovement(), powered, high);

        if (isInWater()) v = v.scale(0.9).add(0, 0.02, 0);
        // a soft floor over the void, except where Northstar has something waiting below
        double floor = level().getMinBuildHeight() + 8 - getY();
        if (floor > 0 && !level().dimension().location().getNamespace().equals("northstar")) v = new Vec3(v.x, Math.max(v.y, Math.min(0.5, floor * 0.1)), v.z);
        setDeltaMovement(v.lengthSqr() < 1.0E-6 ? Vec3.ZERO : v);
    }

    /** Full power: thrust along the nose, momentum, and an assist that brakes when you let go. */
    private Vec3 fly(ShipType type, Vec3 v, boolean powered, double pull, double high) {
        boolean any = inForward || inBack || inLeft || inRight || inUp || inDown;
        double keep = any ? powered ? 0.97 : 0.985 : powered ? 0.94 : 0.997;
        if (any) {
            double a = type.cruise * (powered ? 1.0 : RESERVE) * (1 - keep) / keep;
            Vec3 nose = Vec3.directionFromRotation(getXRot(), getYRot());
            Vec3 right = Vec3.directionFromRotation(0F, getYRot() + 90F);
            double along = v.dot(nose);
            v = nose.scale(along).add(v.subtract(nose.scale(along)).scale(powered ? 0.955 : 1.0)); // bite into the turn
            double main = (inForward ? inBoost && powered ? type.boost : 1.0 : 0.0) - (inBack ? 0.5 : 0.0);
            double side = (inRight ? 0.5 : 0.0) - (inLeft ? 0.5 : 0.0);
            double lift = (inUp ? 0.6 : 0.0) - (inDown ? 0.6 : 0.0);
            v = v.add(nose.scale(a * main)).add(right.scale(a * side)).add(0, a * lift, 0);
        }
        v = v.scale(keep);
        if (!powered && pull > 1.0E-4 && !inUp) return new Vec3(v.x, descend(v.y, high, 0.5), v.z);
        if (pull > 1.0E-4 && high < 0.08 && !inUp) v = new Vec3(v.x * 0.85, Math.min(v.y, -0.03), v.z * 0.85); // sit on the feet
        return v;
    }

    /** Under real gravity: a low hover that never gets far off the ground, and a long glide when it starts high. */
    private Vec3 skim(ShipType type, Vec3 v, boolean powered, double high) {
        double keep = 0.93;
        double a = type.hover * (powered ? 1.0 : RESERVE) * (1 - keep) / keep;
        Vec3 nose = Vec3.directionFromRotation(0F, getYRot());
        Vec3 right = Vec3.directionFromRotation(0F, getYRot() + 90F);
        double main = (inForward ? inBoost && powered ? 1.5 : 1.0 : 0.0) - (inBack ? 0.5 : 0.0);
        double side = (inRight ? 0.6 : 0.0) - (inLeft ? 0.6 : 0.0);
        double x = (v.x + nose.x * a * main + right.x * a * side) * keep;
        double z = (v.z + nose.z * a * main + right.z * a * side) * keep;
        double y;
        if (!powered) {
            y = descend(v.y, high, 1.0);
        } else if (high > HOVER_TOP + 3) {
            hover = 2.5;
            double sink = Mth.clamp((high - hover) * 0.025, 0.08, 1.4) * (inUp ? 0.4 : inDown ? 1.3 : 1.0);
            y = v.y + (-sink - v.y) * 0.08;
        } else {
            hover = Mth.clamp(hover + (inUp ? 0.07 : 0.0) - (inDown ? 0.09 : 0.0), 0.0, HOVER_TOP);
            y = (v.y + Mth.clamp((hover - high) * 0.03, -0.04, 0.06)) * 0.82;
            if (hover <= 0.01) y = Math.min(y, -0.03);
        }
        if (onGround() && hover <= 0.01) {
            x *= 0.6;
            z *= 0.6;
        }
        return new Vec3(x, y, z);
    }

    /** Nobody at the stick: park in space, land everywhere else. */
    private Vec3 settle(Vec3 v, double pull, double high) {
        hover = 0;
        if (pull <= 1.0E-4) return v.scale(0.95);
        double keep = onGround() ? 0.6 : 0.97;
        return new Vec3(v.x * keep, descend(v.y, high, 1.0), v.z * keep);
    }

    private static double descend(double vy, double high, double fastest) {
        double sink = Mth.clamp(high * 0.03, 0.06, fastest);
        return vy + (-sink - vy) * 0.08;
    }

    /** One short look down, then the height map. */
    public double heightAboveGround() {
        Vec3 from = position().add(0, 0.05, 0);
        BlockHitResult hit = level().clip(new ClipContext(from, from.add(0, -10, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
        if (hit.getType() == HitResult.Type.BLOCK) return Math.max(0, getY() - hit.getLocation().y);
        double above = getY() - level().getHeight(Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ());
        return above > 10 ? above : 10;
    }

    @Override
    protected double speedLimit() {
        return shipType().cruise * shipType().boost * 1.5;
    }

    @Override
    protected double bumpSpeed() {
        return 0.28;
    }

    @Override
    protected void bailOut(Entity rider) {
        if (rider instanceof LivingEntity living) living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 400, 0));
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        setTriggers(false, false);
        if (!level().isClientSide && getControllingPassenger() == null) {
            setFlags(0);
            stopCutting();
        }
    }

    // ------------------------------------------------------------------ server: fuel and laser

    @Override
    protected void craftServerTick(ServerLevel level) {
        if (!(getControllingPassenger() instanceof ServerPlayer pilot)) return;
        if (fuel > 0F) {
            float burn = flag(ShipControls.FORWARD) ? flag(ShipControls.BOOST) ? BURN_BOOST : BURN_THRUST
                    : flag(ShipControls.BACK | ShipControls.LEFT | ShipControls.RIGHT | ShipControls.UP | ShipControls.DOWN) ? BURN_NUDGE
                    : onGround() || Math.abs(getY() - yo) < 1.0E-4 && !space ? 0F : BURN_IDLE;
            boolean firing = flag(ShipControls.FIRE) && laserPause <= 0;
            if (firing) burn += BURN_LASER;
            if (burn > 0F) {
                setFuel(fuel - burn * shipType().thirst);
                if (fuel <= 0F) pilot.displayClientMessage(Component.translatable("entity.haldensub.empty"), true);
            }
            if (laserPause > 0) laserPause--;
            if (firing) {
                laser(level, pilot);
                return;
            }
        }
        stopCutting();
    }

    private void laser(ServerLevel level, ServerPlayer pilot) {
        Vec3 from = pilot.getEyePosition();
        Vec3 to = from.add(pilot.getLookAngle().scale(LASER_RANGE));
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, this));
        Vec3 end = hit.getType() == HitResult.Type.BLOCK ? hit.getLocation() : to;

        if (tickCount % 10 == 0) {
            EntityHitResult body = ProjectileUtil.getEntityHitResult(level, this, from, end, new AABB(from, end).inflate(1.0),
                    e -> e instanceof Enemy && e.isAlive() && e.isPickable() && !hasIndirectPassenger(e));
            if (body != null) {
                body.getEntity().hurt(damageSources().playerAttack(pilot), 4F * shipType().laser * laserPower);
                stopCutting();
                return;
            }
        }
        if (hit.getType() != HitResult.Type.BLOCK) {
            stopCutting();
            return;
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        float hardness = state.getDestroySpeed(level, pos);
        if (!canCut(level, pilot, pos, state, hardness)) {
            stopCutting();
            return;
        }
        if (!pos.equals(cutting)) {
            stopCutting();
            cutting = pos.immutable();
        }
        cut += shipType().laser * laserPower / (hardness * 14F + 3F);
        if (cut >= 1F) {
            stopCutting();
            breakInto(level, pilot, pos, state);
        } else {
            int stage = (int) (cut * 10F);
            if (stage != cutStage) level.destroyBlockProgress(getId(), pos, cutStage = stage);
        }
    }

    /** Rock, soil and ore that a diamond pick could take. Never machines, never the unbreakable. */
    private static boolean canCut(ServerLevel level, ServerPlayer pilot, BlockPos pos, BlockState state, float hardness) {
        if (hardness < 0F || state.isAir() || state.hasBlockEntity() || state.is(LASER_PROOF)) return false;
        if (!state.is(BlockTags.MINEABLE_WITH_PICKAXE) && !state.is(BlockTags.MINEABLE_WITH_SHOVEL) && !state.is(Tags.Blocks.ORES)) return false;
        if (state.requiresCorrectToolForDrops() && !cutter().isCorrectToolForDrops(state) && !state.is(BlockTags.MINEABLE_WITH_SHOVEL)) return false;
        return pilot.mayBuild() && level.mayInteract(pilot, pos);
    }

    private static ItemStack cutter() {
        if (cutter == null) cutter = new ItemStack(Items.DIAMOND_PICKAXE);
        return cutter;
    }

    private void breakInto(ServerLevel level, ServerPlayer pilot, BlockPos pos, BlockState state) {
        if (cargo.stream().noneMatch(ItemStack::isEmpty)) {
            laserPause = 30;
            pilot.displayClientMessage(Component.translatable("entity.haldensub.hold_full"), true);
            return;
        }
        if (CommonHooks.fireBlockBreak(level, pilot.gameMode.getGameModeForPlayer(), pilot, pos, state).isCanceled()) {
            laserPause = 20;
            return;
        }
        List<ItemStack> drops = Block.getDrops(state, level, pos, null, pilot, cutter().copy());
        if (!level.destroyBlock(pos, false, pilot)) return;
        for (ItemStack drop : drops) {
            ItemStack rest = stow(drop);
            if (!rest.isEmpty()) Block.popResource(level, blockPosition(), rest);
        }
    }

    private void stopCutting() {
        if (cutting != null && cutStage >= 0) level().destroyBlockProgress(getId(), cutting, -1);
        cutting = null;
        cut = 0F;
        cutStage = -1;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide) stopCutting();
        super.remove(reason);
    }

    // ------------------------------------------------------------------ client looks

    @Override
    protected void craftClientTick() {
        LivingEntity pilot = getControllingPassenger();
        boolean powered = getFuel() > 0;
        float want = pilot == null ? 0F : !powered ? 0.12F
                : flag(ShipControls.FORWARD) ? flag(ShipControls.BOOST) ? 1.7F : 1F
                : flag(ShipControls.BACK | ShipControls.LEFT | ShipControls.RIGHT | ShipControls.UP | ShipControls.DOWN) ? 0.5F : 0.25F;
        thrustO = thrust;
        thrust += (want - thrust) * 0.2F;

        leanO = lean;
        float roll = Mth.wrapDegrees(getYRot() - yRotO) * 5F + (flag(ShipControls.RIGHT) ? 10F : 0F) - (flag(ShipControls.LEFT) ? 10F : 0F);
        lean += (Mth.clamp(onGround() ? 0F : roll, -30F, 30F) - lean) * 0.12F;

        if ((tickCount + getId()) % 5 == 0) {
            Vec3 from = position().add(0, 0.05, 0);
            groundNear = onGround() || level().clip(new ClipContext(from, from.add(0, -2.5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS;
        }
        gearO = gear;
        gear = Mth.clamp(gear + (groundNear || pilot == null ? 0.1F : -0.1F), 0F, 1F);

        if (thrust > 0.6F && random.nextInt(space ? 5 : 3) == 0) {
            ShipType type = shipType();
            double back = type == ShipType.HAULER ? -3.8 : -2.3;
            Vec3 at = pitched((random.nextBoolean() ? 1 : -1) * 0.85, 0, back).add(0, type.pivot, 0);
            Vec3 blow = Vec3.directionFromRotation(getXRot(), getYRot()).scale(-0.15);
            level().addParticle(space ? ParticleTypes.END_ROD : ParticleTypes.SMOKE, getX() + at.x, getY() + at.y, getZ() + at.z, blow.x, blow.y, blow.z);
        }

        boolean firing = isFiring();
        noCulling = firing;
        if (!firing) {
            beamEnd = null;
            return;
        }
        Vec3 eye = pilot.getEyePosition();
        Vec3 to = eye.add(pilot.getLookAngle().scale(LASER_RANGE));
        BlockHitResult hit = level().clip(new ClipContext(eye, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, this));
        beamEnd = hit.getLocation();
        if (hit.getType() == HitResult.Type.BLOCK) {
            level().addParticle(random.nextInt(4) == 0 ? ParticleTypes.LAVA : ParticleTypes.ELECTRIC_SPARK, beamEnd.x, beamEnd.y, beamEnd.z,
                    random.nextGaussian() * 0.3, random.nextGaussian() * 0.3, random.nextGaussian() * 0.3);
        }
    }

    /** Where the beam leaves the hull, relative to the ship. */
    public Vec3 muzzle() {
        ShipType type = shipType();
        Vec3 at = type == ShipType.HAULER ? pitched(0, -1.0, 1.9) : pitched(0, -0.65, 1.9);
        return at.add(0, type.pivot, 0);
    }
}
