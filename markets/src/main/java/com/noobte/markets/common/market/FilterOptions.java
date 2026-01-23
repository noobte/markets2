package com.noobte.markets.common.market;

import com.noobte.markets.api.listing.IListing;
import com.noobte.markets.api.listing.ITradeable;

import io.netty.buffer.ByteBuf;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.ByteBufUtils;

public class FilterOptions {
	
	public ItemStack item = ItemStack.EMPTY;
	public ItemStack currency = ItemStack.EMPTY;
	public String textQuery = "";
	public Category cat = Category.ALL;
	
	
	public void toBuffer(ByteBuf buf) {
		ByteBufUtils.writeItemStack(buf, item);
		ByteBufUtils.writeItemStack(buf, currency);
		ByteBufUtils.writeUTF8String(buf, textQuery);
		cat.toBuffer(buf);
	}
	
	public static FilterOptions fromBuffer(ByteBuf buf) {
		FilterOptions o = new FilterOptions();
		o.item = ByteBufUtils.readItemStack(buf);
		o.currency = ByteBufUtils.readItemStack(buf);
		o.textQuery = ByteBufUtils.readUTF8String(buf);
		o.cat = Category.fromBuffer(buf);
		return o;
	}

	public boolean accepts(IListing iListing) {
		if(iListing.remaining() <= 0)
			return false;
		if(cat != null && cat != Category.ALL) {
			boolean f2 = false;
			for(ITradeable tr : iListing.getProducts()) {
				if(tr instanceof TradeableItem)
				{
					if(cat.matchesQuery(((TradeableItem)tr).item) || cat.childMatches(((TradeableItem)tr).item))
						f2 = true;
				}
			}
			if(!f2)
				return false;
		}
		if(!"".equals(textQuery) && textQuery != null) {
			boolean f2 = false;
			for(ITradeable tr : iListing.getProducts()) {
				boolean f3 = true;
				try {
					f3 = tr.getLabel().toLowerCase().matches(textQuery) || tr.getLabel().toLowerCase().matches(textQuery + ".+");
				}catch(IllegalArgumentException e) {
					f3 = false;
				}
				if(f3 || tr.getLabel().toLowerCase().contains(textQuery))
				{
					f2 = true;
				}
			}
			if(!f2)
				return false;
		}
		if(item != ItemStack.EMPTY) {
			boolean f2 = false;
			for(ITradeable tr : iListing.getProducts()) {
				if(tr.matches(item))
				{
					f2 = true;
				}
			}
			if(!f2)
				return false;
		}
		if(currency != ItemStack.EMPTY) {
			for(ITradeable tr : iListing.getPayments()) {
				if(!tr.matches(currency))
				{
					return false;
				}
			}
		}
		return true;
	}

}
