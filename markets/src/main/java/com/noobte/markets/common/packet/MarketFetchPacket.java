package com.noobte.markets.common.packet;

import com.noobte.markets.Main;
import com.noobte.markets.api.IMarket;
import com.noobte.markets.client.gui.GuiMarket;
import com.noobte.markets.common.market.FilterOptions;

import io.netty.buffer.ByteBuf;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;

public class MarketFetchPacket implements IMessage, IMessageHandler<MarketFetchPacket, IMessage>{
	
	IMarket market;
	BlockPos bp;
	FilterOptions filter;

	public MarketFetchPacket(IMarket market) {
		this.market = market;
	}

	public MarketFetchPacket(BlockPos market, FilterOptions filter) {
		this.bp = market;
		this.filter = filter;
	}
	
	public MarketFetchPacket() {
		
	}
	
	@Override
	public IMessage onMessage(MarketFetchPacket message, MessageContext ctx) {
		if(ctx.side == Side.SERVER) {
			TileEntity ent = ctx.getServerHandler().player.world.getTileEntity(message.bp);
			if(ent != null && ent instanceof  IMarket) {
				return new MarketFetchPacket(((IMarket) ent).snapshot(message.filter));
			}
		}else {
			Main.proxy.updateGui(message.market);
		}
		return null;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		if(buf.readBoolean())
		{
			buf.readBoolean();
			this.market = new GuiMarket(buf);
		}
		else if(buf.readBoolean())
		{
			this.bp = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
			this.filter = FilterOptions.fromBuffer(buf);
		}
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeBoolean(this.market != null);
		buf.writeBoolean(this.bp != null);
		if(this.market != null) {
			this.market.toBuffer(buf);
		}else if (bp != null) {
			buf.writeInt(bp.getX());
			buf.writeInt(bp.getY());
			buf.writeInt(bp.getZ());
			filter.toBuffer(buf);
		}
	}

}
