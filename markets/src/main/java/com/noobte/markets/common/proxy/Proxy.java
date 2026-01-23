package com.noobte.markets.common.proxy;

import com.noobte.markets.api.IMarket;

import net.minecraft.item.Item;

public interface Proxy {

	void registerItemRenderer(Item itemFromBlock, int i, String string);

	void updateGui(IMarket market);
	
}
