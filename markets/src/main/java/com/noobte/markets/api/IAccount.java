package com.noobte.markets.api;

import java.util.List;

import com.noobte.machinelib.api.IWorld;
import com.noobte.machinelib.api.json.JClass;
import com.noobte.markets.api.listing.ITradeable;

import net.minecraft.util.math.BlockPos;

public interface IAccount {
	
	boolean valid(IWorld world);
	
	boolean take(IWorld world, int count, List<ITradeable> items, boolean simulate);
	boolean give(IWorld world, int count, List<ITradeable> items, boolean simulate);
	
	JClass toJSON();

	int getDistance(BlockPos pos);

	String getLabel(IWorld world);
}
