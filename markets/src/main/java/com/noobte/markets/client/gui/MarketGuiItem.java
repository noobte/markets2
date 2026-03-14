package com.noobte.markets.client.gui;

import com.noobte.machinelib.api.item.IItemStack;
import com.noobte.machinelib.client.gui.GuiItem;
import com.noobte.machinelib.client.gui.IGuiScreen;
import com.noobte.machinelib.client.gui.ItemDropDown;

public class MarketGuiItem extends GuiItem {

	public MarketGuiItem(IGuiScreen parent, IItemStack stack, int count, int x, int y, int sx, int sy) {
		super(parent, stack, count, x, y, sx, sy);
	}
	
	@Override
	public boolean onClicked(int mx, int my, int mouseButton) {
		if(mouseButton == 1) {
			parent.setPopup(new ItemDropDown(parent, getStack(), mx, my, 50, 50));
			return true;
		}
		return super.onClicked(mx, my, mouseButton);
	}

}
