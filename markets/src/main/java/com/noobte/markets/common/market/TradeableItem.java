package com.noobte.markets.common.market;

import com.noobte.machinelib.MachineLibHelper;
import com.noobte.machinelib.api.item.IItemStack;
import com.noobte.machinelib.api.json.JClass;
import com.noobte.machinelib.api.player.IPlayer;
import com.noobte.markets.api.listing.ITradeable;
import com.noobte.markets.api.listing.Tradeable;

import io.netty.buffer.ByteBuf;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.network.ByteBufUtils;

public class TradeableItem extends Tradeable{

	public final IItemStack item;
	public int count;
	
	public TradeableItem(IItemStack item, int count) {
		this.item = item;
		this.count = count;
	}
	
	public TradeableItem(JClass json) {
		this.item = MachineLibHelper.itemHelper.fromJSON(json.getJClass("item"));
		this.count = json.getInt("count");
	}

	@Override
	public String getLabel() {
		return item.getDisplayName();
	}

	@Override
	public boolean consume(IPlayer player, boolean simulate) {
		return false;
	}

	@Override
	public boolean give(IPlayer player, boolean simulate) {
		if(!simulate) {
			for(int i = 0; i < count/item.getMaxStackSize(); i++) {
				IItemStack s1 = item.copy();
				s1.setCount(item.getMaxStackSize());
				player.give(s1);
			}
			IItemStack s1 = item.copy();
			s1.setCount(count % item.getMaxStackSize());
			player.give(s1);
		}
		return true;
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
	public boolean matches(IItemStack s) {
		IItemStack s1 = s.copy();
		s1.setCount(1);
		return item.areItemStacksEqual(s1);
	}

	@Override
	public JClass toJSON() {
		JClass c = new JClass();
		c.put("item", MachineLibHelper.itemHelper.toJSON(item));
		c.put("count", count);
		return c;
	}
	
	
	
}
