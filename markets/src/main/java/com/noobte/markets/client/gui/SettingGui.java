package com.noobte.markets.client.gui;

import java.io.IOException;

import javax.vecmath.Vector2f;

import com.noobte.machinelib.client.gui.GuiComponent;
import com.noobte.machinelib.client.gui.GuiItem;
import com.noobte.machinelib.client.gui.PopupBG;
import com.noobte.machinelib.client.gui.GuiButtonWrapper;
import com.noobte.machinelib.client.gui.TextFieldComponent;
import com.noobte.machinelib.client.gui.GuiTextLabel;
import com.noobte.markets.api.IAccount;
import com.noobte.markets.api.listing.ChestSeller;
import com.noobte.markets.common.market.FleeSettings;
import com.noobte.markets.common.registry.MKItems;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

public class SettingGui extends GuiComponent{

	PopupBG bg;
	MarketGui gui;
	public int selectingPay = 2;
	GuiTextLabel payAdrLabel = null;
	GuiTextLabel prodAdrLabel = null;
	FleeSettings settings;
	GuiComponent layer1;
	TextFieldComponent percentage;
	
	
	public SettingGui(MarketGui gui, int right, int bottom, IAccount def, FleeSettings settings) {
		super(gui, gui.getGuiLeft(), gui.getGuiTop(), right, bottom);
		this.settings = settings;
		this.gui = gui;
		this.bg = new PopupBG(gui,  gui.getGuiLeft(), gui.getGuiTop(), right, bottom, true);
		this.bg.addChild(new GuiTextLabel(gui, 0, 5, 50, 10, "Settings", 0xFFFAFAFA));
		
		this.bg.addChild(new GuiButtonWrapper(gui, 10, "X", right - 15, 0,15, 15));
		
	//	this.bg.addChild(new PopupButton(gui, 11, "Set", right - 20, 80,20, 20));
		this.bg.addChild(new GuiButtonWrapper(gui, 11, "Set", right - 20, bottom - 20,20, 20));
	//	this.bg.addChild(new TextLabel(gui, 0, 80, 50, 10, "Default Payment Address", 0xFFFAFAFA));
	//	payAdrLabel = new TextLabel(gui, 0, 90, 50, 10, "NONE!", 0xFFFF0000);
	//	this.bg.addChild(payAdrLabel);
		Runnable oc1 = ()->{
			selectingPay = 1;//ware
		};
		Runnable oc2 = ()->{
			selectingPay = 0;//tax
		};
		Runnable oc3 = ()->{
			selectingPay = 3;//tax
		};
		String lab = "NONE!";
		if(settings.ownerWallet != null)
		{
			ChestSeller tx = new ChestSeller(settings.ownerWallet, settings.ownerWalletFace);
			lab = tx.getLabel(gui.mc.world);
		}
		String lab2 = "NONE!";
		if(settings.pos != null)
		{
			ChestSeller tx = new ChestSeller(settings.pos, settings.face);
			lab2 = tx.getLabel(gui.mc.world);
		}
		this.bg.addChild(new GuiButtonWrapper(gui, 0, "O", right - 20, bottom - 40,20, 20, oc1));
		this.bg.addChild(new GuiTextLabel(gui, 0, bottom - 40, 50, 10, "Default Warehouse Address", 0xFFFAFAFA));
		prodAdrLabel = new GuiTextLabel(gui, 0, bottom - 30, 50, 10, lab2,"NONE!".equals(lab2) ? 0xFFFF0000 : 0xFFFAFAFA);
		this.bg.addChild(prodAdrLabel);
		this.bg.addChild(new GuiButtonWrapper(gui, 0, "O", right - 20, bottom - 60,20, 20, oc2));
		this.bg.addChild(new GuiTextLabel(gui, 0, bottom - 60, 50, 10, "Tax Address", 0xFFFAFAFA));
		payAdrLabel = new GuiTextLabel(gui, 0, bottom - 50, 50, 10, lab,"NONE!".equals(lab) ? 0xFFFF0000 : 0xFFFAFAFA);
		this.bg.addChild(payAdrLabel);
		this.layer1 = new GuiComponent(gui, 0, 0, right, bottom, false);
		this.bg.addChild(layer1);

		this.bg.addChild(new GuiTextLabel(gui, 0, bottom - 100, 50, 10, "% Fee (rounded up)", 0xFFFAFAFA));
		this.percentage = new TextFieldComponent(gui, 0, parent.getMC().fontRenderer, right-50,  bottom - 100, 40, 12,(c) ->{
			return ("" + c).matches("[\\d\\x08\\x7F\\.]") || c == 0;
		},
		(s)->{
			try {
				if(Float.parseFloat(s) > 100) {
					percentage.setText("100.0");
				}
			}catch (NumberFormatException nfe) {
			}
		});
		this.percentage.setText(settings.percentFee + "");
		this.bg.addChild(percentage);
		this.bg.addChild(new GuiTextLabel(gui, right - 8, bottom - 98, 50, 10, "%", 0xFFFAFAFA));
		
		this.bg.addChild(new GuiButtonWrapper(gui, 0, "O", right - 20, bottom - 80,20, 20, oc3));
		this.bg.addChild(new GuiTextLabel(gui, 0, bottom - 80, 50, 10, "Fixed Tax", 0xFFFAFAFA));
		layer1.addChild(new SearchableItem(gui, settings.fixedFee, settings.fixedFee.getCount(), right - 40,  bottom - 80, 16, 16));
	}
	
