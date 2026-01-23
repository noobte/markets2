package com.noobte.markets.common.blocks;

import com.noobte.markets.Main;
import com.noobte.markets.common.registry.IHasModel;
import com.noobte.markets.common.registry.RegistryHandler;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;

public class BlockBase extends Block implements IHasModel{

	protected ItemBlock thisItem;
	public BlockBase(String name, Material materialIn,SoundType st) {
		super(materialIn);
		this.setTranslationKey(name);
		this.setRegistryName(name);
		this.setSoundType(st);
		this.setCreativeTab(Main.tab);
		RegistryHandler.BLOCKS.add(this);
		thisItem = getItemBlock();
		// TODO Auto-generated constructor stub
		
	}
	
	
	
	protected ItemBlock getItemBlock() {
		thisItem =  (ItemBlock) new ItemBlock(this).setRegistryName(this.getRegistryName()).setCreativeTab(Main.tab);
		RegistryHandler.ITEMS.add(thisItem);
		return thisItem;
	}
	
	@Override
	public void registerModels() {
		Main.proxy.registerItemRenderer(Item.getItemFromBlock(this), 0, "inventory");
	}
	
}
