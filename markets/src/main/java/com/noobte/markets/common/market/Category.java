package com.noobte.markets.common.market;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import com.noobte.markets.common.items.CoinItem;

import io.netty.buffer.ByteBuf;
import net.minecraft.init.Items;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemArrow;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBoat;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.oredict.OreDictionary;

public class Category {
	static int ID = 0;
	public static final Category ALL = new Category("All",
			new Category("$$$$$",(stack) ->(stack.getItem() instanceof CoinItem)),
			new Category("Food",(stack) ->(stack.getItem() instanceof ItemFood)),
			new Category("Blocks",(stack) ->(stack.getItem() instanceof ItemBlock)),
			new Category("Ingots",(stack) ->(OreDictionary.containsMatch(false, OreDictionary.getOres("listAllIngot"), stack) || stack.getItem() == Items.IRON_INGOT || stack.getItem() == Items.GOLD_INGOT)),
			new Category("Fuel",(stack) ->(TileEntityFurnace.isItemFuel(stack))),
			new Category("Fluids",
					new Category("Containers",
							new Category("Empty", t -> (FluidUtil.getFluidHandler(t) != null && FluidUtil.getFluidContained(t) == null)),
							new Category("Filled", t -> (FluidUtil.getFluidHandler(t) != null && FluidUtil.getFluidContained(t) != null))
							)
					),
			new Category("Equipment", 
					new Category("Swords",(stack) ->(stack.getItem() instanceof ItemSword)),
					new Category("Pickaxes",(stack) ->(stack.getItem() instanceof ItemPickaxe)),
					new Category("Hoes",(stack) ->(stack.getItem() instanceof ItemHoe)),
					new Category("Shovels",(stack) ->(stack.getItem().getRegistryName().toString().toLowerCase().contains("shovel"))),
					new Category("Axes",(stack) ->(stack.getItem() instanceof ItemAxe)),
					new Category("Armor",(stack) ->(stack.getItem() instanceof ItemArmor)),
					new Category("Arrows",(stack) ->(stack.getItem() instanceof ItemArrow)),
					new Category("Bows",(stack) ->(stack.getItem() instanceof ItemBow))
					),
			new Category("Boats",(stack) ->(stack.getItem() instanceof ItemBoat))
			);
	
	public List<Category> children = new ArrayList<Category>();
	int id;
	boolean open = false;
	Predicate<ItemStack> pred;
	String label;
	public Category(String label, Predicate<ItemStack> pred,Category... children) {
		this.id = ID++;
		this.pred = pred;
		this.label = label;
		Collections.addAll(this.children, children);
	}

	public Category(String label, Category... children) {
		this(label, (stack) -> false, children);
	}
	
	public void toBuffer(ByteBuf buf) {
		buf.writeInt(id);
	}
	
	public static Category fromBuffer(ByteBuf buf) {
		Category c = ALL.getCat(buf.readInt());
		return c;
	}
	
	public Category getCat(int int1) {
		if(this.id == int1)
			return this;
		if(this.children.size() > 0) {
			for(Category c : children) {
				c = c.getCat(int1);
				if(c != null)
					return c;
			}
		}
		return null;
	}

	public boolean matchesQuery(ItemStack listing) {
		return pred != null && pred.test(listing);
	}

	public boolean childMatches(ItemStack listing) {
		for(Category c : children)
			if(c.matchesQuery(listing) || c.childMatches(listing))
				return true;
		return false;
	}

	public String getLabel() {
		return label;
	}

	public int getId() {
		return id;
	}
	
	public void setOpen(boolean b) {
		this.open = b;
	}
	
	public boolean open() {
		return open;
	}
}

