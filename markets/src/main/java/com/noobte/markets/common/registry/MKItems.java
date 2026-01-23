package com.noobte.markets.common.registry;

import java.util.ArrayList;
import java.util.List;

import com.noobte.markets.common.items.Address;
import com.noobte.markets.common.items.CoinItem;
import com.noobte.markets.common.items.DieItem;

import net.minecraft.item.Item;

public class MKItems {

	public static Item IRON_DIE;
	public static Item COPPER_DIE;
	public static Item ADDRESS;
	public static List<Item> COINS = new ArrayList<Item>();
	
	public static Item PAPER_BILL_RED;
	public static Item PAPER_BILL_GREEN;
	public static Item PAPER_BILL_YELLOW;
	
	public static void init() {
		ADDRESS = new Address("address");
		COINS.add(new CoinItem("dull_coin", "nuggetIron"));
		COINS.add(new CoinItem("silver_coin", "nuggetSilver"));
		COINS.add(new CoinItem("gold_coin", "nuggetGold"));
		COINS.add(new CoinItem("bronze_coin", "nuggetBronze"));
		COINS.add(new CoinItem("brass_coin", "nuggetBrass"));
		COINS.add(new CoinItem("copper_coin", "nuggetcopper"));
		
		PAPER_BILL_GREEN = new CoinItem("paper_bill_green").setDesc("Marked with \"For motion picture purposes.\"");
		PAPER_BILL_RED = new CoinItem("paper_bill_red").setDesc("Folded wad of red paper.");
		PAPER_BILL_YELLOW = new CoinItem("paper_bill_yellow").setDesc("The paper sticks to your fingers.");
		
		IRON_DIE = new DieItem("die", 2048).setDesc("").setMaxStackSize(1);
		COPPER_DIE = new DieItem("copper_die", 512).setDesc("").setMaxStackSize(1);
	}
	
}
