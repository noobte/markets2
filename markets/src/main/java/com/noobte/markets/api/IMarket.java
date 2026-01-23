package com.noobte.markets.api;

import java.util.List;
import java.util.UUID;

import com.noobte.markets.api.listing.IListing;
import com.noobte.markets.common.market.FilterOptions;
import com.noobte.markets.common.market.FleeSettings;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface IMarket {
	
	List<IListing> getListings();
	
	void addListing(IListing listing);

	void toBuffer(ByteBuf buf);

	IListing getListing(UUID id);

	void removeListing(UUID id);
	
	public void executeTrade(World w, UUID id, int count, IAccount acc);

	IMarket snapshot(FilterOptions filter);
	
	UUID getOwner();
	
	void setOwner(UUID owner);

	void setWarehouseAddress(BlockPos warehousePos, EnumFacing face);

	IAccount getWareAddr();

	void setSettings(FleeSettings settings);

	ItemStack getFixedFee();

	IAccount getOwnerAddress();

	float getPercentFee();

	public void postTrade(EntityPlayerMP player, BlockPos pos, IListing listing) ;

	FleeSettings getSettings();
}
