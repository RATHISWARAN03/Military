package com.milassert.model;

import java.time.LocalDate;

public class Transfer {
	private int id;
	private int fromBaseId;
	private int toBaseId;
	private int assetTypeId;
	private int quantity;
	private LocalDate transferDate;
	
	public Transfer() {
	}
	
	public Transfer(int id, int fromBaseId, int toBaseId, int assetTypeId, int quantity, LocalDate transferDate) {
		super();
		this.id = id;
		this.fromBaseId = fromBaseId;
		this.toBaseId = toBaseId;
		this.assetTypeId = assetTypeId;
		this.quantity = quantity;
		this.transferDate = transferDate;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getFromBaseId() {
		return fromBaseId;
	}

	public void setFromBaseId(int fromBaseId) {
		this.fromBaseId = fromBaseId;
	}

	public int getToBaseId() {
		return toBaseId;
	}

	public void setToBaseId(int toBaseId) {
		this.toBaseId = toBaseId;
	}

	public int getAssetTypeId() {
		return assetTypeId;
	}

	public void setAssetTypeId(int assetTypeId) {
		this.assetTypeId = assetTypeId;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public LocalDate getTransferDate() {
		return transferDate;
	}

	public void setTransferDate(LocalDate transferDate) {
		this.transferDate = transferDate;
	}

	@Override
	public String toString() {
		return "Transfer [id=" + id + ", fromBaseId=" + fromBaseId + ", toBaseId=" + toBaseId + ", assetTypeId="
				+ assetTypeId + ", quantity=" + quantity + ", transferDate=" + transferDate + "]";
	}
}
