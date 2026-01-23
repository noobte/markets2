package com.noobte.markets;

import com.noobte.markets.common.packet.BuyPacket;
import com.noobte.markets.common.packet.MarketFetchPacket;
import com.noobte.markets.common.packet.PostListingPacket;
import com.noobte.markets.common.packet.SetSettings;

import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class NetworkWrapper {

public static SimpleNetworkWrapper networkWrapper;
	
	public static void init() {
		networkWrapper = NetworkRegistry.INSTANCE.newSimpleChannel("marketwrapper");
		
		networkWrapper.registerMessage(MarketFetchPacket.class, MarketFetchPacket.class, 0, Side.CLIENT);	
		networkWrapper.registerMessage(MarketFetchPacket.class, MarketFetchPacket.class, 1, Side.SERVER);	
		networkWrapper.registerMessage(BuyPacket.class, BuyPacket.class, 2, Side.CLIENT);	
		networkWrapper.registerMessage(BuyPacket.class, BuyPacket.class, 3, Side.SERVER);	
		networkWrapper.registerMessage(PostListingPacket.class, PostListingPacket.class, 4, Side.CLIENT);	
		networkWrapper.registerMessage(PostListingPacket.class, PostListingPacket.class, 5, Side.SERVER);	
		networkWrapper.registerMessage(SetSettings.class, SetSettings.class, 6, Side.CLIENT);	
		networkWrapper.registerMessage(SetSettings.class, SetSettings.class, 7, Side.SERVER);	
	}
}
