package com.noobte.markets.common.market;

import java.util.ArrayList;
import java.util.List;

import com.noobte.machinelib.ArrayUtils;
import com.noobte.markets.api.IAccount;
import com.noobte.markets.api.listing.ITradeable;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PlayerAccount implements IAccount {

	private final EntityPlayer pl;
	
	public PlayerAccount(EntityPlayerMP player) {
		this.pl = player;		
	}

	@Override
	public boolean valid(World world) {
		return pl != null;
	}

	@Override
	public boolean take(World world,int count, List<ITradeable> items, boolean simulate) {
		List<ItemStack> stacks = pl.inventory.mainInventory;
		if(simulate) {
			stacks = ArrayUtils.deepCopyI(pl.inventory.mainInventory, new ArrayList<ItemStack>());
		}

		List<ITradeable> tradeables = ITradeable.copyMult(items, count);

		for(ITradeable tr : tradeables) {
			for(ItemStack s : stacks) {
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
	public boolean give(World world,int count, List<ITradeable> items, boolean simulate) {
		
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
	public String getLabel(World w) {
		return pl.getName();
	}

}
