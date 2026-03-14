package com.noobte.markets.common.blocks;

import java.util.List;
import java.util.UUID;

import com.noobte.machinelib.Utils;
import com.noobte.machinelib.api.IWorld;
import com.noobte.machinelib.api.json.JClass;
import com.noobte.machinelib.api.player.IPlayer;
import com.noobte.machinelib.common.machine.MachineTE;
import com.noobte.markets.api.IAccount;
import com.noobte.markets.api.IMarket;
import com.noobte.markets.api.listing.IListing;
import com.noobte.markets.common.market.FilterOptions;
import com.noobte.markets.common.market.FleeSettings;
import com.noobte.markets.common.market.Market;
import com.noobte.markets.common.market.MarketMachine;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MarketTE extends MachineTE<MarketMachine> implements IMarket{

	public MarketTE(MarketMachine machine) {
		super(machine);
	}
	
	Market market = new Market();
	
	@Override
	public JClass toJSON() {
		JClass c = super.toJSON();
		
		c.put("market", Utils.NBTtoJSON(market.toNBT()));
		
		return c;
	}
	
	@Override
	public void fromJSON(JClass c) {
		market.fromNBT(Utils.JSONtoNBT(c.getJClass("market")));
		
		super.fromJSON(c);
		
	}
	
	@Override
	public void onPlayerInteract(IWorld world, IPlayer player) {
		// TODO Auto-generated method stub
		super.onPlayerInteract(world, player);;
		if(market.getOwner() == null)
			market.setOwner(player.getUniqueID());
	}
	
	@Override
	public void update() {
	}


	@Override
	public List<IListing> getListings() {
		return market.getListings();
	}

	@Override
	public void addListing(IListing listing) {
		market.addListing(listing);
	}

	@Override
	public void toBuffer(ByteBuf buf) {
		market.toBuffer(buf);
	}

	@Override
	public IListing getListing(UUID id) {
		return market.getListing(id);
	}

	@Override
	public void removeListing(UUID id) {
		market.removeListing(id);
	}

	@Override
	public void executeTrade(World w, UUID id, int count, IAccount acc) {
		market.executeTrade(w, id,count, acc);
	}

	@Override
	public IMarket snapshot(FilterOptions filter) {
		return market.snapshot(filter);
	}

	@Override
	public UUID getOwner() {
		return market.getOwner();
	}

	@Override
	public void setOwner(UUID owner) {
		market.setOwner(owner);
	}

	@Override
	public void setWarehouseAddress(BlockPos warehousePos, EnumFacing face) {
		market.setWarehouseAddress(warehousePos, face);
	}

	@Override
	public IAccount getWareAddr() {
		return market.getWareAddr();
	}

	@Override
	public void setSettings(FleeSettings settings) {
		market.setSettings(settings);
	}

	@Override
	public ItemStack getFixedFee() {
		return market.getFixedFee();
	}

	@Override
	public IAccount getOwnerAddress() {
		return market.getOwnerAddress();
	}

	@Override
	public float getPercentFee() {
		return market.getPercentFee();
	}

	@Override
	public void postTrade(EntityPlayerMP player, BlockPos pos, IListing listing) {
		market.postTrade(player, pos, listing);
	}

	@Override
	public FleeSettings getSettings() {
		return market.getSettings();
	}

}
