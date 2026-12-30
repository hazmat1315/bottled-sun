package works.halden.sub;

import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/**
 * What the submarine and the ships share. The driver's client moves the craft (as with a vanilla boat) and the server
 * checks the result, keeps the hull integrity and the cargo, and decides when the hull has had enough.
 */
public abstract class HaldenCraft extends Entity implements Container, MenuProvider, HasCustomInventoryScreen {
    private static final EntityDataAccessor<Integer> DATA_INTEGRITY = SynchedEntityData.defineId(HaldenCraft.class, EntityDataSerializers.INT);

    public static final int REPAIR = 10;
    public static final int LEAKING = 40;
    /** Integrity of the wreck you get back after losing the hull. */
    public static final float WRECK = 5F;

    private static final List<TagKey<Item>> PLATES = List.of(plate("iron"), plate("copper"), plate("steel"), plate("titanium"));

    protected NonNullList<ItemStack> cargo = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
    protected float integrity = 100F;

    // controls, set by the driver's client every tick
    protected boolean inForward, inBack, inLeft, inRight, inUp, inDown;
    protected float turnSpeed;

    // smooth following for everybody who is not driving
    private int lerpSteps;
    private double lerpX, lerpY, lerpZ, lerpYRot, lerpXRot;

    // server bookkeeping
    private Vec3 lastPos;
    private Vec3 lastGoodPos;
    private final double[] speeds = new double[6];
    private int fastTicks;
    private int bumpCooldown;
    private int hitCooldown;
    private float breakProgress;
    protected boolean gone;

    // looks, client only
    public float tilt, tiltO;
    public float lean, leanO;
    public int hurtTime;

