package com.noobte.markets.common.blocks;

import com.noobte.machinelib.common.block.MachineBlock;
import com.noobte.machinelib.common.block.MachineTileEntity;
import com.noobte.machinelib.common.machine.Machine;
import com.noobte.markets.Main;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;

public class MarketBlock extends MachineBlock{

	public MarketBlock(String name, Material mat, SoundType sound, AxisAlignedBB bb, Machine machine, boolean running, CreativeTabs tab,
			AxisAlignedBB... collisionBoxes) {
		super(name, mat, sound, bb, machine, running, tab, collisionBoxes);
	}


	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) 
	{
		if(!worldIn.isRemote)
		{
			ItemStack holding = playerIn.getHeldItem(hand);
			if (holding.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY, null)) {
				return FluidUtil.interactWithFluidHandler(playerIn,hand, worldIn, pos, facing);
				
			}else
			{
				playerIn.openGui(Main.instance, machine.getGui(), worldIn, pos.getX(), pos.getY(), pos.getZ());
				((MachineTileEntity)worldIn.getTileEntity(pos)).addPlayer((EntityPlayerMP) playerIn);
			//	if(worldIn.getTileEntity(pos) instanceof IMarket)
			//		NetworkWrapper.networkWrapper.sendTo(new MarketFetchPacket((IMarket) worldIn.getTileEntity(pos)), (EntityPlayerMP) playerIn);
			}

		}
		
		
		return true;
	}
	
	
}
