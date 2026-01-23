package com.noobte.markets.common.registry;


import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@EventBusSubscriber
public class RegistryHandler {

	public static final ArrayList<Block> BLOCKS = new ArrayList<Block>();
	public static final ArrayList<Item> ITEMS = new ArrayList<Item>();
	
	@SubscribeEvent
	public static void onBLockRegister(RegistryEvent.Register<Block> event) {
		for(Block b : BLOCKS) {
			event.getRegistry().register(b);
		}
	}
	@SubscribeEvent(priority=EventPriority.LOWEST, receiveCanceled=true)
	public static void onItemRegister(RegistryEvent.Register<Item> event) {
		event.getRegistry().registerAll(ITEMS.toArray(new Item[0]));
	}
	
	

	@SubscribeEvent
	@SideOnly(Side.CLIENT)
	public static void onModelRegister(ModelRegistryEvent event) {
		
		for(Item item : ITEMS) {
			if (item instanceof IHasModel) {
				((IHasModel)item).registerModels();
			}
		}
		for(Block block : BLOCKS) {
			if (block instanceof IHasModel) {
				((IHasModel)block).registerModels();
			}
		}
	}
	
}
