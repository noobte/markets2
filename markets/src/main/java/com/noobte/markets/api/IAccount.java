package com.noobte.markets.api;

import java.util.List;

import com.noobte.markets.api.listing.ITradeable;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface IAccount {
	
	boolean valid(World world);
	
	boolean take(World world, int count, List<ITradeable> items, boolean simulate);
	boolean give(World world, int count, List<ITradeable> items, boolean simulate);
	
	NBTTagCompound toNBT();

	int getDistance(BlockPos pos);

	String getLabel(World world);
}
