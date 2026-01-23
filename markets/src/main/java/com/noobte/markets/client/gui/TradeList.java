package com.noobte.markets.client.gui;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import com.noobte.machinelib.client.gui.GuiScrollable;
import com.noobte.markets.api.listing.IListing;

public class TradeList extends GuiScrollable{
	MarketGui gui;
	List<IListing> list;
	
	public TradeList(MarketGui parent, List<IListing> list, int x, int y, int sx, int sy) {
		super(parent, x, y, sx, sy);
		this.gui = parent;
		Collections.sort(list);
		this.list = list;
		int c = 0;
		for(IListing l : list) {
			ListingGui g = new ListingGui(parent,this, l, 0 ,0 + c,sx,18);
			c += g.getContentHeight(0, 0) + 2;
			addChild(g);
		}
	}
	
	
	
	public void handleMouseInput(int mouseX, int mouseY) {
		super.handleMouseInput(mouseX, mouseY);
	}

	/*
	public TradeList(MarketGui gui, List<IListing> list, int width, int height, int top, int bottom, int left, int entryHeight,
			int screenWidth, int screenHeight) {
		super(gui.mc, width, height, top, bottom, left, entryHeight, screenWidth, screenHeight);
		this.gui = gui;
		Collections.sort(list);
		this.list = list;
		
	}*/
/*
	@Override
	protected int getContentHeight() {
		int def = super.getContentHeight();
		return def == 0 ? 1 : def;
	}
	
	@Override
	protected int getSize() {
		return list.size();
	}

	@Override
	protected void elementClicked(int index, boolean doubleClick) {
		selected = index < list.size() ? list.get(index).getId() : null;
		
	}

	@Override
	protected boolean isSelected(int index) {
		return false;
	}

	@Override
	protected void drawBackground() {
		
	}
	
	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
	}
	
	@Override
	protected void drawSlot(int slotIdx, int entryRight, int slotTop, int slotBuffer, Tessellator tess) {
		if(slotIdx < list.size())
		{
			GlStateManager.pushMatrix();
			GlStateManager.pushAttrib();
			if(slotIdx < list.size()) {
				IListing l = list.get(slotIdx);
				if(l.getId().equals(selected)) {
			        GlStateManager.color(1.0F, .50F, 1.0F, 1.0F);
				}else
			        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
				new ListingGui(gui, l, selectedIndex == slotIdx, entryRight - this.listWidth + 7, slotTop, 125, 18, mouseX, mouseY).draw(mouseX, mouseY);
				
			}
			GlStateManager.popAttrib();
			GlStateManager.popMatrix();
		}
		
	}*/

}
