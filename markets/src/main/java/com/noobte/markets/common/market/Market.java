package com.noobte.markets.common.market;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import com.noobte.markets.Main;
import com.noobte.markets.api.IAccount;
import com.noobte.markets.api.IMarket;
import com.noobte.markets.api.listing.ChestSeller;
import com.noobte.markets.api.listing.IListing;
import com.noobte.markets.api.listing.ITradeable;
import com.noobte.markets.api.listing.Listing;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.ByteBufUtils;

public class Market implements IMarket{
	
	HashMap<UUID, IListing> listings = new HashMap<UUID, IListing>();
	IAccount ware = null;
	FleeSettings settings = new FleeSettings();
	UUID owner = null;

	public Market(ByteBuf buf) {
		this.settings = FleeSettings.fromBuffer(buf);
		int numListings = buf.readInt();
		for(int i = 0; i < numListings;i++) {
			addListing(new Listing(buf));
		}
		if(buf.readBoolean()) {
			owner = UUID.fromString(ByteBufUtils.readUTF8String(buf));
		}
		if(buf.readBoolean()) {
			ware = new ChestSeller(ByteBufUtils.readTag(buf));
		}
		
	}
	
	public Market() {
	}

	@Override
	public List<IListing> getListings() {
		List<IListing> l1 = new ArrayList<IListing>();
		l1.addAll(listings.values());
		return l1;
	}

	@Override
	public void addListing(IListing listing) {
		this.listings.put(listing.getId(), listing);
	}

	@Override
	public void toBuffer(ByteBuf buf) {
		this.settings.toBuffer(buf);
		buf.writeInt(listings.size());
		for(IListing l : listings.values())
			l.toBuffer(buf);
		buf.writeBoolean(getOwner() != null);
		if(getOwner() != null)
			ByteBufUtils.writeUTF8String(buf, getOwner().toString());
		buf.writeBoolean(ware != null);
		if(ware != null) {
			ByteBufUtils.writeTag(buf, ware.toNBT());
		}
	}
	
	public void fromNBT(NBTTagCompound comp) {
		listings.clear();
		for(NBTBase c2 : comp.getTagList("list", 10)) {
			if(c2 instanceof NBTTagCompound) {
				NBTTagCompound listingComp = (NBTTagCompound) c2;
				IListing l = new Listing(listingComp);
				listings.put(l.getId(), l);
			}
		}
		if(comp.hasKey("ware")) {
			this.ware = new ChestSeller(comp.getCompoundTag("ware"));
		}
		if(comp.hasKey("owner"))
			this.owner = UUID.fromString(comp.getString("owner"));
		this.settings = FleeSettings.fromNBT(comp.getCompoundTag("settings"));
	}
	
	
	public NBTTagCompound toNBT() {
		NBTTagCompound comp = new NBTTagCompound();
		
		NBTTagList list = new NBTTagList();
		for(IListing l : listings.values()) {
			list.appendTag(l.toNBT());
		}
		comp.setTag("list", list);
		if(owner != null)
			comp.setString("owner", owner.toString());
		if(ware != null)
			comp.setTag("ware", ware.toNBT());
		comp.setTag("settings", settings.toNBT());
		return comp;
		
	}

	@Override
	public IListing getListing(UUID id) {
		return listings.get(id);
	}

	@Override
	public void removeListing(UUID id) {
		listings.remove(id);
	}

