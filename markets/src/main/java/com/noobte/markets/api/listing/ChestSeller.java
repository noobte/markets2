package com.noobte.markets.api.listing;

import java.util.List;

import com.noobte.machinelib.api.IWorld;
import com.noobte.machinelib.api.item.IItemStack;
import com.noobte.machinelib.api.item.ItemHandler;
import com.noobte.machinelib.api.json.JClass;
import com.noobte.markets.api.IAccount;
import com.noobte.markets.common.market.TradeableItem;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

public class ChestSeller implements IAccount {

	BlockPos pos;
	EnumFacing face;
	
	public ChestSeller(JClass tag) {
		pos = new BlockPos(tag.getInt("x"),tag.getInt("y"),tag.getInt("z"));
		face = EnumFacing.values()[tag.getInt("face")];
	}

	public ChestSeller(BlockPos blockPos, EnumFacing face) {
		if(blockPos == null)
			System.out.println("null");
		this.pos = blockPos;
		this.face = face;
	}

	@Override
	public JClass toJSON() {
		JClass comp = new JClass();
		
		comp.put("x", pos.getX());
		comp.put("y", pos.getY());
		comp.put("z", pos.getZ());
		
		comp.put("face", face.ordinal());
		
		return comp;
	}

	@Override
	public boolean valid(IWorld world) {
		ItemHandler handy =  world.getItemHandler(pos, face);
		return handy != null;
	}

	
	

	@Override
	public boolean take(IWorld world, int count, List<ITradeable> items, boolean simulate) {
		ItemHandler handy =  world.getItemHandler(pos, face);
		if(handy == null)
			return false;

		List<ITradeable> tradeables = ITradeable.copyMult(items, count);

		for(int i = 0; i < handy.getSlotCount(); i++)
		{
			IItemStack s = handy.getStackFromSlot(i).copy();

			boolean finishEarly = true;
			for(ITradeable tr : tradeables) {
				if(tr.matches(s)) {
					IItemStack extracted = handy.extractStack(i, Math.min(s.getCount(), tr.getCount()), simulate);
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
	public boolean give(IWorld world, int count, List<ITradeable> items, boolean simulate) {
		ItemHandler handy =  world.getItemHandler(pos, face);
		if(handy == null)
			return false;
		
		List<ITradeable> tradeables = ITradeable.copyMult(items, count);
		
		for(int i = 0; i < handy.getSlotCount(); i++)
		{
			IItemStack inSlot = handy.getStackFromSlot(i).copy();
			IItemStack measure = inSlot.copy();
			
			int maxTx = Math.min(handy.getSlotLimit(i), inSlot.getMaxStackSize());
			measure.setCount(maxTx);
			int remMaxTx = maxTx - handy.insertStack(i, measure, true).getCount();
			
			boolean finishEarly = true;
			for(ITradeable tr : tradeables) {
				if(tr instanceof TradeableItem && tr.getCount() > 0	) {
					IItemStack ex = ((TradeableItem)tr).item;
					IItemStack st = ex.copy();
					int toTx = Math.min(remMaxTx, tr.getCount());
					st.setCount(toTx);
					int rem = handy.insertStack(i, st, simulate).getCount();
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
	public String getLabel(IWorld w) {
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
