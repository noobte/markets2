package com.noobte.markets.common.items;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

public class Address extends ItemBase{

	public Address(String name, String... oreTag) {
		super(name, oreTag);
	}
	
	public BlockPos getBP(ItemStack stack) {
		NBTTagCompound tag = stack.getTagCompound();
		if(tag != null)
			return new BlockPos(tag.getInteger("x"),tag.getInteger("y"),tag.getInteger("z"));
		return null;
	}
	public EnumFacing getFace(ItemStack stack) {
		NBTTagCompound tag = stack.getTagCompound();
		if(tag != null)
			return EnumFacing.values()[tag.getInteger("face")];
		return null;
	}

	public IItemHandler getHandler(World world, ItemStack stack) {
		BlockPos pos = getBP(stack);
		if(pos != null) {
			TileEntity te = world.getTileEntity(pos);
			if(te != null) {
				Object handy = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, getFace(stack));
				if(handy != null && handy instanceof IItemHandler) {
					return (IItemHandler) handy;
				}
			}
		}
		return null;
	}
	
	

}
