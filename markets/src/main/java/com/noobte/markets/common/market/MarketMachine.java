package com.noobte.markets.common.market;

import com.noobte.machinelib.common.machine.BasicMachine;
import com.noobte.machinelib.common.recipe.MachineRecipeHandler;
import com.noobte.markets.Main;
import com.noobte.markets.common.blocks.MarketBlock;
import com.noobte.markets.common.blocks.MarketTileEntity;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;

public class MarketMachine extends BasicMachine{

	public MarketMachine(String name, String realname, AxisAlignedBB bb,
			ResourceLocation bg) {
		super(Main.MODID,name, realname, Material.WOOD, SoundType.WOOD, Main.tab, bb, new MachineRecipeHandler(), bg, MarketTileEntity.class);
	}


	@Override
	protected Block createBlock(String name, Material mat, SoundType st, AxisAlignedBB bb, CreativeTabs tab) {
		Block block;
		if(mat != null)
		{
			MarketBlock unlit = new MarketBlock(name, mat, st, bb, this, false, tab);
			unlit.setUnLit(unlit);
			MarketBlock lit = new MarketBlock(name + "_running", mat, st, bb, this, true, tab);
			unlit.setLit(lit);
			
			lit.setUnLit(unlit);
			lit.setLit(lit);
			
			block = unlit;
		}else
			block = Blocks.SAND;
		return block;
	}
	
	@Override
	public String getModid() {
		return com.noobte.markets.Main.MODID;
	}
	
	
}
