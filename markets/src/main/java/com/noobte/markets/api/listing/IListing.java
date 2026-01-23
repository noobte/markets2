package com.noobte.markets.api.listing;

import java.util.List;
import java.util.UUID;

import com.noobte.markets.api.IAccount;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;

public interface IListing extends Comparable<IListing>{
	
	List<ITradeable> getProducts();
	void setProducts(List<ITradeable> prod);
	List<ITradeable> getPayments();
	void setPayments(List<ITradeable> pays);

	UUID getId();
	
	void toBuffer(ByteBuf buf);

	NBTTagCompound toNBT();

	String getLabel();

	void shrink(int count);

	int remaining();

	IAccount getPaymentAddr();
	IAccount getProductAddr();
	void setProdAddr(IAccount wareAddr);
	
}
