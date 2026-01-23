package com.noobte.markets.common.market;

import com.noobte.markets.api.listing.ITradeable;
import com.noobte.markets.api.listing.Tradeable;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.items.ItemHandlerHelper;

public class TradeableItem extends Tradeable{

	public final ItemStack item;
	public int count;
	
	public TradeableItem(ItemStack item, int count) {
		this.item = item;
		this.count = count;
	}
	
	public TradeableItem(ByteBuf buf) {
		this.item = ByteBufUtils.readItemStack(buf);
		this.count = buf.readInt();
	}

	public TradeableItem(NBTTagCompound compoundTag) {
		this.item = new ItemStack(compoundTag.getCompoundTag("item"));
		this.count = compoundTag.getInteger("count");
	}

	@Override
	public String getLabel() {
		return item.getDisplayName();
	}

	@Override
	public boolean consume(EntityPlayer player, boolean simulate) {
		return false;
	}

	@Override
	public boolean give(EntityPlayer player, boolean simulate) {
		if(!simulate) {
			for(int i = 0; i < count/item.getMaxStackSize(); i++) {
				ItemStack s1 = item.copy();
				s1.setCount(item.getMaxStackSize());
				ItemHandlerHelper.giveItemToPlayer(player, s1);
			}
			ItemStack s1 = item.copy();
			s1.setCount(count % item.getMaxStackSize());
			ItemHandlerHelper.giveItemToPlayer(player, s1);
		}
		return true;
	}

	@Override
	public void toBuffer(ByteBuf buf) {
		ByteBufUtils.writeItemStack(buf, item);
		buf.writeInt(count);
	}

	@Override
	public NBTBase toNBT() {
		NBTTagCompound comp = new NBTTagCompound();
		comp.setTag("item", item.writeToNBT(new NBTTagCompound()));
		comp.setInteger("count", count);
		return comp;
	}

	@Override
	public int getCount() {
		return count;
	}

	@Override
	public ITradeable copy() {
		return new TradeableItem(item.copy(), count);
	}

	@Override
	public void setCount(int i) {
		count = i;
	}

	@Override
	public boolean matches(ItemStack s) {
		ItemStack s1 = s.copy();
		s1.setCount(1);
		return ItemStack.areItemStacksEqual(item, s1);
	}
	
	
	
}
