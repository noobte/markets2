package com.noobte.markets.common.blocks;

import java.util.List;
import java.util.UUID;

import com.noobte.machinelib.api.IMachine;
import com.noobte.machinelib.common.block.MachineTileEntity;
import com.noobte.markets.api.IAccount;
import com.noobte.markets.api.IMarket;
import com.noobte.markets.api.listing.ChestSeller;
import com.noobte.markets.api.listing.IListing;
import com.noobte.markets.api.listing.Listing;
import com.noobte.markets.common.NewMachines;
import com.noobte.markets.common.market.FilterOptions;
import com.noobte.markets.common.market.FleeSettings;
import com.noobte.markets.common.market.Market;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import scala.util.Random;

public class MarketTileEntity extends MachineTileEntity implements IMarket{

	Market market = new Market();
	
	public MarketTileEntity() {
	}
	
	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		compound.setTag("market", market.toNBT());
		return compound;
	}
	
	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		market.fromNBT(compound.getCompoundTag("market"));
	}
	
	@Override
	public IMachine getMachine() {
		return NewMachines.MARKET;
	}
	
	@Override
	public void addPlayer(EntityPlayerMP playerIn) {
		super.addPlayer(playerIn);
		if(market.getOwner() == null)
			market.setOwner(playerIn.getPersistentID());
	}
	
	@Override
	public void update() {
		if(market.getListings().size() <= -100)
		{
			switch (new Random().nextInt(10)) {
			case 0:
				market.addListing(new Listing(5, new ChestSeller(this.pos.add(0, 	1, 0), EnumFacing.DOWN), new ChestSeller(this.pos.add(0, -2, 0), EnumFacing.UP))
						.addProd(new ItemStack(Items.APPLE), 3)
						.addPays(new ItemStack(Items.ARROW), new Random().nextInt(4) + 1)
						);
				break;
			case 1:
				market.addListing(new Listing(5, new ChestSeller(this.pos.add(0, 	1, 0), EnumFacing.DOWN), new ChestSeller(this.pos.add(0, -2, 0), EnumFacing.UP))
						.addProd(new ItemStack(Items.CARROT), 3)
						.addPays(new ItemStack(Items.ARROW), new Random().nextInt(4) + 1)
						);
				break;
			case 2:
				market.addListing(new Listing(5, new ChestSeller(this.pos.add(0, 	1, 0), EnumFacing.DOWN), new ChestSeller(this.pos.add(0, -2, 0), EnumFacing.UP))
						.addProd(new ItemStack(Items.BOW), 1)
						.addPays(new ItemStack(Items.ARROW), new Random().nextInt(4) + 1)
						);
				break;
			case 3:
				market.addListing(new Listing(5, new ChestSeller(this.pos.add(0, 	1, 0), EnumFacing.DOWN), new ChestSeller(this.pos.add(0, -2, 0), EnumFacing.UP))
						.addProd(new ItemStack(Items.BAKED_POTATO), 1)
						.addPays(new ItemStack(Items.ARROW), new Random().nextInt(4) + 1)
						);
				break;
			case 4:
				market.addListing(new Listing(5, new ChestSeller(this.pos.add(0, 	1, 0), EnumFacing.DOWN), new ChestSeller(this.pos.add(0, -2, 0), EnumFacing.UP))
						.addProd(new ItemStack(Items.APPLE), 3)
						.addPays(new ItemStack(Items.BEEF), new Random().nextInt(4) + 1)
						);
				break;
			case 5:
				market.addListing(new Listing(5, new ChestSeller(this.pos.add(0, 	1, 0), EnumFacing.DOWN), new ChestSeller(this.pos.add(0, -2, 0), EnumFacing.UP))
						.addProd(new ItemStack(Items.CARROT), 3)
						.addPays(new ItemStack(Items.BEEF), new Random().nextInt(4) + 1)
						);
				break;
			case 6:
				market.addListing(new Listing(5, new ChestSeller(this.pos.add(0, 	1, 0), EnumFacing.DOWN), new ChestSeller(this.pos.add(0, -2, 0), EnumFacing.UP))
						.addProd(new ItemStack(Items.BOW), 1)
						.addPays(new ItemStack(Items.BEEF), new Random().nextInt(4) + 1)
						);
				break;
			case 7:
				market.addListing(new Listing(5, new ChestSeller(this.pos.add(0, 	1, 0), EnumFacing.DOWN), new ChestSeller(this.pos.add(0, -2, 0), EnumFacing.UP))
						.addProd(new ItemStack(Items.BAKED_POTATO), 1)
						.addPays(new ItemStack(Items.BEEF), new Random().nextInt(4) + 1)
						);
				break;
			case 8:
				market.addListing(new Listing(5, new ChestSeller(this.pos.add(0, 	1, 0), EnumFacing.DOWN), new ChestSeller(this.pos.add(0, -2, 0), EnumFacing.UP))
						.addProd(new ItemStack(Items.BAKED_POTATO), 1)
						.addPays(new ItemStack(Items.CAULDRON), new Random().nextInt(4) + 1)
						);
				break;
			case 9:
				market.addListing(new Listing(5, new ChestSeller(this.pos.add(0, 	1, 0), EnumFacing.DOWN), new ChestSeller(this.pos.add(0, -2, 0), EnumFacing.UP))
						.addProd(new ItemStack(Items.BAKED_POTATO), 1)
						.addPays(new ItemStack(Items.BONE), new Random().nextInt(4) + 1)
						);
				break;
			
			
			default:
				break;
			}
		}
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
