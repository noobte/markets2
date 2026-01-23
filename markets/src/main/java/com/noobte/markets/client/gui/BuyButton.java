package com.noobte.markets.client.gui;

import net.minecraft.client.gui.GuiButton;

public class BuyButton extends GuiButton{

	public BuyButton(int buttonId, int x, int y, int widthIn, int heightIn) {
		super(buttonId, x, y, widthIn, heightIn, "$");
	}

}
