package com.noobte.markets.api.listing;

import java.util.ArrayList;
import java.util.List;

import com.noobte.machinelib.api.item.IItemStack;
import com.noobte.machinelib.api.json.JClass;
import com.noobte.machinelib.api.player.IPlayer;

import io.netty.buffer.ByteBuf;

public interface ITradeable {
	
	String getLabel();
	
	boolean consume(IPlayer player, boolean simulate);
	boolean give(IPlayer player, boolean simulate);
	
	int getCount();

	static List<ITradeable> copy(List<ITradeable> items) {
		ArrayList<ITradeable> l1 = new ArrayList<ITradeable>();
		for(ITradeable tr : items) {
			l1.add(tr.copy());
		}
		return l1;
	}

	ITradeable copy();

	void setCount(int i);

	boolean matches(IItemStack s);

	void toBuffer(ByteBuf buf);

	JClass toJSON();

	static List<ITradeable> copyMult(List<ITradeable> items, int count) {
		ArrayList<ITradeable> l1 = new ArrayList<ITradeable>();
		for(ITradeable tr : items) {
			ITradeable cpy = tr.copy();
			cpy.setCount(cpy.getCount() * count);
			l1.add(cpy);
		}
		return l1;
	}
	
	
}
