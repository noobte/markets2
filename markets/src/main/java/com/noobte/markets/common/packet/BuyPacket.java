package com.noobte.markets.common.packet;

import java.util.UUID;

import com.noobte.markets.api.IAccount;
import com.noobte.markets.api.IMarket;
import com.noobte.markets.api.listing.IListing;
import com.noobte.markets.client.gui.GuiMarket;
import com.noobte.markets.common.market.PlayerAccount;

import io.netty.buffer.ByteBuf;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;

public class BuyPacket implements IMessage, IMessageHandler<BuyPacket, IMessage>{
	
	IMarket market;
	BlockPos bp;
	UUID id;

	public BuyPacket(IMarket market) {
		this.market = market;
	}

	public BuyPacket(BlockPos market, UUID txId) {
		this.bp = market;
		this.id = txId;
	}
	
	public BuyPacket() {
		
	}
	
	@Override
	public IMessage onMessage(BuyPacket message, MessageContext ctx) {
		if(ctx.side == Side.SERVER) {
			TileEntity ent = ctx.getServerHandler().player.world.getTileEntity(message.bp);
			if(ent != null && ent instanceof  IMarket) {
				IMarket mk = (IMarket) ent;
				id = message.id;
				IListing listing = mk.getListing(id);
				if(listing != null) {
					IAccount acc = new PlayerAccount(ctx.getServerHandler().player);
					mk.executeTrade(ctx.getServerHandler().player.world, id,1, acc);
				}
				//	return new BuyPacket((IMarket) ent);
			}
		}else {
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
			this.id = UUID.fromString(ByteBufUtils.readUTF8String(buf));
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
			ByteBufUtils.writeUTF8String(buf, id.toString());
		}
	}

}