    protected HaldenCraft(EntityType<? extends HaldenCraft> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    private static TagKey<Item> plate(String metal) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "plates/" + metal));
    }

    // ------------------------------------------------------------------ what each craft answers for itself

    /** The bare item for this craft. */
    protected abstract Item craftItem();

    public abstract int seats();

    /** Where the feet of a rider are relative to the craft, already turned with it. */
    protected abstract Vec3 seatFeet(int seat);

    /** One tick of steering and physics. Only called where the craft is really being moved. */
    protected abstract void drive();

    protected abstract void craftServerTick(ServerLevel level);

    protected abstract void craftClientTick();

    /** Horizontal blocks per tick that an honest client never exceeds for long. */
    protected abstract double speedLimit();

    /** Speed from which running into things hurts. */
    protected double bumpSpeed() {
        return 0.17;
    }

    /** True once the last moves could not have been made honestly. */
    protected boolean impossible(Vec3 step) {
        return false;
    }

    /** Extra item data, such as fuel. */
    protected void packExtra(ItemStack stack) {}

    /** A chance to use what the player holds (fuel). Called on both sides. */
    public boolean tryFeed(Player player, ItemStack stack) {
        return false;
    }

    protected ParticleOptions wreckParticle() {
        return ParticleTypes.POOF;
    }

    protected String lostMessage() {
        return getType().getDescriptionId() + ".lost";
    }

    // ------------------------------------------------------------------ data

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_INTEGRITY, 100);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Integrity", integrity);
        ContainerHelper.saveAllItems(tag, cargo, registryAccess());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setIntegrity(tag.contains("Integrity", Tag.TAG_ANY_NUMERIC) ? tag.getFloat("Integrity") : 100F);
        cargo = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, cargo, registryAccess());
    }

    /** 0 to 100, rounded up, the same on both sides. */
    public int getIntegrity() {
        return entityData.get(DATA_INTEGRITY);
    }

    public void setIntegrity(float value) {
        integrity = Float.isNaN(value) ? 100F : Mth.clamp(value, 0F, 100F);
        entityData.set(DATA_INTEGRITY, Mth.ceil(integrity));
    }

    // ------------------------------------------------------------------ item in, item out

    public void unpack(ItemStack stack) {
        setIntegrity(Math.max(1F, CraftItem.integrity(stack)));
        stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(cargo);
        if (stack.has(DataComponents.CUSTOM_NAME)) setCustomName(stack.get(DataComponents.CUSTOM_NAME));
    }

    private ItemStack pack(float left, boolean withCargo) {
        ItemStack stack = new ItemStack(craftItem());
        if (left < 100F) stack.set(HaldenSub.INTEGRITY.get(), left);
        if (hasCustomName()) stack.set(DataComponents.CUSTOM_NAME, getCustomName());
        packExtra(stack);
        if (withCargo && !isEmpty()) {
            stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(cargo));
            cargo.clear();
        }
        return stack;
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(craftItem());
    }

    // ------------------------------------------------------------------ moving

    public void setInput(boolean forward, boolean back, boolean left, boolean right, boolean up, boolean down) {
        inForward = forward;
        inBack = back;
        inLeft = left;
        inRight = right;
        inUp = up;
        inDown = down;
    }

    @Override
    public void tick() {
        super.tick();
        if (isRemoved()) return; // Northstar moves things that pass the edge of space to the next dimension in there
        if (hurtTime > 0) hurtTime--;
        followServer();
        if (isControlledByLocalInstance()) {
            if (getControllingPassenger() == null) setInput(false, false, false, false, false, false);
            drive();
            move(MoverType.SELF, getDeltaMovement());
        } else {
            setDeltaMovement(Vec3.ZERO);
        }
        checkInsideBlocks();
        if (level() instanceof ServerLevel server) {
            if (hitCooldown > 0) hitCooldown--;
            if (bumpCooldown > 0) bumpCooldown--;
            if (breakProgress > 0F) breakProgress--;
            checkMovement(server);
            if (!gone) craftServerTick(server);
        } else {
            craftClientTick();
        }
    }

    private void followServer() {
        if (isControlledByLocalInstance()) {
            lerpSteps = 0;
            syncPacketPositionCodec(getX(), getY(), getZ());
        }
        if (lerpSteps > 0) {
            lerpPositionAndRotationStep(lerpSteps, lerpX, lerpY, lerpZ, lerpYRot, lerpXRot);
            lerpSteps--;
        }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpYRot = yRot;
        lerpXRot = xRot;
        lerpSteps = Math.max(3, steps);
    }

    @Override
    public double lerpTargetX() {
        return lerpSteps > 0 ? lerpX : getX();
    }

    @Override
    public double lerpTargetY() {
        return lerpSteps > 0 ? lerpY : getY();
    }

    @Override
    public double lerpTargetZ() {
        return lerpSteps > 0 ? lerpZ : getZ();
    }

    @Override
    public float lerpTargetXRot() {
        return lerpSteps > 0 ? (float) lerpXRot : getXRot();
    }

    @Override
    public float lerpTargetYRot() {
        return lerpSteps > 0 ? (float) lerpYRot : getYRot();
    }

    /** The driver's own client knows best how fast it is going. */
    @Override
    public void lerpMotion(double x, double y, double z) {
        if (!isControlledByLocalInstance()) super.lerpMotion(x, y, z);
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isPushedByFluid() {
        return false;
    }

    // the vanilla bubble columns are far too strong for something you steer
    @Override
    public void onAboveBubbleCol(boolean down) {
        onInsideBubbleColumn(down);
    }

    @Override
    public void onInsideBubbleColumn(boolean down) {
        Vec3 v = getDeltaMovement();
        setDeltaMovement(v.x, down ? Math.max(-0.12, v.y - 0.012) : Math.min(0.3, v.y + 0.02), v.z);
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        if (onGround && fallDistance > 4F && !level().isClientSide && getDeltaMovement().y < -0.35) hitHull(null, (fallDistance - 4F) * 1.5F);
        if (onGround || isInWater()) resetFallDistance();
        else if (y < 0) fallDistance -= (float) y;
    }

    // ------------------------------------------------------------------ server: bumps and honesty

    private void checkMovement(ServerLevel level) {
        Vec3 now = position();
        if (lastPos == null || lastGoodPos == null) {
            lastPos = lastGoodPos = now;
        }
        Vec3 step = now.subtract(lastPos);
        double speed = step.length();
        if (speed > 12.0) { // a teleport, not a dash
            forget(now);
            return;
        }
        System.arraycopy(speeds, 0, speeds, 1, speeds.length - 1);
        speeds[0] = speed;
        lastPos = now;

        // terrain: quick a moment ago, nearly still now, and touching something
        double before = (speeds[2] + speeds[3] + speeds[4] + speeds[5]) / 4.0;
        double after = (speeds[0] + speeds[1]) / 2.0;
        if (bumpCooldown == 0 && isVehicle() && before > bumpSpeed() && before < 4.0 && after < before * 0.3
                && !level.noCollision(this, getBoundingBox().inflate(0.15))) {
            bumpCooldown = 20;
            playSound(HaldenSub.S_BUMP.get(), 0.9F, 0.8F + random.nextFloat() * 0.3F);
            hurtTo(integrity - (float) Math.min(25.0, (before - bumpSpeed() + 0.05) * 16.0), null);
            if (gone) return;
        }

        if (!(getControllingPassenger() instanceof ServerPlayer driver)) {
            fastTicks = 0;
            lastGoodPos = now;
            return;
        }
        double flat = Math.sqrt(step.x * step.x + step.z * step.z);
        fastTicks = flat > speedLimit() ? fastTicks + 1 : Math.max(0, fastTicks - 1);
        if (impossible(step) || fastTicks > 20) {
            placeAt(driver, lastGoodPos);
        } else if (fastTicks == 0 && (step.y <= 0.01 || isInWater() || onGround() || !strictHeight())) {
            lastGoodPos = now;
        }
    }

    /** Whether going up in the air is suspicious in itself. */
    protected boolean strictHeight() {
        return false;
    }

    protected void placeAt(ServerPlayer driver, Vec3 at) {
        moveTo(at.x, at.y, at.z, getYRot(), getXRot());
        if (driver != null) driver.connection.send(new ClientboundMoveVehiclePacket(this));
        forget(at);
    }

    private void forget(Vec3 at) {
        lastPos = lastGoodPos = at;
        Arrays.fill(speeds, 0);
        fastTicks = 0;
    }

    /** Falling out of the world costs you the ride down, not the craft. */
    @Override
    protected void onBelowWorld() {
        if (level().isClientSide || gone) return;
        setDeltaMovement(Vec3.ZERO);
        placeAt(getControllingPassenger() instanceof ServerPlayer driver ? driver : null, new Vec3(getX(), level().getMinBuildHeight() + 8, getZ()));
    }

    // ------------------------------------------------------------------ damage and repair

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source)) return false;
        if (level().isClientSide || gone) return !isRemoved();
        if (source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypeTags.IS_FALL)) return false;
        Entity attacker = source.getEntity();
        // an empty craft is packed up like a boat: hit it a few times
        if (attacker instanceof Player player && source.getDirectEntity() == player && !isVehicle()) {
            markHurt();
            gameEvent(GameEvent.ENTITY_DAMAGE, player);
            if (player.getAbilities().instabuild) {
                gone = true;
                discard();
                return true;
            }
            if (!player.mayBuild()) return false;
            level().broadcastDamageEvent(this, source);
            playSound(HaldenSub.S_BUMP.get(), 0.4F, 1.4F);
            breakProgress += 10F + amount * 10F;
            if (breakProgress > 60F) packUp();
            return true;
        }
        hitHull(source, amount);
        return true;
    }

    /** Bites, arrows and blasts. A little, and not more often than twice a second. */
    public void hitHull(DamageSource source, float amount) {
        if (level().isClientSide || gone || amount <= 0F) return;
        boolean blast = source != null && source.is(DamageTypeTags.IS_EXPLOSION);
        if (hitCooldown > 0 && !blast) return;
        hitCooldown = 10;
        playSound(HaldenSub.S_BUMP.get(), 0.7F, 1.0F + random.nextFloat() * 0.3F);
        float cost = blast ? Math.min(35F, amount * 0.5F) : Mth.clamp(amount * 0.4F, 0.5F, 6F);
        hurtTo(integrity - cost, source);
    }

    protected void hurtTo(float value, DamageSource source) {
        if (gone) return;
        if (source != null) level().broadcastDamageEvent(this, source);
        setIntegrity(value);
        if (integrity <= 0F) breakUp();
    }

    @Override
    public void handleDamageEvent(DamageSource source) {
        hurtTime = 10;
    }

    private void packUp() {
        gone = true;
        drop(pack(integrity, true), false);
        playSound(HaldenSub.S_HATCH.get(), 1F, 0.7F);
        discard();
    }

    /** The hull gives up. Riders out, cargo out, and the wreck is left to be found again. */
    private void breakUp() {
        if (gone || !(level() instanceof ServerLevel level)) return;
        gone = true;
        level.playSound(null, getX(), getY(), getZ(), HaldenSub.S_IMPLODE.get(), SoundSource.NEUTRAL, 2.5F, 0.8F);
        double y = getY() + 1.0;
        level.sendParticles(ParticleTypes.EXPLOSION, getX(), y, getZ(), 3, 0.8, 0.5, 0.8, 0);
        level.sendParticles(wreckParticle(), getX(), y, getZ(), 60, 1.0, 0.8, 1.0, 0.2);
        for (Entity rider : getPassengers()) {
            rider.setAirSupply(rider.getMaxAirSupply());
            if (rider instanceof Player player) player.displayClientMessage(Component.translatable(lostMessage()), true);
            bailOut(rider);
        }
        ejectPassengers();
        dropCargo();
        drop(pack(WRECK, false), true);
        gameEvent(GameEvent.ENTITY_DIE);
        discard();
    }

    /** One last kindness for a rider about to be outside. */
    protected void bailOut(Entity rider) {}

    private void drop(ItemStack stack, boolean wreck) {
        ItemEntity item = new ItemEntity(level(), getX(), getY() + 0.8, getZ(), stack);
        item.setDefaultPickUpDelay();
        item.setUnlimitedLifetime();
        if (wreck) item.setGlowingTag(true);
        level().addFreshEntity(item);
    }

    private void dropCargo() {
        Containers.dropContents(level(), this, this);
        cargo.clear();
    }

    /** Whatever removes it for good, the cargo is never lost with it. */
    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide && reason.shouldDestroy() && !isEmpty()) dropCargo();
        super.remove(reason);
    }

    public static boolean isPlate(ItemStack stack) {
        return !stack.isEmpty() && PLATES.stream().anyMatch(stack::is);
    }

    public boolean tryRepair(Player player, ItemStack stack) {
        if (getIntegrity() >= 100 || !isPlate(stack)) return false;
        if (!level().isClientSide) {
            setIntegrity(integrity + REPAIR);
            stack.consume(1, player);
            playSound(HaldenSub.S_REPAIR.get(), 0.8F, 0.9F + random.nextFloat() * 0.3F);
            player.displayClientMessage(Component.translatable("entity.haldensub.repaired", getIntegrity()), true);
        }
        return true;
    }

    // ------------------------------------------------------------------ getting in and out

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (hasPassenger(player)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        if (tryRepair(player, held) || tryFeed(player, held)) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (player.isSecondaryUseActive()) {
            if (!level().isClientSide) openCustomInventoryScreen(player);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (getPassengers().size() >= seats()) return InteractionResult.PASS;
        if (level().isClientSide) return InteractionResult.SUCCESS;
        if (!player.startRiding(this)) return InteractionResult.PASS;
        playSound(HaldenSub.S_HATCH.get(), 0.7F, 1.1F);
        return InteractionResult.CONSUME;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return !gone && getPassengers().size() < seats();
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        setInput(false, false, false, false, false, false);
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof LivingEntity living ? living : super.getControllingPassenger();
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        // a sitting rider is hung up by the hips, 0.6 above the feet
        return seatFeet(Mth.clamp(getPassengers().indexOf(passenger), 0, seats() - 1)).add(0.0, 0.6, 0.0);
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        super.positionRider(passenger, callback);
        if (level().isClientSide && turnsWithCraft(passenger) && passenger instanceof Player player && player.isLocalPlayer()) {
            passenger.setYRot(passenger.getYRot() + Mth.wrapDegrees(getYRot() - yRotO)); // look along with the turn
        }
        clampRider(passenger);
    }

    /** Whether the view of this rider is carried along when the craft turns. */
    protected boolean turnsWithCraft(Entity passenger) {
        return true;
    }

    @Override
    public void onPassengerTurned(Entity passenger) {
        clampRider(passenger);
    }

    private void clampRider(Entity passenger) {
        passenger.setYBodyRot(getYRot());
        if (turnsWithCraft(passenger)) {
            float off = Mth.wrapDegrees(passenger.getYRot() - getYRot());
            float kept = Mth.clamp(off, -140F, 140F);
            passenger.yRotO += kept - off;
            passenger.setYRot(passenger.getYRot() + kept - off);
        }
        passenger.setYHeadRot(passenger.getYRot());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        double half = getBbWidth() / 2.0 + 0.45;
        Vec3 side = turned(half, 0.1, 0.0);
        Vec3 back = turned(0.0, 0.1, -half - 0.15);
        Vec3 top = new Vec3(getX(), getBoundingBox().maxY + 0.01, getZ());
        Vec3[] spots = topFirst()
                ? new Vec3[] {top, position().add(side), position().add(-side.x, side.y, -side.z), position().add(back)}
                : new Vec3[] {position().add(side), position().add(-side.x, side.y, -side.z), position().add(back), top};
        EntityDimensions size = passenger.getDimensions(passenger.getPose());
        for (Vec3 spot : spots) {
            if (level().noCollision(passenger, size.makeBoundingBox(spot).deflate(1.0E-5))) return spot;
        }
        return position();
    }

    protected boolean topFirst() {
        return true;
    }

    /** An offset in craft space (x right hand of a player facing back, z ahead) turned to the world. */
    protected Vec3 turned(double x, double y, double z) {
        return new Vec3(x, y, z).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    // ------------------------------------------------------------------ small physical facts

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.EVENTS;
    }

    @Override
    public boolean canBeCollidedWith() {
        return !isRemoved();
    }

    @Override
    public boolean canCollideWith(Entity other) {
        return other.canBeCollidedWith() && !isPassengerOfSameVehicle(other);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {}

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.NEUTRAL;
    }

    // ------------------------------------------------------------------ the hold

    @Override
    public void openCustomInventoryScreen(Player player) {
        if (!player.level().isClientSide) player.openMenu(this);
    }

    /** Puts a stack in the hold and returns what did not fit. */
    public ItemStack stow(ItemStack stack) {
        ItemStack left = stack.copy();
        if (!canPlaceItem(0, left)) return left;
        for (int i = 0; i < cargo.size() && !left.isEmpty(); i++) {
            ItemStack there = cargo.get(i);
            if (there.isEmpty() || !ItemStack.isSameItemSameComponents(there, left)) continue;
            int n = Math.min(left.getCount(), getMaxStackSize(there) - there.getCount());
            if (n > 0) {
                there.grow(n);
                left.shrink(n);
            }
        }
        for (int i = 0; i < cargo.size() && !left.isEmpty(); i++) {
            if (cargo.get(i).isEmpty()) cargo.set(i, left.split(getMaxStackSize(left)));
        }
        return left;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : cargo) if (!stack.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return cargo.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        return ContainerHelper.removeItem(cargo, slot, count);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(cargo, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        cargo.set(slot, stack);
        stack.limitSize(getMaxStackSize(stack));
    }

    @Override
    @SuppressWarnings("deprecation") // the slots of the shulker box menu ask the same question
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.getItem().canFitInsideContainerItems();
    }

    @Override
    public void setChanged() {}

    @Override
    public boolean stillValid(Player player) {
        return !isRemoved() && (hasPassenger(player) || player.distanceToSqr(this) < 81.0);
    }

    @Override
    public void clearContent() {
        cargo.clear();
    }
}
