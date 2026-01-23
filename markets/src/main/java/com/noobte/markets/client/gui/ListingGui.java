package com.noobte.markets.client.gui;

import javax.vecmath.Vector2f;

import com.noobte.machinelib.client.gui.GuiComponent;
import com.noobte.machinelib.client.gui.GuiTextLabel;
import com.noobte.markets.api.listing.IListing;
import com.noobte.markets.api.listing.ITradeable;
import com.noobte.markets.common.market.TradeableItem;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;

public class ListingGui extends GuiComponent {

	boolean selected = false;
	IListing listing;
	int p = 0;
	TradeList tradeList;
	GuiComponent priceBox;
	
	@Override
	public boolean onClicked(int mx, int my, int mouseButton) {
		if(mouseButton == 0) {
			tradeList.gui.selected = listing.getId();
			return true;
		}
		return false;
	}
	
	@Override
	public boolean contains(int mx, int my) {
		return super.contains(mx, my);
	}
	
	@Override
	public boolean mouseClicked(int mx, int my, int mouseButton) {
		return super.mouseClicked(mx, my, mouseButton);
	}

	public ListingGui(MarketGui parent, TradeList tradeList, IListing l, int x, int y, int sx, int sy) {
		super(parent, x, y, sx, sy);
		this.listing = l;
		this.tradeList = tradeList;
		this.priceBox = new GuiComponent(parent, x, y, sx, sy);
		int c1 = 0;
		int v1 = 0;
		for(ITradeable tr : listing.getProducts()) {
			if(tr instanceof TradeableItem) {
				TradeableItem tr2 = (TradeableItem) tr;
				addChild(new SearchableItem(parent, tr2.item, tr2.count, c1 + 1, (v1 * 18) + 1, 16, 16));
				c1+= 18;
				if(c1 > sx/2) {
					c1 = 0;
					v1++;
					
				}
			}
		}

		int c2 = 0;
		int v2 = 0;
		for(ITradeable tr : listing.getPayments()) {
			if(tr instanceof TradeableItem) {
				TradeableItem tr2 = (TradeableItem) tr;
				addChild(new SearchableItem(parent, tr2.item, tr2.count,sx-17 -(c2), 1 + (v2 * 18), 16, 16));
				
				c2+= 18;
				if(c2 + 18 > sx/2) {
					c2 = 0;
					v2++;
					
				}
			}
		}
		
		this.sy = Math.max(18,18 +  Math.max(v1, v2) * 18);
		
		if(listing.remaining() > 1) {
			String msg = "" + (listing.remaining());
			addChild(new GuiTextLabel(parent,1, 1, 1, 1, msg, 0xFFFFFFFF));
		}
	}
	
	@Override
	public void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY, Vector2f absolute) {
		parent.getMC().getTextureManager().bindTexture(parent.getBackground());
		if(tradeList.gui.selected != null && tradeList.gui.selected.equals(listing.getId()))
			GlStateManager.color(1, 1, .5f,1);
		else
			GlStateManager.color(1, 1, 1,1);
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        GlStateManager.disableBlend();

		Gui.drawScaledCustomSizeModalRect(x, y, 149, 199, 105, 18, sx, sy, 256, 256);
		
        GlStateManager.enableLighting();
        GlStateManager.enableDepth();
        GlStateManager.enableBlend();
		GlStateManager.color(1, 1, 1,1);
		super.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY, absolute);
	}
	
//	public void draw(int mx, int my) {
//		super.drawScreen(mx, my, 0);
//	}
	
}
