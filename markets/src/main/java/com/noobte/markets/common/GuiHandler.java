package com.noobte.markets.common;

import com.noobte.machinelib.client.gui.MachineContainer;
import com.noobte.machinelib.common.block.MachineTileEntity;
import com.noobte.markets.client.gui.MarketGui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class GuiHandler implements  IGuiHandler{
		
	@Override
	public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
		if(ID == 0) return new MachineContainer(player.inventory, (MachineTileEntity) world.getTileEntity(new BlockPos(x,y,z)), 0, 33);
		return null;
	}

	@Override
	public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
		if(ID == 0) return new MarketGui(player.inventory, (MachineTileEntity)world.getTileEntity(new BlockPos(x,y,z)));
		return null;
	}

}
