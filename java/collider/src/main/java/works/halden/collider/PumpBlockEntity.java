package works.halden.collider;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

/** Drinks ice, coolant or liquid gas and keeps its part of the ring cold. */
public final class PumpBlockEntity extends PartBlockEntity {
    static final int TANK = 8000;
    private static final int SIP = 100;

    final FluidTank tank = new FluidTank(TANK, f -> f.getFluidHolder().getData(Coolant.FLUIDS) != null) {
        @Override
        protected void onContentsChanged() {
            changed();
        }
    };
    /** Cold left from the last sip, how much that sip held, and how fast it can be used. */
    double cold;
    int coldMax = 1;
    int power;

    private final IItemHandler automation = new RangedWrapper(items, 0, 1) {
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }
    };
    private final IFluidHandler fluidIn = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int i) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int i) {
            return TANK;
        }

        @Override
        public boolean isFluidValid(int i, FluidStack stack) {
            return tank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            return tank.fill(stack, action);
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int amount, FluidAction action) {
            return FluidStack.EMPTY;
        }
    };

    public PumpBlockEntity(BlockPos pos, BlockState state) {
        super(HaldenCollider.PUMP_BE.get(), pos, state, 1);
    }

    @Override
    boolean accepts(int slot, ItemStack stack) {
        return stack.getItemHolder().getData(Coolant.ITEMS) != null;
    }

    @Override
    IItemHandler automation() {
        return automation;
    }

    IFluidHandler fluidIn() {
        return fluidIn;
    }

    /** Heat per tick this pump can take right now, 0 when it is dry. */
    int available() {
        if (cold > 0) return power;
        Coolant next = next();
        return next == null ? 0 : next.power();
    }

    private Coolant next() {
        Coolant c = tank.getFluidAmount() >= SIP ? tank.getFluid().getFluidHolder().getData(Coolant.FLUIDS) : null;
        return c != null ? c : items.getStackInSlot(0).getItemHolder().getData(Coolant.ITEMS);
    }

    /** Takes away heat, and starts on the next bucket or block when the last one is used up. */
    void take(double heat) {
        while (heat > 0) {
            if (cold <= 0 && !sip()) return;
            double part = Math.min(cold, heat);
            cold -= part;
            heat -= part;
        }
        setChanged();
    }

    private boolean sip() {
        Coolant c = next();
        if (c == null) return false;
        if (tank.getFluidAmount() >= SIP) {
            coldMax = c.cold() * SIP;
            tank.drain(SIP, IFluidHandler.FluidAction.EXECUTE);
        } else {
            coldMax = c.cold();
            items.extractItem(0, 1, false);
        }
        cold = coldMax;
        power = c.power();
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.put("tank", tank.writeToNBT(lookup, new CompoundTag()));
        tag.putDouble("cold", cold);
        tag.putInt("coldMax", coldMax);
        tag.putInt("power", power);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        tank.readFromNBT(lookup, tag.getCompound("tank"));
        cold = tag.getDouble("cold");
        coldMax = Math.max(1, tag.getInt("coldMax"));
        power = tag.getInt("power");
    }
}
