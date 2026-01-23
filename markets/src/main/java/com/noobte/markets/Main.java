package com.noobte.markets;

import com.noobte.markets.api.listing.ITradeable;
import com.noobte.markets.common.GuiHandler;
import com.noobte.markets.common.NewMachines;
import com.noobte.markets.common.event.CTEventHandler;
import com.noobte.markets.common.market.TradeableItem;
import com.noobte.markets.common.proxy.Proxy;
import com.noobte.markets.common.registry.MKItems;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.oredict.OreDictionary;

@Mod(modid = Main.MODID, name = Main.NAME, version = Main.VERSION)
public class Main
{
    public static final String MODID = "markets";
    public static final String NAME = "Markets!";
    public static final String VERSION = "1.0.3";
	public static final CreativeTabs tab = new CreativeTabs("Markets!") {

		@Override
		public ItemStack createIcon() {
			return new ItemStack(Items.GOLD_NUGGET);
		}
		
	};
	public static final int MAX_DISTANCE = 32;
    
	public static Main instance;
	
	public Main() {
		instance = this;
	}
	
    @SidedProxy(clientSide = "com.noobte.markets.client.proxy.ClientProxy", serverSide = "com.noobte.markets.common.proxy.CommonProxy")
    public static Proxy proxy;
	
	

    @EventHandler
    public void preInit(FMLPreInitializationEvent event)
    {	
    	
		MKItems.init();
	    NetworkWrapper.init();
		NewMachines.preInit();
    	NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());
    	
    }

    @EventHandler
    public void init(FMLInitializationEvent event)
    { 
    	OreDictionary.registerOre("dyeBlack", new ItemStack(Items.DYE,1, 0));
    	OreDictionary.registerOre("paper", Items.PAPER);
    	OreDictionary.registerOre("planks", Blocks.PLANKS);
    	OreDictionary.registerOre("chest", Blocks.CHEST);
    	OreDictionary.registerOre("chest", Blocks.TRAPPED_CHEST);
    	OreDictionary.registerOre("book", Items.BOOK);
		MinecraftForge.EVENT_BUS.register(CTEventHandler.class);
    	NewMachines.init();
    }
    @EventHandler
    public void postInit(FMLPostInitializationEvent event)
    { 
    	
    }

    @EventHandler
    public void init(FMLServerStartingEvent event)
    {
    }

	public static int costOf(ITradeable t) {
		if(t instanceof TradeableItem) {
			TradeableItem tr = (TradeableItem) t;
			int cap = 1;
			FluidStack st = FluidUtil.getFluidContained(tr.item);
			if(st != null) {
				cap = st.amount;
			}
			return tr.getCount() * tr.item.getCount() * cap;
		}
		return 1;
	}
}
