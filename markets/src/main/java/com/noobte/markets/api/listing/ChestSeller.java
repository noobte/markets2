package com.noobte.markets.api.listing;

import java.util.List;

import com.noobte.markets.api.IAccount;
import com.noobte.markets.common.market.TradeableItem;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

public class ChestSeller implements IAccount {

	BlockPos pos;
	EnumFacing face;
	
	public ChestSeller(NBTTagCompound tag) {
		pos = new BlockPos(tag.getInteger("x"),tag.getInteger("y"),tag.getInteger("z"));
		face = EnumFacing.values()[tag.getInteger("face")];
	}

	public ChestSeller(BlockPos blockPos, EnumFacing face) {
		if(blockPos == null)
			System.out.println("null");
		this.pos = blockPos;
		this.face = face;
	}

	@Override
	public NBTTagCompound toNBT() {
		NBTTagCompound comp = new NBTTagCompound();
		
		comp.setInteger("x", pos.getX());
		comp.setInteger("y", pos.getY());
		comp.setInteger("z", pos.getZ());
		
		comp.setInteger("face", face.ordinal());
		
		return comp;
	}

	@Override
	public boolean valid(World world) {
		IItemHandler handy = getHandler(world, pos, face);
		return handy != null;
	}

	
	public IItemHandler getHandler(World w, BlockPos pos, EnumFacing face) {
		if(pos == null)
			return null;
		TileEntity te = w.getTileEntity(pos);
		if(te == null)
			return null;
		IItemHandler handy = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, face);
		return handy;
	}
	

	@Override
	public boolean take(World world, int count, List<ITradeable> items, boolean simulate) {
		IItemHandler handy = getHandler(world, pos, face);
		if(handy == null)
			return false;

		List<ITradeable> tradeables = ITradeable.copyMult(items, count);

		for(int i = 0; i < handy.getSlots(); i++)
		{
			ItemStack s = handy.getStackInSlot(i).copy();

			boolean finishEarly = true;
			for(ITradeable tr : tradeables) {
				if(tr.matches(s)) {
					ItemStack extracted = handy.extractItem(i, Math.min(s.getCount(), tr.getCount()), simulate);
					s.shrink(extracted.getCount());
					tr.setCount(tr.getCount() - extracted.getCount());
				}
				if(tr.getCount() > 0)
					finishEarly = false;
			}
			if(finishEarly)
				return true;
		}
			
		return false;
	}


	@Override
	public boolean give(World world, int count, List<ITradeable> items, boolean simulate) {
		IItemHandler handy = getHandler(world, pos, face);
		if(handy == null)
			return false;
		
		List<ITradeable> tradeables = ITradeable.copyMult(items, count);
		
		for(int i = 0; i < handy.getSlots(); i++)
		{
			ItemStack inSlot = handy.getStackInSlot(i).copy();
			ItemStack measure = inSlot.copy();
			
			int maxTx = Math.min(handy.getSlotLimit(i), inSlot.getMaxStackSize());
			measure.setCount(maxTx);
			int remMaxTx = maxTx - handy.insertItem(i, measure, true).getCount();
			
			boolean finishEarly = true;
			for(ITradeable tr : tradeables) {
				if(tr instanceof TradeableItem && tr.getCount() > 0	) {
					ItemStack ex = ((TradeableItem)tr).item;
					ItemStack st = ex.copy();
					int toTx = Math.min(remMaxTx, tr.getCount());
					st.setCount(toTx);
					int rem = handy.insertItem(i, st, simulate).getCount();
					int actual = (toTx - rem);
					remMaxTx -= actual;
					tr.setCount(tr.getCount() - actual);
				}
				if(tr.getCount() > 0)
					finishEarly = false;
			}
			if(finishEarly)
				return true;
		}
		return false;
	}

	@Override
	public int getDistance(BlockPos pos) {
		if(pos == null || this.pos == null)
			return Integer.MAX_VALUE;
		return (int) this.pos.getDistance(pos.getX(), pos.getY(), pos.getZ());
	}

	@Override
	public String getLabel(World w) {
		return w.getBlockState(pos).getBlock().getLocalizedName() + " (" 
				+ pos.getX() + " " 
				+ pos.getY() + " "
				+ pos.getZ() + ")";
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj instanceof ChestSeller) {
			if(((ChestSeller)obj).pos.equals(pos))
				return true;
		}
		return false;
	}

}
