package com.noobte.markets.common.event;

import com.noobte.markets.common.registry.MKItems;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class CTEventHandler {
	
	
	@SubscribeEvent
	public static void rcBlock(RightClickBlock e) {
		if(!e.getWorld().isRemote) {
			ItemStack stack = e.getItemStack();
			if(stack.getItem() == MKItems.ADDRESS) {
				NBTTagCompound comp = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
				comp.setInteger("x", e.getPos().getX());
				comp.setInteger("y", e.getPos().getY());
				comp.setInteger("z", e.getPos().getZ());
				comp.setInteger("f", e.getFace().ordinal());
				stack.setTagCompound(comp);
			}
		}
	}
	
}
