package com.noobte.markets.common.recipe;

import java.util.List;
import java.util.function.Predicate;

import com.noobte.machinelib.common.recipe.ItemModificationRecipe;
import com.noobte.markets.common.items.DieItem;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class CPRecipe extends ItemModificationRecipe {

	public CPRecipe(Predicate<ItemStack> isInput, int time) {
		super(isInput, time);
	}

	@Override
	public ItemStack getOutput(ItemStack origin, List<String> lastTextInputs) {
		ItemStack output = origin.copy();
		output.setCount(1);
		if(lastToolInputs != null && lastToolInputs.size() > 0) {
			ItemStack die = lastToolInputs.get(0);
			if(die.getItem() instanceof DieItem) {
				int hashCode = die.getDisplayName().substring(0,1).hashCode();
				NBTTagCompound comp = origin.hasTagCompound() ? output.getTagCompound() : new NBTTagCompound();
				comp.setInteger("hash", hashCode + comp.getInteger("hash"));
				comp.setString("name", die.getDisplayName());
				output.setTagCompound(comp);
			}
		}
		return output;
	}

}
