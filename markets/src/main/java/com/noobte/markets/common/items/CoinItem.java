package com.noobte.markets.common.items;

import java.util.List;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

public class CoinItem extends ItemBase {
	
	public CoinItem(String string, String... string2) {
		super(string, 0, string2);
	}

	@Override
	public void addInformation(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
		super.addInformation(stack, worldIn, tooltip, flagIn);
		if(stack.hasTagCompound()) {
			int hash = stack.getTagCompound().getInteger("hash");
			String tip = hash + "";
			int cs = tip.length();
			int visible = (cs * 2)/3;
			int hidden = cs - visible;
			tip = tip.substring(0, visible);
			for(int i = 0; i < hidden; i++) {
				tip += "*";
			}
			tooltip.add("[" + tip + "]");
		}
	}
	
	@Override
	public String getItemStackDisplayName(ItemStack stack) {
		if(stack.hasTagCompound() && stack.getTagCompound().getString("name") != null) {
			return(stack.getTagCompound().getString("name"));
		}
		return super.getItemStackDisplayName(stack);
	}
}
