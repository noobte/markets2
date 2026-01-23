	package com.noobte.markets.client.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.vecmath.Vector2f;

import com.noobte.machinelib.client.gui.GuiComponent;
import com.noobte.machinelib.client.gui.GuiItem;
import com.noobte.machinelib.client.gui.PopupBG;
import com.noobte.machinelib.client.gui.GuiButtonWrapper;
import com.noobte.machinelib.client.gui.TextFieldComponent;
import com.noobte.machinelib.client.gui.GuiTextLabel;
import com.noobte.markets.api.listing.ChestSeller;
import com.noobte.markets.api.listing.IListing;
import com.noobte.markets.api.listing.ITradeable;
import com.noobte.markets.api.listing.Listing;
import com.noobte.markets.common.market.TradeableItem;
import com.noobte.markets.common.registry.MKItems;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

public class PostListingGui extends GuiComponent{

	PopupBG bg;
	MarketGui gui;
	public int selectingPay = 2;
	BlockPos payAddr = null;
	EnumFacing payFace = null;
	List<ITradeable> selectedFS = new ArrayList<ITradeable>();
	List<ITradeable> selectedPay = new ArrayList<ITradeable>();
	TextFieldComponent countInput = null;
	GuiTextLabel payAdrLabel = null;
	GuiTextLabel prodAdrLabel = null;
	GuiTextLabel taxLabel = null;
	GuiItem item;
	
	public PostListingGui(MarketGui gui, int right, int bottom, boolean canChangeWare) {
		super(gui, gui.getGuiLeft(), gui.getGuiTop(), right, bottom);
		this.gui = gui;
		this.bg = new PopupBG(gui, gui.getGuiLeft(), gui.getGuiTop(), right, bottom, true);
		this.bg.addChild(new GuiTextLabel(gui, 0, 5, 50, 10, "Add Offer", 0xFFFAFAFA));
		this.bg.addChild(new GuiButtonWrapper(gui, 2, "Post", right - 30, bottom-20, 30, 20));
		this.bg.addChild(new GuiButtonWrapper(gui, 3, "+", 0, 20, 15, 20));
		this.bg.addChild(new GuiButtonWrapper(gui, 4, "+", 0, 40,15, 20));
		this.bg.addChild(new GuiTextLabel(gui, 0, bottom - 55, 50, 10, "Offers:", 0xFFFAFAFA));
		this.countInput = new TextFieldComponent(gui, 5, gui.mc.fontRenderer, right - 85, bottom - 55, 85, 10, (c) ->{
			return ("" + c).matches("[\\d\\x08\\x7F]") || c == 0;
		},
		(s)->{
			try {
				System.out.println("ses" + gui.market.getSettings().fixedFee.getCount() * Integer.parseInt(s));
				item.setCount(gui.market.getSettings().fixedFee.getCount() * Integer.parseInt(s));
			}catch (NumberFormatException nfe) {
			}
		});
		countInput.setText("1");
		
		this.bg.addChild(new GuiTextLabel(gui, 0, bottom - 70, 50, 10, "Fee (Rounded ^)", 0xFFFAFAFA));
		String tax = (Math.ceil(gui.market.getSettings().percentFee * 100)/100) + "%";
		this.taxLabel = new GuiTextLabel(gui, right - gui.mc.fontRenderer.getStringWidth(tax), bottom - 70, 0, 10,tax, 0xFFFAFAFA);
		this.bg.addChild(taxLabel);

		this.bg.addChild(new GuiTextLabel(gui, right -40, bottom - 70, 10, 10, "+", 0xFFFAFAFA));
		item = new SearchableItem(gui, gui.market.getSettings().fixedFee,gui.market.getSettings().fixedFee.getCount(), right - 59, bottom - 73, 20, 20);
		this.bg.addChild(item);
		this.bg.addChild(countInput);
		this.bg.addChild(new GuiButtonWrapper(gui, 6, "X", 135, 0,15, 15));
		this.bg.addChild(new GuiTextLabel(gui, 0, bottom - 40, 50, 10, "Payment Address", 0xFFFAFAFA));
		payAdrLabel = new GuiTextLabel(gui, 0, bottom - 30, 50, 10, "NONE!", 0xFFFF0000);
		this.bg.addChild(payAdrLabel);
		if(canChangeWare) {
			this.bg.addChild(new GuiTextLabel(gui, 0, bottom -20, 50, 10, "Warehouse Address", 0xFFFAFAFA));
			prodAdrLabel = new GuiTextLabel(gui, 0, bottom - 10, 50, 10, "NONE!", 0xFFFF0000);
			this.bg.addChild(prodAdrLabel);
		}
	}
	
