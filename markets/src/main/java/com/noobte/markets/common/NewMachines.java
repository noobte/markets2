package com.noobte.markets.common;

import com.noobte.machinelib.api.IMachine;
import com.noobte.machinelib.common.block.ContainerTileEntity;
import com.noobte.machinelib.common.block.MachineTileEntity;
import com.noobte.machinelib.common.container.Container;
import com.noobte.machinelib.common.machine.BasicMachine;
import com.noobte.machinelib.common.machine.MachineSlot;
import com.noobte.machinelib.common.machine.ProgressBar;
import com.noobte.machinelib.common.recipe.MachineRecipe;
import com.noobte.machinelib.common.recipe.MachineRecipeHandler;
import com.noobte.machinelib.common.recipe.ToolIngredient;
import com.noobte.markets.Main;
import com.noobte.markets.common.items.DieItem;
import com.noobte.markets.common.market.MarketMachine;
import com.noobte.markets.common.market.WarehouseStackHandler;
import com.noobte.markets.common.recipe.CPRecipe;
import com.noobte.markets.common.recipe.PrinterRecipe;
import com.noobte.markets.common.registry.MKItems;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.oredict.OreDictionary;

public class NewMachines {

	public static final class PrinterTileEntity extends MachineTileEntity{

		@Override
		public IMachine getMachine() {
			return PRINTER;
		}

	}
	public static final class CoinPress extends MachineTileEntity{

		@Override
		public IMachine getMachine() {
			return COIN_PRESS;
		}

	}
	
	public static final class WarehouseTileEntity extends ContainerTileEntity{

		@Override
		public Container getContainer() {
			return WAREHOUSE;
		}
		
