package com.milassert.model;

import java.time.LocalDate;

public class Purchase {
    private int id;
    private int baseId;
    private int assetTypeId; // ✔ FIXED NAME
    private int quantity;
    private LocalDate purchaseDate;

    public Purchase() {}

    public Purchase(int id, int baseId, int assetTypeId, int quantity, LocalDate purchaseDate) {
        this.id = id;
        this.baseId = baseId;
        this.assetTypeId = assetTypeId;
        this.quantity = quantity;
        this.purchaseDate = purchaseDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBaseId() {
        return baseId;
    }

    public void setBaseId(int baseId) {
        this.baseId = baseId;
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

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    @Override
    public String toString() {
        return "Purchase [id=" + id + ", baseId=" + baseId + ", assetTypeId=" + assetTypeId +
               ", quantity=" + quantity + ", purchaseDate=" + purchaseDate + "]";
    }
}