	public IListing getListing() {
		if(payAddr == null || selectedFS.size() <= 0 || selectedPay.size() <= 0)
			return null;
		String text = countInput.getText();
		IListing list = null;
		try {
			int count = Integer.parseInt(text);
			if(count <= 0) {
				count = 1;
			}
			list = new Listing(count, new ChestSeller(payAddr, payFace));
			list.setPayments(selectedPay);
			list.setProducts(selectedFS);
		} catch (NumberFormatException e) {
		}
		return list;
	}

	public void mouseReleased(int mouseX, int mouseY, int state) {
		super.mouseReleased(mouseX, mouseY, state);
		bg.mouseReleased(mouseX, mouseY, state);
	}
	
	public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
		super.mouseClicked(mouseX, mouseY, mouseButton);
		return bg.mouseClicked(mouseX, mouseY, mouseButton);
	}

	public boolean contains(int mouseX, int mouseY) {
		return bg.contains(mouseX, mouseY);
	}

	public boolean clickStack(ItemStack stack) {
		if(!stack.isEmpty()) {
			if(stack.getItem() == MKItems.ADDRESS) {
				NBTTagCompound comp = stack.getTagCompound();
				if(comp != null) {
					payAddr = new BlockPos(comp.getInteger("x"),comp.getInteger("y"),comp.getInteger("z"));
					payFace = EnumFacing.values()[comp.getInteger("f")];
					if(payAddr.getDistance(gui.pos.getX(),gui.pos.getY() , gui.pos.getZ()) > 32) {
						payAdrLabel.setText("TOO FAR! (" + payAddr.getX() + " " + payAddr.getY() + " " + payAddr.getZ()  + ")");
						payAdrLabel.setColor(0xFFFF0000);
						if(prodAdrLabel != null) {
							prodAdrLabel.setText("TOO FAR! (" + payAddr.getX() + " " + payAddr.getY() + " " + payAddr.getZ()  + ")");
							prodAdrLabel.setColor(0xFFFF0000);
						}
					}else {
						
						payAdrLabel.setColor(0xFFFFFFFF);
						payAdrLabel.setText(gui.mc.world.getBlockState(payAddr).getBlock().getLocalizedName() + " (" + payAddr.getX() + " " + payAddr.getY() + " " + payAddr.getZ()  + ")");
						if(prodAdrLabel != null) {
							prodAdrLabel.setColor(0xFFFFFFFF);
							prodAdrLabel.setText(gui.mc.world.getBlockState(payAddr).getBlock().getLocalizedName() + " (" + payAddr.getX() + " " + payAddr.getY() + " " + payAddr.getZ()  + ")");
						}
					}
				}
				return true;
			}else {
				if(selectingPay ==1) {
					for(ITradeable s1 : selectedPay) {
						if(s1 instanceof TradeableItem && s1.matches(stack))
						{
							s1.setCount(s1.getCount() + stack.getCount());
							return true;
						}
					}
					ItemStack s1 = stack.copy();
					s1.setCount(1);
					selectedPay.add(new TradeableItem(s1, stack.getCount()));
					
					return true;
				}else if(selectingPay == 2){
					for(ITradeable s1 : selectedFS) {
						if(s1 instanceof TradeableItem && s1.matches(stack))
						{
							s1.setCount(s1.getCount() + stack.getCount());
							return true;
						}
					}
					ItemStack s1 = stack.copy();
					s1.setCount(1);
					selectedFS.add(new TradeableItem(s1, stack.getCount()));
					return true;
				}
			}
		}
		return false;
	}

	public boolean keyTyped(char typedChar, int keyCode) throws IOException {
		return bg.keyTyped(typedChar, keyCode);
	}

	@Override
	public void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY, Vector2f absolute) {
		super.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY,absolute);
		bg.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY,absolute);
	}

	@Override
	public void drawGuiContainerForegroundLayer(int mouseX, int mouseY, Vector2f absolute) {
		super.drawGuiContainerForegroundLayer(mouseX, mouseY,absolute);
		int xoff = 0;
		for(ITradeable s1 : selectedFS) {
			if(s1 instanceof TradeableItem)
				gui.drawItem((xoff * 16) + bg.x + 15, bg.y + 22, mouseX - gui.getGuiLeft(), mouseY- gui.getGuiTop(), ((TradeableItem) s1).item, s1.getCount());
			xoff++;
		}
		xoff = 0;
		for(ITradeable s1 : selectedPay) {
			if(s1 instanceof TradeableItem)
				gui.drawItem((xoff * 16) + bg.x + 15, bg.y + 42, mouseX - gui.getGuiLeft(), mouseY- gui.getGuiTop(), ((TradeableItem) s1).item, s1.getCount());
			xoff++;
		}
		bg.drawGuiContainerForegroundLayer(mouseX, mouseY,absolute);
	}

	@Override
	public int getY() {
		return bg.x;
	}

	@Override
	public int getX() {
		return bg.y;
	}
}