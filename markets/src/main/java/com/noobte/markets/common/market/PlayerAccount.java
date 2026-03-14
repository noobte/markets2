package com.noobte.markets.common.market;

import java.util.ArrayList;
import java.util.List;

import com.noobte.machinelib.api.IWorld;
import com.noobte.machinelib.api.item.IItemStack;
import com.noobte.machinelib.api.player.IPlayer;
import com.noobte.machinelib.common.ArrayUtils;
import com.noobte.markets.api.IAccount;
import com.noobte.markets.api.listing.ITradeable;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;

public class PlayerAccount implements IAccount {

	private final IPlayer<?> pl;
	
	public PlayerAccount(IPlayer<?> player) {
		this.pl = player;		
	}

	@Override
	public boolean valid(IWorld world) {
		return pl != null;
	}

	@Override
	public boolean take(IWorld world,int count, List<ITradeable> items, boolean simulate) {
		List<IItemStack> stacks = pl.getMainInventory();
		if(simulate) {
			stacks = ArrayUtils.deepCopyI(stacks, new ArrayList<IItemStack>());
		}

		List<ITradeable> tradeables = ITradeable.copyMult(items, count);

		for(ITradeable tr : tradeables) {
			for(IItemStack s : stacks) {
				if(tr.matches(s)) {
					int tx = Math.min(tr.getCount(), s.getCount());
					tr.setCount(tr.getCount() - tx);
					s.setCount(s.getCount() - tx);
				}
			}
		}
		for(ITradeable tr : tradeables) {
			if(tr.getCount() > 0)
				return false;
		}
		return true;
	}

	@Override
	public boolean give(IWorld world,int count, List<ITradeable> items, boolean simulate) {
		
		if(!simulate) {
			for(int i = 0; i < count; i++) {
				for(ITradeable tr : items) {
					tr.give(pl, simulate);
				}
			}
		}
		
		return true;
	}

	@Override
	public NBTTagCompound toNBT() {
		return new NBTTagCompound();
	}

	@Override
	public int getDistance(BlockPos pos) {
		return 0;
	}

	@Override
	public String getLabel(IWorld w) {
		return pl.getName();
	}

}
