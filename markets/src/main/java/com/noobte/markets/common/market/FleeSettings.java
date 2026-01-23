package com.noobte.markets.common.market;

import com.noobte.machinelib.common.network.PacketUtils;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.fml.common.network.ByteBufUtils;

public class FleeSettings {
	
	
	public BlockPos pos;
	public EnumFacing face;
	
	public BlockPos ownerWallet;
	public EnumFacing ownerWalletFace;
	
	public ItemStack fixedFee = ItemStack.EMPTY;
	public float percentFee = 0;
	
	
	public static FleeSettings fromBuffer(ByteBuf buf) {
		FleeSettings f = new  FleeSettings();
		
		f.pos = PacketUtils.readBlockPos(buf);
		f.face = PacketUtils.readFace(buf);
		
		f.ownerWallet = PacketUtils.readBlockPos(buf);
		f.ownerWalletFace = PacketUtils.readFace(buf);
		
		f.fixedFee = ByteBufUtils.readItemStack(buf);
		f.percentFee = buf.readFloat();
		
		
		return f;
	}
	
	public void toBuffer(ByteBuf buf) {
		
		PacketUtils.writeBlockPos(buf, pos);
		PacketUtils.writeFace(buf, face);
		
		PacketUtils.writeBlockPos(buf, ownerWallet);
		PacketUtils.writeFace(buf, ownerWalletFace);
		
		ByteBufUtils.writeItemStack(buf, fixedFee);
		buf.writeFloat(percentFee);

	}

	public static FleeSettings fromNBT(NBTTagCompound comp) {
	    if (!comp.hasKey("buffer", Constants.NBT.TAG_BYTE_ARRAY)) {
	        return new FleeSettings();
	    }

	    byte[] data = comp.getByteArray("buffer");

	    if (data.length == 0) {
	        return new FleeSettings();
	    }

	    ByteBuf buf = Unpooled.wrappedBuffer(data);
	    return fromBuffer(buf);
	}

	public NBTBase toNBT() {
		NBTTagCompound comp = new NBTTagCompound();

		ByteBuf buf = Unpooled.buffer();
		toBuffer(buf);
		
		byte[] data = new byte[buf.readableBytes()];
		buf.readBytes(data);
		comp.setByteArray("buffer", data);
		
		return comp;
	}
	
	
	
}
