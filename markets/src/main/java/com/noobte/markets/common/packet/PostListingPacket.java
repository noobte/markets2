package com.noobte.markets.common.packet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.noobte.markets.Main;
import com.noobte.markets.api.IAccount;
import com.noobte.markets.api.IMarket;
import com.noobte.markets.api.listing.IListing;
import com.noobte.markets.api.listing.ITradeable;
import com.noobte.markets.api.listing.Listing;
import com.noobte.markets.common.market.PlayerAccount;
import com.noobte.markets.common.market.TradeableItem;

import io.netty.buffer.ByteBuf;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;

public class PostListingPacket implements IMessage, IMessageHandler<PostListingPacket, IMessage>{
	
	BlockPos bp;
	IListing listing;

	public PostListingPacket(BlockPos pos, IListing listing) {
		this.listing = listing;
		this.bp = pos;
	}
	
	public PostListingPacket() {
		
	}
	
	@Override
	public IMessage onMessage(PostListingPacket message, MessageContext ctx) {
		if(ctx.side == Side.SERVER) {
			TileEntity ent = ctx.getServerHandler().player.world.getTileEntity(message.bp);
			if(ent != null && ent instanceof  IMarket) {
				IMarket mk = (IMarket) ent;
				listing = message.listing;
				if(listing != null) {
					mk.postTrade(ctx.getServerHandler().player,message.bp, listing);
				}
				return null;
			}
		}else {
		}
		return null;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		this.bp = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
		this.listing = new Listing(ByteBufUtils.readTag(buf));
	}

	@Override
	public void toBytes(ByteBuf buf) {
			buf.writeInt(bp.getX());
			buf.writeInt(bp.getY());
			buf.writeInt(bp.getZ());
			ByteBufUtils.writeTag(buf, this.listing.toNBT());
	}

}
