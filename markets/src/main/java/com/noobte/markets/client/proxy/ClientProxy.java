package com.noobte.markets.client.proxy;

import com.noobte.markets.api.IMarket;
import com.noobte.markets.client.gui.MarketGui;
import com.noobte.markets.common.proxy.Proxy;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.model.ModelLoader;

public class ClientProxy implements Proxy {



	@Override
	public void registerItemRenderer(Item item, int meta, String id)
	{
		ModelLoader.setCustomModelResourceLocation(item, meta, new ModelResourceLocation(item.getRegistryName(), "inventory"));
	}

	public MarketGui openGui;
		
	public void updateGui(IMarket market) {
		openGui.updateMarket(market);
	}
}