	@Override
	public void executeTrade(World w, UUID id, int count, IAccount acc) {
		IListing listing = getListing(id);
		if(listing == null)
			return;
		
		IAccount taxAdr = getOwnerAddress();
		List<ITradeable> payment = listing.getPayments();
		List<ITradeable> tax = new ArrayList<ITradeable>();
		List<ITradeable> taxedPayment = new ArrayList<ITradeable>();
		
		boolean flag3 = false;
		if(settings.percentFee > 0 ) {
			if(taxAdr == null || !taxAdr.valid(w)) {
				//there is a tax but it cannot be executed
				return;
			}else {
				//there is a tax and the account is valid
				for(ITradeable tr : payment) {
					ITradeable trTax = tr.copy();
					ITradeable trPay = tr.copy();
					int taxAmt = (int) Math.ceil(((float)tr.getCount()) * (settings.percentFee /100.0));
					trTax.setCount(taxAmt);
					trPay.setCount(tr.getCount() - taxAmt);
					
					taxedPayment.add(trPay);
					tax.add(trTax);
				}
				flag3 = true;
			}
		}else {
			//no tax
			taxedPayment = payment;
			flag3 = false;
		}
		
		IAccount payment_addr = listing.getPaymentAddr();
		IAccount product_addr = listing.getProductAddr();
		
		if(payment_addr.equals(getOwnerAddress()))
			return;
		
		if(payment_addr.valid(w) && product_addr.valid(w)) {
			boolean flag1 = acc.take(w, count, listing.getPayments(), true) && acc.give(w, count, listing.getProducts(), true) && listing.remaining() > 0;
			boolean flag2 = product_addr.take(w, count, listing.getProducts(), true) && payment_addr.give(w, count, taxedPayment, true);
			boolean flag4 = true;
			if(flag3) {
				flag4 = taxAdr.give(w, count, tax, true);
			}
			
			if(flag1 && flag2 && flag4) {
				acc.take(w, count, listing.getPayments(), false);
				acc.give(w, count, listing.getProducts(), false);
				if(flag3)
					taxAdr.give(w, count, tax, false);
				product_addr.take(w, count, listing.getProducts(), false);
				payment_addr.give(w, count, taxedPayment, false);
				listing.shrink(1);
				if(listing.remaining() <= 0) {
					removeListing(id);
				}
			}
		}
	}

	@Override
	public IMarket snapshot(FilterOptions filter) {
		
		Market ss = new Market();
		for(UUID id : listings.keySet()) {
			if(filter.accepts(listings.get(id))) {
				ss.addListing(listings.get(id));
			}
		}
		ss.owner = owner;
		ss.ware = ware;
		ss.settings = settings;
		return ss;
	}

	@Override
	public UUID getOwner() {
		return owner;
	}

	@Override
	public void setOwner(UUID owner) {
		this.owner = owner;
	}

	@Override
	public void setWarehouseAddress(BlockPos warehousePos, EnumFacing face) {
		this.ware = warehousePos == null ? null : new ChestSeller(warehousePos, face);
	}

	@Override
	public IAccount getWareAddr() {
		return ware;
	}

	@Override
	public void setSettings(FleeSettings settings) {
		if(settings.pos != null && settings.pos.equals(settings.ownerWallet))
			return;
		setWarehouseAddress(settings.pos, settings.face);
		if(settings.percentFee < 0)
			settings.percentFee = 0;
		else if (settings.percentFee > 100)
			settings.percentFee = 100;
		this.settings = settings;
	}

	@Override
	public ItemStack getFixedFee() {
		return settings.fixedFee;
	}

	@Override
	public IAccount getOwnerAddress() {
		return settings.ownerWallet == null ? null : new ChestSeller(settings.ownerWallet, settings.ownerWalletFace);
	}

	@Override
	public float getPercentFee() {
		return settings.percentFee;
	}

	@Override
	public void postTrade(EntityPlayerMP player, BlockPos pos, IListing listing) {

		//set it to the warehouse
		if(getWareAddr() != null) {
			listing.setProdAddr(getWareAddr());
		}
		//validate the payment address
		if(listing.getPaymentAddr().getDistance(pos) < Main.MAX_DISTANCE) {
			World world = player.world;
			
			//test if player has items
			IAccount acc = new PlayerAccount(player);
			IAccount ownerAddress = getOwnerAddress();
			
			ItemStack fixedFee = getFixedFee();
			ItemStack fixedFeeC = fixedFee.copy();
			fixedFeeC.setCount(1);
			List<ITradeable> toTake = ITradeable.copy(listing.getProducts());
			List<ITradeable> fee = new ArrayList<ITradeable>();
			fee.add(new TradeableItem(fixedFeeC, fixedFee.getCount()));
			toTake.add(new TradeableItem(fixedFeeC, fixedFee.getCount()));
			boolean flag3 = (fixedFee.isEmpty() || ownerAddress == null || 
					(ownerAddress.give(world, listing.remaining(), fee, true)));
			

			boolean flag1 = acc.take(world,listing.remaining(), toTake, true);
			boolean flag2 = listing.getProductAddr().give(world,listing.remaining(),  listing.getProducts(), true);
			
			if(flag1 && flag2 && flag3) {
				acc.take(world, listing.remaining(),toTake, false);
				ownerAddress.give(world, listing.remaining(), fee, false);
				listing.getProductAddr().give(world,listing.remaining(),  listing.getProducts(), false);
				addListing(listing);
			}
		}
	}

	@Override
	public FleeSettings getSettings() {
		return settings;
	}
	
	
	
}
