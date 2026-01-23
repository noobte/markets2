package com.noobte.markets.common.market;

import com.noobte.markets.common.items.Address;

import akka.japi.Pair;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.IItemHandler;

public class WarehouseStackHandler implements IItemHandler {
	private static final double MAX_WAREHOUSE_DISTANCE = 8;
	private static final double MAX_WAREHOUSE_DISTANCE2 = Math.pow(MAX_WAREHOUSE_DISTANCE, 2);
	private final IItemHandler mainInv;
	private final World world;
	private final BlockPos pos;
	
	public WarehouseStackHandler(World world,BlockPos pos, IItemHandler mainInv) {
		this.mainInv =mainInv;
		this.world = world;
		this.pos = pos;
	}
	
	private boolean isValid(ItemStack adr) {
		if(!(adr.getItem() instanceof Address))
			return false;
		Address a = (Address) adr.getItem();
		IItemHandler handler = a.getHandler(world, adr);
		return pos.distanceSq(a.getBP(adr)) < MAX_WAREHOUSE_DISTANCE2 && !(handler instanceof WarehouseStackHandler);
	}
	
	private Pair<Integer, IItemHandler> getHandler(int slot){
		int count = 0;
		for(int i = 0; i < mainInv.getSlots(); i++) {
			ItemStack stack = mainInv.getStackInSlot(i);
			if(stack.getItem() instanceof Address && isValid(stack)) {
				IItemHandler handler = ((Address)stack.getItem()).getHandler(world, stack);
				if(handler != null) {
					int slots = handler.getSlots();
					if(count <= slot && (count + slots) > slot) {
						return new Pair<Integer, IItemHandler>(slot - count, handler);// handler.getStackInSlot(slot - count);
					}
					count += slots;
				}
			}
		}
		return null;
	}
	
	@Override
	public int getSlots() {
		int count = 0;
		for(int i = 0; i < mainInv.getSlots(); i++) {
			ItemStack stack = mainInv.getStackInSlot(i);
			if(stack.getItem() instanceof Address && isValid(stack)) {
				IItemHandler handler = ((Address)stack.getItem()).getHandler(world, stack);
				if(handler != null) {
					count += handler.getSlots();
				}
			}
		}
		return count;
	}
	
	@Override
	public ItemStack getStackInSlot(int slot) {
		Pair<Integer, IItemHandler> p = getHandler(slot);
		if(p != null)
			return p.second().getStackInSlot(p.first());
		else
			return ItemStack.EMPTY;
	}

	@Override
	public ItemStack insertItem(int slot, ItemStack toInsert, boolean simulate) {
		Pair<Integer, IItemHandler> p = getHandler(slot);
		if(p != null)
			return p.second().insertItem(p.first(), toInsert, simulate);
		else
			return toInsert.copy();
	}

	@Override
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		Pair<Integer, IItemHandler> p = getHandler(slot);
		if(p != null)
			return p.second().extractItem(p.first(), amount, simulate);
		else
			return ItemStack.EMPTY;
	}

	@Override
	public int getSlotLimit(int slot) {
		Pair<Integer, IItemHandler> p = getHandler(slot);
		if(p != null)
			return p.second().getSlotLimit(p.first());
		else
			return 0;
	}
}
