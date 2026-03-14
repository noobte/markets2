package com.noobte.markets.api.listing;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.noobte.machinelib.api.item.IItemStack;
import com.noobte.machinelib.api.json.JClass;
import com.noobte.markets.Main;
import com.noobte.markets.api.IAccount;
import com.noobte.markets.common.market.TradeableItem;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.ByteBufUtils;

public class Listing implements IListing {
	
	IAccount paymentAddr;
	IAccount productAddr;
	List<ITradeable> products = new ArrayList<ITradeable>();
	List<ITradeable> payments = new ArrayList<ITradeable>();
	UUID id;
	public int offers;
	
	public Listing(JClass c) {
		this.products = new ArrayList<ITradeable>();
		this.payments = new ArrayList<ITradeable>();
		int prods = c.getInt("prods");
		int pays = c.getInt("pays");
		this.offers = c.getInt("offers");
		
		for(int i = 0; i < prods;i++) {
			this.products.add(new TradeableItem(c.getJClass("prod_"+i)));
		}
		for(int i = 0; i < pays;i++) {
			this.payments.add(new TradeableItem(c.getJClass("pays_"+i)));
		}
		this.id = UUID.fromString(c.getString("id"));

		int sid = c.getInt("pay_adr_type");
		if(sid == 0) {
			this.paymentAddr = new ChestSeller(c.getJClass("pay_adr"));//.getCompoundTag("pay_adr"));
		}
		int pid = c.getInt("prod_adr_type");
		if(pid == 0) {
			this.productAddr = new ChestSeller(c.getJClass("prod_adr"));
		}
	}
/*
	public Listing(NBTTagCompound listingComp) {
		this.products = new ArrayList<ITradeable>();
		this.payments = new ArrayList<ITradeable>();
		int prods = listingComp.getInteger("prods");
		int pays = listingComp.getInteger("pays");
		for(int i = 0; i < prods;i++) {
			this.products.add(new TradeableItem(listingComp.getCompoundTag("trade_prod"+i)));
		}
		for(int i = 0; i < pays;i++) {
			this.payments.add(new TradeableItem(listingComp.getCompoundTag("trade_pay"+i)));
		}
		this.id = listingComp.getUniqueId("id");
		this.offers = listingComp.getInteger("offers");
		int sid = listingComp.getInteger("pay_adr_type");
		if(sid == 0) {
			this.paymentAddr = new ChestSeller(listingComp.getCompoundTag("pay_adr"));
		}
		int pid = listingComp.getInteger("prod_adr_type");
		if(pid == 0) {
			this.productAddr = new ChestSeller(listingComp.getCompoundTag("prod_adr"));
		}
	}*/

	public Listing(int offers, IAccount pay_adr) {
		this.offers = offers;
		this.id = UUID.randomUUID();
		this.paymentAddr = pay_adr;
		this.productAddr = pay_adr;
	}

	public Listing(int offers, IAccount pay_adr, IAccount prod_adr) {
		this.offers = offers;
		this.id = UUID.randomUUID();
		this.paymentAddr = pay_adr;
		this.productAddr = prod_adr;
	}

	@Override
	public List<ITradeable> getProducts() {
		return products;
	}

	@Override
	public List<ITradeable> getPayments() {
		return payments;
	}

	@Override
	public void toBuffer(ByteBuf buf) {
		buf.writeInt(products.size());
		buf.writeInt(payments.size());
		buf.writeInt(offers);
		for(ITradeable prod : products)
			prod.toBuffer(buf);
		for(ITradeable pay : payments)
			pay.toBuffer(buf);
		ByteBufUtils.writeUTF8String(buf, id.toString());
	}
	

	@Override
	public JClass toJSON() {
		
		JClass comp = new JClass();
		comp.put("prods", products.size());	
		comp.put("pays", payments.size());	
		for(int i = 0; i < products.size(); i++) {
			comp.put("trade_prod"+i, products.get(i).toJSON());
		}
		for(int i = 0; i < payments.size(); i++) {
			comp.put("trade_pay"+i, payments.get(i).toJSON());
		}
		comp.put("id", id.toString());
		comp.put("offers", offers);
		comp.put("pay_adr_type", 0);
		comp.put("pay_adr", paymentAddr.toJSON());
		comp.put("prod_adr_type", 0);
		comp.put("prod_adr", productAddr.toJSON());
		return comp;
	}
	/*
	@Override
	public NBTTagCompound toNBT() {
		
		NBTTagCompound comp = new NBTTagCompound();
		comp.setInteger("prods", products.size());	
		comp.setInteger("pays", payments.size());	
		for(int i = 0; i < products.size(); i++) {
			comp.setTag("trade_prod"+i, products.get(i).toNBT());
		}
		for(int i = 0; i < payments.size(); i++) {
			comp.setTag("trade_pay"+i, payments.get(i).toNBT());
		}
		comp.setUniqueId("id", id);
		comp.setInteger("offers", offers);
		comp.setInteger("pay_adr_type", 0);
		comp.setTag("pay_adr", paymentAddr.toNBT());
		comp.setInteger("prod_adr_type", 0);
		comp.setTag("prod_adr", productAddr.toNBT());
		return comp;
	}*/

	public Listing addProd(IItemStack itemStack, int count) {
		this.products.add(new TradeableItem(itemStack, count));
		return this;
	}

	public Listing addPays(IItemStack itemStack, int  count) {
		this.payments.add(new TradeableItem(itemStack, count));
		return this;
	}

	@Override
	public String getLabel() {
		String prod = products.size() > 0 ? (products.get(0).getLabel() + " x" + products.get(0).getCount()) : "None";
		String pay =  payments.size() > 0 ? (payments.get(0).getLabel() + " x" + payments.get(0).getCount()) : "None";
		return prod + " for " + pay;
	}

	@Override
	public UUID getId() {
		return id;
	}

	
	
	@Override
	public void shrink(int count) {
		this.offers -= count;
	}

	@Override
	public int remaining() {
		return offers;
	}

	@Override
	public IAccount getPaymentAddr() {
		return paymentAddr;
	}

	@Override
	public IAccount getProductAddr() {
		return productAddr;
	}

	@Override
	public void setProducts(List<ITradeable> prod) {
		this.products = prod;
	}

	@Override
	public void setPayments(List<ITradeable> pays) {
		this.payments = pays;
	}

	@Override
	public int compareTo(IListing o) {
		int ourCost = 0;
		for(ITradeable t : payments) {
			ourCost += Main.costOf(t) * t.getCount();
		}
		int ourValue = 0;
		for(ITradeable t : products) {
			ourValue += Main.costOf(t) * t.getCount();
		}
		int other = 0;
		for(ITradeable t : o.getPayments()) {
			other += Main.costOf(t) * t.getCount();
		}
		int otherValue = 0;
		for(ITradeable t : o.getProducts()) {
			otherValue += Main.costOf(t) * t.getCount();
		}
		return (int) (100 * (((float)otherValue/(other == 0 ? 1 : other)) - ((float)ourValue/(ourCost == 0 ? 1 : ourCost))));
	}

	@Override
	public void setProdAddr(IAccount wareAddr) {
		this.productAddr = wareAddr;
	}

}