	public void mouseReleased(int mouseX, int mouseY, int state) {
		super.mouseReleased(mouseX, mouseY, state);
		bg.mouseReleased(mouseX, mouseY, state);
	}
	
	public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
		super.mouseClicked(mouseX, mouseY, mouseButton);
		boolean mc = bg.mouseClicked(mouseX, mouseY, mouseButton);
		return mc;
	}

	public boolean contains(int mouseX, int mouseY) {
		return bg.contains(mouseX, mouseY);
	}

	public boolean clickStack(ItemStack stack) {
		if(!stack.isEmpty()) {
			if(stack.getItem() == MKItems.ADDRESS) {
				NBTTagCompound comp = stack.getTagCompound();
				System.out.println(selectingPay);
				if(comp != null) {
					if(selectingPay == 0) {
						settings.ownerWallet = new BlockPos(comp.getInteger("x"),comp.getInteger("y"),comp.getInteger("z"));
						settings.ownerWalletFace = EnumFacing.values()[comp.getInteger("f")];
						if(payAdrLabel != null) {
							if(settings.ownerWallet.getDistance(gui.pos.getX(),gui.pos.getY(), gui.pos.getZ()) > 32) {
								payAdrLabel.setText("TOO FAR! (" + settings.ownerWallet.getX() + " " + settings.ownerWallet.getY() + " " + settings.ownerWallet.getZ()  + ")");
								payAdrLabel.setColor(0xFFFF0000);
							}else {
								payAdrLabel.setColor(0xFFFFFFFF);
								payAdrLabel.setText(gui.mc.world.getBlockState(settings.ownerWallet).getBlock().getLocalizedName() + 
										" (" + settings.ownerWallet.getX() + " " + settings.ownerWallet.getY() + " " + settings.ownerWallet.getZ()  + ")");
							}
						}
						if(settings.ownerWallet.equals(settings.pos)) {
							settings.pos = null;
							if(prodAdrLabel != null) {
								prodAdrLabel.setText("MUST BE DIFFERENT!");
								prodAdrLabel.setColor(0xFFFF0000);
							}
						}
					}else if(selectingPay == 1){
						settings.pos = new BlockPos(comp.getInteger("x"),comp.getInteger("y"),comp.getInteger("z"));
						settings.face = EnumFacing.values()[comp.getInteger("f")];
						if(prodAdrLabel != null) {
							if(settings.pos.getDistance(gui.pos.getX(),gui.pos.getY(), gui.pos.getZ()) > 32) {
								prodAdrLabel.setText("TOO FAR! (" + settings.pos.getX() + " " + settings.pos.getY() + " " + settings.pos.getZ()  + ")");
								prodAdrLabel.setColor(0xFFFF0000);
							}else {
								prodAdrLabel.setColor(0xFFFFFFFF);
								prodAdrLabel.setText(gui.mc.world.getBlockState(settings.pos).getBlock().getLocalizedName() + 
										" (" + settings.pos.getX() + " " + settings.pos.getY() + " " + settings.pos.getZ()  + ")");
							}
						}
						if(settings.pos.equals(settings.ownerWallet)) {
							settings.ownerWallet = null;
							if(payAdrLabel != null) {
								payAdrLabel.setText("MUST BE DIFFERENT!");
								payAdrLabel.setColor(0xFFFF0000);
							}
						}
					}
				}
				return true;
			}else if(selectingPay == 3){
				ItemStack s = stack.copy();
				if(ItemStack.areItemsEqual(stack, settings.fixedFee)) {
					settings.fixedFee.grow(1);
				}else {
					s.setCount(1);
					settings.fixedFee = s;
				}
				layer1.clearChildren();
				layer1.addChild(new SearchableItem(gui, settings.fixedFee, settings.fixedFee.getCount(), 150 - 20,  150 - 80, 16, 16));
				
				return true;
			}
		}
		return false;
	}

	public FleeSettings getSettings() {
		try {
			settings.percentFee = Float.parseFloat(percentage.getText());
		}catch (NumberFormatException nfe){
			
		}
		return settings;
	}
	
	public boolean keyTyped(char typedChar, int keyCode) throws IOException {
		return bg.keyTyped(typedChar, keyCode);
	}

	@Override
	public void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY, Vector2f absolute) {
	//	super.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);
		bg.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY,absolute);
	}

	@Override
	public void drawGuiContainerForegroundLayer(int mouseX, int mouseY, Vector2f absolute) {
	//	super.drawGuiContainerForegroundLayer(mouseX, mouseY);
		bg.drawGuiContainerForegroundLayer(mouseX, mouseY, absolute);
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