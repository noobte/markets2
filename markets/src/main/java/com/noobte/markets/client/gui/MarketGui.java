package com.noobte.markets.client.gui;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import javax.vecmath.Vector2f;

import org.lwjgl.input.Mouse;

import com.noobte.machinelib.api.item.IItemStack;
import com.noobte.machinelib.client.gui.GuiButtonWrapper;
import com.noobte.machinelib.client.gui.GuiComponent;
import com.noobte.machinelib.client.gui.IGuiComponent;
import com.noobte.machinelib.client.gui.ItemDropDown;
import com.noobte.machinelib.client.gui.MachineGuiWrapper;
import com.noobte.machinelib.client.gui.TextFieldComponent;
import com.noobte.machinelib.common.block.MachineTileEntity;
import com.noobte.markets.Main;
import com.noobte.markets.NetworkWrapper;
import com.noobte.markets.api.IMarket;
import com.noobte.markets.api.listing.IListing;
import com.noobte.markets.client.proxy.ClientProxy;
import com.noobte.markets.common.market.Category;
import com.noobte.markets.common.market.FilterOptions;
import com.noobte.markets.common.packet.BuyPacket;
import com.noobte.markets.common.packet.MarketFetchPacket;
import com.noobte.markets.common.packet.PostListingPacket;
import com.noobte.markets.common.packet.SetSettings;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

public class MarketGui extends MachineGuiWrapper{
	
	boolean updated = false;
	protected IMarket market = null;
	Object lock = new Object();
	TradeList list;
	BlockPos pos;
	SettingGui settings = null;
	PostListingGui post = null;
	ItemDropDown drop = null;
	FilterOptions filter = new FilterOptions();
	TextFieldComponent searchBar;
	GuiComponent guiContainer;
	GuiComponent catContainer;
	UUID selected = null;
	int buttonIds = 13;
	int catYoff = 0;
	
	public MarketGui(InventoryPlayer player, MachineTileEntity te) {
		super(player, te, 41,33);
		((ClientProxy)Main.proxy).openGui = this;
		this.pos = te.getPos();
		NetworkWrapper.networkWrapper.sendToServer(new MarketFetchPacket(te.getPos(),filter));
	}
	void initCategory(Category c, int xpos, int ypos) {
		catContainer.addChild(new GuiButtonWrapper(this, 100 + c.getId(), c.getLabel(), xpos,ypos + catYoff, 50, 8));
		catYoff += 9;
		if(c.open()) {
			for(Category c2 : c.children) {
				initCategory(c2, xpos + 1, ypos);;
			}
		}
	}

	void updateList() {
		
		if(market != null) {
			updated = false;
		//	if(list != null) {
	//			list.list = market.getListings();
	//			Collections.sort(list.list);
	//		}else {
			int ly =  this.getGuiTop() + 7;
			int lx =  this.getGuiLeft() + 60;
			int lw =  this.xSize - (lx) + this.guiLeft - 29;
			int lh =  100;
			List<IListing> l1 = market.getListings();
			Collections.sort(l1);
			list = new TradeList(this, l1, lx, ly, lw, lh);
						// new TradeList(this, l1, lw, lh + lh, this.guiTop + ly, ly + lh, lx + this.guiLeft, 18, width, height);
		//	}
			if(mc.player.getPersistentID().equals(market.getOwner()))
				addButton(new MarketGuiButton(9, this.guiLeft + this.xSize - 28, this.guiTop + 58, 20,20, "*"));
		}
		catContainer.clearChildren();
		catYoff = 0;
		Category c = Category.ALL;
		initCategory(c, 7, 22);
	}
	
	@Override
	public void initGui() {
		super.initGui();
		this.guiTop = 29;
		this.ySize = 199;
		this.xSize = 256;
		this.guiLeft = 125 - 41;

		this.buttonList.clear();
		this.guiContainer = new GuiComponent(this, this.guiLeft, this.guiTop, this.xSize, this.ySize);
		searchBar = new TextFieldComponent(this, 12, this.fontRenderer, 8, 8, 50, 12, (s) -> (true));
		this.guiContainer.addChild(searchBar);
		this.catContainer = new GuiComponent(this, 0, 0, this.xSize, this.ySize, false);
		this.guiContainer.addChild(catContainer);

		synchronized (lock) {
			updateList();
		}
		this.guiContainer.addChild(new GuiButtonWrapper(this, 0, "$", this.xSize - 28, 7, 20, 20));
		this.guiContainer.addChild(new GuiButtonWrapper(this, 1, "+", this.xSize - 28, 28, 20, 20));
		
	}
	
