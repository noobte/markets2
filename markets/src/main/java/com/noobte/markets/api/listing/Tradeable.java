package com.noobte.markets.api.listing;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTBase;

public abstract class Tradeable implements ITradeable {

	public abstract void toBuffer(ByteBuf buf);

	public abstract NBTBase toNBT();

	
}
