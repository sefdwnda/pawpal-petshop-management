package com.petshop.model;

public class StockPurchase {
    private int id;
    private int productId;
    private String productName;
    private String supplierName;
    private int qty;
    private int unitCost;
    private String purchaseDate;

    public StockPurchase(int id, int productId, String productName, String supplierName, int qty, int unitCost, String purchaseDate) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.supplierName = supplierName;
        this.qty = qty;
        this.unitCost = unitCost;
        this.purchaseDate = purchaseDate;
    }

    public int getId() { return id; }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getSupplierName() { return supplierName; }
    public int getQty() { return qty; }
    public int getUnitCost() { return unitCost; }
    public String getPurchaseDate() { return purchaseDate; }
}