		@Override
		public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
			return (T) new WarehouseStackHandler(world, pos, (IItemHandler) super.getCapability(capability, EnumFacing.DOWN));
		}
		
	}

	public static IMachine PRINTER;
	public static IMachine COIN_PRESS;
	public static IMachine MARKET;
	public static Container WAREHOUSE;

	public static void init() {
		
		COIN_PRESS.getRecipeHandler().addRecipe(new MachineRecipe(60)
				.addInput(true, "ingotIron")
				.addOutput(new ItemStack(MKItems.COINS.get(0), 9))
				);

		COIN_PRESS.getRecipeHandler().addRecipe(new MachineRecipe(60)
				.addInput(true, "ingotSilver")
				.addOutput(new ItemStack(MKItems.COINS.get(1), 9))
				);
		
		COIN_PRESS.getRecipeHandler().addRecipe(new MachineRecipe(60)
				.addInput(true, "ingotGold")
				.addOutput(new ItemStack(MKItems.COINS.get(2), 9))
				);
		
		COIN_PRESS.getRecipeHandler().addRecipe(new MachineRecipe(60)
				.addInput(true, "ingotBronze")
				.addOutput(new ItemStack(MKItems.COINS.get(3), 9))
				);
		
		COIN_PRESS.getRecipeHandler().addRecipe(new MachineRecipe(60)
				.addInput(true, "ingotBrass")
				.addOutput(new ItemStack(MKItems.COINS.get(4), 9))
				);
		
		COIN_PRESS.getRecipeHandler().addRecipe(new MachineRecipe(60)
				.addInput(true, "ingotCopper")
				.addOutput(new ItemStack(MKItems.COINS.get(5), 9))
				);
		
		for(Item c : MKItems.COINS) {
			COIN_PRESS.getRecipeHandler().addRecipe(new CPRecipe((stack) -> MKItems.COINS.contains(stack.getItem()), 90)
					.addToolInput(new ToolIngredient(false, new ItemStack(MKItems.COPPER_DIE)))
					.addInput(false, new ItemStack(c, 1)));
			COIN_PRESS.getRecipeHandler().addRecipe(new CPRecipe((stack) -> MKItems.COINS.contains(stack.getItem()), 90)
					.addToolInput(new ToolIngredient(false, new ItemStack(MKItems.IRON_DIE)))
					.addInput(false, new ItemStack(c, 1)));
		}
		

		PRINTER.getRecipeHandler().addRecipe(new MachineRecipe(60)
				.addInput(true, "dyeRed")
				.addInput(true, "paper")
				.addOutput(new ItemStack(MKItems.PAPER_BILL_RED, 12))
				);
		PRINTER.getRecipeHandler().addRecipe(new MachineRecipe(60)
				.addInput(true, "dyeGreen")
				.addInput(true, "paper")
				.addOutput(new ItemStack(MKItems.PAPER_BILL_GREEN, 12))
				);
		PRINTER.getRecipeHandler().addRecipe(new MachineRecipe(60)
				.addInput(true, "dyeYellow")
				.addInput(true, "paper")
				.addOutput(new ItemStack(MKItems.PAPER_BILL_YELLOW, 12))
				);
		

		PRINTER.getRecipeHandler().addRecipe(new PrinterRecipe((stack) -> stack.getItem() == MKItems.PAPER_BILL_RED, 90)
				.addToolInput(new ToolIngredient(false, new ItemStack(MKItems.COPPER_DIE)))
				.addInput(false, new ItemStack(MKItems.PAPER_BILL_RED, 1)));
		PRINTER.getRecipeHandler().addRecipe(new PrinterRecipe((stack) -> stack.getItem() == MKItems.PAPER_BILL_GREEN, 90)
				.addToolInput(new ToolIngredient(false, new ItemStack(MKItems.COPPER_DIE)))
				.addInput(false, new ItemStack(MKItems.PAPER_BILL_GREEN, 1)));
		PRINTER.getRecipeHandler().addRecipe(new PrinterRecipe((stack) -> stack.getItem() == MKItems.PAPER_BILL_YELLOW, 90)
				.addToolInput(new ToolIngredient(false, new ItemStack(MKItems.COPPER_DIE)))
				.addInput(false, new ItemStack(MKItems.PAPER_BILL_YELLOW, 1)));

		PRINTER.getRecipeHandler().addRecipe(new PrinterRecipe((stack) -> stack.getItem() == MKItems.PAPER_BILL_RED, 90)
				.addToolInput(new ToolIngredient(false, new ItemStack(MKItems.IRON_DIE)))
				.addInput(false, new ItemStack(MKItems.PAPER_BILL_RED, 1)));
		PRINTER.getRecipeHandler().addRecipe(new PrinterRecipe((stack) -> stack.getItem() == MKItems.PAPER_BILL_GREEN, 90)
				.addToolInput(new ToolIngredient(false, new ItemStack(MKItems.IRON_DIE)))
				.addInput(false, new ItemStack(MKItems.PAPER_BILL_GREEN, 1)));
		PRINTER.getRecipeHandler().addRecipe(new PrinterRecipe((stack) -> stack.getItem() == MKItems.PAPER_BILL_YELLOW, 90)
				.addToolInput(new ToolIngredient(false, new ItemStack(MKItems.IRON_DIE)))
				.addInput(false, new ItemStack(MKItems.PAPER_BILL_YELLOW, 1)));
		
	}

	public static void preInit() {
		MARKET = new MarketMachine("flee_market", "Flee Market", new AxisAlignedBB(0, 0, 0, 1, 1, 1),new ResourceLocation(Main.MODID + ":textures/gui/market.png"));
		
		COIN_PRESS = new BasicMachine(Main.MODID,"coin_press", "Coin Press", Material.WOOD, SoundType.METAL, Main.tab, new AxisAlignedBB(0, 0, 0, 1, 1, 1), new MachineRecipeHandler(), new ResourceLocation(Main.MODID + ":textures/gui/coin_press.png"), CoinPress.class)
				.addIinput(new MachineSlot(1, 80, 38))
				.addItemToolinput(new MachineSlot(1, 80, 16, (s) ->s.getItem() instanceof DieItem))
				.addIoutput(new MachineSlot(1, 117, 38))
				.setProgressBar(new ProgressBar(99, 43, 179, 41, 15, 4))
				.setInSide(EnumFacing.UP)
				.setOutSide(EnumFacing.DOWN);
	
		
		PRINTER = new BasicMachine(Main.MODID, "printer", "Printer", Material.WOOD, SoundType.METAL, Main.tab,new AxisAlignedBB(.5d/16d, 0, 1d/16d, 15.5/16, 7d/16d, 1), new MachineRecipeHandler(), new ResourceLocation(Main.MODID + ":textures/gui/printer.png"), PrinterTileEntity.class)
				.addIinput(new MachineSlot(64, 62, 31))
				.addIinput(new MachineSlot(64, 62, 51, (stack)->OreDictionary.containsMatch(false, OreDictionary.getOres("paper"), stack)))
				.addItemToolinput(new MachineSlot(1, 62, 13, (stack)-> stack.getItem() instanceof DieItem))
				.addIoutput(new MachineSlot(64, 117, 31))
				.setProgressBar(new ProgressBar(88, 35, 178, 41, 16, 4))
				.setInSide(EnumFacing.UP)
				.setOutSide(EnumFacing.DOWN);


		WAREHOUSE = new Container(Main.MODID,"warehouse_controller", Material.WOOD, SoundType.WOOD, new AxisAlignedBB(0, 0, 0, 1, 1, 1), WarehouseTileEntity.class);
		
		int yoff = 7;
		int xoff = 7;
		for(int y = 0; y < 3; y++)
			for(int x = 0; x < 9; x++)
				WAREHOUSE.addSlot(new MachineSlot(1, xoff + x * 18, yoff + y * 18, (stack) ->{
					return stack.getItem() == MKItems.ADDRESS;
				}));
	}

}
