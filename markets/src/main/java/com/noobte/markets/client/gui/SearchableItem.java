package com.noobte.markets.client.gui;

import com.noobte.machinelib.client.gui.GuiItem;
import com.noobte.machinelib.client.gui.IGuiScreen;
import com.noobte.machinelib.client.gui.ItemDropDown;

import net.minecraft.item.ItemStack;

public class SearchableItem extends GuiItem {

	public SearchableItem(IGuiScreen parent, ItemStack stack, int count, int x, int y, int sx, int sy) {
		super(parent, stack, count, x, y, sx, sy);
	}
	
	@Override
	public boolean mouseClicked(int mx, int my, int mouseButton) {
		if(mouseButton == 1) {
			parent.setPopup(new ItemDropDown(parent, getStack(), parent.getMouseX(), parent.getMouseY(), 60, 40));
			return true;
		}
		return super.mouseClicked(mx, my, mouseButton);
	}
	
	
	
}