	@Override
	protected void actionPerformed(GuiButton button) throws IOException {
		super.actionPerformed(button);

		
		if(button.id == 0 && market.getListing(selected) != null) {
			NetworkWrapper.networkWrapper.sendToServer(new BuyPacket(pos, selected));
			NetworkWrapper.networkWrapper.sendToServer(new MarketFetchPacket(pos,filter));
		}else
		{
			synchronized (lock) {
				if(button.id == 1) {
					this.post = new PostListingGui(this, 150, 150, (market != null && market.getWareAddr() == null));
				}else if(button.id == 2) {
					if(this.post != null) {
						IListing listing = this.post.getListing();
						if(listing != null) {
							NetworkWrapper.networkWrapper.sendToServer(new PostListingPacket(pos, listing));
							NetworkWrapper.networkWrapper.sendToServer(new MarketFetchPacket(pos,filter));
						}
					}
				}else if(button.id == 3) {
					if(post != null)
						post.selectingPay = 2;
				}else if(button.id == 4) {
					if(post != null)
						post.selectingPay = 1;
				}else if(button.id == 6) {
					post = null;
				}else if(button.id == 7) {
					if(drop != null) {
						IItemStack s1 = drop.stack.copy();
						s1.setCount(1);
						filter.item = s1;
						list.list.clear();
						NetworkWrapper.networkWrapper.sendToServer(new MarketFetchPacket(pos,filter));
						drop = null;
					}
				}else if(button.id == 8) {
					if(drop != null) {
						IItemStack s1 = drop.stack.copy();
						s1.setCount(1);
						filter.currency = s1;
						list.list.clear();
						NetworkWrapper.networkWrapper.sendToServer(new MarketFetchPacket(pos,filter));
						drop = null;
					}
				}else if(button.id == 9) {
					this.settings = new SettingGui(this, 170, 150, market != null ? market.getWareAddr() : null, market.getSettings());
				}else if(button.id == 10) {
					this.settings = null;
				}else if(button.id == 11) {
					if(this.settings != null) {
						NetworkWrapper.networkWrapper.sendToServer(new SetSettings(pos, this.settings.getSettings()));
				//		NetworkWrapper.networkWrapper.sendToServer(new MarketFetchPacket(pos,filter));
						this.settings = null;
					}
				}else if(button.id >= 100) {
					Category c = Category.ALL.getCat(button.id - 100);
					filter.cat = c;
					filter.item = ItemStack.EMPTY;
					c.setOpen(!c.open());
					NetworkWrapper.networkWrapper.sendToServer(new MarketFetchPacket(pos,filter));
				}
				
				
			}
		}
	}
	
	
	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		((ClientProxy)Main.proxy).openGui  = null;
	}
	
	@Override
	public void drawBackground(int tint) {
		super.drawBackground(tint);
		synchronized (lock) {
		//	if(list != null)
		//		list.drawBackground();
		}
	}
	
	@Override
	protected void keyTyped(char typedChar, int keyCode) throws IOException {
		synchronized (lock) {
			System.out.println((int)typedChar + " " + keyCode);
			if(list != null) {
				list.keyTyped(typedChar, keyCode);
			}
			if(drop != null) {
				if(typedChar == 27 && keyCode == 1) {
					drop = null;
				}
			}else if(settings != null) {
				if(typedChar == 27 && keyCode == 1) {
					settings = null;
				}else {
					settings.keyTyped(typedChar, keyCode);
				}
			}else if(post != null) {
				if(typedChar == 27 && keyCode == 1) {
					post = null;
				}else {
					post.keyTyped(typedChar, keyCode);
				}
			}else if(guiContainer != null) {
				if(guiContainer.keyTyped(typedChar, keyCode))
				{
					filter.textQuery = searchBar.getText();
					NetworkWrapper.networkWrapper.sendToServer(new MarketFetchPacket(pos,filter));
					if(!(typedChar == 27 && keyCode == 1)) {
						return;
					}
				}
				super.keyTyped(typedChar, keyCode);
			}
		}
	}
	
	@Override
	protected void mouseReleased(int mouseX, int mouseY, int state) {
		synchronized (lock) {
			if(list != null) {
				list.mouseReleased(mouseX, mouseY, state);
			}
			if(settings != null && settings.contains(mouseX, mouseY))
				settings.mouseReleased(mouseX, mouseY, state);
			else if(post != null && post.contains(mouseX, mouseY)) {
				post.mouseReleased(mouseX, mouseY, state);
			}else if(guiContainer != null)
			{
				guiContainer.mouseReleased(mouseX, mouseY, state);
				super.mouseReleased(mouseX, mouseY, state);
			}
		}
		
	}
	
	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {

		synchronized (lock) {
			if (drop != null && drop.contains(mouseX, mouseY)) {
				drop.mouseClicked(mouseX, mouseY, mouseButton);
			}else if(settings != null && settings.contains(mouseX, mouseY))
			{
				drop = null;
				settings.mouseClicked(mouseX, mouseY, mouseButton);
			}
			else if(post != null && post.contains(mouseX, mouseY))
			{
				drop = null;
				if(post != null)
					post.selectingPay = 0;
				post.mouseClicked(mouseX, mouseY, mouseButton);
			}else if(list != null && list.contains(mouseX, mouseY)) {
				drop = null;
				list.mouseClicked(mouseX, mouseY, mouseButton);
			}else if(guiContainer != null && !guiContainer.mouseClicked(mouseX, mouseY, mouseButton))
			{
				drop = null;
				super.mouseClicked(mouseX, mouseY, mouseButton);
			}
		}
	}
	
	@Override
	public void handleMouseInput() throws IOException {
        int mouseX = Mouse.getEventX() * this.width / this.mc.displayWidth;
        int mouseY = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;

        super.handleMouseInput();
        synchronized (lock) {
            if (this.list != null)
                this.list.handleMouseInput(mouseX, mouseY);
		}

	}
	
	@Override
	protected void handleMouseClick(Slot slotIn, int slotId, int mouseButton, ClickType type) {
		synchronized (lock) {
			if(slotIn != null ) {
				if(settings != null) {
					if(settings.clickStack(slotIn.getStack()))
						return;
				}
				if(post != null){
					if(post.clickStack(slotIn.getStack()))
						return;
				}
				if(mouseButton == 1 && !slotIn.getStack().isEmpty())
				{
			        int i = Mouse.getEventX() * this.width / this.mc.displayWidth;
			        int j = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
					drop = new ItemDropDown(this, slotIn.getStack(), i, j, 60, 40);
					return;
				}
			}
			super.handleMouseClick(slotIn, slotId, mouseButton, type);
		}
	}
	
	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		synchronized (lock) {
			if(market != null) {
				if(updated) {
					updateList();
				}
				if(list != null)
				{
					list.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY, new Vector2f(0,0));
				}
				if(guiContainer != null)
				{
					guiContainer.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY, new Vector2f(0,0));
				}
				if(post != null)
				{
					post.drawGuiContainerBackgroundLayer(partialTicks,mouseX, mouseY, new Vector2f(0,0));
				}
				if(settings != null) {
					settings.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY, new Vector2f(0,0));
				}
				if(drop != null)
					drop.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY, new Vector2f(0,0));
			}else {
				this.fontRenderer.drawString("Loading", (this.xSize / 2 - this.fontRenderer.getStringWidth("Loading") / 2) + 3, 16, 4210752);
			}
		}

		synchronized (lock) {
			if(guiContainer != null)
			{
				guiContainer.drawGuiContainerForegroundLayer(mouseX, mouseY, new Vector2f(0,0));
			}
			if(list != null)
			{
				list.drawGuiContainerForegroundLayer(mouseX, mouseY, new Vector2f(0,0));
			}
			if(post != null)
			{
				post.drawGuiContainerForegroundLayer(mouseX, mouseY, new Vector2f(0,0));
			}
			if(settings != null) {
				settings.drawGuiContainerForegroundLayer(mouseX, mouseY, new Vector2f(0,0));
			}
			if(drop != null)
			{
				drop.drawGuiContainerForegroundLayer(mouseX, mouseY, new Vector2f(0,0));
			}
		}
	}
	
	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		super.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);
	}
	
	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		super.drawGuiContainerForegroundLayer(mouseX, mouseY);
	}
	
	public void updateMarket(IMarket market) {
		synchronized (lock) {
			this.updated = true;
			this.market = market;
			this.post = null;
		}
	}
	
	@Override
	public void setPopup(IGuiComponent itemDropDown) {
		
		this.drop = (ItemDropDown) itemDropDown;
	}
}
