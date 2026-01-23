package com.noobte.markets.common.packet;

import com.noobte.markets.api.IMarket;
import com.noobte.markets.common.market.FleeSettings;

import io.netty.buffer.ByteBuf;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;

public class SetSettings implements IMessage, IMessageHandler<SetSettings, IMessage>{
	
	BlockPos bp;
	FleeSettings settings;

	public SetSettings(BlockPos market, FleeSettings settings) {
		this.bp = market;
		this.settings = settings;
	}
	
	public SetSettings() {
		
	}
	
	@Override
	public IMessage onMessage(SetSettings message, MessageContext ctx) {
		if(ctx.side == Side.SERVER) {
			TileEntity ent = ctx.getServerHandler().player.world.getTileEntity(message.bp);
			settings = message.settings;
			if(ent != null && ent instanceof IMarket) {
				if(ctx.getServerHandler().player.getUniqueID().equals(((IMarket)ent).getOwner())) {
					((IMarket)ent).setSettings(settings);
					System.out.println(((IMarket)ent).getSettings().ownerWallet);
				}
			}
		}
		return null;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		this.bp = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
		this.settings = FleeSettings.fromBuffer(buf);
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(bp.getX());
		buf.writeInt(bp.getY());
		buf.writeInt(bp.getZ());
		settings.toBuffer(buf);
	}

}
