package com.noobte.markets.common.items;

import java.util.List;

import com.noobte.markets.Main;
import com.noobte.markets.common.registry.IHasModel;
import com.noobte.markets.common.registry.RegistryHandler;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

public class ItemBase extends Item implements IHasModel{
	
	String[] ore;
	String desc = null;
	
	public ItemBase(String name, int maxDamage, String... oreTag) {
		setRegistryName(name);
		setTranslationKey(name);
		this.ore = oreTag;
		setCreativeTab(Main.tab);
		setMaxDamage(maxDamage);
		RegistryHandler.ITEMS.add(this);
	}
	
	
	public ItemBase(String name, String... oreTag) {
		this(name,0,oreTag);
	}

	public ItemBase setDesc(String desc) {
		this.desc = desc;
		return this;
	}
	
	@Override
	public void addInformation(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
		super.addInformation(stack, worldIn, tooltip, flagIn);
		if(desc != null)
			tooltip.add(desc);
	}
	
	@Override
	public String getItemStackDisplayName(ItemStack stack) {
		
		String ogName = super.getItemStackDisplayName(stack);
		if(ogName.contains("item.")) {
			String[] name = getTranslationKey().substring(5).split("_");
			String r = "";
			for(String s : name) {
				if(s.length() > 1)
				r += String.valueOf(s.charAt(0)).toUpperCase() + s.substring(1) + " ";
			}
			return r;
		}else
			return ogName;
		
	}
	
	@Override
	public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
		
		if(!worldIn.isRemote)
		{
		}
		return super.onItemRightClick(worldIn, playerIn, handIn);
	}
	
	public String[] getOre() {
		return ore;
	}
	
	@Override
	public void registerModels() {
		Main.proxy.registerItemRenderer(this, 0, getTranslationKey());
	}

}
